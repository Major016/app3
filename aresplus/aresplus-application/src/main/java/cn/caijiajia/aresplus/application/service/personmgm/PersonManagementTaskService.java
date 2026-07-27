package cn.caijiajia.aresplus.application.service.personmgm;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.service.auth.UserRoleDataAuthService;
import cn.caijiajia.aresplus.application.service.personmgm.configvalue.PersonMgmConfigValue;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.domain.bo.PersonManagementTaskConfigBo;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.personmgm.*;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.personmgm.PersonManagementTaskAttachReq;
import cn.caijiajia.aresplus.dto.req.personmgm.PersonManagementTaskCreateRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/5/18
 */
@Slf4j
@Service
public class PersonManagementTaskService implements ApplicationContextAware {
    private ApplicationContext applicationContext;
    @Resource
    private PersonManagementRuleConfigMapper personManagementRuleConfigMapper;

    @Resource
    private PersonManagementRuleConfigDetailMapper personManagementRuleConfigDetailMapper;

    @Resource
    private PersonManagementTaskMapper personManagementTaskMapper;

    @Resource
    private PersonManagementTaskExecutionMapper personManagementTaskExecutionMapper;

    @Resource
    private PersonManagementTaskUserMapper personManagementTaskUserMapper;

    @Resource
    private PersonManagementTaskExecutionPreviousMapper personManagementTaskExecutionPreviousMapper;

    @Resource
    private PlcUserMapper plcUserMapper;

    @Resource
    private Configs configs;

    @Autowired
    private UserRoleDataAuthService userRoleDataAuthService;

    @Autowired
    private PersonMgmBpmService personMgmBpmService;

    @Value("${aresplus.person.attach.file.folderName}")
    private String attachFolderName;

    /**
     * 规则调用任务创建
     *
     * @param personManagementTaskCreateRequest
     * @param userModel
     * @return CommonResult
     */
    public CommonResult personManagementTaskCreate(PersonManagementTaskCreateRequest personManagementTaskCreateRequest, UserModel userModel) {
        Long ruleConfigId = personManagementTaskCreateRequest.getRuleConfigId();
        PersonManagementRuleConfig personManagementRuleConfig = personManagementRuleConfigMapper.selectByPrimaryKey(ruleConfigId);
        if (Objects.isNull(personManagementRuleConfig)) {
            log.error("【personManagementTaskCreate】规则获取为空，规则编号：{}", ruleConfigId);
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_RULE_NULL_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_RULE_NULL_ERROR_MSG);
        }
        String applyReason = personManagementTaskCreateRequest.getApplyReason();
        if (applyReason.length() > 200) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_REASON_LENGTH_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_REASON_LENGTH_ERROR_MSG);
        }
        String ruleConfigType = personManagementRuleConfig.getRuleConfigType();
        String replaceConfigStatus = personManagementRuleConfig.getReplaceConfigStatus();
        List<Long> allPrimaryUserIds;
        if (PersonManagementRuleConfigTypeEnum.PERSON.name().equals(ruleConfigType)) {
            allPrimaryUserIds = personTaskCheck(personManagementTaskCreateRequest, personManagementRuleConfig);
        } else {
            allPrimaryUserIds = scheduleTaskCheck(personManagementTaskCreateRequest, personManagementRuleConfig);
        }
        if (CollectionUtils.isEmpty(allPrimaryUserIds)) {
            log.error("【personManagementTaskCreate】变更人为空！");
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EMPTY_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EMPTY_ERROR_MSG);
        }
        //人员id有效性
        List<Long> distinctPrimaryUserIds = allPrimaryUserIds.stream().distinct().collect(Collectors.toList());
        List<String> userNames = plcUserMapper.queryUserNameByUserIdAndIsNotDel(distinctPrimaryUserIds);
        if (CollectionUtils.isEmpty(userNames) || userNames.size() != distinctPrimaryUserIds.size()) {
            log.error("【personManagementTaskCreate】 存在非ares系统用户，distinctPrimaryUserIds：{}", distinctPrimaryUserIds);
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_MSG);
        }
        //人员离职状态校验
        List<Long> offlineUsers = findOfflineStatusFromUsers(distinctPrimaryUserIds);
        if (!CollectionUtils.isEmpty(offlineUsers)) {
            log.error("【personManagementTaskCreate】所选用户中包含离职员工,id为: {}", offlineUsers);
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_USER_STATUS_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_USER_STATUS_ERROR_MSG);
        }
        //数据权限校验
//        if (!checkUserRoleDataAuth(userModel, distinctPrimaryUserIds)) {
//            log.error("【personManagementTaskCreate】数据权限检测异常 distinctPrimaryUserIds：{}", distinctPrimaryUserIds);
//            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_DATA_AUTH_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_DATA_AUTH__ERROR_MSG);
//        }
        //任务占用情况校验
        PersonManagementTaskExample personManagementTaskExample = new PersonManagementTaskExample();
        personManagementTaskExample.createCriteria()
                .andReplaceUserIdIn(distinctPrimaryUserIds)
                .andStatusIn(Stream.of(PersonManagementTaskStatusEnum.INIT.name(), PersonManagementTaskStatusEnum.PART_DONE.name(), PersonManagementTaskStatusEnum.RUNNING.name()).collect(Collectors.toList()))
                .andRuleConfigTypeEqualTo(ruleConfigType);
        List<PersonManagementTask> replaceOccupiedTasks = personManagementTaskMapper.selectByExample(personManagementTaskExample);
        List<Map<String, BigInteger>> primaryOccupiedTasks = personManagementTaskUserMapper.getOccupiedTasks(distinctPrimaryUserIds,ruleConfigType);
        if (!CollectionUtils.isEmpty(replaceOccupiedTasks) || !CollectionUtils.isEmpty(primaryOccupiedTasks)) {
            String occupiedTasksErrorMsg = buildOccupiedTasksMsg(replaceOccupiedTasks, primaryOccupiedTasks, ruleConfigType);
            log.error("【personManagementTaskCreate】不能对某人同时发起同类型的未完成的变更任务，占用情况: {}", occupiedTasksErrorMsg);
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_STATUS_ERROR_CODE, occupiedTasksErrorMsg);
        }

        //初始化任务基本信息
        PersonManagementTask personManagementTask = new PersonManagementTask();
        personManagementTask.setRuleConfigId(ruleConfigId);
        personManagementTask.setRuleConfigType(ruleConfigType);
        personManagementTask.setRuleName(personManagementRuleConfig.getRuleName());
        personManagementTask.setRuleDescription(personManagementRuleConfig.getRuleDescription());
        personManagementTask.setApplyReason(applyReason);
        if (PersonManagementReplaceConfigStatusEnum.OPEN.name().equals(replaceConfigStatus)) {
            personManagementTask.setReplaceUserId(personManagementTaskCreateRequest.getReplaceUser());
        }
        personManagementTask.setStatus(PersonManagementTaskStatusEnum.INIT.name());
        personManagementTask.setBpmSecondCategory(personManagementRuleConfig.getBpmSecondCategory());
        personManagementTask.setBpmThirdCategory(personManagementRuleConfig.getBpmThirdCategory());

        String bpmCode = personManagementRuleConfig.getBpmCode();
        personManagementTask.setBpmCode(bpmCode);
        //无需审批流的情况,任务的审批结果 - “通过 审批时间 - 当前系统时间
        boolean isBlankBpm = false;
        if (StringUtils.isNotBlank(bpmCode) && PersonManagementBpmCodeEnum.BLANK_BPM.name().equals(bpmCode)) {
            personManagementTask.setBpmResult(PersonManagementBpmResultEnum.PASS.name());
            personManagementTask.setBpmApprovalTime(new Date());
            isBlankBpm =true;
        }
        personManagementTask.setEffectiveTime(personManagementTaskCreateRequest.getEffectiveTime());

        //人员信息变更的任务需要判断是否有附件上传
        if (PersonManagementRuleConfigTypeEnum.PERSON.name().equals(ruleConfigType)
            && Objects.nonNull(personManagementTaskCreateRequest.getAttach())){
            log.info("有附件上传，附件oss信息:{}",JSON.toJSONString(personManagementTaskCreateRequest));
            PersonManagementTaskAttachReq attach = personManagementTaskCreateRequest.getAttach();
            String ossKeyName = attach.getFolder() + "/" + attach.getFileName();
            personManagementTask.setAttach(ossKeyName);
        }
        personManagementTask.setCreatedBy(userModel.getUserName());
        personManagementTask.setUpdatedBy(userModel.getUserName());
        personManagementTaskMapper.insertSelective(personManagementTask);

        //保存变更人信息
        List<PersonManagementTaskUser> personManagementTaskUsers = new ArrayList<>();
        for (Long primaryUser : distinctPrimaryUserIds) {
            if(primaryUser.equals(personManagementTaskCreateRequest.getReplaceUser())){
                continue;
            }
            PersonManagementTaskUser personManagementTaskUser = new PersonManagementTaskUser();
            personManagementTaskUser.setTaskId(personManagementTask.getId());
            personManagementTaskUser.setUserId(primaryUser);
            personManagementTaskUsers.add(personManagementTaskUser);
        }
        if (!CollectionUtils.isEmpty(personManagementTaskUsers)) {
            personManagementTaskUserMapper.saveAll(personManagementTaskUsers);
        }

        //保存每个执行项的执行信息
        List<Map<String, Object>> itemDetails = personManagementTaskCreateRequest.getItemDetails();
        Map<String, String> itemDetailMaps = new HashMap<>();
        if (!CollectionUtils.isEmpty(itemDetails)) {
            for (Map<String, Object> itemDetail : itemDetails) {
                String itemCode = itemDetail.get("itemCode").toString();
                Object configValue = itemDetail.get("configValue");
                itemDetailMaps.put(itemCode, JSON.toJSONString(configValue));
            }
        }
        List<PersonManagementTaskExecution> personManagementTaskExecutions = new ArrayList<>();
        PersonManagementRuleConfigDetailExample personManagementRuleConfigDetailExample = new PersonManagementRuleConfigDetailExample();
        personManagementRuleConfigDetailExample.createCriteria().andRuleConfigIdEqualTo(ruleConfigId);
        List<PersonManagementRuleConfigDetail> personManagementRuleConfigDetails = personManagementRuleConfigDetailMapper.selectByExampleWithBLOBs(personManagementRuleConfigDetailExample);
        if (!CollectionUtils.isEmpty(personManagementRuleConfigDetails)) {
            for (PersonManagementRuleConfigDetail personManagementRuleConfigDetail : personManagementRuleConfigDetails) {
                PersonManagementTaskExecution personManagementTaskExecution = CreatePersonManagementTaskExecutionFromItemDetail(personManagementRuleConfigDetail, personManagementTask, personManagementTaskCreateRequest);
                //自定义的需要从req构建,预定义的规则配置中构建
                String configMode = personManagementRuleConfigDetail.getConfigMode();
                String itemCode = personManagementTaskExecution.getItemCode();
                if (PersonManagementRuleConfigModeEnum.CUSTOM_CONFIG.getName().equals(configMode)) {
                    String itemCodeBatch = itemCode + "_BATCH";
                    if (!itemDetailMaps.containsKey(itemCode) && itemDetailMaps.containsKey(itemCodeBatch)) {
                        itemCode = itemCodeBatch;
                        personManagementTaskExecution.setItemCode(itemCode);
                    }
                    personManagementTaskExecution.setExecuteValue(itemDetailMaps.get(itemCode));
                } else {
                    personManagementTaskExecution.setExecuteValue(personManagementRuleConfigDetail.getConfigValue());
                }
                personManagementTaskExecutions.add(personManagementTaskExecution);
            }
            personManagementTaskExecutionMapper.saveAll(personManagementTaskExecutions);
        }
        //发起bpm流程
        if(!isBlankBpm){
            try {
                PersonManagementTaskExecutionExample personManagementTaskExecutionExample = new PersonManagementTaskExecutionExample();
                personManagementTaskExecutionExample.createCriteria()
                        .andTaskIdEqualTo(personManagementTask.getId());
                List<PersonManagementTaskExecution> personManagementTaskExecutionsWithId = personManagementTaskExecutionMapper.selectByExampleWithBLOBs(personManagementTaskExecutionExample);
                String bpmOrderNo = personMgmBpmService.createBpmOrder(personManagementTask, personManagementTaskUsers, personManagementTaskExecutionsWithId);
                personManagementTask.setBpmOrderNo(bpmOrderNo);
                personManagementTaskMapper.updateByPrimaryKeySelective(personManagementTask);
            }catch (Exception e){
                log.error("bpm发起异常 {}",e.getMessage());
                deleteTaskById(personManagementTask.getId());
                throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_BPM_CREATE_ERROR_CODE,ErrorResponseConstant.PERSON_MGM_BPM_CREATE_ERROR_MSG);
            }
        }
        return new CommonResult(true, 200, "成功");
    }

    public void deleteTaskById(Long taskId){
        PersonManagementTaskExample personManagementTaskExample = new PersonManagementTaskExample();
        personManagementTaskExample.createCriteria()
                        .andIdEqualTo(taskId);
        personManagementTaskMapper.deleteByExample(personManagementTaskExample);
        PersonManagementTaskExecutionExample personManagementTaskExecutionExample = new PersonManagementTaskExecutionExample();
        personManagementTaskExecutionExample.createCriteria()
                .andTaskIdEqualTo(taskId);
        personManagementTaskExecutionMapper.deleteByExample(personManagementTaskExecutionExample);
        PersonManagementTaskUserExample personManagementTaskUserExample = new PersonManagementTaskUserExample();
        personManagementTaskUserExample.createCriteria()
                        .andTaskIdEqualTo(taskId);
        personManagementTaskUserMapper.deleteByExample(personManagementTaskUserExample);
    }


    /**
     * 人员信息变更任务校验
     *
     * @param personManagementTaskCreateRequest
     * @param personManagementRuleConfig
     * @return List<Long> 变更人列表
     */
    public List<Long> personTaskCheck(PersonManagementTaskCreateRequest personManagementTaskCreateRequest, PersonManagementRuleConfig personManagementRuleConfig) {
        List<Long> allUserIds = new ArrayList<>();
        PersonManagementTaskConfigBo personManagementTaskConfigBo = configs.getPersonManagementTaskConfigBo();
        int personLimit = personManagementTaskConfigBo.getPersonLimit();
        List<Long> primaryUsers = personManagementTaskCreateRequest.getPrimaryUsers();
        String replaceConfigStatus = personManagementRuleConfig.getReplaceConfigStatus();
        //主办人为空校验
        if (CollectionUtils.isEmpty(primaryUsers)) {
            log.error("【personManagementTaskCreate】主办人未选择！");
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EMPTY_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EMPTY_ERROR_MSG);
        }

        //递补规则开启时，主办人只能1个人
        if (PersonManagementReplaceConfigStatusEnum.OPEN.name().equals(replaceConfigStatus)) {
            if (!CollectionUtils.isEmpty(primaryUsers) && primaryUsers.size() > 1) {
                log.error("【personManagementTaskCreate】递补规则场景下，主办人员不可多选！请更换规则或重新选择用户！");
                throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CREATE_PRIMARYUSERS_COUNT_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CREATE_PRIMARYUSERS_COUNT_ERROR_MSG);
            }
        } else {
            //主办人个数限制校验
            if (!CollectionUtils.isEmpty(primaryUsers) && primaryUsers.size() > personLimit) {
                log.error("【personManagementTaskCreate】主办人个数超过限制");
                throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CREATE_PRIMARYUSERS_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CREATE_PRIMARYUSERS_ERROR_MSG);
            }
        }
        allUserIds.addAll(primaryUsers);

        // 替补人个数校验
        if (PersonManagementReplaceConfigStatusEnum.OPEN.name().equals(replaceConfigStatus)) {
            if (Objects.isNull(personManagementTaskCreateRequest.getReplaceUser())) {
                log.error("【personManagementTaskCreate】替补人未选择");
                throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CREATE_REPLACEUSERS_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CREATE_REPLACEUSERS_ERROR_MSG);
            }
            allUserIds.add(personManagementTaskCreateRequest.getReplaceUser());
        }

        //主办人和替补人不能是同一个人
        if (PersonManagementReplaceConfigStatusEnum.OPEN.name().equals(replaceConfigStatus)
                && personManagementTaskCreateRequest.getReplaceUser().equals(primaryUsers.get(0))) {
            log.error("【personManagementTaskCreate】主办人和替补人不能是同一个人");
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EQUALS_REPLACE_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EQUALS_REPLACE_ERROR_MSG);
        }

        //人员信息类型的生效时间区间校验
        Date effectiveTime = personManagementTaskCreateRequest.getEffectiveTime();
        if (!checkEffectiveTime(effectiveTime)) {
            log.error("【personManagementTaskCreate】规则调用生效时间异常");
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CREATE_EFFECTIVETIME_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CREATE_EFFECTIVETIME_ERROR_MSG);
        }
        List<Map<String, Object>> itemDetails = personManagementTaskCreateRequest.getItemDetails();
        if (CollectionUtils.isEmpty(itemDetails)) {
            return allUserIds;
        }
        for (Map<String, Object> itemDetail : itemDetails) {
            checkPersonMgmConfigValue(itemDetail);
        }
        return allUserIds;
    }

    /**
     * 排班变更任务校验
     *
     * @param personManagementTaskCreateRequest
     * @param personManagementRuleConfig
     * @return List<Long> 变更人列表
     */
    public List<Long> scheduleTaskCheck(PersonManagementTaskCreateRequest personManagementTaskCreateRequest, PersonManagementRuleConfig personManagementRuleConfig) {
        List<Long> primaryUsers = new ArrayList<>();
        List<Map<String, Object>> itemDetails = personManagementTaskCreateRequest.getItemDetails();
        if (CollectionUtils.isEmpty(itemDetails)) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CREATE_ITEM_EMPTY_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CREATE_ITEM_EMPTY_ERROR_MSG);
        }
        //排班任务调用时只有一个规则项
        Map<String, Object> item = itemDetails.get(0);
        String itemCode = item.get("itemCode").toString();
        PersonMgmConfigValue personMgmConfigValue = checkPersonMgmConfigValue(item);
        //获取变更人列表
        List<Long> userIds = personMgmConfigValue.getUserIds(itemCode);
        if (!CollectionUtils.isEmpty(userIds)) {
            primaryUsers.addAll(userIds);
        }
        return primaryUsers;
    }

    public PersonMgmConfigValue checkPersonMgmConfigValue(Map<String, Object> item){
        String itemCode = item.get("itemCode").toString();
        Object configValue = item.get("configValue");

        String configValueBeanByCode = ItemCodeEnum.findConfigValueBeanByCode(itemCode);
        //获取对应的configValuebean(属性为空)
        PersonMgmConfigValue personMgmConfigValue = (PersonMgmConfigValue) applicationContext.getBean(configValueBeanByCode);

        //从传递的configValue构建对象，并填充上面的bean
        String configValueClassByCode = ItemCodeEnum.findConfigValueClassByCode(itemCode);
        String configValueStr = null;
        try {
            configValueStr = JSON.toJSONString(configValue);
        } catch (Exception e) {
            log.error("【personManagementTaskCreate】规则项configValue格式错误");
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FORMAT_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FORMAT_ERROR_MSG);
        }
        if (StringUtils.isBlank(configValueStr)) {
            log.error("【personManagementTaskCreate】规则项configValue格式错误");
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FORMAT_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FORMAT_ERROR_MSG);
        }
        Class<?> itemConfigValueClass = null;
        try {
            itemConfigValueClass = Class.forName("cn.caijiajia.aresplus.application.service.personmgm.configvalue.".concat(configValueClassByCode));
        } catch (ClassNotFoundException e) {
            log.error("【personManagementTaskCreate】规则项配置类不存在,规则项code:{},规则项配置类:{}", itemCode, configValueClassByCode);
            throw new CjjServerException(ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_CLASS_NOT_FOUND_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_CLASS_NOT_FOUND_ERROR_MSG);
        }
        PersonMgmConfigValue personMgmConfigValueWithValue = (PersonMgmConfigValue) JSON.parseObject(configValueStr, itemConfigValueClass);

        //填充属性
        try {
            BeanUtils.copyProperties(personMgmConfigValueWithValue,personMgmConfigValue);
        } catch (Exception e) {
            log.error("【scheduleTaskCheck】属性拷贝异常");
        }
        //参数值校验
        if (!personMgmConfigValue.checkData()) {
            log.error("【personManagementTaskCreate】规则项configValue校验不通过");
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_CHECK_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_CHECK_ERROR_MSG);
        }
         return   personMgmConfigValue;
    }


    /**
     * 任务生效时间校验
     *
     * @param effectiveTime
     * @return boolean
     */
    public boolean checkEffectiveTime(Date effectiveTime) {
        if (Objects.isNull(effectiveTime)) {
            log.error("【checkEffectiveTime】生效时间为空");
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_EFFECTIVE_TIME_EMPTY_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_EFFECTIVE_TIME_EMPTY_ERROR_MSG);
        }
        if (effectiveTime.before(new Date())) {
            log.error("【checkEffectiveTime】生效时间不能小于当前时间", DateUtils.convert2Str(effectiveTime));
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_DATE_TIME_BEFORE_NOW_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_DATE_TIME_BEFORE_NOW_ERROR_MSG);
        }
        LocalDateTime localDateTime = LocalDateTime.ofInstant(effectiveTime.toInstant(), ZoneId.systemDefault());
        LocalTime effectiveLocalTime = localDateTime.toLocalTime();
        PersonManagementTaskConfigBo personManagementTaskConfigBo = configs.getPersonManagementTaskConfigBo();
        LocalTime effectiveTimeStart = LocalTime.parse(personManagementTaskConfigBo.getEffectiveTimeStart());
        LocalTime effectiveTimeEnd = LocalTime.parse(personManagementTaskConfigBo.getEffectiveTimeEnd());
        if (!effectiveLocalTime.isBefore(effectiveTimeStart) && !effectiveLocalTime.isAfter(effectiveTimeEnd)) {
            return true;
        }
        log.error("【checkEffectiveTime】规则调用生效时间异常,设置的生效时间：{},生效时间限制区间为{}-{}", DateUtils.convert2Str(effectiveTime,DateUtils.YMDHMS2), personManagementTaskConfigBo.getEffectiveTimeStart(), personManagementTaskConfigBo.getEffectiveTimeEnd());
        throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_EFFECTIVE_TIME_ERROR_CODE,ErrorResponseConstant.PERSON_MGM_TASK_EFFECTIVE_TIME_ERROR_MSG+":"+personManagementTaskConfigBo.getEffectiveTimeStart()+"-"+personManagementTaskConfigBo.getEffectiveTimeEnd());
    }

    /**
     * 构建PersonManagementTaskExecution
     *
     * @param personManagementRuleConfigDetail
     * @param personManagementTask
     * @param personManagementTaskCreateRequest
     * @return PersonManagementTaskExecution
     */
    public PersonManagementTaskExecution CreatePersonManagementTaskExecutionFromItemDetail(PersonManagementRuleConfigDetail personManagementRuleConfigDetail, PersonManagementTask personManagementTask, PersonManagementTaskCreateRequest personManagementTaskCreateRequest) {
        PersonManagementTaskExecution personManagementTaskExecution = new PersonManagementTaskExecution();
        personManagementTaskExecution.setTaskId(personManagementTask.getId());
        personManagementTaskExecution.setRuleConfigType(personManagementTask.getRuleConfigType());
        personManagementTaskExecution.setTaskExecutionName(personManagementTask.getRuleName() + "_" + personManagementRuleConfigDetail.getItemName());
        personManagementTaskExecution.setItemCode(personManagementRuleConfigDetail.getItemCode());
        personManagementTaskExecution.setItemGroup(personManagementRuleConfigDetail.getItemGroup());
        personManagementTaskExecution.setPriority(personManagementRuleConfigDetail.getPriority());
        personManagementTaskExecution.setStatus(PersonManagementExecutionStatusEnum.INIT.name());
        return personManagementTaskExecution;
    }

    /**
     * 查询用户中的离职人员
     *
     * @param users
     * @return
     */
    public List<Long> findOfflineStatusFromUsers(List<Long> users) {
        List<Long> offlineStatusFromUsers = new ArrayList<>();
        if (!CollectionUtils.isEmpty(users)) {
            offlineStatusFromUsers = plcUserMapper.findOfflineStatusFromUsers(users);
        }
        return offlineStatusFromUsers;
    }

    /**
     * 任务占用情况信息(不全部返回，仅输出一条占用信息)
     *
     * @param replaceOccupiedTasks
     * @param primaryOccupiedTasks
     * @param ruleConfigType
     * @return string
     */
    public String buildOccupiedTasksMsg(List<PersonManagementTask> replaceOccupiedTasks, List<Map<String, BigInteger>> primaryOccupiedTasks, String ruleConfigType) {
        StringBuilder sb = new StringBuilder();
        String descByType = PersonManagementRuleConfigTypeEnum.findDescByType(ruleConfigType);
        if (!CollectionUtils.isEmpty(replaceOccupiedTasks)) {
            Long TaskId = replaceOccupiedTasks.get(0).getId();
            Long replaceUserId = replaceOccupiedTasks.get(0).getReplaceUserId();
            sb.append(generateOccupiedTasksMsg(replaceUserId, TaskId, descByType));
            return sb.toString();
        }
        if (!CollectionUtils.isEmpty(primaryOccupiedTasks)) {
            Long userId = primaryOccupiedTasks.get(0).get("user_id").longValue();
            Long taskId = primaryOccupiedTasks.get(0).get("task_id").longValue();
            sb.append(generateOccupiedTasksMsg(userId, taskId, descByType));
            return sb.toString();
        }
        return sb.toString();
    }

    /**
     * 生成任务占用情况信息
     *
     * @param userId
     * @param taskId
     * @param descByType
     * @return string
     */
    public String generateOccupiedTasksMsg(Long userId, Long taskId, String descByType) {
        // 用户：xxx，目前存在于未执行完成的人员调整任务中，任务号为xxxxxx。需等待调整任务执行完成后再次发起！
        StringBuilder sb = new StringBuilder();
        String realName = plcUserMapper.queryRealNameByUserId(userId);

        if (StringUtils.isBlank(realName)) {
            return sb.toString();
        }
        sb.append("用户：");
        sb.append(realName);
        sb.append(", 目前存在于未执行完成的");
        sb.append(descByType);
        sb.append("任务中，任务号为: ");
        sb.append(taskId);
        sb.append("。需等待调整任务执行完成后再次发起！");
        return sb.toString();
    }

    /**
     * 用户ids数据权限校验
     *
     * @param userModel
     * @param userIds
     * @return boolean
     */
    boolean checkUserRoleDataAuth(UserModel userModel, List<Long> userIds) {
        List<Long> limitUserIdByDataAuth = userRoleDataAuthService.getLimitUserIdByDataAuth(userModel);
        if (CollectionUtils.isEmpty(limitUserIdByDataAuth) || CollectionUtils.isEmpty(userIds)) {
            return true;
        }
        if (limitUserIdByDataAuth.containsAll(userIds)) {
            return true;
        }
        return false;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
