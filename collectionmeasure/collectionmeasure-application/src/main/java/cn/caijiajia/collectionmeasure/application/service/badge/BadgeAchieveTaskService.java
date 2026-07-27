package cn.caijiajia.collectionmeasure.application.service.badge;

import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.infrastructure.dao.*;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * BadgeAchieveTaskService
 */
@Service
@Slf4j
public class BadgeAchieveTaskService {

    private static final List<String> EMPTY_ONLY_OPS = Lists.newArrayList(
            BadgeOperatorEnum.STRING_EMPTY.getCode(),
            BadgeOperatorEnum.STRING_NOT_EMPTY.getCode(),
            BadgeOperatorEnum.STRING_EQUALS.getCode()
    );

    @Resource
    private BadgeAchieveTaskDetailDAO badgeAchieveTaskDetailDAO;

    @Resource
    private BadgeAchieveTaskDAO badgeAchieveTaskDAO;

    @Resource
    private BadgeRuleConfigDAO badgeRuleConfigDAO;

    @Resource
    private MeasurePlanTaskDAO measurePlanTaskDAO;

    @Resource
    private MeasurePlanTaskResultDAO measurePlanTaskResultDAO;

    @Resource
    private BadgeAchieveRecordDAO badgeAchieveRecordDAO;

    /**
     * 插入徽章实跑任务
     *
     * @param badgeKey     badgeKey
     * @param tenantCode   tenantCode
     * @param operatorName operatorName
     * @param now           now
     * @return BadgeAchieveTask
     */
    public BadgeAchieveTask insertRealRunBadgeAchieveTask(String badgeKey, String tenantCode, String operatorName, Date now) {
        // 4) 生成任务
        String taskId = java.util.UUID.randomUUID().toString().replace("-", "");
        BadgeAchieveTask task = new BadgeAchieveTask();
        task.setTaskId(taskId);
        task.setTaskType(Byte.valueOf(BadgeTaskTypeEnum.REAL_RUNNING.getCode())); // 1-试跑
        task.setTaskStatus(Byte.valueOf(BadgeTaskStatusEnum.INIT.getCode())); // "1" -> 1
        task.setFailMsg(null);
        task.setOperatorName(operatorName);
        task.setTenantCode(tenantCode);
        task.setMeasureDate(now);
        task.setBadgeKey(badgeKey);
        try {
            int ins = badgeAchieveTaskDAO.insertSelective(task);
            //判断是否添加成功
            if (ins <= 0) {
                log.warn("insert badgeAchieveTask fail. badgeAchieveTask:" + task);
                return null;
            }
        } catch (Exception ex) {
            log.error("insert badgeAchieveTask fail. badgeAchieveTask:" + task, ex);
            return null;
        }
        return task;
    }

    /**
     * 处理徽章实跑任务
     * @param badgeAchieveTask badgeAchieveTask
     * @param planCode planCode
     */
    public void processingRealBadgeAchieveTask(BadgeAchieveTask badgeAchieveTask, String planCode) {
        String jsonString = JSONObject.toJSONString(badgeAchieveTask);
        //因为开始处理，要把数据先修改处理中
        int updated = getUpdatedStatusToRunning(badgeAchieveTask);
        //如果更新失败，说明有线程再处理，跳过
        if (updated <= 0) {
            log.warn("processingbadgeAchieveTask error. update badgeAchieveTask fail,the state has been changed. badgeAchieveTask:" + jsonString);
            return;
        }
        //默认失败
        badgeAchieveTask.setTaskStatus((byte) 4);
        //不为空的情况，获取徽章key
        String badgeKey = badgeAchieveTask.getBadgeKey();
        //获取徽章key的任务跑批配置
        BadgeRuleConfig badgeRuleConfig = getBadgeRuleConfig(badgeAchieveTask, badgeKey, jsonString);
        if (badgeRuleConfig == null) return;
        Byte issueType = badgeRuleConfig.getIssueType();
        Byte badgeAchieveRecordStatus = null;
        //发放类型，1-自动发放，2-人工审批
        if (issueType.equals(Byte.valueOf(IssueTypeEnum.AUTO.getCode()))) {
            badgeAchieveRecordStatus = Byte.valueOf(BadgeAchieveRecordStatusEnum.ISSUED.getCode());
        } else {
            badgeAchieveRecordStatus = Byte.valueOf(BadgeAchieveRecordStatusEnum.TO_BE_REVIEWED.getCode());
        }

        //先获取数据中的执行时间
        List<MeasurePlanTaskResult> measurePlanTaskResults = getMeasurePlanTaskResults(badgeAchieveTask, planCode);
        if (measurePlanTaskResults == null) return;

        //实跑还有一个点，就是用户已经拥有或者发放终止的该徽章，需要剔除计算
        List<String> nameList = measurePlanTaskResults.stream().map(measurePlanTaskResult -> measurePlanTaskResult.getUserName()).collect(Collectors.toList());
        //这个不可能为空，但是以防万一
        if (CollectionUtils.isEmpty(nameList)) {
            log.warn("processingbadgeAchieveTask error. measurePlanTaskResults nameList is empty. badgeAchieveTask:" + jsonString);
            badgeAchieveTask.setFailMsg("对应的measure实跑结果全部没有用户名");
            badgeAchieveTaskDAO.updateByPrimaryKeySelective(badgeAchieveTask);
            return;
        }
        List<String> badgeUserNameList = badgeAchieveRecordDAO.selectUserNameByUserNameAndKeyAndTenantCode(badgeKey, badgeAchieveTask.getTenantCode(), nameList);
        //剔除已经达成或者发放终止的该徽章
        if (CollectionUtils.isNotEmpty(badgeUserNameList)){
            measurePlanTaskResults = measurePlanTaskResults.stream().filter(measurePlanTaskResult -> !badgeUserNameList.contains(measurePlanTaskResult.getUserName())).collect(Collectors.toList());
            //如果剔除完之后，没有数据了，就直接算为成功，并且跳过
            if (CollectionUtils.isEmpty(measurePlanTaskResults)){
                log.info("processingbadgeAchieveTask done. 经办全部已拥有徽章. badgeAchieveTask:" + jsonString);
                badgeAchieveTask.setTaskStatus((byte)3);
                badgeAchieveTaskDAO.updateByPrimaryKeySelective(badgeAchieveTask);
                return;
            }
        }

        //更新徽章实跑结果
        badgeAchieveTask.setTaskStatus((byte)3);
        badgeAchieveTaskDAO.updateByPrimaryKeySelective(badgeAchieveTask);
        //拿到plan的实跑数据+达成运算符和结果
        String badgeAchieveTaskTaskId = badgeAchieveTask.getTaskId();
        List<String> sucUserNames = calculationListResult(measurePlanTaskResults, badgeRuleConfig, badgeAchieveTaskTaskId);
        if (CollectionUtils.isNotEmpty(sucUserNames)){
            for (String sucUserName : sucUserNames) {
                BadgeAchieveRecord badgeAchieveRecord = new BadgeAchieveRecord();
                badgeAchieveRecord.setUserName(sucUserName);
                badgeAchieveRecord.setBadgeKey(badgeKey);
                badgeAchieveRecord.setTenantCode(badgeAchieveTask.getTenantCode());
                String achieveNo = java.util.UUID.randomUUID().toString().replace("-", "");
                badgeAchieveRecord.setAchieveNo(achieveNo);
                Date now = new Date();
                badgeAchieveRecord.setCreatedAt(now);
                badgeAchieveRecord.setUpdatedAt(now);
                badgeAchieveRecord.setCreatedBy(Constants.SYSTEM);
                badgeAchieveRecord.setUpdatedBy(Constants.SYSTEM);
                badgeAchieveRecord.setStatus(badgeAchieveRecordStatus);
                if (badgeAchieveRecordStatus.equals(Byte.valueOf(BadgeAchieveRecordStatusEnum.ISSUED.getCode()))) {
                    badgeAchieveRecord.setGrantDate(now);
                    badgeAchieveRecord.setGrantAuditor(Constants.SYSTEM);
                }
                badgeAchieveRecordDAO.insertSelective(badgeAchieveRecord);
            }
        }
    }

    /**
     * 处理徽章试跑任务
     * @param badgeAchieveTask badgeAchieveTask
     */
    public void processingTryBadgeAchieveTask(BadgeAchieveTask badgeAchieveTask){
        String jsonString = JSONObject.toJSONString(badgeAchieveTask);
        //因为开始处理，要把数据先修改处理中
        int updated = getUpdatedStatusToRunning(badgeAchieveTask);
        //如果更新失败，说明有线程再处理，跳过
        if (updated <= 0) {
            log.warn("processingbadgeAchieveTask error. update badgeAchieveTask fail,the state has been changed. badgeAchieveTask:" + jsonString);
            return;
        }
        //默认失败
        badgeAchieveTask.setTaskStatus((byte) 4);
        //先获取数据中的执行时间
        Date measureDate = badgeAchieveTask.getMeasureDate();
        //不为空的情况，获取徽章key
        String badgeKey = badgeAchieveTask.getBadgeKey();
        //获取徽章key的任务跑批配置
        BadgeRuleConfig badgeRuleConfig = getBadgeRuleConfig(badgeAchieveTask, badgeKey, jsonString);
        if (badgeRuleConfig == null) return;
        //获取planCode
        String planCode = badgeRuleConfig.getPlanCode();
        //判断是否存在
        if (planCode == null) {
            log.warn("processingbadgeAchieveTask error. planCode is null. badgeAchieveTask:" + badgeAchieveTask);
            badgeAchieveTask.setFailMsg("badgeRuleConfig的planCode字段为空");
            badgeAchieveTaskDAO.updateByPrimaryKeySelective(badgeAchieveTask);
            return;
        }
        List<MeasurePlanTaskResult> measurePlanTaskResults = getMeasurePlanTaskResults(badgeAchieveTask, planCode);
        if (measurePlanTaskResults == null) return;

        //更新徽章试跑结果
        badgeAchieveTask.setTaskStatus((byte)3);
        badgeAchieveTaskDAO.updateByPrimaryKeySelective(badgeAchieveTask);
        //拿到plan的试跑数据+达成运算符和结果
        String badgeAchieveTaskTaskId = badgeAchieveTask.getTaskId();
        calculationListResult(measurePlanTaskResults, badgeRuleConfig, badgeAchieveTaskTaskId);

    }

    /**
     * 获取徽章规则配置
     * @param badgeAchieveTask badgeAchieveTask
     * @param badgeKey badgeKey
     * @param jsonString jsonString
     * @return BadgeRuleConfig
     */
    private BadgeRuleConfig getBadgeRuleConfig(BadgeAchieveTask badgeAchieveTask, String badgeKey, String jsonString) {
        BadgeRuleConfigExample badgeRuleConfigExample = new BadgeRuleConfigExample();
        badgeRuleConfigExample.createCriteria().andBadgeKeyEqualTo(badgeKey).andTenantCodeEqualTo(badgeAchieveTask.getTenantCode());
        badgeRuleConfigExample.setOrderByClause("updated_at desc");
        List<BadgeRuleConfig> badgeRuleConfigs = badgeRuleConfigDAO.selectByExample(badgeRuleConfigExample);
        //判断是否存在，如果不存在，就结束
        if (CollectionUtils.isEmpty(badgeRuleConfigs)) {
            log.warn("processingbadgeAchieveTask error. badgeRuleConfigs is empty. badgeAchieveTask:" + jsonString);
            badgeAchieveTask.setFailMsg("badgeKey对应的badgeRuleConfig数据为空");
            badgeAchieveTaskDAO.updateByPrimaryKeySelective(badgeAchieveTask);
            return null;
        }
        //只取第一个
        BadgeRuleConfig badgeRuleConfig = badgeRuleConfigs.get(0);
        //获取达成比较操作符
        String achieveSymbol = badgeRuleConfig.getAchieveSymbol();
        if (StringUtils.isEmpty(achieveSymbol)) {
            log.warn("processingbadgeAchieveTask error. achieveSymbol is null. badgeAchieveTask:" + jsonString);
            badgeAchieveTask.setFailMsg("badgeRuleConfig的achieveSymbol字段为空");
            badgeAchieveTaskDAO.updateByPrimaryKeySelective(badgeAchieveTask);
            return null;
        }
        return badgeRuleConfig;
    }

    /**
     * 获取方案下的所有实跑数据
     * @param badgeAchieveTask badgeAchieveTask
     * @param planCode
     *
     * @return List<MeasurePlanTaskResult>
     */
    private List<MeasurePlanTaskResult> getMeasurePlanTaskResults(BadgeAchieveTask badgeAchieveTask, String planCode) {
        String jsonString = JSONObject.toJSONString(badgeAchieveTask);
        Date measureDate = badgeAchieveTask.getMeasureDate();
        MeasurePlanTaskExample measurePlanTaskExample = new MeasurePlanTaskExample();
        measurePlanTaskExample.createCriteria().andPlanCodeEqualTo(planCode).andMeasureDateEqualTo(measureDate);
        measurePlanTaskExample.setOrderByClause("updated_at desc");
        List<MeasurePlanTask> measurePlanTasks = measurePlanTaskDAO.selectByExample(measurePlanTaskExample);
        //判断是否存在
        if (CollectionUtils.isEmpty(measurePlanTasks)) {
            log.warn("processingbadgeAchieveTask error. measurePlanTasks is empty. badgeAchieveTask:" + jsonString);
            badgeAchieveTask.setFailMsg("方案日期无实跑数据");
            badgeAchieveTaskDAO.updateByPrimaryKeySelective(badgeAchieveTask);
            return null;
        }
        //存在的话，也有其他的逻辑：第一条数据如果为运行中，直接跳过
        MeasurePlanTask measurePlanTask = measurePlanTasks.get(0);
        String status = measurePlanTask.getStatus();
        if(MeasureTaskStatus.PROCESSING.getCode().equals(status)){
            log.warn("processingbadgeAchieveTask error. the first measurePlanTask is processing. badgeAchieveTask:" + badgeAchieveTask);
            badgeAchieveTask.setFailMsg("方案日期无实跑数据");
            badgeAchieveTaskDAO.updateByPrimaryKeySelective(badgeAchieveTask);
            return null;
        }
        //如果第一条数据是init，fail就看是否有成功的数据
        if(MeasureTaskStatus.INIT.getCode().equals(status) || MeasureTaskStatus.FAIL.getCode().equals(status)){
            List<MeasurePlanTask> planTasks = measurePlanTasks.stream().filter(data -> MeasureTaskStatus.SUCCESS.getCode().equals(data.getStatus())).collect(Collectors.toList());
            if(CollectionUtils.isEmpty(planTasks)){
                log.warn("processingbadgeAchieveTask error. the first measurePlanTask is init or fail, but no success measurePlanTask. badgeAchieveTask:" + jsonString);
                badgeAchieveTask.setFailMsg("方案日期无实跑数据");
                badgeAchieveTaskDAO.updateByPrimaryKeySelective(badgeAchieveTask);
                return null;
            }
            measurePlanTask = planTasks.get(0);
        }
        //说明有成功数据 进行真正的试跑
        String taskId = measurePlanTask.getTaskId();
        List<MeasurePlanTaskResult> measurePlanTaskResults = measurePlanTaskResultDAO.selectByTaskId(taskId);
        //判断数据是否为空
        if (CollectionUtils.isEmpty(measurePlanTaskResults)) {
            log.warn("processingbadgeAchieveTask error. measurePlanTaskResults is empty. badgeAchieveTask:" + jsonString);
            badgeAchieveTask.setFailMsg("方案日期中用户无指标值");
            badgeAchieveTaskDAO.updateByPrimaryKeySelective(badgeAchieveTask);
            return null;
        }
        //一种特殊情况所有的数据结果都是空
        List<MeasurePlanTaskResult> resMsgResultList = measurePlanTaskResults.stream().filter(measurePlanTaskResult -> StringUtils.isNotEmpty(measurePlanTaskResult.getResultMsg())).collect(Collectors.toList());
        if(resMsgResultList.size() == measurePlanTaskResults.size()){
            log.warn("processingbadgeAchieveTask error. measurePlanTaskResults all is null. badgeAchieveTask:" + jsonString);
            badgeAchieveTask.setFailMsg("方案日期中用户无指标值");
            badgeAchieveTaskDAO.updateByPrimaryKeySelective(badgeAchieveTask);
            return null;
        }
        return measurePlanTaskResults;
    }

    /**
     * 更新任务状态，把初始化改为运行中
     *
     * @param badgeAchieveTask badgeAchieveTask
     * @return int
     */
    private int getUpdatedStatusToRunning(BadgeAchieveTask badgeAchieveTask) {
        badgeAchieveTask.setTaskStatus((byte) 2);
        BadgeAchieveTaskExample badgeAchieveTaskExample = new BadgeAchieveTaskExample();
        badgeAchieveTaskExample.createCriteria().andIdEqualTo(badgeAchieveTask.getId()).andTaskStatusEqualTo((byte) 1);
        int updated = badgeAchieveTaskDAO.updateByExampleSelective(badgeAchieveTask, badgeAchieveTaskExample);
        return updated;
    }

    /**
     * 计算所有数据结果
     *
     * @param measurePlanTaskResults    measurePlanTaskResults
     * @param badgeRuleConfig           badgeRuleConfig
     * @param taskId                    taskId
     * @return List<String>
     */
    private List<String> calculationListResult(List<MeasurePlanTaskResult> measurePlanTaskResults, BadgeRuleConfig badgeRuleConfig, String taskId) {
        String achieveSymbol = badgeRuleConfig.getAchieveSymbol();
        String achieveResult = badgeRuleConfig.getAchieveResult();

        Byte statusSuc = Byte.valueOf(AchieveTaskDetailStatusEnum.SUCCESS.getCode());
        Byte statusFail = Byte.valueOf(AchieveTaskDetailStatusEnum.FAIL.getCode());

        List<String> sucUserNames = new ArrayList<>();

        ScriptEngineManager manager = new ScriptEngineManager();
        //遍历measurePlanTaskResults
        List<BadgeAchieveTaskDetail> details = new ArrayList<>();
        for (MeasurePlanTaskResult measurePlanTaskResult : measurePlanTaskResults) {
            BadgeAchieveTaskDetail detail = new BadgeAchieveTaskDetail();
            detail.setBadgeKey(badgeRuleConfig.getBadgeKey());
            detail.setTaskId(taskId);
            detail.setAchieveResult(badgeRuleConfig.getAchieveResult());
            detail.setUserName(measurePlanTaskResult.getUserName());
            detail.setPlanResult(measurePlanTaskResult.getResult());
            try {
                Pair<Boolean, String> res = calculationResult(measurePlanTaskResult, achieveSymbol, achieveResult, manager);
                //true说明成功
                if(res.getKey()){
                    detail.setStatus(statusSuc);
                    sucUserNames.add(measurePlanTaskResult.getUserName());
                } else {
                    detail.setStatus(statusFail);
                    detail.setStautsMsg(res.getRight());
                }
            } catch (Exception e) {
                log.warn("calculationResult error. calculationResult:{}, badgeTaskId:{}" + measurePlanTaskResult, taskId, e);
                detail.setStatus(statusFail);
                detail.setStautsMsg("数据计算失败");
            }
            details.add(detail);
        }
        //新增
        try {
            badgeAchieveTaskDetailDAO.insertBatch(details);
            return sucUserNames;
        } catch (Exception ex) {
            log.warn("badgeAchieveTaskDetailDAO.insertBatch error. badgeTaskId:{}" + taskId, ex);
        }
        return null;
    }

    /**
     * 计算结果
     *
     * @param measurePlanTaskResult  方案结果
     * @param achieveSymbol 运算符
     * @param achieveResult 达成结果
     * @param manager       脚本管理器
     * @return Pair<Boolean, String>
     */
    private Pair<Boolean, String> calculationResult(MeasurePlanTaskResult measurePlanTaskResult, String achieveSymbol, String achieveResult, ScriptEngineManager manager) {
        String result = measurePlanTaskResult.getResult();
        String resultMsg = measurePlanTaskResult.getResultMsg();
        log.info("calculationResult start:achieveSymbol:{}, achieveResult:{}, result:{}", achieveSymbol, achieveResult, result);
        //如果resultMsg不为空说明计算结果是失败的
        if (StringUtils.isNotEmpty(resultMsg)) {
            return Pair.of(false, "方案结果计算失败:" + resultMsg);
        }

        //先判断运算符是否是字符串运算符
        String msg = "";
        String failMsg = "徽章达成计算结果未达成";
        boolean success = false;
        if (EMPTY_ONLY_OPS.contains(achieveSymbol)) {
            //运算符是字符串运算符
            switch (achieveSymbol) {
                case "STRING_EMPTY":
                    if(StringUtils.isEmpty(result)){
                        success = true;
                    } else {
                        success = false;
                        msg = failMsg;
                    }
                    break;
                case "STRING_NOT_EMPTY":
                    if(StringUtils.isNotEmpty(result)){
                        success = true;
                    } else {
                        success = false;
                        msg = failMsg;
                    }
                    break;
                case "STRING_EQUALS":
                    if(Objects.equals(result, achieveResult)){
                        success = true;
                    } else {
                        success = false;
                        msg = failMsg;
                    }
                    break;
                default:
                    success = false;
                    msg = "无此计算符";
                    break;
            }
        } else {
            //运算符是数字运算符
            //数字计算中结果不能是空值，如果是直接返回失败
            if (StringUtils.isEmpty(result)) {
                return Pair.of(false, "数字运算符时，方案结果不能为空");
            }
            ScriptEngine engine = manager.getEngineByName("JavaScript");
            String expression = result + " " + achieveSymbol + " " + achieveResult;
            try {
                Boolean res = (Boolean) engine.eval(expression);
                if (res) {
                    success = true;
                } else {
                    success = false;
                    msg = failMsg;
                }
            } catch (Exception e) {
                //计算报错
                String taskId = measurePlanTaskResult.getTaskId();
                String userName = measurePlanTaskResult.getUserName();
                log.warn("数字运算符,计算失败。taskId:{}, userName:{},expression:{}", taskId, userName, expression, e);
                success = false;
                msg = "数字运算符,计算失败";
            }
        }
        log.info("calculationResult end:achieveSymbol:{}, achieveResult:{}, result:{}, success:{}", achieveSymbol, achieveResult, result, success);
        return Pair.of(success, msg);
    }
    
    /**
     * 检查是否已经运行过
     *
     * @param key       徽章key
     * @param tenantCode 租户code
     * @param date      时间
     * @return boolean
     */
    public boolean checkRealRun(String key, String tenantCode, Date date) {
        BadgeAchieveTaskExample example = new BadgeAchieveTaskExample();
        example.createCriteria()
                .andBadgeKeyEqualTo(key)
                .andTenantCodeEqualTo(tenantCode)
                .andTaskTypeEqualTo(Byte.valueOf(BadgeTaskTypeEnum.REAL_RUNNING.getCode()))
                .andTaskStatusNotEqualTo(Byte.valueOf(BadgeTaskStatusEnum.FAIL.getCode()))
                .andMeasureDateEqualTo(date);
        return badgeAchieveTaskDAO.countByExample(example) > 0 ? true : false;
    }
}
