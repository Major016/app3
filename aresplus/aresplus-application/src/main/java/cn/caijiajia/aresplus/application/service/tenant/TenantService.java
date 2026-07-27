package cn.caijiajia.aresplus.application.service.tenant;

import cn.caijiajia.aresplus.application.converter.system.TenantConverter;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.req.system.TenantAddReq;
import cn.caijiajia.aresplus.dto.req.system.TenantGetReq;
import cn.caijiajia.aresplus.dto.req.system.TenantListReq;
import cn.caijiajia.aresplus.dto.req.system.TenantUpdateReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.system.*;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcRoleTenantMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcTenantMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcTenant;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcTenantExample;
import cn.caijiajia.collectionbase.enums.CommonState;
import cn.caijiajia.collectionbase.enums.TenantBusinessType;
import cn.caijiajia.collectionbase.enums.TenantIntegrationMode;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 租户管理
 *
 * @author shijianpeng
 */
@Service
public class TenantService {
    @Resource
    private PlcTenantMapper plcTenantMapper;
    @Resource
    private PlcRoleTenantMapper plcRoleTenantMapper;
    @Resource
    private UserRepository userRepository;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private TenantConverter tenantConverter;

    /**
     * 新增租户
     *
     * @param req req
     * @return CommonResult<TenantAddResp>
     */
    @Transactional(rollbackFor = Exception.class)
    public CommonResult<TenantAddResp> addTenant(TenantAddReq req) {
        // 加锁
        String lockKey = RedisLockKey.TENANT_ADD.getCode() + req.getCode();
        boolean isLock = distributedLock.tryLockV1(lockKey, -1, -1);
        if (!isLock) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.BUSY_OPERATION_MSG);
        }
        try {
            // 校验
            this.checkBeforeAdd(req);
            // 插入新租户
            PlcTenant plcTenant = tenantConverter.toPlcTenant(req);
            // 操作人
            BaseUserModel baseUserModel = req.getBaseUserModel();
            String userName = baseUserModel.getUserName();
            plcTenant.setCreatedBy(userName);
            plcTenant.setUpdatedBy(userName);
            plcTenantMapper.insertSelective(plcTenant);
            // 返回
            return CommonResultUtil.success();
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 修改租户
     *
     * @param req req
     * @return CommonResult<TenantUpdateResp>
     */
    @Transactional(rollbackFor = Exception.class)
    public CommonResult<TenantUpdateResp> updateTenant(TenantUpdateReq req) {
        // 校验
        this.checkBeforeUpdate(req);
        // 根据租户code查询租户信息
        String code = req.getCode();
        PlcTenantExample plcTenantExample = new PlcTenantExample();
        plcTenantExample.createCriteria().andCodeEqualTo(code);
        // 更新租户信息
        PlcTenant updatePlcTenant = tenantConverter.toPlcTenant(req);
        // 更新人
        BaseUserModel baseUserModel = req.getBaseUserModel();
        String userName = baseUserModel.getUserName();
        updatePlcTenant.setUpdatedBy(userName);
        int row = plcTenantMapper.updateByExampleSelective(updatePlcTenant, plcTenantExample);
        if (row > 0) {
            // 更新成功
            if (CommonState.DISABLED.name().equals(updatePlcTenant.getStatus())) {
                // 同步清除租户和角色的授权关系
                plcRoleTenantMapper.deleteByTenantCode(code);
            }
            return CommonResultUtil.success();
        }
        // 更新失败
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "租户不存在");
    }

    /**
     * 获取租户
     *
     * @param req req
     * @return CommonResult<TenantGetResp>
     */
    public CommonResult<TenantGetResp> getTenant(TenantGetReq req) {
        // 根据租户code查询租户信息
        String code = req.getCode();
        PlcTenant plcTenant = plcTenantMapper.selectByCode(code);
        if (plcTenant == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "租户不存在");
        }
        // 组装返回数据
        TenantGetResp resp = tenantConverter.toTenantGetResp(plcTenant);
        return CommonResultUtil.success(resp);
    }

    /**
     * 获取租户列表
     *
     * @param req req
     * @return CommonResult<PageResponse<TenantListResp>>
     */
    public CommonResult<PageResponse<TenantListResp>> getTenantList(TenantListReq req) {
        // 构建查询条件
        PlcTenantExample plcTenantExample = this.assemblePlcTenantExample(req);
        // 查询
        PageResponse<TenantListResp> pageResponse;
        List<PlcTenant> plcTenantList;
        try (Page<PlcTenant> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            // 查询数据
            plcTenantList = plcTenantMapper.selectByExample(plcTenantExample);
            pageResponse = PageResponse.of(page.getTotal(), page.getPages());
        }
        // 查询用户信息
        List<String> userNameList = plcTenantList.stream()
                .map(PlcTenant::getUpdatedBy)
                .collect(Collectors.toList());
        Map<String, String> idAndUserNameMap = userRepository.getRealNameMapByUserName(userNameList);
        // 转换为响应对象
        List<TenantListResp> tenantListRespList = this.assembleTenantListResp(plcTenantList, idAndUserNameMap);
        pageResponse.setContent(tenantListRespList);
        return CommonResultUtil.success(pageResponse);
    }

    /**
     * 获取启用的租户列表
     *
     * @return CommonResult<List<TenantResp>>
     */
    public CommonResult<List<TenantResp>> getEnabledTenantList() {
        // 构建查询条件
        PlcTenantExample plcTenantExample = new PlcTenantExample();
        PlcTenantExample.Criteria criteria = plcTenantExample.createCriteria();
        // 状态
        criteria.andStatusEqualTo(CommonState.ENABLED.name());
        // 查询数据
        List<PlcTenant> plcTenantList = plcTenantMapper.selectByExample(plcTenantExample);
        if (CollectionUtils.isEmpty(plcTenantList)) {
            return CommonResultUtil.success(Collections.emptyList());
        }
        // 转换数据
        List<TenantResp> tenantRespList = tenantConverter.toTenantResp(plcTenantList);
        return CommonResultUtil.success(tenantRespList);
    }

    /**
     * 构建查询条件
     *
     * @param req req
     * @return PlcTenantExample
     */
    private PlcTenantExample assemblePlcTenantExample(TenantListReq req) {
        // 构建查询条件
        PlcTenantExample plcTenantExample = new PlcTenantExample();
        PlcTenantExample.Criteria criteria = plcTenantExample.createCriteria();
        // 租户名称
        String name = req.getName();
        if (StringUtils.isNotBlank(name)) {
            criteria.andNameLike(name);
        }
        // 状态
        String status = req.getStatus();
        if (StringUtils.isNotBlank(status)) {
            criteria.andStatusEqualTo(status);
        }
        // 业务类型
        String type = req.getType();
        if (StringUtils.isNotBlank(type)) {
            criteria.andTypeEqualTo(type);
        }
        // 更新时间-开始
        Date updatedAtStart = req.getUpdatedAtStart();
        if (updatedAtStart != null) {
            criteria.andUpdatedAtGreaterThanOrEqualTo(updatedAtStart);
        }
        // 更新时间-结束
        Date updatedAtEnd = req.getUpdatedAtEnd();
        if (updatedAtEnd != null) {
            criteria.andCreatedAtLessThanOrEqualTo(updatedAtEnd);
        }
        // 默认排序
        plcTenantExample.setOrderByClause("updated_at DESC");
        return plcTenantExample;
    }

    /**
     * 新增租户校验
     *
     * @param req req
     */
    private void checkBeforeAdd(TenantAddReq req) {
        // 通用校验
        this.commonCheck(req);
        // 校验租户Code或租户名称是否已存在
        PlcTenantExample plcTenantExample = new PlcTenantExample();
        plcTenantExample.createCriteria().andCodeEqualTo(req.getCode());
        long count = plcTenantMapper.countByExample(plcTenantExample);
        if (count > 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "租户Code已存在!");
        }
        plcTenantExample = new PlcTenantExample();
        plcTenantExample.createCriteria().andNameEqualTo(req.getName());
        count = plcTenantMapper.countByExample(plcTenantExample);
        if (count > 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "租户名称已存在!");
        }
    }

    /**
     * 更新租户校验
     *
     * @param req req
     */
    private void checkBeforeUpdate(TenantAddReq req) {
        // 通用校验
        this.commonCheck(req);
        // 校验租户名称是否已存在
        PlcTenantExample plcTenantExample = new PlcTenantExample();
        plcTenantExample.createCriteria()
                .andCodeNotEqualTo(req.getCode())
                .andNameEqualTo(req.getName());
        long count = plcTenantMapper.countByExample(plcTenantExample);
        if (count > 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "租户名称已存在!");
        }
    }

    /**
     * 通用校验
     *
     * @param req req
     */
    private void commonCheck(TenantAddReq req) {
        // 校验业务类型
        String type = req.getType();
        TenantBusinessType tenantBusinessTypeEnum = INameConvertEnumUtils.convertToEnum(TenantBusinessType.class, type);
        if (tenantBusinessTypeEnum == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "业务类型不合法!");
        }
        // 校验集成方式
        String integrationMode = req.getIntegrationMode();
        TenantIntegrationMode integrationModeEnum = INameConvertEnumUtils.convertToEnum(TenantIntegrationMode.class, integrationMode);
        if (integrationModeEnum == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "集成方式不合法!");
        }
        // 校验状态
        String status = req.getStatus();
        CommonState statusEnum = INameConvertEnumUtils.convertToEnum(CommonState.class, status);
        if (statusEnum == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "状态不合法!");
        }
    }

    /**
     * 组装租户列表响应对象
     *
     * @param plcTenantList    plcTenantList
     * @param idAndUserNameMap idAndUserNameMap
     * @return List<TenantListResp>
     */
    private List<TenantListResp> assembleTenantListResp(List<PlcTenant> plcTenantList, Map<String, String> idAndUserNameMap) {
        return plcTenantList.stream()
                .map(plcTenant -> {
                    TenantListResp tenantListResp = tenantConverter.toTenantListResp(plcTenant);
                    String updatedBy = plcTenant.getUpdatedBy();
                    tenantListResp.setUpdatedBy(idAndUserNameMap.getOrDefault(updatedBy, updatedBy));
                    return tenantListResp;
                })
                .collect(Collectors.toList());
    }
}