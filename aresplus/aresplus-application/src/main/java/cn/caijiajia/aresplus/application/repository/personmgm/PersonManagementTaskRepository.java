package cn.caijiajia.aresplus.application.repository.personmgm;


import cn.caijiajia.aresplus.application.repository.DepartmentRepository;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.repository.rule.RuleCodeRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.personmgm.PersonManagementBpmResultEnum;
import cn.caijiajia.aresplus.dto.enums.personmgm.PersonManagementExecutionStatusEnum;
import cn.caijiajia.aresplus.dto.enums.personmgm.PersonManagementRuleConfigTypeEnum;
import cn.caijiajia.aresplus.dto.enums.personmgm.PersonManagementTaskStatusEnum;
import cn.caijiajia.aresplus.dto.resp.personmgm.RuleTaskResponse;
import cn.caijiajia.aresplus.dto.resp.personmgm.TaskDetailResponse;
import cn.caijiajia.aresplus.dto.resp.personmgm.TaskInfoWithDetailsResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * PersonManagementTaskRepository
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/5/18
 */
@Slf4j
@Repository
public class PersonManagementTaskRepository {
    @Resource
    private PersonManagementRuleConfigMapper personManagementRuleConfigMapper;

    @Resource
    private PersonManagementTaskMapper personManagementTaskMapper;

    @Resource
    private PersonManagementTaskExecutionMapper personManagementTaskExecutionMapper;

    @Resource
    private PersonManagementTaskUserMapper personManagementTaskUserMapper;

    @Resource
    private PlcUserMapper plcUserMapper;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private ConstantConfigRepository constantConfigRepository;

    @Resource
    private PersonMgmRuleConfigRepository personMgmRuleConfigRepository;

    @Resource
    private DepartmentRepository departmentRepository;

    @Resource
    private UserRepository userRepository;
    @Resource
    private RuleCodeRepository ruleCodeRepository;

    protected static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    private final String ORG_CODE = "PERSON_INFO_ORG";

    private final String RULE_ADJUST = "PERSON_INFO_RULE_ADJUST";

    private final String TYPE_CODE = "PERSON_INFO_TYPE";

    private final String MODEL_CODE = "PERSON_INFO_MODEL";

    private final String PERSON_MGM_SUM = "personMgrSum";

    private final String SCHEDULE_MGM_SUM = "schedMgrSum";


    @Resource
    private PersonManagementTaskExecutionPreviousMapper personManagementTaskExecutionPreviousMapper;

    public PageInfo<RuleTaskResponse> queryTaskByParam(PersonManagementTask personManagementTask,
                                                       Integer page, Integer size,
                                                       Date startingTime, Date endingTime,
                                                       Date startEffectiveTime, Date endEffectiveTime){
        PersonManagementTaskExample example = new PersonManagementTaskExample();
        PersonManagementTaskExample.Criteria criteria = example.createCriteria();
        example.setOrderByClause("created_at DESC");

        if(personManagementTask.getBpmOrderNo() != null){
            criteria.andBpmOrderNoEqualTo(personManagementTask.getBpmOrderNo());
        }
        if(personManagementTask.getBpmResult() != null){
            criteria.andBpmResultEqualTo(personManagementTask.getBpmResult());
        }
        if(personManagementTask.getId() != null){
            criteria.andIdEqualTo(personManagementTask.getId());
        }
        if(personManagementTask.getCreatedBy() != null){
            List<PlcUser> users = userRepository.findByRealName(personManagementTask.getCreatedBy());
            if (!CollectionUtils.isEmpty(users)) {
                List<String> userNames = users.stream().map(PlcUser::getUserName).collect(Collectors.toList());
                criteria.andCreatedByIn(userNames);
            }else {
                return PageInfo.of(Lists.newArrayList());
            }
        }
        if(personManagementTask.getRuleName() != null){
            String ruleName = personManagementTask.getRuleName();
            ruleName = "%" + ruleName + "%";
            criteria.andRuleNameLike(ruleName);
        }
        if(personManagementTask.getRuleConfigType() != null){
            criteria.andRuleConfigTypeEqualTo(personManagementTask.getRuleConfigType());
        }
        if(personManagementTask.getBpmSecondCategory() != null){
            criteria.andBpmSecondCategoryEqualTo(personManagementTask.getBpmSecondCategory());
        }
        if(personManagementTask.getBpmThirdCategory() != null){
            criteria.andBpmThirdCategoryEqualTo(personManagementTask.getBpmThirdCategory());
        }
        if(personManagementTask.getStatus() != null){
            criteria.andStatusEqualTo(personManagementTask.getStatus());
        }
        if(startingTime != null){
            String format = DateUtil.format(startingTime, "yyyy-MM-dd HH:mm:ss");
            log.info("startingTime:{}", format);
            criteria.andCreatedAtGreaterThanOrEqualTo(startingTime);
        }
        if(endingTime != null){
            String format1 = DateUtil.format(endingTime, "yyyy-MM-dd HH:mm:ss");
            log.info("endingTime1:{}", format1);
            Date endingTimePlus = DateUtils.subtractDays(endingTime, -1);
            String format2 = DateUtil.format(endingTimePlus, "yyyy-MM-dd HH:mm:ss");
            log.info("endingTime2:{}", format2);
            criteria.andCreatedAtLessThan(endingTimePlus);
        }
        if(startEffectiveTime != null){
            criteria.andEffectiveTimeGreaterThanOrEqualTo(startEffectiveTime);
        }
        if(endEffectiveTime != null){
            Date endEffectiveTimePlus = DateUtils.subtractDays(endEffectiveTime, -1);
            criteria.andEffectiveTimeLessThan(endEffectiveTimePlus);
        }

        Page<PersonManagementTask> startPage = PageHelper.startPage(page, size);
        List<PersonManagementTask> personManagementTasks = personManagementTaskMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(personManagementTasks)) {
            return PageInfo.of(Lists.newArrayList());
        }
        List<String> userNames = personManagementTasks.stream().map(PersonManagementTask::getCreatedBy).distinct().collect(Collectors.toList());
        List<PlcUser> byUserNames = userRepository.findByUserNames(userNames);
        Map<String, String> userMap = byUserNames.stream().collect(Collectors.toMap(PlcUser::getUserName, PlcUser::getRealName));
        PageInfo<PersonManagementTask> taskPageInfo = new PageInfo<>(personManagementTasks);

        /**
         * 需要把英文code 映射为中文
         */
        List<ConstantConfig> personMgrSum = new ArrayList<>();
        personMgrSum.addAll(constantConfigRepository.queryConstantByParam(null, null, PERSON_MGM_SUM, 1));
        personMgrSum.addAll(constantConfigRepository.queryConstantByParam(null, null, SCHEDULE_MGM_SUM, 1));
        List<ConstantConfig> subersonMgrSum = constantConfigRepository.queryConstantInParentParam(personMgrSum);

        Map<String, String> personMap = personMgrSum.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));
        Map<String, String> subPersonMap = subersonMgrSum.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));

        taskPageInfo.getList().forEach(item->{
            String secondCategory = personMap.get(item.getBpmSecondCategory());
            String thirdCategory = subPersonMap.get(item.getBpmThirdCategory());

            item.setBpmSecondCategory(null != secondCategory ? secondCategory : item.getBpmSecondCategory());
            item.setBpmThirdCategory(null != thirdCategory ? thirdCategory : item.getBpmThirdCategory());
            item.setCreatedBy(userMap.get(item.getCreatedBy()));
        });

        Type type = new TypeToken<PageInfo<RuleTaskResponse>>() {
        }.getType();
        PageInfo<RuleTaskResponse> responsePageInfo = (PageInfo<RuleTaskResponse>) modelMapper.map(taskPageInfo, type);

        return responsePageInfo;
    }


    @Transactional
    public void stopTask(List<Long> taskIds) {
        Condition<PersonManagementTask> condition = new Condition<>(PersonManagementTask.class);
        condition.and().andIn(PersonManagementTask::getId, taskIds);
        List<PersonManagementTask> managementTasks = personManagementTaskMapper.findAllByCondition(condition);

        managementTasks.forEach(item->{
            String status = item.getStatus();
            if(PersonManagementTaskStatusEnum.SUCCESS.getCode().equals(status)
                || PersonManagementTaskStatusEnum.FAIL.getCode().equals(status)){
                throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_STATUS_ERROR_CODE,
                        ErrorResponseConstant.PERSON_MGM_STATUS_ERROR_MSG);
            }
        });

        PersonManagementTaskExecution personManagementTaskExecution = new PersonManagementTaskExecution();
        personManagementTaskExecution.setStatus(PersonManagementExecutionStatusEnum.FAIL.toString());
        personManagementTaskExecution.setErrorMessage(ErrorResponseConstant.PERSON_STOP_TASK_ERROR_MSG);

        ArrayList<String> statusList = new ArrayList<>();
        statusList.add(PersonManagementExecutionStatusEnum.INIT.toString());

        Condition<PersonManagementTaskExecution> queryCondition = new Condition<>(PersonManagementTaskExecution.class);
        queryCondition.and().andIn(PersonManagementTaskExecution::getTaskId, taskIds);
        queryCondition.and().andIn(PersonManagementTaskExecution::getStatus, statusList);

        personManagementTaskExecutionMapper.update(personManagementTaskExecution, queryCondition);

        PersonManagementTask personManagementTask = new PersonManagementTask();
        personManagementTask.setStatus(PersonManagementTaskStatusEnum.FAIL.toString());
        personManagementTask.setErrorMessage(ErrorResponseConstant.PERSON_STOP_TASK_ERROR_MSG);

        Condition<PersonManagementTask> taskCondition = new Condition<>(PersonManagementTask.class);
        taskCondition.and().andIn(PersonManagementTask::getId, taskIds);

        personManagementTaskMapper.update(personManagementTask, taskCondition);
    }

    @Transactional
    public TaskInfoWithDetailsResponse queryTaskDetails(PersonManagementTask task) {
        if(task == null){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_INFO_NULL_CODE,
                    ErrorResponseConstant.PERSON_MGM_TASK_INFO_NULL_MSG);
        }
        /**
         * 查询前需要把英文code 映射为中文
         */
        List<ConstantConfig> personMgrSum = new ArrayList<>();
        personMgrSum.addAll(constantConfigRepository.queryConstantByParam(null, null, PERSON_MGM_SUM, 1));
        personMgrSum.addAll(constantConfigRepository.queryConstantByParam(null, null, SCHEDULE_MGM_SUM, 1));
        List<ConstantConfig> subersonMgrSum = constantConfigRepository.queryConstantInParentParam(personMgrSum);

        Map<String, String> personMap = personMgrSum.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));
        Map<String, String> subPersonMap = subersonMgrSum.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));

        String secondCategory = personMap.get(task.getBpmSecondCategory());
        String thirdCategory = subPersonMap.get(task.getBpmThirdCategory());

        task.setBpmSecondCategory(null != secondCategory ? secondCategory : task.getBpmSecondCategory());
        task.setBpmThirdCategory(null != thirdCategory ? thirdCategory : task.getBpmThirdCategory());

        task.setBpmResult(task.getBpmResult() != null ? PersonManagementBpmResultEnum.findName(task.getBpmResult()): task.getBpmResult());
        task.setStatus(task.getStatus() != null ? PersonManagementTaskStatusEnum.findName(task.getStatus()): task.getStatus());
        task.setRuleConfigType(task.getStatus() != null ? PersonManagementRuleConfigTypeEnum.findDescByType(task.getRuleConfigType()): task.getRuleConfigType());
        Long taskId = task.getId();
        /**
         * 查询实际规则执行项
         */
        Condition<PersonManagementTaskExecution> detailCondition = new Condition<>(PersonManagementTaskExecution.class);
        detailCondition.and().andEqual(PersonManagementTaskExecution::getTaskId, taskId);

        List<PersonManagementTaskExecution> taskExecutions = personManagementTaskExecutionMapper.findAllByCondition(detailCondition);


        /**
         * 查询变更人员
         */
        Condition<PersonManagementTaskUser> userCondition = new Condition<>(PersonManagementTaskUser.class);
        userCondition.and().andEqual(PersonManagementTaskUser::getTaskId, taskId);
        List<PersonManagementTaskUser> taskUsers = personManagementTaskUserMapper.findAllByCondition(userCondition);

        /**
         * 映射变更信息
         */
        Type type = new TypeToken<TaskInfoWithDetailsResponse>() {
        }.getType();
        TaskInfoWithDetailsResponse taskResponse = (TaskInfoWithDetailsResponse) modelMapper.map(task, type);

        /**
         * 映射变更详细执行项
         */
        Type listType = new TypeToken<List<TaskDetailResponse>>() {
        }.getType();
        List<TaskDetailResponse> detailResponse = modelMapper.map(taskExecutions, listType);
        for (int i = 0; i < detailResponse.size(); i++) {
            PersonManagementTaskExecution personManagementTaskExecution = taskExecutions.get(i);
            String executeValue = personManagementTaskExecution.getExecuteValue();

            JSONObject jsonObject = JSON.parseObject(executeValue);
            detailResponse.get(i).setExecuteValue(jsonObject);
        }

        /**
         * set ItemName
         */
        Map<String, Map<String, Object>> conplusConfigDetail = personMgmRuleConfigRepository.preSetConfigDetail();
        detailResponse.forEach(item -> {
            String itemCode = item.getItemCode();
            Map<String, Object> stringObjectMap = conplusConfigDetail.get(itemCode);
            String itemName = stringObjectMap.get("itemName").toString();
            item.setItemName(itemName);

            /**
             * 规则码资源调整
             */
            if(RULE_ADJUST.equals(itemCode)){
                JSONObject executeValue = item.getExecuteValue();
                if(executeValue != null){
                    String value = executeValue.getString("value");
                    if (StringUtils.isNotBlank(value)) {
                        List<String> ruleCodeList = JSONArray.parseArray(value, String.class);
                        if (!CollectionUtils.isEmpty(ruleCodeList)) {
                            List<PlcRuleCode> ruleCodeByRuleCodes = ruleCodeRepository.getRuleCodeByRuleCodes(ruleCodeList);
                            Map<String, String> ruleCodeMap = ruleCodeByRuleCodes.stream().collect(Collectors.toMap(PlcRuleCode::getRuleCode, PlcRuleCode::getRuleName));
                            StringJoiner joiner = new StringJoiner(",");
                            ruleCodeList.forEach(v -> joiner.add(v + "-" + ruleCodeMap.get(v)));
                            executeValue.put("value", joiner.toString());
                            item.setExecuteValue(executeValue);
                        }
                    }
                }
            }

            /**
             * 组织机构需要返回级联的组织机构
             */
            if(ORG_CODE.equals(itemCode)){
                JSONObject executeValue = item.getExecuteValue();
                if(executeValue != null){
                    String value = executeValue.get("value").toString();
                    if(StringUtil.isNotEmpty(value)){
                        Long departmentId = Long.parseLong(value);
                        String departments = departmentRepository.queryAllRootDepartments(departmentId);
                        executeValue.put("value", departments);
                        item.setExecuteValue(executeValue);
                    }
                }
            }

            /**
             * 人员类型需要完成映射
             */
            if(TYPE_CODE.equals(itemCode)){

                List<ConstantConfig> constantConfigs = constantConfigRepository.queryConstantByParam(null, null, Constants.PERSONNEL_TYPE_CODE, 1);
                Map<String, String> personTypeMap = constantConfigs.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));

                JSONObject executeValue = item.getExecuteValue();
                if(executeValue != null){
                    String value = executeValue.get("value").toString();
                    if(StringUtil.isNotEmpty(value)){
                        String personMapOrDefault = personTypeMap.getOrDefault(value, value);
                        executeValue.put("value", personMapOrDefault);
                        item.setExecuteValue(executeValue);
                    }
                }
            }

            /**
             * 模块需要完成映射
             */
            if(MODEL_CODE.equals(itemCode)){
                List<ConstantConfig> constantConfigs = constantConfigRepository.queryConstantByParam(null, null, Constants.MODULE_FILED_CODE, 1);
                Map<String, String> moduleMap = constantConfigs.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));

                JSONObject executeValue = item.getExecuteValue();
                if(executeValue != null){
                    String value = executeValue.get("value").toString();
                    if(StringUtil.isNotEmpty(value)){
                        String personMapOrDefault = moduleMap.getOrDefault(value, value);
                        executeValue.put("value", personMapOrDefault);
                        item.setExecuteValue(executeValue);
                    }
                }
            }
        });

        /**
         * 根据主办人 userIds 查询实际用户名
         */
        List<Long> userIds = taskUsers.stream().map(PersonManagementTaskUser::getUserId).collect(Collectors.toList());
//        if(task.getReplaceUserId() != null){
//            userIds.add(task.getReplaceUserId());
//        }

        if(!CollectionUtils.isEmpty(userIds)){
            Condition<PlcUser> userNameCondition = new Condition<>(PlcUser.class);
            userNameCondition.and().andIn(PlcUser::getId, userIds);

            List<PlcUser> userList = plcUserMapper.findAllByCondition(userNameCondition);
            List<String> realNames = userList.stream().map(PlcUser::getRealName).collect(Collectors.toList());

            taskResponse.setChangeCount(userIds.size());
            taskResponse.setChangePeople(realNames);

            String nameString = String.join(", ", realNames);
            taskResponse.setChangePeopleString(nameString);
        }

        PlcUser replaceUser = userRepository.findById(taskResponse.getReplaceUserId());
        if(Objects.nonNull(replaceUser)){
            taskResponse.setReplaceUserName(replaceUser.getRealName());
        }
        List<PlcUser> createdByUser = userRepository.findByUserName(taskResponse.getCreatedBy());
        taskResponse.setCreatedBy(createdByUser.get(0).getRealName());
        taskResponse.setExecutionResultDetail(detailResponse);

        return taskResponse;
    }

    /**
     * 根据任务ID和物品代码查询文件名称。
     *
     * @param taskId 任务的唯一标识符。
     * @param itemCode 物品的代码，用于指定特定的物品。
     * @return 返回匹配的文件名称。如果没有找到匹配项，则返回空字符串。
     */
    public String queryFileName(Long taskId, String itemCode){
        /**
         * 查询实际规则执行项
         */
        Condition<PersonManagementTaskExecution> detailCondition = new Condition<>(PersonManagementTaskExecution.class);
        detailCondition.and().andEqual(PersonManagementTaskExecution::getTaskId, taskId);

        List<PersonManagementTaskExecution> taskExecutions = personManagementTaskExecutionMapper.findAllByCondition(detailCondition);

        List<PersonManagementTaskExecution> personManagementTaskExecutions = taskExecutions.stream()
                .filter(item-> item.getItemCode().equals(itemCode)).collect(Collectors.toList());
        if(personManagementTaskExecutions.isEmpty()){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_FILE_NULL_CODE,
                    ErrorResponseConstant.PERSON_MGM_TASK_FILE_NULL_MSG);
        }

        PersonManagementTaskExecution personManagementTaskExecution = personManagementTaskExecutions.get(0);
        String executeValue = personManagementTaskExecution.getExecuteValue();
        if(StringUtil.isEmpty(executeValue)){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_FILE_NULL_CODE,
                    ErrorResponseConstant.PERSON_MGM_TASK_FILE_NULL_MSG);
        }
        JSONObject jsonObject = JSON.parseObject(executeValue);
        String fileName = jsonObject.get("fileName").toString();

        return fileName;
    }

    /**
     * 根据任务ID查询任务详情。
     *
     * @param taskId 任务的唯一标识符。
     * @return 返回查询到的任务管理任务实例。
     */
    public PersonManagementTask queryTaskById(Long taskId){
        Condition<PersonManagementTask> queryCondition = new Condition<>(PersonManagementTask.class);
        queryCondition.and().andEqual(PersonManagementTask::getId, taskId);

        return personManagementTaskMapper.findOne(queryCondition);

    }
}
