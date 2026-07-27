package cn.caijiajia.themis.application.service.system;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.CaseSwitchTypeEnum;
import cn.caijiajia.aresplus.dto.enums.DataAuthType;
import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyCodeReq;
import cn.caijiajia.aresplus.dto.req.system.UserRequest;
import cn.caijiajia.aresplus.dto.req.user.UserBeanReq;
import cn.caijiajia.aresplus.dto.req.user.UserSimpleListReq;
import cn.caijiajia.aresplus.dto.req.user.UsersByCompanyCodeReq;
import cn.caijiajia.aresplus.dto.req.user.manage.UserManageListReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.user.UserRoleAuthResp;
import cn.caijiajia.aresplus.dto.resp.user.UserSimpleListResp;
import cn.caijiajia.aresplus.dto.resp.user.UsersByCompanyCodeResp;
import cn.caijiajia.aresplus.dto.resp.userManage.MedUserManageListResp;
import cn.caijiajia.aresplus.dto.vo.system.RoleVO;
import cn.caijiajia.aresplus.dto.vo.system.UserVO;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.AresUserFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.algorithm.model.RuleCodeModel;
import cn.caijiajia.collectionbase.algorithm.model.UserInfoModel;
import cn.caijiajia.collectionbase.enums.BusinessType;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.enums.MedCenter;
import cn.caijiajia.collectionbase.resp.DepartmentTreeVo;
import cn.caijiajia.collectionbase.resp.GetAllUsersResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.converter.system.SysResourceConverter;
import cn.caijiajia.themis.application.converter.system.SysRoleConverter;
import cn.caijiajia.themis.application.converter.system.SysUserConverter;
import cn.caijiajia.themis.application.manager.general.MedCenterOperatingTenantManager;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.ExceptionUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.enums.UserStatus;
import cn.caijiajia.themis.domain.system.SysResourceBO;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.PageReq;
import cn.caijiajia.themis.dto.req.system.SysLawAllotUserReq;
import cn.caijiajia.themis.dto.req.system.SysMedAllotUserReq;
import cn.caijiajia.themis.dto.req.system.SysUserModifyReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.system.SysLawUserListResp;
import cn.caijiajia.themis.dto.vo.system.DictVO;
import cn.caijiajia.themis.dto.vo.system.UserSimpleVO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.mapper.MedCenterMappingOperatingTenantMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawBatchInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCenterMappingOperatingTenant;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCenterMappingOperatingTenantExample;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * SysUserService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SysUserService {
    @Resource
    private SysDepartmentService sysDepartmentService;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private SysUserConverter sysUserConverter;
    @Resource
    private SysRoleConverter sysRoleConverter;
    @Resource
    private SysResourceConverter sysResourceConverter;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;

    @Resource
    private MedCenterOperatingTenantManager medCenterOperatingTenantManager;

    @Resource
    private MedCenterMappingOperatingTenantMapper medCenterMappingOperatingTenantMapper;

    @Resource
    private AresUserFeignClient aresUserFeignClient;

    @Resource
    private LawBatchInfoDAO lawBatchInfoDAO;

    /**
     * 根据用户名获取
     *
     * @param userName userName
     * @return UserVO
     */
    public UserVO getUserByUserName(String userName) {
        // 查询
        return systemBasisFeignClient.getUserByUserName(userName);
    }

    /**
     * 更新密码
     *
     * @param req req
     * @return CommonResp<?>
     */
    public CommonResp<?> updateUserPassword(SysUserModifyReq req) {
        cn.caijiajia.aresplus.dto.req.system.UserModifyRequest userModifyRequest = new cn.caijiajia.aresplus.dto.req.system.UserModifyRequest();
        userModifyRequest.setUserId(UserContext.get().getUserId());
        userModifyRequest.setOldPassword(req.getOldPassword());
        userModifyRequest.setNewPassword(req.getNewPassword());
        // 更新密码
        CommonResult<?> commonResult = aresPlusFeignClient.updateUserPassword(userModifyRequest);
        if (commonResult == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
        if (!commonResult.isSuccess()) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), StringUtils.isBlank(commonResult.getMessage()) ? ResponseCode.COMMON_ERROR.getMsg() : commonResult.getMessage());
        }
        return CommonResp.ok();
    }

    /**
     * 组装用户信息
     *
     * @param sysUserBO 用户信息
     */
    public void assembleUserInfo(SysUserBO sysUserBO) {
        Long userId = sysUserBO.getUserId();
        // 密码过期天数
        sysUserBO.setPasswordOverdueDay(this.getPasswordOverdueDay(userId));
        // 机构名称
        sysUserBO.setDeptName(sysDepartmentService.getDeptNameByDeptId(sysUserBO.getDeptId()));
        // 角色
        UserRoleAuthResp userRoleAuthResp = systemBasisFeignClient.getUserRoleAuth(userId);
        if (userRoleAuthResp == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "您的账号缺少角色设置，请联系管理员配置！");
        }
        List<RoleVO> roleVOList = userRoleAuthResp.getRoles();
        // 角色为空
        if (CollectionUtils.isEmpty(roleVOList)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "您的账号缺少角色设置，请联系管理员配置！");
        }
        // 角色
        sysUserBO.setRoles(sysRoleConverter.toSysRoleBO(roleVOList));
        // 资源
        List<SysResourceBO> resources = sysResourceConverter.resourceVO2SysResourceBO(userRoleAuthResp.getResources());
        // 排序
        resources.sort(Comparator.comparing(SysResourceBO::getResoSort, Comparator.nullsLast(Integer::compareTo)));
        sysUserBO.setResources(resources);
        // 数据权限
        sysUserBO.setDataAuth(this.getDataAuthByRole(userRoleAuthResp.getDataAuths()));
        // 数据权限下的机构Id
        List<Long> dataAuthDeptIdList = this.getDataAuthDeptId(sysUserBO);
        sysUserBO.setDataAuthDeptId(dataAuthDeptIdList);
        // 数据权限下的公司Code
        sysUserBO.setDataAuthCompanyCode(this.getDataAuthCompanyCode(sysUserBO, dataAuthDeptIdList));
        // 数据权限下的用户Id
        sysUserBO.setDataAuthUserId(this.getDataAuthUserId(sysUserBO, dataAuthDeptIdList));
    }

    /**
     * 获取密码过期天数
     *
     * @param userId 用户Id
     * @return Integer
     */
    private Integer getPasswordOverdueDay(Long userId) {
        UserRequest req = new UserRequest();
        req.setUserId(userId);
        CommonResult<?> commonResult;
        try {
            // 获取密码过期天数
            commonResult = aresPlusFeignClient.getPasswordOverdueDay(req);
        } catch (Exception e) {
            ExceptionUtil.dealTimeOutException(e);
            return Integer.MAX_VALUE;
        }
        if (commonResult == null) {
            return Integer.MAX_VALUE;
        }
        Object data = commonResult.getData();
        if (data == null) {
            return Integer.MAX_VALUE;
        }
        if (data instanceof Integer) {
            return Integer.valueOf(data.toString());
        }
        return Integer.MAX_VALUE;
    }

    /**
     * 获取数据权限
     *
     * @param dataAuthList 数据权限
     * @return String
     */
    private String getDataAuthByRole(List<String> dataAuthList) {
        // 全部
        if (dataAuthList.contains(DataAuthType.ALL.name())) {
            return DataAuthType.ALL.name();
        }
        // 当前机构及子机构
        if (dataAuthList.contains(DataAuthType.DEPARTMENT.name())) {
            return DataAuthType.DEPARTMENT.name();
        }
        // 本人
        if (dataAuthList.contains(DataAuthType.SELF.name())) {
            return DataAuthType.SELF.name();
        }
        return StringUtils.EMPTY;
    }

    /**
     * 获取数据权限下的机构Id
     *
     * @param sysUserBO 用户
     * @return List<Long>
     */
    private List<Long> getDataAuthDeptId(SysUserBO sysUserBO) {
        String dataAuth = sysUserBO.getDataAuth();
        // 全部
        if (DataAuthType.ALL.name().equals(dataAuth)) {
            return Collections.emptyList();
        }
        // 当前机构及子机构
        if (DataAuthType.DEPARTMENT.name().equals(dataAuth)) {
            return this.getDataAuthDepartmentDeptId(sysUserBO);
        }
        // 本人
        return Collections.emptyList();
    }

    /**
     * 获取数据权限下-当前机构及子机构的机构Id
     *
     * @param sysUserBO sysUserBO
     * @return List<Long>
     */
    private List<Long> getDataAuthDepartmentDeptId(SysUserBO sysUserBO) {
        // 获取机构树
        List<DepartmentTreeVo> departmentTreeVoList = sysDepartmentService.querySingleDepartmentTreeByCodes();
        if (CollectionUtils.isEmpty(departmentTreeVoList)) {
            return Collections.emptyList();
        }
        // 获取当前用户所属机构Id
        Long deptId = sysUserBO.getDeptId();
        Set<Long> allDeptIdSet = new HashSet<>();
        if (deptId != null) {
            // 默认可看当前机构
            allDeptIdSet.add(deptId);
        }
        String userName = sysUserBO.getUserName();
        // 遍历机构树
        this.traverseTree(departmentTreeVoList, userName, allDeptIdSet);
        return new ArrayList<>(allDeptIdSet);
    }

    /**
     * 获取数据权限下的公司
     *
     * @param sysUserBO  用户
     * @param deptIdList 数据权限下的机构Id
     * @return List<String> 公司Code
     */
    private List<String> getDataAuthCompanyCode(SysUserBO sysUserBO, List<Long> deptIdList) {
        String dataAuth = sysUserBO.getDataAuth();
        // 全部
        if (DataAuthType.ALL.name().equals(dataAuth)) {
            // 全部不在查询
            return Collections.emptyList();
        }
        // 当前机构及子机构
        if (DataAuthType.DEPARTMENT.name().equals(dataAuth)) {
            // 机构校验
            if (CollectionUtils.isEmpty(deptIdList)) {
                return Collections.emptyList();
            }
            // 获取机构对应的公司Code
            OutSourceCompanyCodeReq req = new OutSourceCompanyCodeReq();
            req.setDeptIdList(deptIdList);
            return aresPlusFeignClient.getCompanyCode(req);
        }
        // 本人
        return Collections.emptyList();
    }

    /**
     * 获取数据权限下的用户Id
     *
     * @param sysUserBO  用户
     * @param deptIdList 数据权限下的机构Id
     * @return List<Long>
     */
    private List<Long> getDataAuthUserId(SysUserBO sysUserBO, List<Long> deptIdList) {
        String dataAuth = sysUserBO.getDataAuth();
        // 全部
        if (DataAuthType.ALL.name().equals(dataAuth)) {
            // 全部不在查询
            return Collections.emptyList();
        }
        // 当前机构及子机构
        if (DataAuthType.DEPARTMENT.name().equals(dataAuth)) {
            // 机构校验
            if (CollectionUtils.isEmpty(deptIdList)) {
                return Collections.emptyList();
            }
            return systemBasisFeignClient.getUserIdByDeptId(deptIdList);
        }
        // 本人
        if (DataAuthType.SELF.name().equals(dataAuth)) {
            return Collections.singletonList(sysUserBO.getUserId());
        }
        return Collections.emptyList();
    }

    /**
     * 遍历树
     *
     * @param departmentTreeVoList departmentTreeVoList
     * @param userName             userName
     * @param allDeptIdSet         allDeptIdSet
     */
    private void traverseTree(List<DepartmentTreeVo> departmentTreeVoList, String userName, Set<Long> allDeptIdSet) {
        for (DepartmentTreeVo departmentTreeVo : departmentTreeVoList) {
            // 栈
            Stack<DepartmentTreeVo> stack = new Stack<>();
            // 入栈
            stack.push(departmentTreeVo);
            // 遍历
            while (!stack.isEmpty()) {
                DepartmentTreeVo current = stack.pop();
                // Process current node
                boolean isOwn = userName.equals(current.getDeptOwnerUserName())
                        || allDeptIdSet.contains(current.getParentId());
                // 是否是可见的机构
                if (isOwn) {
                    allDeptIdSet.add(current.getId());
                }
                // Push children onto the stack
                List<DepartmentTreeVo> children = current.getChildren();
                if (CollectionUtils.isNotEmpty(children)) {
                    children.forEach(stack::push);
                }
            }
        }
    }

    /**
     * user 复制到 userModel
     *
     * @param user 用户
     * @return UserInfoModel userModel
     */
    public UserInfoModel copyUserToModel(GetAllUsersResponse user) {
        UserInfoModel userModel = new UserInfoModel();
        userModel.setUserId(user.getId());
        userModel.setHandCode(user.getEmployeeNumber());
        userModel.setRealName(user.getRealName());
        userModel.setDeptId(user.getDeptId());
        // 机构名称无则查询
        if (StringUtils.isNotBlank(user.getDeptName())) {
            userModel.setDeptName(user.getDeptName());
        }else {
            userModel.setDeptName(sysDepartmentService.getDeptNameByDeptId(user.getDeptId()));
        }
        userModel.setProportion(user.getProportion());
        return userModel;
    }

    /**
     * 获取当前规则码下经办信息
     *
     * @param userIds 分配运行模型列表，包含需要查询的用户ID信息。
     * @return 用户信息列表，根据提供的分配运行模型列表中的用户ID查询得到。
     */
    public List<UserInfoModel> getAllUserModel(List<Long> userIds) {
        UserBeanReq req = new UserBeanReq();
        req.setUserIdList(userIds);
        // 查询用户信息+部门名称
        List<GetAllUsersResponse> userList = systemBasisFeignClient.selectAllMedUserByIdList(req);
        return userList.stream().map(this::copyUserToModel).collect(Collectors.toList());
    }

    /**
     * 获取所有用户信息
     * @param ruleCode 规则码
     *
     * @return List<UserInfoModel> 用户信息
     */
    public List<UserInfoModel> getAllUserModel(RuleCodeModel ruleCode) {
        List<GetAllUsersResponse> userList = systemBasisFeignClient.selectAllMedUserByAllocating(ruleCode.getRuleId());
        return userList.stream().map(this::copyUserToModel).collect(Collectors.toList());
    }

    /**
     * 获取调解员简单信息列表
     *
     * @param req req
     * @return PageResp<UserSimpleVO>
     */
    public PageResp<UserSimpleVO> getMedUserSimpleList(PageReq req, String medCode) {
        int pageNum = req.getPageNum();
        int pageSize = req.getPageSize();
        // 限定条件
        UserSimpleListReq userSimpleListReq = new UserSimpleListReq();
        // 在职
        userSimpleListReq.setUserStatus(UserStatus.ONTHEJOB.name());
        // 是否挂网：是
        userSimpleListReq.setHangingNetFlag(CommonFlag.YES.getCode());
        // 业务类型：调解
        userSimpleListReq.setBusinessType(BusinessType.MEDIATION.name());

        String operatingTenant = medCenterOperatingTenantManager.getOperatingTenantByMedCenter(medCode);
        if(StringUtils.isEmpty(operatingTenant)){
            log.info("未找到机构对应的运营租户，medCode：" + medCode);
        return PageResp.empty();
        }
        userSimpleListReq.setTenantCode(operatingTenant);
        // 分页
        userSimpleListReq.setPage(pageNum);
        userSimpleListReq.setSize(pageSize);
        // 查询
        PageResponse<UserSimpleListResp> pageResponse = systemBasisFeignClient.getUserSimpleList(userSimpleListReq);
        if (pageResponse == null) {
            // 空
            return PageResp.empty();
        }
        // 数据转化
        List<UserSimpleListResp> userSimpleListRespList = pageResponse.getContent();
        List<UserSimpleVO> userSimpleVOList = userSimpleListRespList.stream()
                .map(userSimpleListResp -> {
                    UserSimpleVO userSimpleVO = sysUserConverter.toUserSimpleVO(userSimpleListResp);
                    // 产品临时方案：
                    String realName = userSimpleListResp.getRealName();
                    userSimpleVO.setRealName(realName.replaceAll("\\d", ""));
                    // 机构名称
                    if(medCode.equals(MedCenter.SYTJ.getCode())) {
                        userSimpleVO.setDeptName(Constants.MEDIATION_DEPT_NAME_SYTJ);
                    } else {
                        userSimpleVO.setDeptName(Constants.MEDIATION_DEPT_NAME);
                    }
                    return userSimpleVO;
                })
                .collect(Collectors.toList());
        // 数据转化
        return PageResp.of(pageResponse.getTotalElements(), pageResponse.getTotalPages(), userSimpleVOList);
    }

    /**
     * 获取法诉跟进人列表
     *
     * @param request request
     * @return PageResponse<SysLawUserListResp>
     */
    public PageResponse<SysLawUserListResp> getLawUserList(SysLawAllotUserReq request) {
        String batchNo = request.getBatchNo();

        // 1、根据批次号查询公司Code
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        if (lawBatchInfo == null) {
            log.warn("根据批次号未查询到批次信息, batchNo: {}", batchNo);
            return PageResponse.empty();
        }

        String companyCode = lawBatchInfo.getCompanyCode();
        if (StringUtils.isBlank(companyCode)) {
            log.warn("批次信息中公司Code为空, batchNo: {}", batchNo);
            return PageResponse.empty();
        }

        UsersByCompanyCodeReq req = new UsersByCompanyCodeReq();
        req.setCompanyCode(companyCode);
        req.setEmployeeNumber(request.getEmployeeNumber());
        req.setRealName(request.getRealName());
        req.setPage(request.getPageNum());
        req.setSize(request.getPageSize());
        ResponseEntity<PageResponse<UsersByCompanyCodeResp>> response = aresUserFeignClient.getUsersByCompanyCode(req);
        if (response == null || response.getBody() == null || CollectionUtils.isEmpty(response.getBody().getContent())) {
            return PageResponse.empty();
        }

        // 4、数据转换
        PageResponse<UsersByCompanyCodeResp> pageResponse = response.getBody();
        List<SysLawUserListResp> lawUserListRespList = pageResponse.getContent().stream()
                .map(e -> {
                    SysLawUserListResp sysLawUserListResp = new SysLawUserListResp();
                    sysLawUserListResp.setId(e.getId());
                    sysLawUserListResp.setRealName(e.getRealName());
                    sysLawUserListResp.setEmployeeNumber(e.getEmployeeNumber());
                    sysLawUserListResp.setModuleDesc(e.getModuleDesc());
                    sysLawUserListResp.setCaseSwitchDesc(e.getCaseSwitchDesc());
                    sysLawUserListResp.setProportion(e.getProportion());
                    sysLawUserListResp.setUserStatusDesc(e.getUserStatusDesc());
                    return sysLawUserListResp;
                })
                .collect(Collectors.toList());

        // 5、构建返回结果
        return PageResponse.of(lawUserListRespList, pageResponse.getTotalElements(), pageResponse.getTotalPages());
    }

    /**
     * 获取调解员列表
     *
     * @param request request
     * @return PageResponse<MedUserManageListResp>
     */
    public PageResponse<MedUserManageListResp> getMedUserList(SysMedAllotUserReq request) {
        String operatingTenant = medCenterOperatingTenantManager.getOperatingTenantByMedCenter(request.getMedCenterCode());
        if(StringUtils.isEmpty(operatingTenant)){
            log.info("未找到机构对应的运营租户，medCode：" + request.getMedCenterCode());
            return null;
        }
        // 默认只查询调解
        UserManageListReq req = new UserManageListReq();
        req.setRealName(request.getRealName());
        req.setEmployeeNumber(request.getEmployeeNumber());
        req.setPage(request.getPage());
        req.setSize(request.getSize());
        req.setTenantCode(operatingTenant);

        req.setProportion(0);
        // 查询管理用户列表
        return this.getMediationUserList(req);
    }

    /**
     * 获取调解员列表
     *
     * @param req req
     * @return PageResponse<MedUserManageListResp>
     */
    public PageResponse<MedUserManageListResp> getMediationUserList(UserManageListReq req) {
        req.setBusinessType(BusinessType.MEDIATION.name());
        req.setCaseSwitches(Collections.singletonList(CaseSwitchTypeEnum.OPEN.getCode()));
        req.setUserStatuses(Collections.singletonList(UserStatus.ONTHEJOB.name()));
        return systemBasisFeignClient.getMediationUserList(req);
    }

    /**
     * listAuthCenter
     * @param userId userId
     * @return  List<DictVO>
     */
    public List<DictVO> listAuthCenter(Long userId) {
        //默认返回值
        List<DictVO> dictVOList = new ArrayList<>();
        //获取用户下所有的租户
        CommonResult<List<String>> tenantByUserId = systemBasisFeignClient.getTenantByUserId(userId);
        if(Objects.isNull(tenantByUserId) || CollectionUtils.isEmpty(tenantByUserId.getData()) || CollectionUtils.isEmpty(tenantByUserId.getData())){
            return dictVOList;
        }
        //判断themis有没有对应的租户
        List<String> stringList = tenantByUserId.getData();
        MedCenterMappingOperatingTenantExample example = new MedCenterMappingOperatingTenantExample();
        example.createCriteria().andOperatingSystemTenantCodeIn(stringList);
        example.setOrderByClause("created_at");
        List<MedCenterMappingOperatingTenant> medCenterMappingOperatingTenants = medCenterMappingOperatingTenantMapper.selectByExample(example);
        //构建返回值
        return medCenterMappingOperatingTenants.stream().map(medCenterMappingOperatingTenant -> {
            DictVO dictVO = new DictVO();
            //如果找到对应的机构名称 就返回
            String medCenterCode = medCenterMappingOperatingTenant.getMedCenterCode();
            String name = MedCenter.getByCode(medCenterCode);
            if(StringUtils.isNotEmpty(name)){
                dictVO.setCode(medCenterCode);
                dictVO.setName(name);
            }
            return dictVO;
        }).collect(Collectors.toList());
    }
}
