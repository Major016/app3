package cn.caijiajia.aresplus.application.service.user;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.system.ResourceConverter;
import cn.caijiajia.aresplus.application.converter.system.RoleConverter;
import cn.caijiajia.aresplus.application.converter.user.UserConverter;
import cn.caijiajia.aresplus.application.repository.PlcMobileAccountRepository;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.repository.role.RoleRepository;
import cn.caijiajia.aresplus.application.repository.system.SystemParamRepository;
import cn.caijiajia.aresplus.application.repository.user.UserFieldRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.DepartmentService;
import cn.caijiajia.aresplus.application.service.agentinfo.PlcUserAgentInfoService;
import cn.caijiajia.aresplus.application.service.cloudmobile.PlcCloudMobileAccountService;
import cn.caijiajia.aresplus.application.service.hecc.PlcHeccAccountService;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.application.utils.Md5;
import cn.caijiajia.aresplus.domain.bo.user.UserSimpleListBo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.FileCategoryEnum;
import cn.caijiajia.aresplus.dto.enums.ProfessionalStatus;
import cn.caijiajia.aresplus.dto.enums.SwitchState;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.system.UserModifyRequest;
import cn.caijiajia.aresplus.dto.req.system.UserRequest;
import cn.caijiajia.aresplus.dto.req.user.BatchUpdateUserRequest;
import cn.caijiajia.aresplus.dto.req.user.UserBeanReq;
import cn.caijiajia.aresplus.dto.req.user.UserNameListRequest;
import cn.caijiajia.aresplus.dto.req.user.UserSimpleListReq;
import cn.caijiajia.aresplus.dto.req.user.UsersByCompanyCodeReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.user.*;
import cn.caijiajia.aresplus.dto.vo.system.ResourceVO;
import cn.caijiajia.aresplus.dto.vo.system.RoleVO;
import cn.caijiajia.aresplus.dto.vo.system.UserVO;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.enums.UserType;
import cn.caijiajia.collectionbase.req.GetAllUsersRequest;
import cn.caijiajia.collectionbase.resp.DepartmentTreeVo;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import cn.caijiajia.collectionbase.resp.GetAllUsersResponse;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Iterables;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * UserService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class UserService {
    @Resource
    private UserRepository userRepository;
    @Resource
    private RoleRepository roleRepository;
    @Resource
    private PlcUserPasswordLogMapper plcUserPasswordLogMapper;
    @Resource
    private SystemParamRepository systemParamRepository;
    @Resource
    private ConstantConfigRepository constantConfigRepository;
    @Resource
    private PlcUserAgentInfoService plcUserAgentInfoService;
    @Resource
    private PlcHeccAccountService plcHeccAccountService;
    @Resource
    private PlcUserFieldMapper plcUserFieldMapper;
    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Resource
    private PlcRoleDataAuthMapper plcRoleDataAuthMapper;
    @Resource
    private PlcResourceMapper plcResourceMapper;
    @Resource
    private Configs configs;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;
    @Resource
    private PlcUserChangeLogMapper plcUserChangeLogMapper;
    @Resource(name = "taskExecutor")
    public ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource
    private RedisTemplate<String, Object> jsonRedisTemplate;
    @Resource
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;
    @Resource
    private DepartmentService departmentService;
    @Resource
    private OssService ossService;
    @Value("${aresplus.oss.buketName}")
    private String bucketName;
    @Resource
    private UserConverter userConverter;
    @Resource
    private RoleConverter roleConverter;
    @Resource
    private ResourceConverter resourceConverter;
    @Resource
    private PlcCloudMobileAccountService plcCloudMobileAccountService;
    @Resource
    private PlcMobileAccountRepository plcMobileAccountRepository;
    @Resource
    private PlcViolationLevelMapper plcViolationLevelMapper;
    @Resource
    private PlcOutSourceCompanyMapper plcOutSourceCompanyMapper;
    @Resource
    private PlcCompanyDepartmentMapper plcCompanyDepartmentMapper;
    @Resource
    private UserFieldRepository userFieldRepository;

    /**
     * 更新用户密码
     *
     * @param req req
     * @return UserModifyResponse
     */
    public CommonResult updateUserPassword(UserModifyRequest req) {
        Long userId = req.getUserId();
        String oldPassword = Md5.encrypt(req.getOldPassword());
        String newPassword = Md5.encrypt(req.getNewPassword());
        if (StringUtils.equals(newPassword, oldPassword)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.PASSWORD_IS_IDENTICAL_MSG);
        }
        PlcUser plcUserDb = userRepository.findById(userId);
        if (plcUserDb == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.USER_NOT_EXISTS_MSG);
        }
        if (!StringUtils.equals(oldPassword, plcUserDb.getPassword())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.PASSWORD_IS_NOT_IDENTICAL_MSG);
        }
        // 不能与最近3次密码相同
        List<String> lastPasswrodList = plcUserPasswordLogMapper.selectLastPasswordByUserId(userId);
        if (lastPasswrodList.contains(newPassword)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.PASSWORD_IS_IDENTICAL_OLD_MSG);
        }
        PlcUser plcUser = new PlcUser();
        plcUser.setId(userId);
        plcUser.setPassword(newPassword);
        userRepository.save(plcUser);
        PlcUserPasswordLog plcUserPasswordLog = new PlcUserPasswordLog();
        plcUserPasswordLog.setOldPassword(oldPassword);
        plcUserPasswordLog.setLastUpdateTime(new Date());
        plcUserPasswordLog.setUserId(userId);
        plcUserPasswordLogMapper.saveByHints(plcUserPasswordLog, new Hints().ignoreNullValue(true));
        return CommonResultUtil.success();
    }

    /**
     * 获取密码过期天数
     *
     * @param req req
     * @return CommonResult
     */
    public CommonResult getPasswordOverdueDay(UserRequest req) {
        Long userId = req.getUserId();
        PlcUser plcUserDb = userRepository.findById(userId);
        if (plcUserDb == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.USER_NOT_EXISTS_MSG);
        }
        String defaultPassword = systemParamRepository.findParamValueByParamCode(Constants.SYS_PARAM_DEFAULT_PASSWORD);
        String md5DefaultPassword = Md5.encrypt(Objects.requireNonNull(Md5.encrypt(defaultPassword)));
        if (StringUtils.equals(md5DefaultPassword, plcUserDb.getPassword())) {
            return CommonResultUtil.success(0);
        }
        Date date = plcUserPasswordLogMapper.findLastUpdateTime(userId);
        if (date == null) {
            return CommonResultUtil.success(0);
        }
        String paramValue = systemParamRepository.findParamValueByParamCode(Constants.SYS_PARAM_DEFAULT_OVERDUE_MONTH);
        Date endDate = DateUtils.addMonths(date, Integer.parseInt(paramValue));
        Date now = DateUtils.getTimeAtEndOfDay(new Date());
        if (endDate.compareTo(now) <= 0) {
            return CommonResultUtil.success(0);
        }
        return CommonResultUtil.success(DateUtils.daysBetween(now, endDate));
    }


    /**
     * 更新用户
     *
     * @param request    request
     * @param user       user
     * @param department department
     * @param userModel  userModel
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserForBatch(BatchUpdateUserRequest request, PlcUser user, Department department, UserModel userModel) {
        Long preDeptId = user.getDeptId();
        Date preDeptChangeDate = user.getDeptChangeDate();
        if (department != null) {
            user.setDeptId(department.getId());
            // 更改用户案件绑定表的部门相关字段
            this.updateUserCaseBelongDepartment(user.getId(), department);
        }
        if (StringUtils.isNotBlank(request.getModuleCode())) {
            if (StringUtils.equals(request.getModuleCode(), cn.caijiajia.collectionbase.common.Constants.CLEAR)) {
                //清空模块
                this.deleteUserFieldByFieldCode(user.getId(), cn.caijiajia.collectionbase.common.Constants.MODULE);
            }else {
                // 更新用户field表数据
                this.updateUserFieldByModule(user.getId(), request.getModuleCode(), userModel);
            }
        }
        if (StringUtils.isNotBlank(request.getUserTypeCode())) {
            if (StringUtils.equals(request.getUserTypeCode(), cn.caijiajia.collectionbase.common.Constants.CLEAR)) {
                //清空人员类型
                user.setUserType(null);
            }else {
                user.setUserType(request.getUserTypeCode());
            }
        }
        SwitchState caseSwitch = request.getCaseSwitch();
        if (caseSwitch != null) {
            user.setCaseSwitch(caseSwitch.name());
        }
        if (Objects.nonNull(request.getProportion())) {
            user.setProportion(request.getProportion().setScale(2, RoundingMode.HALF_UP));
        }
        // 当选项为“请选择”时，默认该字段保持当前值，不做任何变更处理。-- 请选择就传空
        if (Objects.nonNull(request.getIsAdmin())) {
            user.setIsAdmin(request.getIsAdmin().shortValue());
        }
        // 请选择就传空
        if (Objects.nonNull(request.getUserStatus())) {
            user.setUserStatus(request.getUserStatus().name());
            // 回收度言账户和云手机账户
            if (Objects.equals(request.getUserStatus(), ProfessionalStatus.DIMISSION)) {
                // 用户离职时，所有“仍可直接发起呼叫/短信”的外部账号都必须一起回收，
                // 否则会出现业务账号已禁用，但设备侧配置仍然留存的问题。
                plcUserAgentInfoService.remove(user.getId(), userModel);
                plcHeccAccountService.remove(user.getId(), userModel);
                plcCloudMobileAccountService.removePlcCloudMobileAccount(user.getUserName(), userModel.getUserName());
                // 工作手机配置也要一起回收，否则离职坐席仍可能残留双卡账号和设备绑定关系。
                plcMobileAccountRepository.deleteMobileAccountsByUserName(user.getUserName(), userModel);
            }
        }
        if (request.getCallAssistType() != null) {
            user.setCallAssistType(request.getCallAssistType().name());
        }

        /**
         * 作业标签
         */
        if (StringUtils.isNotBlank(request.getJobLabel())) {
            if (StringUtils.equals(request.getJobLabel(), cn.caijiajia.collectionbase.common.Constants.CLEAR)) {
                user.setJobLabel(null);
            }else {
                user.setJobLabel(request.getJobLabel());
            }
        }
        // 登录方式
        String loginWay = request.getLoginWay();
        if (StringUtils.isNotBlank(loginWay)) {
            user.setLoginWay(loginWay);
        }
        user.setUpdatedAt(new Date());
        user.setOperatorId(userModel.getUserId());
        user.setOperatorRealName(userModel.getRealName());
        plcUserMapper.updateById(user);
        this.saveChangeLog(user, preDeptId, preDeptChangeDate);
    }

    /**
     * 获取并且检查用户
     *
     * @param request request
     * @return List<PlcUser>
     */
    public List<PlcUser> getAndCheckUser(BatchUpdateUserRequest request) {
        StringBuilder sb = new StringBuilder();
        List<Long> userIdList = request.getUserIdList();
        Condition<PlcUser> plcUserCondition = new Condition<>(PlcUser.class);
        plcUserCondition.and().andIn(PlcUser::getId, userIdList);
        List<PlcUser> userList = plcUserMapper.findAllByCondition(plcUserCondition);
        if (CollectionUtils.isEmpty(userList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户不存在");
        }
        boolean isCancelAdmin = request.getIsAdmin() != null && request.getIsAdmin() == 0;
        boolean isDimission = Objects.nonNull(request.getUserStatus()) && ProfessionalStatus.DIMISSION.equals(request.getUserStatus());
        if (isCancelAdmin || isDimission) {
            userList.forEach(user -> {
                // 编辑或批量编辑操作取消”管理员“时（管理员字段为“否”），需要校验取消管理员的用户是否为”机构负责人“
                if (isCancelAdmin && user.getIsAdmin() == 1) {
                    List<Department> ownerByUserName = plcDepartmentMapper.getByDeptOwnerUserName(user.getUserName());
                    if (CollectionUtils.isNotEmpty(ownerByUserName)) {
                        List<String> collect = ownerByUserName.stream().map(Department::getDeptName).collect(Collectors.toList());
                        sb.append(user.getUserName()).append("为").append(collect).append("机构负责人，请先取消机构负责人！").append("\n");
                    }
                }
                // 当用户离职的时候判断是否机构负责人
                if (isDimission) {
                    List<Department> ownerByUserName = plcDepartmentMapper.getByDeptOwnerUserName(user.getUserName());
                    if (CollectionUtils.isNotEmpty(ownerByUserName)) {
                        List<String> collect = ownerByUserName.stream().map(Department::getDeptName).collect(Collectors.toList());
                        sb.append(user.getUserName()).append("为").append(collect).append("机构负责人，请先取消机构负责人！[离职]").append("\n");

                    }
                }
            });
        }
        if (StringUtils.isNotBlank(sb.toString())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, sb.toString());
        }
        return userList;
    }

    /**
     * saveChangeLog
     *
     * @param user              user
     * @param preDeptId         preDeptId
     * @param preDeptChangeDate preDeptChangeDate
     */
    private void saveChangeLog(PlcUser user, Long preDeptId, Date preDeptChangeDate) {
        PlcUserChangeLog userChangeLog = new PlcUserChangeLog();
        BeanUtils.copyProperties(user, userChangeLog);
        userChangeLog.setId(null);
        userChangeLog.setUserId(user.getId());
        userChangeLog.setPreDeptId(preDeptId);
        userChangeLog.setPreDeptChangeDate(preDeptChangeDate);
        userChangeLog.setIsDelete(user.getIsDel());
        PlcUserFieldExample plcUserFieldExample = new PlcUserFieldExample();
        plcUserFieldExample.createCriteria().andUserIdEqualTo(user.getId());
        List<PlcUserField> fields = plcUserFieldMapper.selectByExample(plcUserFieldExample);
        if (CollectionUtils.isNotEmpty(fields)) {
            Map<String, String> collect = fields.stream()
                    .collect(Collectors.toMap(PlcUserField::getFieldCode, f -> Optional.ofNullable(f.getFieldValue()).orElse(""),
                            (key1, key2) -> key2));
            userChangeLog.setDataInfo(JSONObject.toJSONString(collect));
        }
        log.info("modifyUser-userChangeLog:{}", userChangeLog);
        plcUserChangeLogMapper.save(userChangeLog);
    }

    /**
     * 更新用户案件所属部门
     *
     * @param userId     userId
     * @param department department
     */
    private void updateUserCaseBelongDepartment(Long userId, Department department) {
        List<Long> caseInfoRecordIdList = plcCaseInfoRecordMapper.getIdByCurrentCollectorId(userId);
        if (CollectionUtils.isEmpty(caseInfoRecordIdList)) {
            return;
        }
        Collections.sort(caseInfoRecordIdList);
        Iterable<List<Long>> pageList = Iterables.partition(caseInfoRecordIdList, configs.getCaseInfoRecordBatchSize());
        Date now = new Date();
        pageList.forEach(list -> {
            Condition<CaseInfoRecord> caseInfoRecordCondition = new Condition<>(CaseInfoRecord.class);
            caseInfoRecordCondition.and().andIn(CaseInfoRecord::getId, list);
            CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
            caseInfoRecord.setCurrentDeptId(department.getId());
            caseInfoRecord.setDeptCode(department.getDeptCode());
            caseInfoRecord.setDeptName(department.getDeptName());
            caseInfoRecord.setUpdatedAt(now);
            plcCaseInfoRecordMapper.update(caseInfoRecord, caseInfoRecordCondition);
        });
        threadPoolTaskExecutor.execute(() -> {
            List<String> caseNumberList = plcCaseInfoRecordMapper.getCaseNumberByCurrentCollectorId(userId);
            if (CollectionUtils.isNotEmpty(caseNumberList)) {
                // 删除水平越权中缓存的key
                jsonRedisTemplate.delete(caseNumberList);
            }
        });
    }

    /**
     * 更新用户module属性
     */
    private void updateUserFieldByModule(Long userId, String moduleCode, UserModel userModel) {
        final String fieldCode = "module";
        // 更新用户field表数据
        int row = plcUserFieldMapper.updateFieldValueByUserIdAndFieldCode(userId, fieldCode, moduleCode);
        if (row > 0) {
            return;
        }
        PlcUserField plcUserField = new PlcUserField();
        plcUserField.setUserId(userId);
        plcUserField.setFieldCode(fieldCode);
        plcUserField.setFieldValue(moduleCode);
        plcUserField.setOperatorId(userModel.getUserId());
        plcUserField.setOperatorRealName(userModel.getRealName());
        plcUserFieldMapper.insertSelective(plcUserField);
    }

    private void deleteUserFieldByFieldCode(Long userId, String fieldCode) {
        PlcUserFieldExample userFieldExample = new PlcUserFieldExample();
        userFieldExample.createCriteria().andUserIdEqualTo(userId).andFieldCodeEqualTo(fieldCode);
        plcUserFieldMapper.deleteByExample(userFieldExample);

    }

    public PageResponse<GetAllUsersResponse> getAllUsersByDistribute(GetAllUsersRequest request){

        UsersByDistributeQuery query = new UsersByDistributeQuery();
        query.setRealName(request.getRealName());
        query.setEmployeeNumber(request.getEmployeeNumber());
        query.setUserStatus(request.getUserStatus());
        query.setBusinessType(request.getBusinessType());


        // 根据组织code查组织信息
        if(StringUtils.isNotBlank(request.getDeptCode())){
            DepartmentTreeVo departmentTreeVo = departmentService.getDepartmentVoByDeptCode(request.getDeptCode());
            if(departmentTreeVo==null){
                throw new CjjClientException(ErrorResponseConstant.CASE_EXIST_FOR_DEPARTMENT_CODE,
                        ErrorResponseConstant.CASE_EXIST_FOR_DEPARTMENT_MSG);
            }
            //根据组织id来遍历组织信息
           List<DepartmentTreeVo> list =departmentService.getSubAndSelfDepartmentByDeptId(departmentTreeVo.getId());
            List<Long> ids =list.stream().map(DepartmentTreeVo::getId).collect(Collectors.toList());
            query.setDeptIds(ids);
        }
        List<DepartmentVo> deptVoList = departmentService.queryAllDepartmentVos();
        Page<Object> page = PageHelper.startPage(request.getPageNo(), request.getPageSize());
        List<PlcUser> userList= plcUserMapper.getAllUsersByDistribute(query);
        List<GetAllUsersResponse> list = userList.stream().map(user -> {
            GetAllUsersResponse getAllUsersResponse = new GetAllUsersResponse();
            getAllUsersResponse.setUserStatus(user.getUserStatus());
            getAllUsersResponse.setId(user.getId());
            getAllUsersResponse.setCaseSwitch(user.getCaseSwitch());
            getAllUsersResponse.setIsAdmin(Short.toString(user.getIsAdmin()));
            getAllUsersResponse.setEmployeeNumber(user.getEmployeeNumber());
            getAllUsersResponse.setRealName(user.getRealName());
            DepartmentVo dv = departmentService.getDepartmentVoCacheById(user.getDeptId(),deptVoList);
            if(dv!=null){
                getAllUsersResponse.setDeptName(dv.getDeptName());
            }
            getAllUsersResponse.setProportion(user.getProportion());
            getAllUsersResponse.setUserName(user.getUserName());
            return getAllUsersResponse;
        }).collect(Collectors.toList());


        return PageResponse.of(list, page.getTotal(), page.getPageSize());
    }

    /**
     * 根据真实姓名模糊查询
     * @param realName 真是姓名
     * @return List<UserNameResponse>
     */
    public List<UserNameResponse> getUserNamesByRealNameLike(String realName) {
        if(StringUtils.isEmpty(realName)){
            log.warn("realName is null");
            return null;
        }
        String realNameLike = "%" + realName + "%";
        List<PlcUser> userNameList = plcUserMapper.getUserNamesByRealNameLike(realNameLike);
        if(CollectionUtils.isEmpty(userNameList)){
            log.warn("userNameList is null");
            return null;
        }
        return userNameList.stream().map(user -> UserNameResponse.builder().userName(user.getUserName()).realName(user.getRealName()).build()).collect(Collectors.toList());
    }

    /**
     * 真实姓名列表查询
     * @param request UserNameListRequest
     * @return List<UserNameResponse>
     */
    public List<UserNameResponse> getRealNameListByUserName(UserNameListRequest request) {
        List<String> userNameList = request.getUserNameList();
        if(CollectionUtils.isEmpty(userNameList)){
            log.warn("userNameList is null");
            return null;
        }
        List<PlcUser> resList = plcUserMapper.getRealNameListByUserName(userNameList);
        if(CollectionUtils.isEmpty(resList)){
            log.warn("resList is null");
            return null;
        }
        return resList.stream().map(user -> UserNameResponse.builder().userName(user.getUserName()).realName(user.getRealName()).build()).collect(Collectors.toList());
    }

    /**
     * 根据用户id查询部门名称
     * @param userId 用户id
     * @return 部门名称
     */
    public String selectDeptNameByUserId(Long userId){
        return plcDepartmentMapper.selectDeptNameByUserId(userId);
    }

    /**
     * 查询待分案的所有调解用户
     * @param ruleId 分案规则id
     * @return List<GetAllUsersResponse> 所有用户列表
     */
    public List<GetAllUsersResponse> selectAllMedUserByAllocatingRule(Long ruleId) {
        if(ruleId == null){
            return null;
        }
        List<PlcUser> resList = userRepository.getMedUsersByRuleId(ruleId);
        return toGetAllUsersResponseList(resList);
    }

    /**
     * 用户信息转换响应体
     * @param resList 用户列表
     * @return List<GetAllUsersResponse> 用户信息列表
     */
    private List<GetAllUsersResponse> toGetAllUsersResponseList(List<PlcUser> resList) {
        List<GetAllUsersResponse> responseList = new ArrayList<>();
        resList.forEach(user -> {
            GetAllUsersResponse getAllUsersResponse = new GetAllUsersResponse();
            getAllUsersResponse.setId(user.getId());
            getAllUsersResponse.setRealName(user.getRealName());
            getAllUsersResponse.setUserName(user.getUserName());
            getAllUsersResponse.setEmployeeNumber(user.getEmployeeNumber());
            getAllUsersResponse.setCaseSwitch(user.getCaseSwitch());
            getAllUsersResponse.setProportion(user.getProportion());
            getAllUsersResponse.setIsAdmin(Short.toString(user.getIsAdmin()));
            getAllUsersResponse.setDeptId(user.getDeptId());
            getAllUsersResponse.setUserStatus(user.getUserStatus());
            getAllUsersResponse.setDeptName(user.getDept());
            responseList.add(getAllUsersResponse);
        });
        return responseList;
    }

    /**
     * 查询用户ID集合的所有调解用户
     * @param request 条件
     * @return List<GetAllUsersResponse> 所有用户列表
     */
    public List<GetAllUsersResponse> selectAllMedUserByIdList(UserBeanReq request) {
        if(CollectionUtils.isEmpty(request.getUserIdList())){
            return null;
        }
        List<PlcUser> resList = plcUserMapper.findByIds(request.getUserIdList());
        return userConverter.toAllUsersResponseList(resList);
    }

    /**
     * 获取用户简单信息列表
     *
     * @param req req
     * @return PageResponse<UserSimpleListResp>
     */
    public PageResponse<UserSimpleListResp> getUserSimpleList(@Valid UserSimpleListReq req) {
        UserSimpleListBo userSimpleListBo = userConverter.toUserSimpleListBo(req);
        // 分页查询
        PageResponse<UserSimpleListResp> pageResponse;
        List<PlcUser> plcUserList;
        try (Page<PlcUser> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            // 查询
            plcUserList = plcUserMapper.getUserSimpleList(userSimpleListBo);
            if (CollectionUtils.isEmpty(plcUserList)) {
                return PageResponse.empty();
            }
            // 分页
            pageResponse = PageResponse.of(page.getTotal(), page.getPages());
        }
        // 准备数据
        Set<Long> deptIdSet = new HashSet<>();
        List<Long> userIdList = new ArrayList<>();
        plcUserList.forEach(plcUser -> {
            deptIdSet.add(plcUser.getDeptId());
            userIdList.add(plcUser.getId());
        });
        // 常量
        Map<String, String> expertiseAreasCodeAndValueMap = constantConfigRepository.queryConstantByParamCacheMap(Constants.EXPERTISE_AREAS_CODE);
        // 获取文件记录
        List<PlcCollectionFileInfo> plcCollectionFileInfoList = Optional.ofNullable(plcCollectionFileInfoMapper.findByUnionIdsAndCategory(userIdList, FileCategoryEnum.USER_ID_PHOTO.getCode()))
                .orElse(Collections.emptyList());
        Map<Long, String> unionIdAndFilePathMap = plcCollectionFileInfoList.stream()
                .collect(Collectors.toMap(PlcCollectionFileInfo::getUnionId, PlcCollectionFileInfo::getFilePath, (k1, k2) -> k1));
        // 遍历
        List<UserSimpleListResp> respList = plcUserList.stream().map(plcUser -> {
                    // 转化
                    UserSimpleListResp resp = userConverter.toUserSimpleListResp(plcUser);
                    // 擅长领域
                    resp.setExpertiseAreasDesc(constantConfigRepository.transformExpertiseAreasDesc(expertiseAreasCodeAndValueMap, plcUser.getExpertiseAreas()));
                    // 证件照地址Url
                    String fileOssPath = unionIdAndFilePathMap.get(plcUser.getId());
                    if (StringUtils.isNotBlank(fileOssPath)) {
                        // 实际最多有效期30分钟
                        String idPhotoIdUrl = ossService.generateUrl(bucketName, fileOssPath, DateUtils.getTimeAtEndOfDay(new Date()));
                        // 对外访问，需要去除internal
                        String idPhotoIdUrlAfter = idPhotoIdUrl.replace("-internal", "");
                        log.debug("idPhotoIdUrl:{},idPhotoIdUrlAfter:{}", idPhotoIdUrl, idPhotoIdUrlAfter);
                        resp.setIdPhotoIdUrl(idPhotoIdUrlAfter);
                    }
                    return resp;
                }
        ).collect(Collectors.toList());
        // 返回
        pageResponse.setContent(respList);
        return pageResponse;
    }

    /**
     * 构建用户查询条件
     *
     * @param req req
     * @return Condition<PlcUser>
     */
    private Condition<PlcUser> assembleUserCondition(UserSimpleListReq req) {
        // condition
        Condition<PlcUser> condition = new Condition<>(PlcUser.class);
        // 状态
        String userStatus = req.getUserStatus();
        if (StringUtils.isNotBlank(userStatus)) {
            condition.and().andEqual(PlcUser::getUserStatus, userStatus);
        }
        // 是否挂网
        String hangingNetFlag = req.getHangingNetFlag();
        if (StringUtils.isNotBlank(hangingNetFlag)) {
            condition.and().andEqual(PlcUser::getHangingNetFlag, hangingNetFlag);
        }
        // 业务类型
        String businessType = req.getBusinessType();
        if (StringUtils.isNotBlank(businessType)) {
            condition.and().andEqual(PlcUser::getBusinessType, businessType);
        }
        return condition;
    }

    /**
     * 根据用户名查询用户
     *
     * @param userName 用户名
     * @return UserVO
     */
    public UserVO getUserByUserName(String userName) {
        PlcUser plcUser = plcUserMapper.findByUserName(userName);
        return userConverter.toUserVO(plcUser);
    }

    /**
     * 根据机构Id查询用户Id
     *
     * @param deptIdList 机构Id
     * @return List<Long>
     */
    public List<Long> getUserIdByDeptId(List<Long> deptIdList) {
        return plcUserMapper.selectUserIdByDeptId(deptIdList);
    }

    /**
     * 根据UserId，查询用户角色、权限
     *
     * @param userId 用户Id
     * @return List<RoleVO>
     */
    public UserRoleAuthResp getUserRoleAuth(Long userId) {
        // 查询角色
        List<PlcRole> plcRoleList = roleRepository.selectSimpleByUserId(userId);
        if (CollectionUtils.isEmpty(plcRoleList)) {
            return null;
        }
        // 转换
        List<RoleVO> roleVOList = roleConverter.toRoleVO(plcRoleList);
        List<Long> roleIdList = plcRoleList.stream().map(PlcRole::getId).distinct().collect(Collectors.toList());
        // 数据权限
        List<String> dataAuthList = plcRoleDataAuthMapper.selectDataAuthByRoleId(roleIdList);
        // 菜单权限
        List<PlcResource> plcResourceList = plcResourceMapper.selectSimpleByRoleIdList(roleIdList);
        List<ResourceVO> resourceVOList = resourceConverter.toResourceVO(plcResourceList);
        // 组装
        UserRoleAuthResp resp = new UserRoleAuthResp();
        resp.setRoles(roleVOList);
        resp.setDataAuths(dataAuthList);
        resp.setResources(resourceVOList);
        return resp;
    }

    /**
     * 角色违规情况
     * @param userName userName
     * @return ViolationResultResponse
     */
    public ViolationResultResponse isViolation(String userName) {
        PlcViolationLevel plcViolationLevel = plcViolationLevelMapper.selectOneByUserName(userName);
        return userConverter.toViolationResultResponse(plcViolationLevel);
    }

    /**
     * 根据用户Id查询租户
     * @param id id
     * @return List<String>
     */
    public List<String> getTenantByUserId(Long id) {
        return plcUserMapper.selectTenantByUserId(id);
    }

    /**
     * 根据公司code分页查询机构下的用户
     *
     * @param req 请求参数
     * @return PageResponse<UsersByCompanyCodeResp>
     */
    public PageResponse<UsersByCompanyCodeResp> getUsersByCompanyCode(UsersByCompanyCodeReq req) {
        // 参数校验
        String companyCode = req.getCompanyCode();
        if (StringUtils.isBlank(companyCode)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "公司编码不能为空");
        }

        // 步骤1：根据companyCode查询plc_out_source_company表获取公司id
        PlcOutSourceCompany company = plcOutSourceCompanyMapper.findbyCompanyCode(companyCode);
        if (company == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "公司不存在");
        }

        // 步骤2：根据公司id查询plc_company_department表获取dept_id集合
        List<Long> deptIdList = plcCompanyDepartmentMapper.selectDeptIdByCompanyId(company.getId());
        if (CollectionUtils.isEmpty(deptIdList)) {
            log.warn("公司[{}]未关联任何机构", companyCode);
            return PageResponse.empty();
        }

        // 步骤3：根据dept_id集合查询PlcUser表获取用户数据。
        // 这里只查 caseSwitch 开启、在职、且用户类型为 personnelType34 的坐席，
        // 目的是把“公司 -> 可分案人员”的口径固定到当前业务认可的经办范围。
        Condition<PlcUser> condition = new Condition<>(PlcUser.class);
        condition.and().andIn(PlcUser::getDeptId, deptIdList)
                .andEqual(PlcUser::getCaseSwitch, SwitchState.OPEN.name())
                .andEqual(PlcUser::getUserStatus, ProfessionalStatus.ONTHEJOB.name())
                .andEqual(PlcUser::getUserType, UserType.personnelType34.getCode());
        // 添加姓名模糊查询条件
        String realName = req.getRealName();
        if (StringUtils.isNotBlank(realName)) {
            condition.and().andLike(PlcUser::getRealName, "%" + realName + "%");
        }
        // 添加工号精准查询条件
        String employeeNumber = req.getEmployeeNumber();
        if (StringUtils.isNotBlank(employeeNumber)) {
            condition.and().andEqual(PlcUser::getEmployeeNumber, employeeNumber);
        }
        // 构建排序（按创建时间降序）
        Hints<PlcUser> hints = new Hints<>();
        hints.addSort(PlcUser::getCreatedAt, Direction.DESC);

        // 分页查询
        PageResponse<UsersByCompanyCodeResp> pageResponse;
        List<PlcUser> plcUserList;
        try (Page<PlcUser> pageHelper = PageHelper.startPage(req.getPage(), req.getSize())) {
            // 查询用户列表（PageHelper会自动拦截并分页）
            plcUserList = plcUserMapper.findAllByConditionHints(condition, hints);

            // 如果没有数据，返回空结果
            if (CollectionUtils.isEmpty(plcUserList)) {
                return PageResponse.empty();
            }
            // 创建分页响应
            pageResponse = PageResponse.of(pageHelper.getTotal(), pageHelper.getPages());
        }

        // 用户主表不直接带模块描述，后面要根据用户字段表做一次批量补充。
        List<Long> userIdList = plcUserList.stream().map(PlcUser::getId).collect(Collectors.toList());

        // 常量配置负责把模块编码翻译为展示名称，避免前端再次查码表。
        List<ConstantConfig> constantConfigList = Optional.ofNullable(constantConfigRepository.queryConstantByParamCache(Constants.MODULE_FILED_CODE, null)).orElse(Collections.emptyList());
        Map<String, String> codeAndValueMap = constantConfigList.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));
        // 用户字段表里保存模块归属，按 userId 聚合后再与主表结果合并。
        List<PlcUserField> plcUserFieldList = Optional.ofNullable(userFieldRepository.findByUserIdAndFieldCode(userIdList, Collections.singletonList(Constants.MODULE_FILED_CODE))).orElse(Collections.emptyList());
        Map<Long, String> userIdAndFieldValueMap = plcUserFieldList.stream().collect(Collectors.toMap(PlcUserField::getUserId, PlcUserField::getFieldValue));

        // 这里保留 converter 的基础映射，再补模块描述，保证接口结果可以直接展示。
        List<UsersByCompanyCodeResp> respList = plcUserList.stream()
                .map(user -> {
                    // 使用 UserConverter 进行基础字段转换
                    UsersByCompanyCodeResp resp = userConverter.toUsersByCompanyCodeResp(user);
                    // 模块描述
                    String moduleCode = userIdAndFieldValueMap.get(user.getId());
                    if (StringUtils.isNotBlank(moduleCode)) {
                        resp.setModuleDesc(codeAndValueMap.get(moduleCode));
                    }
                    return resp;
                })
                .collect(Collectors.toList());
        // 设置响应内容。PageResponse 的分页元信息前面已经构建好，这里只补内容列表。
        pageResponse.setContent(respList);

        return pageResponse;
    }
}
