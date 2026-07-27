package cn.caijiajia.aresjob.service.personmanage;


import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.config.SwitchConfigs;
import cn.caijiajia.aresjob.enums.*;
import cn.caijiajia.aresjob.enums.personMgm.*;
import cn.caijiajia.aresjob.job.impl.TenantCaseDistributeService;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.aresjob.repository.*;
import cn.caijiajia.aresjob.service.CaseTurnRecordService;
import cn.caijiajia.aresjob.service.NumberAverageService;
import cn.caijiajia.aresjob.service.PlcRuleCodeAlgorithmService;
import cn.caijiajia.aresjob.service.PlcRuleCodeService;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.aresplus.dto.model.UserSchedulingExcelModel;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionbase.enums.DepartmentType;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.aresjob.enums.ErrorResponseConstant.*;

@Service
@Slf4j
public class PersonInfoChangeService implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Resource
    private DepartmentRepository departmentRepository;

    @Resource
    private UserRepository userRepository;

    @Resource
    private ConstantConfigRepository constantConfigRepository;

    @Resource
    private UserFieldRepository userFieldRepository;

    @Resource
    private RuleCodeRepository ruleCodeRepository;

    @Resource
    private UserAgentRepository userAgentRepository;

    @Resource
    private MobileAccountRepository mobileAccountRepository;

    @Resource
    private UserRoleRepository userRoleRepository;

    @Resource
    private UserSchedulingRepository userSchedulingRepository;


    @Qualifier("userScheduleTaskExecutor")
    @Autowired
    protected TaskExecutor scheduleTaskExecutor;

    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;

    @Resource
    private PlcMonthAllocatedRecMapper plcMonthAllocatedRecMapper;
    @Resource
    private PlcUserSchedulingMapper plcUserSchedulingMapper;

    @Autowired
    public AresPlusFeignClient aresPlusFeignClient;

    @Autowired
    public PlcHandleMapper plcHandleMapper;

    @Autowired
    public NumberAverageService numberAverageService;

    @Autowired
    public PlcRuleCodeService plcRuleCodeService;

    @Autowired
    public PlcRuleCodeAlgorithmService plcRuleCodeAlgorithmService;
    @Autowired
    public TenantCaseDistributeService tenantCaseDistributeService;

    @Autowired
    public PlcConstantConfigRepository plcConstantConfigRepository;

    @Autowired
    public PlcRoleRepository plcRoleRepository;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }


    /**
     * 组织机构变更
     * @param userId
     * @param deptId
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void changeDepartment(Long userId, Long deptId){
        PlcDepartment department = departmentRepository.queryEnableDepartmentById(deptId);
        if(department == null){
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_DEPARTMENT_NULL_CODE,
                    ErrorResponseConstant.PERSON_EXEC_DEPARTMENT_NULL_MSG);
        }
        PlcUser plcUser = new PlcUser();
        plcUser.setDeptId(deptId);
        plcUser.setUpdatedAt(new Date());
        plcUser.setOperatorId(Constants.SYSTEM_ID);
        plcUser.setOperatorRealName(Constants.SYSTEM_STR);
        Boolean updateById = userRepository.updateById(plcUser, userId);
    }

    /**
     * 是否管理员变更
     * @param userId
     * @param isAdmin
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void changeAdmin(Long userId, int isAdmin){
        if(!(isAdmin == 0 || isAdmin == 1)){
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_ADMIN_ERROR_CODE,
                    ErrorResponseConstant.PERSON_EXEC_ADMIN_ERROR_MSG);
        }
        PlcUser plcUser = new PlcUser();
        plcUser.setIsAdmin((short) isAdmin);
        plcUser.setUpdatedAt(new Date());
        plcUser.setOperatorId(Constants.SYSTEM_ID);
        plcUser.setOperatorRealName(Constants.SYSTEM_STR);
        Boolean updateById = userRepository.updateById(plcUser, userId);
    }

    /**
     * 人员类型变更
     * @param id
     * @param userType
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void changePersonType(Long id, String userType){
        long ifExistPersonType = constantConfigRepository.ifExistParam(userType);
        if(ifExistPersonType <= 0){
            throw new CjjClientException(PERSON_EXEC_CASE_PERSON_TYPE_ERROR_CODE,PERSON_EXEC_CASE_PERSON_TYPE_ERROR_MSG);
        }

        PlcUser plcUser = new PlcUser();
        plcUser.setUserType(userType);
        plcUser.setUpdatedAt(new Date());
        plcUser.setOperatorId(Constants.SYSTEM_ID);
        plcUser.setOperatorRealName(Constants.SYSTEM_STR);
        Boolean updateById = userRepository.updateById(plcUser, id);
    }

    /**
     * 更新模块
     * @param id
     * @param module
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void changeModule(Long id, String module){
        PlcConstantConfig constantConfig = plcConstantConfigRepository.findByParentParamCodeAndParamCode(Constants.MODULE, module);
        if (Objects.nonNull(constantConfig)) {
            PlcUserField plcUserField = userFieldRepository.findModuleByUserId(id);
            if(plcUserField == null ){
                userFieldRepository.insertModule(id, module);
            }else{
                userFieldRepository.updateModule(id, module, plcUserField.getId());
            }
        }else {
            throw new CjjClientException(ErrorResponseConstant.PERSON_CHANGE_MODULE_ERROR_CODE,
                    ErrorResponseConstant.PERSON_CHANGE_MODULE_ERROR_MSG);
        }
    }

    /**
     * 修改坐席辅助类型
     * @param userId
     * @param callAssistType
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void changeAssist(Long userId, String callAssistType){
        if(!CallAssistType.checkIfInEnum(callAssistType)){
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_ASSIST_ERROR_CODE,
                    ErrorResponseConstant.PERSON_EXEC_ASSIST_ERROR_MSG);
        }

        PlcUser plcUser = new PlcUser();
        plcUser.setCallAssistType(callAssistType);
        plcUser.setUpdatedAt(new Date());
        plcUser.setOperatorId(Constants.SYSTEM_ID);
        plcUser.setOperatorRealName(Constants.SYSTEM_STR);
        userRepository.updateById(plcUser, userId);

    }

    /**
     * 修改角色信息
     * @param userId
     * @param roleIds
     * @param operateType
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void changeRole(Long userId, List<Long> roleIds, String operateType){
        List<PlcRole> roles = plcRoleRepository.findByIds(roleIds);
        if(roleIds.size() != roles.size()){
            throw new CjjClientException(ErrorResponseConstant.PERSON_CHANGE_ROLE_ERROR_CODE,
                    ErrorResponseConstant.PERSON_CHANGE_ROLE_ERROR_MSG);
        }
        if (!CollectionUtils.isEmpty(roles) && roles.size() == roleIds.size()) {
            if(operateType.equals(RoleOperateType.COVER.getName())){
                userRoleRepository.coverRoles(userId, roleIds);
            }else if(operateType.equals(RoleOperateType.ADD.getName())){
                userRoleRepository.addRolesByUserId(userId, roleIds);
            }else if(operateType.equals(RoleOperateType.DELETE.getName())){
                userRoleRepository.deleteRolesByUserId(userId, roleIds);
            }else{
                throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_ADJUST_TYPE_ERROR_CODE,
                        ErrorResponseConstant.PERSON_EXEC_ADJUST_TYPE_ERROR_MSG);
            }
        }
        // TODO 是否需要刷新 Redis 水平和垂直鉴权？
    }

    /**
     * 修改分案开关
     * @param userId
     * @param caseSwitch
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void changeCaseSwitch(Long userId, String caseSwitch){
        PlcUser plcUser = new PlcUser();
        plcUser.setCaseSwitch(caseSwitch);
        plcUser.setUpdatedAt(new Date());
        plcUser.setOperatorId(Constants.SYSTEM_ID);
        plcUser.setOperatorRealName(Constants.SYSTEM_STR);
        userRepository.updateById(plcUser, userId);
    }

    /**
     * 修改分案系数
     * @param userId
     * @param bigDecimal
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void changeCaseCoefficient(Long userId, BigDecimal bigDecimal){
        PlcUser plcUser = new PlcUser();
        plcUser.setProportion(bigDecimal);
        plcUser.setUpdatedAt(new Date());
        plcUser.setOperatorId(Constants.SYSTEM_ID);
        plcUser.setOperatorRealName(Constants.SYSTEM_STR);
        userRepository.updateById(plcUser, userId);
    }

    /**
     * 次日案件均撒
     * @param userId
     * @param caseAdjustType
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void caseAdjust(Long userId,String caseAdjustType){
        PersonCaseAdjustEnum personCaseAdjustEnum = PersonCaseAdjustEnum.findPersonCaseAdjustEnum(caseAdjustType);
        if(Objects.isNull(personCaseAdjustEnum)){
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_CASE_ADJUST_TYPE_ERROR_CODE,
                    ErrorResponseConstant.PERSON_EXEC_CASE_ADJUST_TYPE_ERROR_MSG);
        }
        List<PlcCaseInfo> caseInfos = plcCaseInfoMapper.findByCurrentCollectorId(userId);
        if (CollectionUtils.isEmpty(caseInfos)) {
            throw new CjjClientException(PERSON_CASE_ADJUST_ERROR_CODE,PERSON_CASE_ADJUST_ERROR_MSG);
        }
        Map<String, List<PlcCaseInfo>> caseInfoMap = caseInfos.stream().collect(Collectors.groupingBy(PlcCaseInfo::getRuleCode));
        Map<String, PlcRuleCode> ruleCodeMap = Maps.newHashMap();
        Map<String, List<PlcUser>> userMap = Maps.newHashMap();
        buildData(caseInfoMap.keySet(), userId, ruleCodeMap, userMap, caseAdjustType);
        caseInfoMap.forEach((k, v) -> {
            PlcRuleCode ruleCode = ruleCodeMap.get(k);
            List<PlcUser> userList = userMap.get(k);
            LinkedList<AllotRunningModel> allotRunningModels = numberAverageService.allotMajor(ruleCode, v, userList, AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType());
            UserModel userModel = new UserModel();
            userModel.setUserId(Constants.SYSTEM_ID);
            userModel.setUserName(Constants.SYSTEM_STR);
            userModel.setRealName(Constants.SYSTEM_STR);
            numberAverageService.saveMajor(ruleCode, userModel, allotRunningModels, TurnType.MANUAL);
        });
    }

    private void buildData(Set<String> keySet, Long userId, Map<String, PlcRuleCode> ruleCodeMap, Map<String, List<PlcUser>> userMap, String caseAdjustType) {
        keySet.forEach(v -> {
            PlcRuleCode ruleCode = ruleCodeRepository.findByRuleCode(v);
            if (Objects.isNull(ruleCode)) {
                log.error("未查询到规则码：{}", v);
                throw new CjjClientException(PERSON_CASE_ADJUST_RULE_CODE_IS_NULL_ERROR_CODE, PERSON_CASE_ADJUST_RULE_CODE_IS_NULL_ERROR_MSG);
            }
            List<Long> userIds = plcHandleMapper.findUserIdByRule(v);
            userIds.remove(userId);
            if (CollectionUtils.isEmpty(userIds)) {
                log.error("催收资源为空：{}", v);
                throw new CjjClientException(PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY_ERROR_CODE,PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY__ERROR_MSG);
            }
            List<PlcUser> users = Lists.newArrayList();
            switch (caseAdjustType){
                case "NEXT_DAY_AVERAGE":
                    //案件次日均撒：将主办人名下（case_info_record）主催案件，by规则码分配至该规则码的催收资源。
                    List<PlcUser> allUsers = userRepository.findByUserIdListAndUserStatus(userIds, ProfessionalStatus.ONTHEJOB.name());
                    if (CollectionUtils.isEmpty(allUsers)) {
                        throw new CjjClientException(PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY_ERROR_CODE,PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY__ERROR_MSG);
                    }
                    users = checkUsers(allUsers.stream().map(PlcUser::getId).collect(Collectors.toList()));
                    break;
                case "NEXT_DAY_AVERAGE_TEL":
                    //案件次日均撒（电催）：将主办人名下（case_info_record）主催案件，by规则码分配至该规则码下的电催类催收资源，电催/委外的判断通过人员所属组织架构的「催收方式」进行判断。
                    List<PlcUser> telUsers = userRepository.findByUserIdListAndDeptType(userIds, DepartmentType.TEL.name());
                    if (CollectionUtils.isEmpty(telUsers)) {
                        throw new CjjClientException(PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY_ERROR_CODE,PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY__ERROR_MSG);
                    }
                    users = checkUsers(telUsers.stream().map(PlcUser::getId).collect(Collectors.toList()));
                    break;
                case "NEXT_DAY_AVERAGE_OUTER":
                    //案件次日均撒（委外）：将主办人名下（case_info_record）主催案件，by规则码分配至该规则码下的委外类催收资源，电催/委外的判断通过人员所属组织架构的「催收方式」进行判断。
                    List<PlcUser> outerUsers = userRepository.findByUserIdListAndDeptType(userIds, DepartmentType.OUTER.name());
                    if (CollectionUtils.isEmpty(outerUsers)) {
                        throw new CjjClientException(PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY_ERROR_CODE,PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY__ERROR_MSG);
                    }
                    users = checkUsers(outerUsers.stream().map(PlcUser::getId).collect(Collectors.toList()));
                    break;
                default:
                    break;
            }
            if (CollectionUtils.isEmpty(users)) {
                throw new CjjClientException(PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY_ERROR_CODE,PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY__ERROR_MSG);
            }
            userMap.put(v, users);
            ruleCodeMap.put(v, ruleCode);
        });
    }

    List<PlcUser> checkUsers(List<Long> userIds){
        //当前规则码下的催收资源过滤（排班开关、参与分案、用户开关）
        List<PlcUser> userList = tenantCaseDistributeService.collectionFiltration(userIds);
        if (CollectionUtils.isEmpty(userList)) {
            throw new CjjClientException(PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY_ERROR_CODE,PERSON_MGM_CASE_ADJUST_RULE_CODE_EMPTY__ERROR_MSG);
        }
        if (tenantCaseDistributeService.proportionAllNull(userList)) {
            //催收资源分案系数都为0!
            throw new CjjClientException(PERSON_MGM_CASE_ADJUST_PROPORTION_ZERO_ERROR_CODE, PERSON_MGM_CASE_ADJUST_PROPORTION_ZERO_ERROR_MSG);
        }
        return userList;
    }

    /**
     * 规则码资源调整
     * @param userId
     * @param operateType
     * @param ruleCodeList
     * @param userModel
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void ruleAdjust(Long userId, String operateType, List<String> ruleCodeList, UserModel userModel){
        if(operateType.equals(RuleOperateType.PRE_ADD.getName()) || operateType.equals(RuleOperateType.CUSTOMIZE_ADD.getName())){
            List<Long> ruleCodeIdList  = ruleCodeRepository.checkIfRuleCodeExist(ruleCodeList);
            if(ruleCodeIdList.size() != ruleCodeList.size()){
                throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_RULE_TYPE_NULL_CODE,
                        ErrorResponseConstant.PERSON_EXEC_RULE_TYPE_NULL_MSG);
            }
            ruleCodeRepository.addRuleToUser(userId, ruleCodeIdList, userModel);
        }else if(operateType.equals(RuleOperateType.REMOVE.getName())){
            ruleCodeRepository.clearUserRuleId(userId);
        }else{
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_ADJUST_TYPE_ERROR_CODE,
                    ErrorResponseConstant.PERSON_EXEC_ADJUST_TYPE_ERROR_MSG);
        }
    }

    /**
     * 坐席号调整
     * @param userId
     * @param adjustType
     * @param userModel
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void agentAdjust(Long userId, String adjustType, UserModel userModel){
        if(adjustType.equals(AgentAdjust.ADD.getName())){
            // 坐席号增加 , 开关控制新老逻辑
            if(switchConfigs.getAresHeccAgentAdjustTaskSwitch() == 1){
                userAgentRepository.insertHeccAgentRecord(userId, userModel);
            } else {
                userAgentRepository.insertAgentRecord(userId, userModel);
            }
        }else if(adjustType.equals(AgentAdjust.REMOVE.getName())){
            userAgentRepository.deleteAllAgentRecord(userId);
        }else{
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_ADJUST_TYPE_ERROR_CODE,
                    ErrorResponseConstant.PERSON_EXEC_ADJUST_TYPE_ERROR_MSG);
        }
    }

    /**
     * 人员信息管理，班表调整，包括主办人班表调整和替补人班表调整
     * @param jsonObject
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void personScheduleAdjust(JSONObject jsonObject, List<Long> userIds){
        if(jsonObject == null ){
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_SCHEDULE_TYPE_NULL_CODE,
                    ErrorResponseConstant.PERSON_EXEC_SCHEDULE_TYPE_NULL_MSG);
        }

        if(jsonObject.get("operationType") != null && jsonObject.get("operationType").toString().equals("DIMISSION")){
            for (Long userId : userIds) {
                userSchedulingRepository.updateUserSchedule(userId);
            }
        }else{
            List<UserSchedulingExcelModel> userSchedulingExcelModelList = getPersonExcelModel(jsonObject);
            List<String> userNameList = userSchedulingExcelModelList.stream().map(UserSchedulingExcelModel::getUserName).collect(Collectors.toList());

            Map<String, Long> nameMap = userRepository.mapUserByUserNameList(userNameList);
            Map<String, List<UserSchedulingExcelModel>> userScheduleMap = userSchedulingExcelModelList.stream()
                    .collect(Collectors.groupingBy(UserSchedulingExcelModel::getUserName));
            /**
             * 插入操作
             */
            userScheduleMap.forEach((userName, model) -> userSchedulingRepository.updateUserScheduleBatch(model, nameMap.get(userName)));
        }
    }

    /**
     * 手机号移除
     * @param userId
     * @param userModel
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void mobileRemove(Long userId, UserModel userModel){
        PlcUser userInfoByUserId = userRepository.findUserInfoByUserId(userId);
        mobileAccountRepository.deleteMobileByUserId(userInfoByUserId.getUserName(),userModel);
    }

    /**
     * 组织机构继承
     * @param primaryUserId
     * @param replaceUserId
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void orgReplace(Long primaryUserId, Long replaceUserId){
        PlcUser primaryUser = userRepository.findUserInfoByUserId(primaryUserId);

        if(primaryUser == null){
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_USER_NULL_CODE,
                    ErrorResponseConstant.PERSON_EXEC_USER_NULL_MSG);
        }
        Long deptId = primaryUser.getDeptId();

        /**
         * 检查是否是组织机构的拥有者
         */
        List<PlcDepartment> plcDepartments = departmentRepository.checkIfDepartmentOwner(primaryUser.getUserName());

        PlcUser updateUserInfo = new PlcUser();
        updateUserInfo.setDeptId(deptId);

        if(CollectionUtils.isEmpty(plcDepartments)){
            userRepository.updateById(updateUserInfo, replaceUserId);
        }else{
            userRepository.updateById(updateUserInfo, replaceUserId);
            PlcUser replaceUser = userRepository.findUserInfoByUserId(replaceUserId);

            List<Long> departmentIds = plcDepartments.stream().map(PlcDepartment::getId).collect(Collectors.toList());
            PlcDepartment department = new PlcDepartment();
            department.setDeptOwnerUserName(replaceUser.getUserName());
            department.setDeptOwnerRealName(replaceUser.getRealName());

            departmentRepository.updateByDepartmentIds(department, departmentIds);
        }
    }

    /**
     * 管理员继承
     * @param primaryUserId
     * @param replaceUserId
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void adminReplace(Long primaryUserId, Long replaceUserId){
        PlcUser plcUser = userRepository.findUserInfoByUserId(primaryUserId);
        if(plcUser == null){
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_USER_NULL_CODE,
                    ErrorResponseConstant.PERSON_EXEC_USER_NULL_MSG);
        }

        Short isAdmin = plcUser.getIsAdmin();

        PlcUser updateUserInfo = new PlcUser();
        updateUserInfo.setIsAdmin(isAdmin);

        userRepository.updateById(updateUserInfo, replaceUserId);
    }

    /**
     * 模块递补
     * @param primaryUserId 主办人
     * @param replaceUserId 替补人
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void moduleReplace(Long primaryUserId, Long replaceUserId){
        PlcUserField module = userFieldRepository.findModuleByUserId(primaryUserId);
        if (Objects.nonNull(module)) {
            String fieldValue = module.getFieldValue();
            PlcConstantConfig constantConfig = plcConstantConfigRepository.findByParentParamCodeAndParamCode(Constants.MODULE, fieldValue);
            if(Objects.nonNull(constantConfig)){
                PlcUserField moduleByUserId = userFieldRepository.findModuleByUserId(replaceUserId);
                if(moduleByUserId != null){
                    userFieldRepository.updateModule(replaceUserId, fieldValue, moduleByUserId.getId());
                }else{
                    userFieldRepository.insertModule(replaceUserId, fieldValue);
                }
            }else {
                throw new CjjClientException(PERSON_CHANGE_MODULE_ERROR_CODE,
                        PERSON_CHANGE_MODULE_ERROR_MSG);
            }
        }else {
            throw new CjjClientException(ErrorResponseConstant.PERSON_REPLACE_MODULE_ERROR_CODE,
                    PERSON_REPLACE_MODULE_ERROR_MSG);
        }
    }

    /**
     * 18 递补人规则-人员类型继承
     * @param primaryUserId 主办人
     * @param replaceUserId 替补人
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void replacePersonType(Long primaryUserId, Long replaceUserId){
        PlcUser userInfoByUserId = userRepository.findUserInfoByUserId(primaryUserId);
        if(Objects.nonNull(userInfoByUserId)){
            String userType = userInfoByUserId.getUserType();
            if (StringUtils.isNotBlank(userType)) {
                PlcUser plcUser = new PlcUser();
                plcUser.setUserType(userInfoByUserId.getUserType());
                plcUser.setUpdatedAt(new Date());
                plcUser.setOperatorId(Constants.SYSTEM_ID);
                plcUser.setOperatorRealName(Constants.SYSTEM_STR);
                userRepository.updateById(plcUser, replaceUserId);
            }else {
                throw new CjjClientException(ErrorResponseConstant.PERSON_REPLACE_PERSON_TYPE_ERROR_CODE,
                        PERSON_REPLACE_PERSON_TYPE_ERROR_MSG);
            }
        }
    }


    /**
     * 19 递补人规则-分案开关继承
     * @param primaryUserId 主办人
     * @param replaceUserId 替补人
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void replaceCaseSwitch(Long primaryUserId, Long replaceUserId){
        PlcUser userInfoByUserId = userRepository.findUserInfoByUserId(primaryUserId);
        if(Objects.nonNull(userInfoByUserId)){
            PlcUser plcUser = new PlcUser();
            plcUser.setCaseSwitch(userInfoByUserId.getCaseSwitch());
            plcUser.setUpdatedAt(new Date());
            plcUser.setOperatorId(Constants.SYSTEM_ID);
            plcUser.setOperatorRealName(Constants.SYSTEM_STR);
            userRepository.updateById(plcUser, replaceUserId);
        }
    }


    /**
     * 20 递补人规则-分案系数继承
     * @param primaryUserId 主办人
     * @param replaceUserId 替补人
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void replaceCaseProportion(Long primaryUserId, Long replaceUserId){
        PlcUser userInfoByUserId = userRepository.findUserInfoByUserId(primaryUserId);
        if(Objects.nonNull(userInfoByUserId)){
            PlcUser plcUser = new PlcUser();
            plcUser.setProportion(userInfoByUserId.getProportion());
            plcUser.setUpdatedAt(new Date());
            plcUser.setOperatorId(Constants.SYSTEM_ID);
            plcUser.setOperatorRealName(Constants.SYSTEM_STR);
            userRepository.updateById(plcUser, replaceUserId);
        }
    }

    /**
     * 21 递补人规则-角色继承
     * 继承有效的角色
     * @param primaryUserId 主办人
     * @param replaceUserId 替补人
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void replaceRole(Long primaryUserId, Long replaceUserId){
        List<Long> roleByUserId = userRoleRepository.findRoleByUserId(primaryUserId);
        if(CollectionUtils.isEmpty(roleByUserId)){
           throw new CjjClientException(PERSON_EXEC_REPLACE_ROLE_ERROR_CODE,PERSON_EXEC_REPLACE_ROLE_ERROR_MSG);
        }
        List<PlcRole> roles = plcRoleRepository.findByIds(roleByUserId);
        if(CollectionUtils.isEmpty(roles)){
            log.error("角色继承:无可继承的有效角色");
        }else {
            List<Long> enabledRoleIds = roles.stream().map(item -> item.getId()).collect(Collectors.toList());
            userRoleRepository.coverRoles(replaceUserId,enabledRoleIds);
        }

    }


    /**
     * 22 递补人规则-规则码继承
     * @param primaryUserId 主办人
     * @param replaceUserId 替补人
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void replaceRuleCode(Long primaryUserId, Long replaceUserId){
        List<Long> enableRuleIdByUserId = ruleCodeRepository.getEnableRuleIdByUserId(primaryUserId);
        if(CollectionUtils.isEmpty(enableRuleIdByUserId)){
            throw new CjjClientException(PERSON_EXEC_REPLACE_RULE_CODE_ERROR_CODE,PERSON_EXEC_REPLACE_RULE_CODE_ERROR_MSG);
        }
        ruleCodeRepository.clearUserRuleId(replaceUserId);
        ruleCodeRepository.addRuleToUser(replaceUserId,enableRuleIdByUserId,UserModel.getSystemUser());
    }

    /**
     * 23 递补人规则-案件继承
     * @param primaryUserId 主办人
     * @param replaceUserId 替补人
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void replaceCase(Long primaryUserId, Long replaceUserId){
        List<String> enableRuleIdByUserId = ruleCodeRepository.getEnableRuleCodeByUserId(replaceUserId);
        if(CollectionUtils.isEmpty(enableRuleIdByUserId)){
            throw new CjjClientException(PERSON_EXEC_REPLACE_CASE_ERROR_CODE,PERSON_EXEC_REPLACE_CASE_ERROR_MSG);
        }
        PlcCaseInfoRecordExample plcCaseInfoRecordExample = new PlcCaseInfoRecordExample();
        plcCaseInfoRecordExample.createCriteria()
                .andCurrentCollectorIdEqualTo(primaryUserId)
                .andRuleCodeIn(enableRuleIdByUserId)
                ;
        List<PlcCaseInfoRecord> plcCaseInfoRecords = plcCaseInfoRecordMapper.selectByExample(plcCaseInfoRecordExample);
        if(CollectionUtils.isEmpty(plcCaseInfoRecords)){
            throw new CjjClientException(PERSON_EXEC_REPLACE_CASE_ERROR_CODE,PERSON_EXEC_REPLACE_CASE_ERROR_MSG);
        }
        PlcUser userInfoByUserId = userRepository.findUserInfoByUserId(replaceUserId);
        Long deptId = userInfoByUserId.getDeptId();
        String realName = userInfoByUserId.getRealName();
        String employeeNumber = userInfoByUserId.getEmployeeNumber();
        PlcDepartment plcDepartment = departmentRepository.queryEnableDepartmentById(deptId);
        String deptCode = plcDepartment.getDeptCode();
        String deptName = plcDepartment.getDeptName();
        ArrayList<PlcCaseTurnRecord> turnRecords = new ArrayList<>();
        for (PlcCaseInfoRecord plcCaseInfoRecord : plcCaseInfoRecords) {
            turnRecords.add(getCaseFlowRecord(plcCaseInfoRecord,TurnGoal.SHIFT_OUT ,TurnType.CASE_INHERIT,TurnProperty.MAJOR));
            plcCaseInfoRecord.setCurrentCollectorId(replaceUserId);
            plcCaseInfoRecord.setCurrentCollectorRealName(realName);
            plcCaseInfoRecord.setCurrentCollectorCode(employeeNumber);
            plcCaseInfoRecord.setCurrentDeptId(deptId);
            plcCaseInfoRecord.setDeptCode(deptCode);
            plcCaseInfoRecord.setDeptName(deptName);
            plcCaseInfoRecord.setOperatorId(Constants.SYSTEM_ID);
            plcCaseInfoRecord.setUpdatedAt(new Date());
            plcCaseInfoRecord.setOperatorRealName(Constants.SYSTEM_STR);
            plcCaseInfoRecordMapper.updateByPrimaryKeySelective(plcCaseInfoRecord);
            turnRecords.add(getCaseFlowRecord(plcCaseInfoRecord,TurnGoal.SHIFT_TO ,TurnType.CASE_INHERIT,TurnProperty.MAJOR));
        }
        turnRecords.forEach(caseTurnRecord -> plcCaseTurnRecordMapper.insertSelective(caseTurnRecord));

    }

    /**
     * 24 递补人规则-月度累计金额覆盖
     * @param primaryUserId 主办人
     * @param replaceUserId 替补人
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void replaceMonthAmount(Long primaryUserId, Long replaceUserId){
        List<String> enableRuleIdByUserId = ruleCodeRepository.getEnableRuleCodeByUserId(replaceUserId);
        if(CollectionUtils.isEmpty(enableRuleIdByUserId)){
            log.error("无可用规则码");
            return;
        }
        PlcMonthAllocatedRecExample plcMonthAllocatedRecExample = new PlcMonthAllocatedRecExample();
        plcMonthAllocatedRecExample.createCriteria()
                .andUserIdEqualTo(primaryUserId)
                .andAllocatedYearEqualTo(DateUtil.getYearFromDate(new Date()))
                .andAllocatedMonthEqualTo(DateUtil.getMonthFromDate(new Date())+1)
                .andRuleCodeIn(enableRuleIdByUserId);
        List<PlcMonthAllocatedRec> plcMonthAllocatedRecs = plcMonthAllocatedRecMapper.selectByExample(plcMonthAllocatedRecExample);
        if(CollectionUtils.isEmpty(plcMonthAllocatedRecs)){
            log.error("主办人无可被继承的月度累计金额记录");
            return;
        }
        for (PlcMonthAllocatedRec plcMonthAllocatedRec : plcMonthAllocatedRecs) {
            PlcMonthAllocatedRecExample plcMonthAllocatedRecExample1 = new PlcMonthAllocatedRecExample();
            plcMonthAllocatedRecExample1.createCriteria()
                     .andUserIdEqualTo(replaceUserId)
                    .andAllocatedYearEqualTo(plcMonthAllocatedRec.getAllocatedYear())
                    .andAllocatedMonthEqualTo(plcMonthAllocatedRec.getAllocatedMonth())
                    .andRuleCodeEqualTo(plcMonthAllocatedRec.getRuleCode());
            List<PlcMonthAllocatedRec> plcMonthAllocatedRecs1 = plcMonthAllocatedRecMapper.selectByExample(plcMonthAllocatedRecExample1);
            if(CollectionUtils.isEmpty(plcMonthAllocatedRecs1)){
                plcMonthAllocatedRec.setUserId(replaceUserId);
                PlcUser userInfoByUserId = userRepository.findUserInfoByUserId(replaceUserId);
                plcMonthAllocatedRec.setHandleCode(Objects.nonNull(userInfoByUserId)?userInfoByUserId.getEmployeeNumber():null);
                plcMonthAllocatedRec.setId(null);
                plcMonthAllocatedRec.setUpdatedAt(new Date());
                plcMonthAllocatedRec.setCreatedAt(new Date());
                plcMonthAllocatedRec.setUpdatedName(Constants.SYSTEM_STR);
                plcMonthAllocatedRec.setCreatedName(Constants.SYSTEM_STR);
                plcMonthAllocatedRecMapper.insertSelective(plcMonthAllocatedRec);
            }else {
                PlcMonthAllocatedRec plcMonthAllocatedRec1 = plcMonthAllocatedRecs1.get(0);
                plcMonthAllocatedRec1.setAllocatedAmount(plcMonthAllocatedRec.getAllocatedAmount());
                plcMonthAllocatedRec1.setAllocatedNumber(plcMonthAllocatedRec.getAllocatedNumber());
                plcMonthAllocatedRec1.setUpdatedAt(new Date());
                plcMonthAllocatedRec1.setUpdatedName(Constants.SYSTEM_STR);
                plcMonthAllocatedRecMapper.updateByPrimaryKeySelective(plcMonthAllocatedRec1);
            }

        }

    }


    /**
     * 记录操作流水
     */
    public PlcCaseTurnRecord getCaseFlowRecord(PlcCaseInfoRecord caseInfoRecord, TurnGoal turnGoal , TurnType turnType, TurnProperty property){
        PlcCaseTurnRecord turnRecord = new PlcCaseTurnRecord();
        turnRecord.setCaseNumber(caseInfoRecord.getCaseNumber());
        turnRecord.setTurnGoal(turnGoal.name());
        turnRecord.setTurnType(turnType.name());
        turnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        turnRecord.setDeptId(caseInfoRecord.getCurrentDeptId());
        turnRecord.setDeptName(caseInfoRecord.getDeptName());
        turnRecord.setTurnProperty(property.name());
        switch (property){
            case MAJOR:
                turnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
                turnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
                break;
            case ASSIST:
                turnRecord.setCurrentCollectorId(caseInfoRecord.getAssistCollectorId());
                turnRecord.setCurrentCollectorName(caseInfoRecord.getAssistCollectorRealName());
                break;
            default:
                break;
        }
        PlcCaseInfoExample plcCaseInfoExample=new PlcCaseInfoExample();
        plcCaseInfoExample.createCriteria().andCaseNumberEqualTo(caseInfoRecord.getCaseNumber());
        PlcCaseInfo plcCaseInfo=plcCaseInfoMapper.selectByExample(plcCaseInfoExample).get(0);
        if(caseInfoRecord.getCurrentCollectorId()==null){
            turnRecord.setLeaveDueDate(plcCaseInfo.getEntrustEndDate());
        }else{
            turnRecord.setLeaveDueDate(Objects.equals(caseInfoRecord.getRuleCategory(), RuleCategory.OUTER.name()) ? plcCaseInfo.getEntrustEndDate(): caseInfoRecord.getCaseExpireDate());
        }
        turnRecord.setCaseTurnTime(new Date());
        turnRecord.setOperatorId(Constants.SYSTEM_ID);
        turnRecord.setOperatorRealName(Constants.SYSTEM_STR);
        turnRecord.setCreatedAt(new Date());
        turnRecord.setUpdatedAt(new Date());
        caseTurnRecordService.setCaseTurnInTime(turnRecord);
        return turnRecord;
    }



    /**
     * 给发起调用来解析 Excel 信息用的方法
     * 人员信息管理2种
     * @return
     * @throws Exception
     */
    public List<UserSchedulingExcelModel> getPersonExcelModel(JSONObject jsonObject) {
        String bucketName = jsonObject.getString("bucketName");
        String fileName = jsonObject.getString("fileName");
        String folder = jsonObject.getString("folder");
        List<UserSchedulingExcelModel> personExcelModel = aresPlusFeignClient.getPersonExcelModel(bucketName, folder, fileName);
        return personExcelModel;
    }



}
