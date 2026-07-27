package cn.caijiajia.aresplus.application.service.personmgm;

import cn.caijiajia.aresplus.application.repository.DepartmentRepository;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.repository.rule.RuleCodeRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.personmgm.configvalue.PersonMgmConfigValue;
import cn.caijiajia.aresplus.application.service.personmgm.configvalue.PersonScheduleAdjustConfigValue;
import cn.caijiajia.aresplus.application.service.personmgm.configvalue.ReplaceScheduleAdjustConfigValue;
import cn.caijiajia.aresplus.application.service.personmgm.revertJson.RevertJsonConfigValue;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.personmgm.*;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.oaplus.common.v2.request.ProcessInstanceReq;
import cn.caijiajia.oaplus.common.v2.response.ProcessInstanceResp;
import cn.caijiajia.oaplus.v2.feignclient.FlowplusFeignDelegator;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.aresplus.dto.common.ErrorResponseConstant.*;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/8
 */
@Slf4j
@Service
public class PersonMgmBpmService implements ApplicationContextAware {
    @Autowired
    FlowplusFeignDelegator flowplusFeignDelegator;

    @Resource
    private PersonManagementTaskMapper personManagementTaskMapper;

    @Resource
    private PersonManagementTaskExecutionMapper personManagementTaskExecutionMapper;

    @Resource
    private PersonManagementTaskUserMapper personManagementTaskUserMapper;

    @Resource
    private PlcUserMapper plcUserMapper;

    @Resource
    private ConstantConfigRepository constantConfigRepository;

    @Resource
    private DepartmentRepository departmentRepository;

    @Resource
    private UserRepository userRepository;

    @Resource
    private RuleCodeRepository ruleCodeRepository;

    @Autowired
    private PersonMgmTaskInfoService personMgmTaskInfoService;

    private ApplicationContext applicationContext;

    @Autowired
    private PersonScheduleAdjustConfigValue personScheduleAdjustConfigValue;

    @Autowired
    private ReplaceScheduleAdjustConfigValue replaceScheduleAdjustConfigValue;

    @Autowired
    private ScheduleChangeService scheduleChangeService;

    @Autowired
    private PersonChangeService personChangeService;


    public static String BPM_REFUSED = "审批拒绝";
    public static String BPM_AFTER_EFFECTIVE_TIME = "审批通过时间晚于生效时间";
    private final String PERSON_MGM_SUM = "personMgrSum";
    private final String SCHEDULE_MGM_SUM = "schedMgrSum";

    /**
     * 发起bpm工单
     *
     * @param task
     * @param personManagementTaskUsers
     * @param personManagementTaskExecutions
     * @return bpmOrderNo
     */
    public String createBpmOrder(PersonManagementTask task, List<PersonManagementTaskUser> personManagementTaskUsers, List<PersonManagementTaskExecution> personManagementTaskExecutions) {
        ProcessInstanceReq processInstanceReq = buildBpm(task, personManagementTaskUsers, personManagementTaskExecutions);
        ProcessInstanceResp processInstanceResp = flowplusFeignDelegator.startProcess(processInstanceReq);
        return processInstanceResp.getOrderNo();
    }

    /**
     * 构建bpm参数
     *
     * @param task
     * @param personManagementTaskUsers
     * @param personManagementTaskExecutions
     * @return ProcessInstanceReq
     */
    public ProcessInstanceReq buildBpm(PersonManagementTask task, List<PersonManagementTaskUser> personManagementTaskUsers, List<PersonManagementTaskExecution> personManagementTaskExecutions) {
        Map<String, Object> variables = new HashMap<>(4);
        Map<String, Object> dataMap = new HashMap<>(5);
        Map<String, Object> changeInfo = new HashMap<>(4);
        List<Map<String, Object>> replaceInfo = new ArrayList<>();

        if (CollectionUtils.isEmpty(personManagementTaskExecutions)) {
            log.error("执行项为空");
            throw new CjjClientException(PERSON_MGM_TASK_CREATE_ITEM_EMPTY_ERROR_CODE, PERSON_MGM_TASK_CREATE_ITEM_EMPTY_ERROR_MSG);
        }
        if (CollectionUtils.isEmpty(personManagementTaskUsers)) {
            log.error("变更人为空");
            throw new CjjClientException(PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EMPTY_ERROR_CODE, PERSON_MGM_TASK_CREATE_PRIMARYUSERS_EMPTY_ERROR_MSG);
        }

        // 分类摘要信息
        List<ConstantConfig> personMgrSum = new ArrayList<>();
        personMgrSum.addAll(constantConfigRepository.queryConstantByParam(null, null, PERSON_MGM_SUM, 1));
        personMgrSum.addAll(constantConfigRepository.queryConstantByParam(null, null, SCHEDULE_MGM_SUM, 1));
        List<ConstantConfig> subersonMgrSum = constantConfigRepository.queryConstantInParentParam(personMgrSum);
        Map<String, String> personMap = personMgrSum.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));
        Map<String, String> subPersonMap = subersonMgrSum.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));
        String secondCategory = personMap.get(task.getBpmSecondCategory());
        String thirdCategory = subPersonMap.get(task.getBpmThirdCategory());
        dataMap.put("bpmSecondCategory", secondCategory);
        dataMap.put("bpmThirdCategory", thirdCategory);
        dataMap.put("applyReason", task.getApplyReason());
        // 变更人员信息
        String ruleConfigType = task.getRuleConfigType();
        if (PersonManagementRuleConfigTypeEnum.PERSON.name().equals(ruleConfigType)) {
            List<Long> changeIds = personManagementTaskUsers.stream().map(i -> i.getUserId()).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(changeIds)) {
                Condition<PlcUser> userNameCondition = new Condition<>(PlcUser.class);
                userNameCondition.and().andIn(PlcUser::getId, changeIds);
                List<PlcUser> userList = plcUserMapper.findAllByCondition(userNameCondition);
                List<String> realNames = userList.stream().map(PlcUser::getRealName).collect(Collectors.toList());
                dataMap.put("userCount", changeIds.size());
                String nameString = String.join(",", realNames);
                dataMap.put("userRealNames", nameString);
            }
        }

        //申请人信息
        String createdBy = task.getCreatedBy();
        List<PlcUser> createdByUser = userRepository.findByUserName(createdBy);
        if (CollectionUtils.isEmpty(createdByUser)) {
            throw new CjjClientException(PERSON_MGM_BPM_CREATE_USER_ERROR_CODE, PERSON_MGM_BPM_CREATE_USER_ERROR_MSG);
        }
        String applyUserName = createdByUser.get(0).getRealName();
        Long deptId = createdByUser.get(0).getDeptId();
        String departments = departmentRepository.queryAllRootDepartments(deptId);
        dataMap.put("applyUserRealName", applyUserName);
        dataMap.put("applyUserOrg", departments);

        //规则名称
        dataMap.put("ruleName", task.getRuleName());

        //人员信息变更的数据构建
        if (PersonManagementRuleConfigTypeEnum.PERSON.name().equals(ruleConfigType)) {
            //生效时间
            if(Objects.nonNull(task.getEffectiveTime())){
                dataMap.put("effectiveTime",DateUtils.convert2Str(task.getEffectiveTime(),DateUtils.YMDHMS2));
            }
            //其他附件信息
            String attach = task.getAttach();
            if(StringUtils.isNotBlank(attach)){
                dataMap.put("attachUrl", personMgmTaskInfoService.generateDownloadUrl(attach));
            }
            //变更信息
            buildPersonChangeInfo(task, personManagementTaskUsers, personManagementTaskExecutions, changeInfo, replaceInfo);
        }
        // 班表调整数据构建
        if (PersonManagementRuleConfigTypeEnum.SCHEDULE.name().equals(ruleConfigType)) {
            buildScheduleChangeInfo(task, personManagementTaskUsers, personManagementTaskExecutions, changeInfo);
        }

        // bpm产数构造
        variables.put("dataMap", dataMap);
        variables.put("changeInfo", changeInfo);
        variables.put("replaceInfo", replaceInfo);

        String bpmCode = task.getBpmCode();
        PersonManagementBpmCodeEnum personManagementBpmCodeEnum = PersonManagementBpmCodeEnum.findByCode(bpmCode);
        if (Objects.isNull(personManagementBpmCodeEnum)) {
            throw new CjjClientException(PERSON_MGM_BPM_CODE_ERROR_CODE, PERSON_MGM_BPM_CODE_ERROR_MSG);
        }
        String processKey = personManagementBpmCodeEnum.getProcessKey();
        String bpmName = personManagementBpmCodeEnum.getName();

        String todayStr = DateUtils.convert2Str(new Date(), DateUtils.YMD2);
        String issue = new StringBuilder().append(applyUserName)
                .append(todayStr)
                .append("发起的【")
                .append(bpmName)
                .append("】流程").toString();

        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
                // 流程唯一标识，必填
                .processKey(processKey)
                // 任务标题组合格式：发起人姓名+日期+发起的【工单名称】，例如：刘威2019-12-31发起的【数据下载审批】流程
                .issue(issue)
                // 任务描述
                .description(bpmName)
                //任务简要说明（用于移动端显示）
                .summary(bpmName)
                // 流程变量，这些数据会在回调的时候全部返回
                .variables(variables)
                .build();
        return processInstanceReq;
    }


    /**
     * 构建人员变更信息 tableColumns,tableDetails,otherInfo
     */
    public void buildPersonChangeInfo(PersonManagementTask task, List<PersonManagementTaskUser> personManagementTaskUsers, List<PersonManagementTaskExecution> personManagementTaskExecutions, Map<String, Object> changeInfo, List<Map<String, Object>> replaceInfo) {
        List<Map<String, Object>> tableColumns = new ArrayList<>();
        List<Map<String, Object>> tableDetails = new ArrayList<>();
        List<Map<String, Object>> otherInfo = new ArrayList<>();

        //主办人信息,注意 规则码资源调整放在主办信息里
        buildPersonTableInfo(task, personManagementTaskUsers, personManagementTaskExecutions, tableColumns, tableDetails);
        // 其他变更信息，注意 班表调整 放在最后
        buildPersonOtherInfo(task, personManagementTaskUsers, personManagementTaskExecutions, otherInfo);
        //递补信息 注意班表调整方在最后处理
        buildPersonReplaceInfo(task, personManagementTaskUsers, personManagementTaskExecutions, replaceInfo);

        changeInfo.put("tableColumns", tableColumns);
        changeInfo.put("tableDetails", tableDetails);
        changeInfo.put("otherInfo", otherInfo);

        // 预计算，便于计算排班率
        try {
            List<Long> userIds = personManagementTaskUsers.stream().map(item -> item.getUserId()).distinct().collect(Collectors.toList());
            personChangeService.personModuleInfoChange(task,personManagementTaskExecutions,userIds);
        }catch (Exception e){
            log.error("personChangeService人员信息变更预计算异常{}",e.getMessage());
        }
    }

    /**
     * 构建人员信息变更 表格中的基本信息部分
     */
    public void buildPersonTableInfo(PersonManagementTask task, List<PersonManagementTaskUser> personManagementTaskUsers, List<PersonManagementTaskExecution> personManagementTaskExecutions, List<Map<String, Object>> tableColumns, List<Map<String, Object>> tableDetails) {
        List<PersonManagementTaskExecution> personTaskExecutions = personManagementTaskExecutions.stream().filter(item -> PersonManagementItemGroupEnum.PERSON.getCode().equals(item.getItemGroup()) || ItemCodeEnum.PERSON_INFO_RULE_ADJUST.getCode().equals(item.getItemCode())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(personTaskExecutions)) {
            log.error("人员信息调整基本信息执行项为空");
            return;
        }
        if (CollectionUtils.isEmpty(personManagementTaskUsers)) {
            log.error("人员信息调整变更人为空");
            return;
        }
        // 表头信息
        Map<String, Object> tableColumnChangeTypeItem = new HashMap<>(2);
        tableColumnChangeTypeItem.put("key", "changeType");
        tableColumnChangeTypeItem.put("title", "变更状态");
        Map<String, Object> tableColumnUserItem = new HashMap<>(2);
        tableColumnUserItem.put("key", "user");
        tableColumnUserItem.put("title", "人员");
        tableColumns.add(tableColumnChangeTypeItem);
        tableColumns.add(tableColumnUserItem);

        for (PersonManagementTaskExecution personTaskExecution : personTaskExecutions) {
            String itemCode = personTaskExecution.getItemCode();
            Map<String, Object> tableColumnItem = new HashMap<>(2);
            tableColumnItem.put("key", itemCode);
            tableColumnItem.put("title", ItemCodeEnum.findNameByCode(itemCode));
            tableColumns.add(tableColumnItem);
        }

        //变更前内容
        for (PersonManagementTaskUser personManagementTaskUser : personManagementTaskUsers) {
            Long userId = personManagementTaskUser.getUserId();
            PlcUser user = userRepository.findById(userId);
            Map<String, Object> tableDetailsItem = new HashMap<>(12);
            tableDetailsItem.put("changeType", "变更前");
            tableDetailsItem.put("user", user.getRealName());
            for (PersonManagementTaskExecution personTaskExecution : personTaskExecutions) {
                String itemCode = personTaskExecution.getItemCode();
                String configValueBeanByCode = ItemCodeEnum.findConfigValueBeanByCode(itemCode);
                PersonMgmConfigValue personMgmConfigValue = (PersonMgmConfigValue) applicationContext.getBean(configValueBeanByCode);
                Object preDataView = personMgmConfigValue.getPreDataView(userId);
                tableDetailsItem.put(itemCode, Objects.isNull(preDataView) ? "/" : preDataView);
            }
            tableDetails.add(tableDetailsItem);
        }

        //变更后内容
        Map<String, Object> changeAfterItem = new HashMap<>(12);
        changeAfterItem.put("changeType", "变更后");
        changeAfterItem.put("user", "/");
        for (PersonManagementTaskExecution personTaskExecution : personTaskExecutions) {
            String itemCode = personTaskExecution.getItemCode();
            JSONObject executeValue = JSONObject.parseObject(personTaskExecution.getExecuteValue());
            String configValueBeanByCode = ItemCodeEnum.findConfigValueBeanByCode(itemCode);
            PersonMgmConfigValue personMgmConfigValue = (PersonMgmConfigValue) applicationContext.getBean(configValueBeanByCode);
            Object configDataView = personMgmConfigValue.getConfigDataView(executeValue);
            changeAfterItem.put(itemCode,  Objects.isNull(configDataView) ? "/" : configDataView);
        }
        tableDetails.add(changeAfterItem);
    }

    /**
     * 构建人员信息变更 其他信息部分 注意班表调整方在最后处理
     */
    public void buildPersonOtherInfo(PersonManagementTask task, List<PersonManagementTaskUser> personManagementTaskUsers, List<PersonManagementTaskExecution> personManagementTaskExecutions, List<Map<String, Object>> otherInfo) {
        List<PersonManagementTaskExecution> otherTaskExecutions = personManagementTaskExecutions.stream().filter(item -> PersonManagementItemGroupEnum.OTHER.getCode().equals(item.getItemGroup()) && !ItemCodeEnum.PERSON_INFO_RULE_ADJUST.getCode().equals(item.getItemCode())).collect(Collectors.toList());
        PersonManagementTaskExecution personScheduleTaskExecution = null;
        if (CollectionUtils.isEmpty(otherTaskExecutions)) {
            log.error("人员信息调整其他信息执行项为空");
            return;
        }
        for (PersonManagementTaskExecution otherTaskExecution : otherTaskExecutions) {
            String itemCode = otherTaskExecution.getItemCode();
            JSONObject executeValue = JSONObject.parseObject(otherTaskExecution.getExecuteValue());
            if (ItemCodeEnum.PERSON_INFO_SCHEDULE_ADJUST.getCode().equals(itemCode)) {
                personScheduleTaskExecution = otherTaskExecution;
            } else {
                Map<String, Object> otherInfoItem = new HashMap<>(2);
                String configValueBeanByCode = ItemCodeEnum.findConfigValueBeanByCode(itemCode);
                PersonMgmConfigValue personMgmConfigValue = (PersonMgmConfigValue) applicationContext.getBean(configValueBeanByCode);
                Object configDataView = personMgmConfigValue.getConfigDataView(executeValue);
                otherInfoItem.put("key", itemCode);
                otherInfoItem.put("value", Objects.isNull(configDataView) ? "/" : configDataView);
                otherInfo.add(otherInfoItem);
            }
        }
        // 排班单独处理
        if (Objects.nonNull(personScheduleTaskExecution)) {
            Map<String, Object> otherInfoItem = new HashMap<>(2);
            otherInfoItem.put("key", ItemCodeEnum.PERSON_INFO_SCHEDULE_ADJUST.getCode());
            JSONObject executeValue = JSONObject.parseObject(personScheduleTaskExecution.getExecuteValue());
            otherInfoItem.put("value", personScheduleAdjustConfigValue.getConfigDataView(executeValue));
            otherInfo.add(otherInfoItem);
            //排班预先计算，便于排班率计算
            try {
                List<Long> userIds = personManagementTaskUsers.stream().map(item -> item.getUserId()).distinct().collect(Collectors.toList());
                String operationType = executeValue.getString("operationType");
                Long executionId = personScheduleTaskExecution.getId();
                if(PersonScheduleOperationTypeEnum.DIMISSION.name().equals(operationType)){
                    scheduleChangeService.updateUserScheduleDimission(executionId,userIds);
                } else {
                    scheduleChangeService.personScheduleAdjust(executionId,executeValue,userIds);
                }
            }catch (Exception e){
                log.error("主办人班表预计算异常 {}",e.getMessage());
            }


        }

    }

    /**
     * 构建人员信息变更 递补人部分 注意班表调整方在最后处理
     */
    public void buildPersonReplaceInfo(PersonManagementTask task, List<PersonManagementTaskUser> personManagementTaskUsers, List<PersonManagementTaskExecution> personManagementTaskExecutions, List<Map<String, Object>> replaceInfo) {
        Long replaceUserId = task.getReplaceUserId();
        if (Objects.isNull(replaceUserId)) {
            return;
        }
        PlcUser replaceUser = userRepository.findById(replaceUserId);
        Map<String, Object> replaceUserMap = new HashMap<>(2);
        replaceUserMap.put("key", "userName");
        replaceUserMap.put("value", replaceUser.getRealName());
        replaceInfo.add(replaceUserMap);
        List<PersonManagementTaskExecution> replaceTaskExecutions = personManagementTaskExecutions.stream().filter(item -> PersonManagementItemGroupEnum.REPLACE.getCode().equals(item.getItemGroup())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(replaceTaskExecutions)) {
            return;
        }
        PersonManagementTaskExecution replaceScheduleTaskExecution = null;
        for (PersonManagementTaskExecution replaceTaskExecution : replaceTaskExecutions) {
            String itemCode = replaceTaskExecution.getItemCode();
            if (ItemCodeEnum.REPLACE_SCHEDULE_ADJUST.getCode().equals(itemCode)) {
                replaceScheduleTaskExecution = replaceTaskExecution;
            } else {
                Map<String, Object> replaceInfoItem = new HashMap<>(2);
                replaceInfoItem.put("key", itemCode);
                replaceInfoItem.put("value", "是");
                replaceInfo.add(replaceInfoItem);
            }
        }
        // 排班单独处理
        if (Objects.nonNull(replaceScheduleTaskExecution)) {
            Map<String, Object> replaceInfoItem = new HashMap<>(2);
            replaceInfoItem.put("key", ItemCodeEnum.REPLACE_SCHEDULE_ADJUST.getCode());
            JSONObject executeValue = JSONObject.parseObject(replaceScheduleTaskExecution.getExecuteValue());
            replaceInfoItem.put("value", replaceScheduleAdjustConfigValue.getConfigDataView(executeValue));
            replaceInfo.add(replaceInfoItem);
            //排班预先计算，便于排班率计算
            try {
                Long executionId = replaceScheduleTaskExecution.getId();
                scheduleChangeService.personScheduleAdjust(executionId,executeValue, Lists.newArrayList(replaceUserId));
            }catch (Exception e){
                log.error("替补人班表预计算异常 {}",e.getMessage());
            }

        }

    }

    public void scheduleMutiExePre(ItemCodeEnum code,Long executionId,List<PersonSchedulingExcelModel> scheduleExcelModel){
        switch (code){
            case SCHEDULE_SINGLE_SHIFT_BATCH:
                scheduleChangeService.scheduleSingleShiftBatch(executionId,scheduleExcelModel);
                break;
            case SCHEDULE_MULTIPLE_SHIFT_BATCH:
                scheduleChangeService.scheduleMultipleShiftBatch(executionId,scheduleExcelModel);
                break;
            case SCHEDULE_OVERTIME_APPLICATION_BATCH:
                scheduleChangeService.scheduleOvertimeApplicationBatch(executionId,scheduleExcelModel);
                break;
            case SCHEDULE_LEAVE_APPLICATION_BATCH:
                scheduleChangeService.scheduleLeaveApplicationBatch(executionId,scheduleExcelModel);
                break;
            case SCHEDULE_OVERTIME_CANCEL_BATCH:
                scheduleChangeService.scheduleOvertimeCancelBatch(executionId,scheduleExcelModel);
                break;
            case SCHEDULE_LEAVE_CANCEL_BATCH:
                scheduleChangeService.scheduleLeaveCancelBatch(executionId,scheduleExcelModel);
                break;
            default:
                break;
        }
    }

    public void scheduleSingleExePre(ItemCodeEnum code,PersonManagementTaskExecution personManagementTaskExecution){
        switch (code){
            case SCHEDULE_SINGLE_SHIFT:
                scheduleChangeService.scheduleSingleShift(personManagementTaskExecution);
                break;
            case SCHEDULE_MULTIPLE_SHIFT:
                scheduleChangeService.scheduleMultipleShift(personManagementTaskExecution);
                break;
            case SCHEDULE_OVERTIME_APPLICATION:
                scheduleChangeService.scheduleOvertimeApplication(personManagementTaskExecution);
                break;
            case SCHEDULE_OVERTIME_CANCEL:
                scheduleChangeService.scheduleOvertimeCancel(personManagementTaskExecution);
                break;
            case SCHEDULE_LEAVE_APPLICATION:
                scheduleChangeService.scheduleLeaveApplication(personManagementTaskExecution);
                break;
            case SCHEDULE_LEAVE_CANCEL:
                scheduleChangeService.scheduleLeaveCancel(personManagementTaskExecution);
                break;
            default:
                break;

        }
    }


    /**
     * 构建班表变更信息
     */
    public void buildScheduleChangeInfo(PersonManagementTask task, List<PersonManagementTaskUser> personManagementTaskUsers, List<PersonManagementTaskExecution> personManagementTaskExecutions, Map<String, Object> changeInfo) {
        List<Map<String, Object>> tableDetails = new ArrayList<>();
        List<PersonManagementTaskExecution> scheduleTaskExecutions = personManagementTaskExecutions.stream().filter(item -> PersonManagementItemGroupEnum.SCHEDULE.getCode().equals(item.getItemGroup())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(scheduleTaskExecutions)) {
            return;
        }
        PersonManagementTaskExecution scheduleTaskExecution = scheduleTaskExecutions.get(0);
        JSONObject executeValue = JSONObject.parseObject(scheduleTaskExecution.getExecuteValue());
        String itemCode = scheduleTaskExecution.getItemCode();
        if (ScheduleMutiExecType.checkIfIllegalCode(itemCode)) {
            String fileName = executeValue.get("fileName").toString();
            List<PersonSchedulingExcelModel> scheduleExcelModules;
            if (StringUtil.isNotEmpty(fileName)) {
                try {
                    scheduleExcelModules = personMgmTaskInfoService.getScheduleExcelModule(fileName, itemCode);
                } catch (IOException e) {
                    throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_EXCEL_OTHER_ERROR_CODE,
                            ErrorResponseConstant.PERSON_MGM_TASK_EXCEL_OTHER_ERROR_MSG);
                }
                //排班预先计算，便于排班率计算
                try {
                    scheduleMutiExePre(ItemCodeEnum.findByCode(itemCode),scheduleTaskExecution.getId(),scheduleExcelModules) ;
                }catch (Exception e){
                    log.error("批量排班预计算异常 {}",e.getMessage());
                }
                buildScheduleTableDetails(tableDetails, scheduleExcelModules,false);
            }
        } else if (ScheduleExecType.checkIfIllegalCode(itemCode)) {
            String beanName = ScheduleSingleExecType.getBeanName(itemCode);
            RevertJsonConfigValue revertJsonConfigValue = (RevertJsonConfigValue) applicationContext.getBean(beanName);
            PersonSchedulingExcelModel personSchedulingExcelModel = revertJsonConfigValue.revertJson(JSON.toJSONString(executeValue));
            buildScheduleTableDetails(tableDetails, Collections.singletonList(personSchedulingExcelModel),true);
            //排班预先计算，便于排班率计算
            try {
                scheduleSingleExePre(ItemCodeEnum.findByCode(itemCode),scheduleTaskExecution);
            }catch (Exception e){
                log.error("单笔排班预计算异常 {}",e.getMessage());
            }
        }
        changeInfo.put("tableDetails", tableDetails);
    }

    public void buildScheduleTableDetails(List<Map<String, Object>> tableDetails, List<PersonSchedulingExcelModel> scheduleExcelModules,boolean hasRealName) {
        if (CollectionUtils.isEmpty(scheduleExcelModules)) {
            return;
        }
        if(!hasRealName){
            personMgmTaskInfoService.scheduleExcelModulesRealNameSet(scheduleExcelModules);
        }
        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModules) {
            Map<String, Object> tableItem = new HashMap<>(6);
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String secondPartScheduling = personSchedulingExcelModel.getSecondPartScheduling();
            String secondPerson = personSchedulingExcelModel.getSecondPerson();
            String secondScheduleStatus = personSchedulingExcelModel.getSecondScheduleStatus();
            String secondPartSchedulingView="Y".equals(secondPartScheduling)? "是":("N".equals(secondPartScheduling)?"否":"/");
            tableItem.put("firstPerson", Objects.isNull(firstPerson)?"/":firstPerson);
            tableItem.put("firstSchedulingDate",concatDate(personSchedulingExcelModel.getFirstSchedulingDate(),personSchedulingExcelModel.getFirstHalfDay()));
            tableItem.put("secondPerson", Objects.isNull(secondPerson)?"/":secondPerson);
            tableItem.put("secondSchedulingDate", concatDate(personSchedulingExcelModel.getSecondSchedulingDate() ,personSchedulingExcelModel.getSecondHalfDay()));
            tableItem.put("secondScheduleStatus", Objects.isNull(secondScheduleStatus)?"/":secondScheduleStatus);
            tableItem.put("secondPartScheduling", secondPartSchedulingView);
            tableDetails.add(tableItem);
        }
    }

    public  String concatDate(String schedulingDate, String halfDay){
        if(Objects.isNull(schedulingDate)){
            return "/";
        }
        if(Objects.isNull(halfDay)){
            return schedulingDate;
        }else {
           return schedulingDate+" "+halfDay;
        }
    }

    public ProcessInstanceReq buildBpmFromTaskId(Long taskId) {
        PersonManagementTask personManagementTask = personManagementTaskMapper.selectByPrimaryKey(taskId);
        PersonManagementTaskUserExample personManagementTaskUserExample = new PersonManagementTaskUserExample();
        personManagementTaskUserExample.createCriteria()
                .andTaskIdEqualTo(taskId);
        List<PersonManagementTaskUser> personManagementTaskUsers = personManagementTaskUserMapper.selectByExample(personManagementTaskUserExample);
        PersonManagementTaskExecutionExample personManagementTaskExecutionExample = new PersonManagementTaskExecutionExample();
        personManagementTaskExecutionExample.createCriteria()
                .andTaskIdEqualTo(taskId);
        List<PersonManagementTaskExecution> personManagementTaskExecutions = personManagementTaskExecutionMapper.selectByExampleWithBLOBs(personManagementTaskExecutionExample);
        return buildBpm(personManagementTask, personManagementTaskUsers, personManagementTaskExecutions);
    }

    /**
     * bpm回调结果处理
     */
    public void bpmResultDeal(String orderNo, String bpmResult, Date bpmApprovalTime) {
        PersonManagementBpmResultEnum personManagementBpmResultEnum = PersonManagementBpmResultEnum.findByBpmResult(bpmResult);
        if (Objects.isNull(personManagementBpmResultEnum)) {
            log.error("无法映射的bpm回调结果代码 bpmResult：{}", bpmResult);
            return;
        }

        PersonManagementTaskExample personManagementTaskExample = new PersonManagementTaskExample();
        personManagementTaskExample.createCriteria()
                .andBpmOrderNoEqualTo(orderNo);
        List<PersonManagementTask> personManagementTasks = personManagementTaskMapper.selectByExample(personManagementTaskExample);
        if (CollectionUtils.isEmpty(personManagementTasks) || personManagementTasks.size() != 1) {
            log.error("任务不存在，或存在多个关联任务，bpm_order_no:{}", orderNo);
            return;
        }
        PersonManagementTask personManagementTask = personManagementTasks.get(0);
        PersonManagementTask personManagementTaskUpdate = new PersonManagementTask();
        personManagementTaskUpdate.setBpmResult(personManagementBpmResultEnum.getCode());
        personManagementTaskUpdate.setBpmApprovalTime(bpmApprovalTime);
        if (personManagementBpmResultEnum.equals(PersonManagementBpmResultEnum.REFUSED)) {
            personManagementTaskUpdate.setStatus(PersonManagementTaskStatusEnum.FAIL.name());
            personManagementTaskUpdate.setErrorMessage(BPM_REFUSED);
            personManagementTaskUpdate.setId(personManagementTask.getId());
            personManagementTaskMapper.updateByPrimaryKeySelective(personManagementTaskUpdate);
            return;
        }

        //人员信息调整需判断是否大于生效时间
        String ruleConfigType = personManagementTask.getRuleConfigType();
        Date effectiveTime = personManagementTask.getEffectiveTime();
        if (PersonManagementRuleConfigTypeEnum.PERSON.name().equals(ruleConfigType)) {
            if (Objects.nonNull(effectiveTime) && Objects.nonNull(bpmApprovalTime) && bpmApprovalTime.after(effectiveTime)) {
                personManagementTaskUpdate.setStatus(PersonManagementTaskStatusEnum.FAIL.name());
                personManagementTaskUpdate.setErrorMessage(BPM_AFTER_EFFECTIVE_TIME);
            }
        }
        personManagementTaskUpdate.setId(personManagementTask.getId());
        personManagementTaskMapper.updateByPrimaryKeySelective(personManagementTaskUpdate);

    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

}
