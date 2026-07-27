package cn.fintecher.fplms.service.service;


import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.system.TenantResp;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.vo.TenantVo;
import cn.fintecher.fplms.entity.domain.PlcRoleTenant;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.LoginRequest;
import cn.fintecher.fplms.service.model.response.TenantRuleInfoResponse;
import cn.fintecher.fplms.service.repository.PlcRoleTenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 *  租户操作类
 */
@Service("tenantService")
public class TenantService {


    @Autowired
    private PlcRoleTenantRepository plcRoleDataAuthRepository;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;
    @Value("${overdue.time}")
    private Integer overdueTime;
    @Autowired
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Autowired
    private Configs configs;

    public void selectTenantByUid(String tenantCode, UserModel userModel){
        if(tenantCode.equals(userModel.getSelectTenantCode())){
            return;
        }
        //根据角色列表获取当前拥有的租户
        List<Long> roleIds =  new ArrayList<>();
        roleIds.addAll(userModel.getRoleIds());
        List<String> ownTenant = plcRoleDataAuthRepository.findTenantsByRoleIds(roleIds);
        if(CollectionUtils.isEmpty(ownTenant)){
            return;
        }
        if(!ownTenant.contains(tenantCode)){
            throw new CjjClientException(1000, "当前用户没有拥有此租户，禁止切换");
        }
        userModel.setSelectTenantCode(tenantCode);
        //存入缓存
        jacksonObjectRedisTemplate.opsForValue().set(Constants.USER_ENTITY_REDIS + userModel.getUserId(), userModel,
                overdueTime, TimeUnit.MINUTES);
    }

    /**
     * 获取角色对应的租户
     *
     * @param roleId 角色Id
     * @return TenantRuleInfoResponse
     */
    public TenantRuleInfoResponse selectTenantByUid(Long roleId) {
        // 获取所有租户
        List<TenantResp> tenantRespList = this.getEnabledTenantList();
        // 根据角色Id查询当前角色关联的租户
        List<String> tenantCodes = plcRoleDataAuthRepository.findTenantsByRoleId(roleId);
        // 组装
        List<TenantVo> tenants = tenantRespList.stream().map(tenantResp -> {
            TenantVo tenantVo = new TenantVo();
            tenantVo.setTenantCode(tenantResp.getCode());
            tenantVo.setTenantName(tenantResp.getName());
            tenantVo.setSelected(tenantCodes.contains(tenantResp.getCode()));
            return tenantVo;
        }).collect(Collectors.toList());
        // 返回
        TenantRuleInfoResponse tenantRuleInfoResponse = new TenantRuleInfoResponse();
        tenantRuleInfoResponse.setTenants(tenants);
        return tenantRuleInfoResponse;
    }

    /**
     * 获取启用的租户配置列表
     *
     * @return List<TenantResp>
     */
    public List<TenantResp> getEnabledTenantList() {
        CommonResult<List<TenantResp>> resp = systemBasisFeignClient.getEnabledTenantList();
        if (resp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取租户列表失败");
        }
        List<TenantResp> tenantRespList = resp.getData();
        if (CollectionUtils.isEmpty(tenantRespList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取租户列表失败");
        }
        return tenantRespList;
    }

    /**
     * 设置角色租户
     *
     * @param roleId 角色Id
     * @param tenants 租户
     */
    public void setTenantAndRole(Long roleId, List<String> tenants){
        plcRoleDataAuthRepository.delTenantByRoleId(roleId);
        if (!CollectionUtils.isEmpty(tenants)) {
            this.setRoleTenant(roleId, tenants);
        }
    }

    /**
     * 清理原来角色对应的租户
     *
     * @param roleId 角色Id
     * @param tenants 租户
     */
    public void delTenantByRoleIdAndTenantCode(Long roleId, List<String> tenants){
        plcRoleDataAuthRepository.delTenantByRoleIdAndTenantCode(roleId, tenants);
    }

    /**
     * 设置角色租户
     *
     * @param roleId roleId
     * @param tenants tenants
     */
    public void setRoleTenant(Long roleId, List<String> tenants) {
        List<PlcRoleTenant> plcRoleDataAuthList = new ArrayList<>();
        tenants.forEach(tenant->{
            PlcRoleTenant plcRoleDataAuth = new PlcRoleTenant();
            plcRoleDataAuth.setRoleId(roleId);
            plcRoleDataAuth.setTenantCode(tenant);
            plcRoleDataAuthList.add(plcRoleDataAuth);
        });
        plcRoleDataAuthRepository.saveAll(plcRoleDataAuthList);
    }

    /**
     * 后续动态读取
     *
     * @param req       req
     * @param userModel userModel
     */
    public void setTenant(LoginRequest req, UserModel userModel) {
        List<Long> roleIds =  new ArrayList<>();
        roleIds.addAll(userModel.getRoleIds());
        List<String> ownTenantCode = plcRoleDataAuthRepository.findTenantsByRoleIds(roleIds);
        if(!CollectionUtils.isEmpty(ownTenantCode)){

            List<Map<String,String>> ownTenants = new ArrayList<>();
            // 获取启用的租户列表
            this.getEnabledTenantList().forEach(tenantResp->{
                if (ownTenantCode.contains(tenantResp.getCode())) {
                    Map<String, String> map = new HashMap<>();
                    map.put("tenantCode", tenantResp.getCode());
                    map.put("tenantName", tenantResp.getName());
                    ownTenants.add(map);
                }
            });
            //后续新增方
            userModel.setOwnTenants(ownTenants);
            if (!ownTenants.isEmpty()) {
                // 租户
                String tenantCode = req.getTenantCode();
                // 默认登陆时租户（），否则拥有的租户权限顺序第一个
                String defaultSelectTenantCode = StringUtils.isEmpty(tenantCode) || !ownTenantCode.contains(tenantCode)
                        ? ownTenants.get(0).get("tenantCode") : tenantCode;
                userModel.setSelectTenantCode(defaultSelectTenantCode);
            }
        }
    }
}
