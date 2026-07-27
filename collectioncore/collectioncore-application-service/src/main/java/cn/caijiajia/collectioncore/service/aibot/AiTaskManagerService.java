package cn.caijiajia.collectioncore.service.aibot;

import cn.caijiajia.aibotengine.common.enums.AiChatTaskTestFlagEnum;
import cn.caijiajia.aibotengine.common.enums.AuthCodeRoleEnum;
import cn.caijiajia.aibotengine.common.req.deepspeaker.AiRobotTaskBatchOperateReq;
import cn.caijiajia.aibotengine.common.req.deepspeaker.AiRobotTestChatReq;
import cn.caijiajia.aibotengine.common.resp.ResultDto;
import cn.caijiajia.aibotengine.common.resp.deepspeaker.AiTaskAuthCodeResp;
import cn.caijiajia.aibotengine.feignclient.AiTaskFeignClient;
import cn.caijiajia.campaignconf.common.cockpit.constant.DeletedEnum;
import cn.caijiajia.collectioncore.common.req.deepspeaker.*;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.*;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.configuration.AiBotAuthConfig;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.AiTaskRecordStandardsChangeBo;
import cn.caijiajia.collectioncore.domain.bo.AiTaskRecordStatusChangeBo;
import cn.caijiajia.collectioncore.domain.enums.aibot.*;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.*;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.*;
import cn.caijiajia.collectioncore.producer.AiBotProducer;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.collectioncore.util.IDGenerator;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.common.req.QueryUserReq;
import cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCreateReq;
import cn.caijiajia.idaas.common.req.user.QueryUserDetailReq;
import cn.caijiajia.idaas.common.resp.Pageable;
import cn.caijiajia.idaas.common.resp.vo.UserV2Vo;
import cn.caijiajia.idaas.feignclient.api.DataAuthorizationApiFeignClient;
import cn.caijiajia.idaas.feignclient.vo.VoUserApiFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI 任务管理service
 *
 * @author sukailiang
 * @date 2025/10/21
 */
@Service
@Slf4j
public class AiTaskManagerService {

    @Autowired
    private Configs configs;

    @Autowired
    private VoUserApiFeignClient voUserApiFeignClient;

    @Autowired
    private AiTaskInfoMapper aiTaskInfoMapper;

    @Autowired
    private AiTaskObjectMapper aiTaskObjectMapper;

    @Autowired
    private AiTaskExecuteRuleMapper aiTaskExecuteRuleMapper;

    @Autowired
    private AiTaskBatchMapper aiTaskBatchMapper;

    @Autowired
    private AiTaskRecordMapper aiTaskRecordMapper;

    @Autowired
    private AiTaskRecordLogMapper aiTaskRecordLogMapper;

    @Autowired
    private IDGenerator idGenerator;

    @Autowired
    private AiTaskFeignClient aiTaskFeignClient;

    @Autowired
    private AiBotProducer aiBotProducer;

    @Autowired
    private DataAuthorizationApiFeignClient dataAuthorizationApiFeignClient;

    @Autowired
    private AiRobotCommonService aiRobotCommonService;


    /**
     * 根据租户列表查询组织id
     *
     * @param aiTenantOrgReq 租户列表请求
     * @return 根组织id列表（去重）
     */
    public List<String> queryOrgIdByTenant(AiTenantOrgReq aiTenantOrgReq) {
        Map<String, List<String>> aiTenantOrgMap = configs.getAiTenantOrgMap();
        List<String> orgIds = new ArrayList<>();

        for (String tenantId : aiTenantOrgReq.getTenantList()) {
            List<String> tenantOrgIds = aiTenantOrgMap.get(tenantId);
            if (CollectionUtils.isNotEmpty(tenantOrgIds)) {
                orgIds.addAll(tenantOrgIds);
            }
        }

        // 去重并返回
        return orgIds.stream().distinct().collect(Collectors.toList());
    }

    /**
     * 根据组织id查询坐席信息
     *
     * @param aiEmployeeReq 坐席信息请求
     * @return 组织下的坐席信息
     */
    public List<UserV2Vo> loadEmployeeInfoByOrgId(AiEmployeeReq aiEmployeeReq) {
        if (CollectionUtils.isEmpty(aiEmployeeReq.getOrgIdList())) {
            log.warn("orgId is null");
            return Collections.emptyList();
        }
        ParameterThreadLocal.setTenantCode("shuhe");
        ParameterThreadLocal.setUid("shuheCollectioncore");
        ParameterThreadLocal.setName("shuheAiBot");
        List<UserV2Vo> result = new ArrayList<>();
        aiEmployeeReq.getOrgIdList().forEach(item -> {
            QueryUserReq queryUserReq = new QueryUserReq();
            queryUserReq.setPageNo(aiEmployeeReq.getPageNum());
            queryUserReq.setPageSize(aiEmployeeReq.getPageSize());
            queryUserReq.setOrgId(item);
            queryUserReq.setIncludeChildren(true);
            try {
                Pageable<UserV2Vo> userV2VoPageable = voUserApiFeignClient.queryUserListV2(queryUserReq);
                if (userV2VoPageable != null && CollectionUtils.isNotEmpty(userV2VoPageable.getData())) {
                    result.addAll(userV2VoPageable.getData());
                }
            } catch (Exception e) {
                log.error("voUserApiFeignClient queryUserListV2 error", e);
            }
        });
        return result;
    }

    /**
     * 任务创建
     *
     * @param aiTaskManageCreateReq 任务创建请求
     * @return 创建结果
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public AiTaskManagerCreatedResp createTask(AiTaskManageCreateReq aiTaskManageCreateReq) {
        log.info("开始创建任务，任务名称：{}，租户：{}，机器人ID：{}",
                aiTaskManageCreateReq.getTaskName(),
                aiTaskManageCreateReq.getTenant(),
                aiTaskManageCreateReq.getAiBotId());

        Date validityStartTime = aiTaskManageCreateReq.getValidityStartTime();
        Date validityEndTime = aiTaskManageCreateReq.getValidityEndTime();

        // 将结束时间设置为当天的23:59:59
        Calendar endTimeCal = Calendar.getInstance();
        endTimeCal.setTime(validityEndTime);
        endTimeCal.set(Calendar.HOUR_OF_DAY, 23);
        endTimeCal.set(Calendar.MINUTE, 59);
        endTimeCal.set(Calendar.SECOND, 59);
//        endTimeCal.set(Calendar.MILLISECOND, 999);
        validityEndTime = endTimeCal.getTime();

        log.info("任务有效期：{} 至 {}", validityStartTime, validityEndTime);

        List<String> validResult = validateTaskDates(validityStartTime, validityEndTime);
        if (CollectionUtils.isNotEmpty(validResult)) {
            log.warn("有效期填写有误，创建失败[{}]", JSON.toJSONString(aiTaskManageCreateReq));
            return AiTaskManagerCreatedResp.builder().result(false).failReason("有效期填写有误").build();
        }
        Condition<AiTaskInfo> tempCondition = new Condition<>(AiTaskInfo.class);
        tempCondition.and().andEqual(AiTaskInfo::getTaskName, aiTaskManageCreateReq.getTaskName());
        AiTaskInfo existAiTaskManageInfo = aiTaskInfoMapper.findOne(tempCondition);
        if (Objects.nonNull(existAiTaskManageInfo)) {
            log.warn("任务名称[{}]已存在，创建任务失败", existAiTaskManageInfo.getTaskName());
            return AiTaskManagerCreatedResp.builder().result(false).failReason("任务名称已存在").build();
        }

        AiTaskInfo aiTaskManageInfo = AiTaskInfo.builder()
                .createdBy(ParameterThreadLocal.getUid())
                .updatedBy(ParameterThreadLocal.getUid())
                .createdByName(ParameterThreadLocal.getName())
                .updatedByName(ParameterThreadLocal.getName())
                .tenant(aiTaskManageCreateReq.getTenant())
                .businessType(aiTaskManageCreateReq.getBusinessType())
                .taskNo(idGenerator.generateCaseIds(1).get(0))
                .taskName(aiTaskManageCreateReq.getTaskName())
                .scene(aiTaskManageCreateReq.getScene())
                .executorType(aiTaskManageCreateReq.getTaskObject())
                .startTime(validityStartTime)
                .endTime(validityEndTime)
                .status(CollectionUtils.isEmpty(validateCurrentTimeAgainstTaskDates(validityStartTime, validityEndTime)) ? AiTaskStatusEnum.IN_OPERATION.getCode() : AiTaskStatusEnum.WAIT.getCode())
                .taskServiceProvider(SupplierEnum.HECC.getCode())
                .testFlag(2)
                .build();
        aiTaskInfoMapper.save(aiTaskManageInfo);
        log.info("任务基本信息保存成功，taskNo：{}，状态：{}", aiTaskManageInfo.getTaskNo(), aiTaskManageInfo.getStatus());
        AiTaskManageCreateReq.FinishRuleInfo finishRuleInfo = aiTaskManageCreateReq.getFinishRuleInfo();
        AiTaskExecuteRule aiTaskExecuteRule = AiTaskExecuteRule.builder()
                .createdBy(ParameterThreadLocal.getUid())
                .updatedBy(ParameterThreadLocal.getUid())
                .taskNo(aiTaskManageInfo.getTaskNo())
                .executeCode(aiTaskManageCreateReq.getAiBotId())
                .executeServiceProvider(SupplierEnum.HECC.getCode())
                .taskType(aiTaskManageCreateReq.getScene())
                .holidayFlag(aiTaskManageCreateReq.isHolidayFlag() ? 1 : 2)
                .frequency(finishRuleInfo.getFrequency())
                .startTime(aiTaskManageCreateReq.getFinishRuleInfo().getStartTime())
                .endTime(aiTaskManageCreateReq.getFinishRuleInfo().getEndTime())
                .totalScoreConfig(finishRuleInfo.getTotalScore())
                .finishTime(finishRuleInfo.getFinishTimes())
                .build();
        aiTaskExecuteRuleMapper.save(aiTaskExecuteRule);
        log.info("任务执行规则保存成功，taskNo：{}，频率：{}，每日时间段：{} - {}",
                aiTaskManageInfo.getTaskNo(),
                finishRuleInfo.getFrequency() == 1 ? "每日" : "每周",
                aiTaskExecuteRule.getStartTime(),
                aiTaskExecuteRule.getEndTime());

        Integer executorType = aiTaskManageInfo.getExecutorType();

        AiBotAuthConfig aiBotAuthConfig = configs.getAiBotAuthConfig();

        List<DataAuthorizationCreateReq> reqs = new ArrayList<>();

        // 先查询所有用户的机器人权限，避免重复赋权
        Map<String, List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo>> userAuthMap = new HashMap<>();
        String targetResourceCode = aiBotAuthConfig.getDataResourceOuterCodePrefix() + aiTaskExecuteRule.getExecuteCode();

        //对象是用户
        if (executorType == 1) {
            List<AiTaskManageCreateReq.Employee> employeeIdList = aiTaskManageCreateReq.getEmployeeList();
            log.info("任务对象类型：用户，数量：{}", employeeIdList.size());

            // 批量查询用户权限
            userAuthMap = batchQueryUserAuth(employeeIdList.stream()
                    .map(AiTaskManageCreateReq.Employee::getUserId)
                    .collect(Collectors.toList()));

            List<AiTaskObject> aiTaskObjects = new ArrayList<>();
            Map<String, List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo>> finalUserAuthMap = userAuthMap;
            employeeIdList.forEach(item -> {
                AiTaskObject aiTaskObject = AiTaskObject.builder()
                        .createdBy(ParameterThreadLocal.getUid())
                        .updatedBy(ParameterThreadLocal.getUid())
                        .tenant(aiTaskManageCreateReq.getTenant())
                        .taskNo(aiTaskManageInfo.getTaskNo())
                        .objectId(item.getUserId())
                        .objectName(item.getUserName())
                        .build();
                aiTaskObjects.add(aiTaskObject);

                // 检查用户是否已有 dot_owner 权限
                if (!hasOwnerPermission(item.getUserId(), targetResourceCode, finalUserAuthMap)) {
                    addUserAiBotAuthorization(reqs, item, aiBotAuthConfig, aiTaskExecuteRule.getExecuteCode());
                } else {
                    log.info("用户[{}]已拥有机器人[{}]的owner权限，跳过赋权", item.getUserId(), aiTaskExecuteRule.getExecuteCode());
                }
            });
            aiTaskObjectMapper.saveAllByHints(aiTaskObjects, null);
            log.info("用户任务对象保存成功，数量：{}", aiTaskObjects.size());
        }
        //对象是组织
        if (executorType == 2) {
            List<AiTaskManageCreateReq.Organization> organizationList = aiTaskManageCreateReq.getOrganizationList();
            log.info("任务对象类型：组织，数量：{}", organizationList.size());
            List<AiTaskObject> aiTaskObjects = new ArrayList<>();
            organizationList.forEach(item -> {
                AiTaskObject aiTaskObject = AiTaskObject.builder()
                        .createdBy(ParameterThreadLocal.getUid())
                        .updatedBy(ParameterThreadLocal.getUid())
                        .tenant(aiTaskManageCreateReq.getTenant())
                        .taskNo(aiTaskManageInfo.getTaskNo())
                        .objectId(item.getOrgId())
                        .objectName(item.getOrgName())
                        .build();
                aiTaskObjects.add(aiTaskObject);
                addOrgAiBotAuthorization(reqs, item, aiBotAuthConfig, aiTaskExecuteRule.getExecuteCode());
            });
            aiTaskObjectMapper.saveAllByHints(aiTaskObjects, null);
            log.info("组织任务对象保存成功，数量：{}", aiTaskObjects.size());
        }
        log.info("开始批量推送权限，数量：{}", reqs.size());
        batchPushAuthorizations(reqs);
        log.info("权限推送完成");

        log.info("开始生成任务批次，taskNo：{}", aiTaskManageInfo.getTaskNo());
        List<AiTaskBatch> aiTaskBatches = batchCreate(aiTaskExecuteRule, aiTaskManageInfo, 1);
        log.info("任务批次生成完成，taskNo：{}，批次数量：{}，首批次时间：{}",
                aiTaskManageInfo.getTaskNo(),
                aiTaskBatches.size(),
                CollectionUtils.isEmpty(aiTaskBatches) ? "无" : DateUtils.convert2Str(aiTaskBatches.get(0).getStartTime(), DateUtils.YMDHMS2));

        // 如果没有生成批次，则回滚事务，不创建任务
        if (CollectionUtils.isEmpty(aiTaskBatches)) {
            log.warn("任务批次生成为空，任务创建失败，taskNo：{}", aiTaskManageInfo.getTaskNo());
            throw new CjjClientException(500, "任务批次生成为空，无法创建任务。可能原因：任务有效期已过或批次时间配置不合理");
        }

        return AiTaskManagerCreatedResp.builder()
                .result(true)
                .batchSuccessNum(aiTaskBatches.size())
                .batchRecentInvokeTime(DateUtils.convert2Str(aiTaskBatches.get(0).getStartTime(), DateUtils.YMDHMS2))
                .build();
    }

    private void addUserAiBotAuthorization(List<DataAuthorizationCreateReq> reqs, AiTaskManageCreateReq.Employee employee, AiBotAuthConfig aiBotAuthConfig, String aiBotId) {
        DataAuthorizationCreateReq agentReq = DataAuthorizationCreateReq.builder()
                .dataResourceTypeCode(aiBotAuthConfig.getDataResourceTypeCode())
                .subjectType("USER")
                .subjectCode(employee.getUserId())
                .resourceOperatingMetaCode(aiBotAuthConfig.getResourceOperatingMetaCode())
                .dataResourceOuterCode(aiBotAuthConfig.getDataResourceOuterCodePrefix() + aiBotId)
                .dataResourceOuterName(aiBotAuthConfig.getDataResourceOuterName())
                .build();
        log.info("员工[{}]赋机器人权限[{}]", employee.getUserId(), JSON.toJSONString(agentReq));
        reqs.add(agentReq);
    }

    private void addOrgAiBotAuthorization(List<DataAuthorizationCreateReq> reqs, AiTaskManageCreateReq.Organization organization, AiBotAuthConfig aiBotAuthConfig, String aiBotId) {
        DataAuthorizationCreateReq agentReq = DataAuthorizationCreateReq.builder()
                .dataResourceTypeCode(aiBotAuthConfig.getDataResourceTypeCode())
                .subjectType("ORG")
                .subjectCode(organization.getOrgId())
                .resourceOperatingMetaCode(aiBotAuthConfig.getResourceOperatingMetaCode())
                .dataResourceOuterCode(aiBotAuthConfig.getDataResourceOuterCodePrefix() + aiBotId)
                .dataResourceOuterName(aiBotAuthConfig.getDataResourceOuterName())
                .build();
        log.info("团队[{}]赋机器人权限[{}]", organization.getOrgId(), JSON.toJSONString(agentReq));
        reqs.add(agentReq);
    }

    private void batchPushAuthorizations(List<DataAuthorizationCreateReq> reqs) {
        for (int i = 0; i < reqs.size(); i += 50) {
            int endIndex = Math.min(i + 50, reqs.size());
            List<DataAuthorizationCreateReq> batchData = reqs.subList(i, endIndex);
            try {
                dataAuthorizationApiFeignClient.createDataAuth(batchData);
            } catch (Exception e) {
                log.error("AI机器人权限推送异常", e);
            }
        }
    }

    private List<AiTaskBatch> batchCreate(AiTaskExecuteRule aiTaskExecuteRule,
                                          AiTaskInfo aiTaskManageInfo,
                                          int operationType) {  // 操作类型参数：1-新增，2-更新
        Date startTime = aiTaskManageInfo.getStartTime();
        Date endTime = aiTaskManageInfo.getEndTime();
        Integer frequency = aiTaskExecuteRule.getFrequency();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        log.info("批次创建开始，taskNo：{}，操作类型：{}，频率：{}，时间范围：{} 至 {}",
                aiTaskManageInfo.getTaskNo(),
                operationType == 1 ? "新增" : "更新",
                frequency == 1 ? "每日" : "每周",
                sdf.format(startTime),
                sdf.format(endTime));
        log.info("aiTaskExecuteRule的startTime：{}，endTime：{}",
                aiTaskExecuteRule.getStartTime(),
                aiTaskExecuteRule.getEndTime());

        // 操作类型校验
        if (operationType != 1 && operationType != 2) {
            log.error("批次创建失败，操作类型无效：{}", operationType);
            throw new IllegalArgumentException("Invalid operationType, must be 1 (add) or 2 (update)");
        }

        List<AiTaskBatch> result;
        if (frequency.intValue() == 1) {
            log.info("开始生成每日批次，taskNo：{}", aiTaskManageInfo.getTaskNo());
            result = generateDailyBatches(startTime, endTime, aiTaskManageInfo, aiTaskExecuteRule, operationType);
        } else if (frequency.intValue() == 2) {
            log.info("开始生成每周批次，taskNo：{}", aiTaskManageInfo.getTaskNo());
            result = generateWeeklyBatches(startTime, endTime, aiTaskManageInfo, aiTaskExecuteRule, operationType);
        } else {
            log.warn("批次创建失败，频率类型无效：{}，taskNo：{}", frequency, aiTaskManageInfo.getTaskNo());
            result = Collections.emptyList();
        }

        log.info("批次创建完成，taskNo：{}，生成批次数：{}", aiTaskManageInfo.getTaskNo(), result.size());
        return result;
    }

    // 日批次生成逻辑
    private List<AiTaskBatch> generateDailyBatches(Date startTime, Date endTime,
                                                   AiTaskInfo taskInfo,
                                                   AiTaskExecuteRule rule,
                                                   int operationType) {
        log.info("每日批次生成，taskNo：{}，每日时间段：{} - {}",
                taskInfo.getTaskNo(), rule.getStartTime(), rule.getEndTime());

        List<AiTaskBatch> batches = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startTime);
        resetTimeToStartOfDay(calendar);

        // 获取结束日期的日期部分（00:00:00）
        Calendar endCalendar = Calendar.getInstance();
        endCalendar.setTime(endTime);
        resetTimeToStartOfDay(endCalendar);
        Date endDateOnly = endCalendar.getTime();

        // 更新操作：判断当天是否已有批次，有则跳过，无则根据时间判断是否生成
        Date todayBatchStartTime = null;  // 当天批次开始时间（如果需要生成）
        Integer todayBatchStatus = null;  // 当天批次状态（如果需要生成）

        if (operationType == 2 && isSameDay(calendar.getTime(), new Date())) {
            boolean hasTodayBatch = checkTodayBatchExists(taskInfo.getTaskNo(), calendar.getTime());
            if (hasTodayBatch) {
                log.info("更新操作，当天已有批次，跳过当天批次生成，taskNo：{}", taskInfo.getTaskNo());
                calendar.add(Calendar.DAY_OF_MONTH, 1);  // 跳过当天
            } else {
                // 当天没有运行中批次，需要判断当前时间与规则时间的关系
                Date now = new Date();
                String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(now);
                Date ruleStartTime = parseDateTime(dateStr + " " + rule.getStartTime());
                Date ruleEndTime = parseDateTime(dateStr + " " + rule.getEndTime());

                if (now.before(ruleStartTime)) {
                    // 当前时间早于规则开始时间，批次从规则开始时间开始，状态为"待开始"
                    todayBatchStartTime = ruleStartTime;
                    todayBatchStatus = AiTaskBatchStatusEnum.WAIT.getCode();
                    log.info("更新操作，当天没有批次且当前时间[{}]早于规则开始时间[{}]，生成当天批次（从规则开始时间开始，状态：待开始），taskNo：{}",
                            now, ruleStartTime, taskInfo.getTaskNo());
                } else if (!now.before(ruleStartTime) && now.before(ruleEndTime)) {
                    // 当前时间在规则时间范围内，批次从当前时间开始，状态为"运行中"
                    todayBatchStartTime = now;
                    todayBatchStatus = AiTaskBatchStatusEnum.IN_OPERATION.getCode();
                    log.info("更新操作，当天没有批次且当前时间[{}]在规则时间范围内[{} - {}]，生成当天批次（从当前时间开始，状态：运行中），taskNo：{}",
                            now, ruleStartTime, ruleEndTime, taskInfo.getTaskNo());
                } else {
                    // 当前时间已超过规则结束时间，跳过当天批次
                    log.info("更新操作，当天没有批次但当前时间[{}]已超过规则结束时间[{}]，跳过当天批次生成，taskNo：{}",
                            now, ruleEndTime, taskInfo.getTaskNo());
                    calendar.add(Calendar.DAY_OF_MONTH, 1);  // 跳过当天
                }
            }
        }

        int batchCount = 0;
        while (calendar.getTime().before(endDateOnly) || calendar.getTime().equals(endDateOnly)) {
            Date currentDay = calendar.getTime();
            String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(currentDay);

            Date batchStart = parseDateTime(dateStr + " " + rule.getStartTime());
            Date batchEnd = parseDateTime(dateStr + " " + rule.getEndTime());
            Integer batchStatus = null;  // 批次状态（null表示使用默认逻辑判断）

            // 更新操作且当天：使用预先计算的开始时间和状态
            if (operationType == 2 && isSameDay(currentDay, new Date()) && todayBatchStartTime != null) {
                batchStart = todayBatchStartTime;
                batchStatus = todayBatchStatus;
                log.info("更新操作当天批次，使用预先计算的开始时间[{}]和状态[{}]，taskNo：{}",
                        batchStart, batchStatus, taskInfo.getTaskNo());
            }

            // 新增操作且当天：根据当前时间与规则时间的关系判断批次开始时间和状态
            if (operationType == 1 && isSameDay(currentDay, new Date())) {
                Date now = new Date();

                if (now.before(batchStart)) {
                    // 当前时间早于规则开始时间，批次从规则开始时间开始，状态为"待开始"
                    batchStatus = AiTaskBatchStatusEnum.WAIT.getCode();
                    log.info("新增操作，当前时间[{}]早于规则开始时间[{}]，生成当天批次（从规则开始时间开始，状态：待开始），taskNo：{}",
                            now, batchStart, taskInfo.getTaskNo());
                } else if (!now.before(batchStart) && now.before(batchEnd)) {
                    // 当前时间在规则时间范围内，批次从当前时间开始，状态为"运行中"
                    batchStart = now;
                    batchStatus = AiTaskBatchStatusEnum.IN_OPERATION.getCode();
                    log.info("新增操作，当前时间[{}]在规则时间范围内[{} - {}]，生成当天批次（从当前时间开始，状态：运行中），taskNo：{}",
                            now, batchStart, batchEnd, taskInfo.getTaskNo());
                } else {
                    // 当前时间已超过规则结束时间，跳过当天批次
                    log.info("新增操作，当前时间[{}]已超过规则结束时间[{}]，跳过当天批次生成，taskNo：{}",
                            now, batchEnd, taskInfo.getTaskNo());
                    calendar.add(Calendar.DAY_OF_MONTH, 1);
                    continue;
                }
            }

            // 如果批次结束时间超过任务有效期结束时间，调整为结束日期的23:59:59
            if (batchEnd.after(endTime)) {
                Date originalBatchEnd = batchEnd;
                Calendar endTimeCal = Calendar.getInstance();
                endTimeCal.setTime(endTime);
                endTimeCal.set(Calendar.HOUR_OF_DAY, 23);
                endTimeCal.set(Calendar.MINUTE, 59);
                endTimeCal.set(Calendar.SECOND, 59);
//                endTimeCal.set(Calendar.MILLISECOND, 999);
                Date adjustedEndTime = endTimeCal.getTime();
                // 如果批次结束时间仍然超过调整后的时间，则使用调整后的时间
                if (batchEnd.after(adjustedEndTime)) {
                    batchEnd = adjustedEndTime;
                }
                log.info("每日批次结束时间调整，原batchEnd：{}，调整后：{}", originalBatchEnd, batchEnd);
            }

            if (batchStart.before(batchEnd)) {
                // 判断是否需要跳过节假日批次
                // 如果任务配置了节假日禁推，且批次整个时间跨度都在节假日内，则跳过
                if (rule.getHolidayFlag() != null && rule.getHolidayFlag() == 1) {
                    if (isAllDaysHoliday(batchStart, batchEnd)) {
                        log.info("跳过节假日批次：taskNo={}，批次时间[{} - {}]整个跨度都在节假日内",
                                taskInfo.getTaskNo(), batchStart, batchEnd);
                        calendar.add(Calendar.DAY_OF_MONTH, 1);
                        continue;
                    }
                }

                // 如果指定了批次状态，使用指定的状态创建批次，否则使用默认逻辑
                if (batchStatus != null) {
                    createSingleBatchWithStatus(taskInfo, batchStart, batchEnd, batchStatus, batches);
                } else {
                    createSingleBatch(taskInfo, batchStart, batchEnd, batches);
                }
                batchCount++;
            }
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        log.info("每日批次生成完成，taskNo：{}，生成批次数：{}", taskInfo.getTaskNo(), batchCount);
        saveBatches(batches);
        return batches;
    }

    // 改造后的周批次生成逻辑
    private List<AiTaskBatch> generateWeeklyBatches(Date startTime, Date endTime,
                                                    AiTaskInfo taskInfo,
                                                    AiTaskExecuteRule rule,
                                                    int operationType) {
        log.info("每周批次生成开始，taskNo：{}，startTime：{}，endTime：{}", taskInfo.getTaskNo(), startTime, endTime);

        List<AiTaskBatch> batches = new ArrayList<>();
        Calendar current = Calendar.getInstance();
        current.setTime(startTime);
        int currentDayOfWeek = current.get(Calendar.DAY_OF_WEEK);
        log.info("任务开始日期星期几：{}（1=周日，2=周一...7=周六），是否为周一：{}",
                currentDayOfWeek, currentDayOfWeek == Calendar.MONDAY);

        // 获取结束日期（用于判断是否继续生成批次）
        Calendar endCalendar = Calendar.getInstance();
        endCalendar.setTime(endTime);
        log.info("任务结束日期：{}", endCalendar.getTime());

        // 更新操作：参考日批次逻辑，检查本周是否已有批次
        Date today = new Date();
        if (operationType == 2) {
            // 获取本周的周一和周日
            Calendar todayMondayCal = getMondayOfWeek(Calendar.getInstance());
            Calendar todaySundayCal = (Calendar) todayMondayCal.clone();
            todaySundayCal.add(Calendar.DAY_OF_MONTH, 6);
            todaySundayCal.set(Calendar.HOUR_OF_DAY, 23);
            todaySundayCal.set(Calendar.MINUTE, 59);
            todaySundayCal.set(Calendar.SECOND, 59);

            // 判断startTime是否在本周范围内
            boolean startTimeInThisWeek = !startTime.before(todayMondayCal.getTime())
                    && !startTime.after(todaySundayCal.getTime());

            // 检查今天所在的本周是否已有批次
            boolean hasThisWeekBatch = checkWeekBatchExists(taskInfo.getTaskNo(), today);

            log.info("更新操作，今天：{}，本周范围：{} ~ {}，startTime：{}，startTime是否在本周：{}，本周是否已有批次：{}",
                    today, todayMondayCal.getTime(), todaySundayCal.getTime(),
                    startTime, startTimeInThisWeek, hasThisWeekBatch);

            if (hasThisWeekBatch) {
                // 本周已有批次，跳过本周，从下周一开始生成
                log.info("更新操作，本周已有批次，跳过本周，从下周一开始生成，taskNo：{}", taskInfo.getTaskNo());
                // 获取下周一
                Calendar nextMondayCal = getMondayOfWeek(Calendar.getInstance());
                nextMondayCal.add(Calendar.WEEK_OF_YEAR, 1);
                current = nextMondayCal;
            } else {
                // 本周没有批次
                if (startTimeInThisWeek) {
                    // startTime在本周，生成本周批次（从今天开始）
                    log.info("更新操作，本周没有批次且startTime在本周，生成本周批次（从今天开始），taskNo：{}", taskInfo.getTaskNo());
                    // 将startTime调整为今天，以便后续处理首周批次
                    current.setTime(today);
                } else {
                    // startTime不在本周（在未来），从startTime开始生成
                    log.info("更新操作，本周没有批次但startTime不在本周（在未来），从startTime开始生成批次，taskNo：{}", taskInfo.getTaskNo());
                    // 保持current为startTime，让后续逻辑正常处理
                }
            }
        }

        // 处理首周（如果不是从周一开始）
        if (current.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            log.info("{}操作，处理首周批次（非周一开始），taskNo：{}", operationType == 1 ? "新增" : "更新", taskInfo.getTaskNo());

            // 设置批次开始时间为任务开始日期的7:00
            Calendar batchStartCal = Calendar.getInstance();
            batchStartCal.setTime(startTime);
            batchStartCal.set(Calendar.HOUR_OF_DAY, 7);
            batchStartCal.set(Calendar.MINUTE, 0);
            batchStartCal.set(Calendar.SECOND, 0);
            batchStartCal.set(Calendar.MILLISECOND, 0);
            Date batchStart = batchStartCal.getTime();

            // 获取本周结束时间（下周一00:00:00）
            Calendar batchEndCal = getEndOfWeek(current);
            Date batchEnd = batchEndCal.getTime();

            // 如果批次结束时间超过任务有效期结束时间，以任务有效期结束时间为准
            if (batchEnd.after(endTime)) {
                // 将结束时间设置为任务有效期结束日期的23:59:59
                Calendar endTimeCal = Calendar.getInstance();
                endTimeCal.setTime(endTime);
                endTimeCal.set(Calendar.HOUR_OF_DAY, 23);
                endTimeCal.set(Calendar.MINUTE, 59);
                endTimeCal.set(Calendar.SECOND, 59);
//                endTimeCal.set(Calendar.MILLISECOND, 999);
                batchEnd = endTimeCal.getTime();
                log.info("首周批次batchEnd超过任务结束时间，调整后batchEnd：{}", batchEnd);
            }

            // 如果是当天创建任务，批次从当前时间开始
            if (isSameDay(startTime, new Date())) {
                batchStart = new Date();
                log.info("新增操作当天首周批次，从当前时间开始，batchStart：{}", batchStart);
            }

            log.info("首周批次时间，batchStart：{}，batchEnd：{}", batchStart, batchEnd);

            // 判断是否需要跳过节假日批次
            if (rule.getHolidayFlag() != null && rule.getHolidayFlag() == 1) {
                if (isAllDaysHoliday(batchStart, batchEnd)) {
                    log.info("跳过节假日批次（首周）：taskNo={}，批次时间[{} - {}]整个跨度都在节假日内",
                            taskInfo.getTaskNo(), batchStart, batchEnd);
                    current = getNextMonday(current);
                } else {
                    createSingleBatch(taskInfo, batchStart, batchEnd, batches);
                    current = getNextMonday(current);
                }
            } else {
                createSingleBatch(taskInfo, batchStart, batchEnd, batches);
                current = getNextMonday(current);
            }
        } else {
            log.info("不满足首周处理条件，operationType：{}，是否为周一：{}", operationType, currentDayOfWeek == Calendar.MONDAY);
        }

        // 处理完整周，只要批次开始时间在任务结束时间之前就继续生成
        int weekCount = 0;
        log.info("完整周循环开始，current：{}，endTime：{}", current.getTime(), endTime);
        while (current.getTime().before(endTime) || current.getTime().equals(endTime)) {
            current.set(Calendar.HOUR_OF_DAY, 7);
            current.set(Calendar.MINUTE, 0);
            current.set(Calendar.SECOND, 0);
            current.set(Calendar.MILLISECOND, 0);
            Date batchStart = current.getTime();

            // 如果批次开始时间已经超过任务结束时间，停止生成
            if (batchStart.after(endTime)) {
                log.info("批次开始时间{}已超过任务结束时间{}，停止生成批次", batchStart, endTime);
                break;
            }

            // 如果是当天创建任务且任务从今天开始，批次从当前时间开始
            if (operationType == 1 && isSameDay(current.getTime(), new Date()) && isSameDay(startTime, new Date())) {
                batchStart = new Date();
                log.info("完整周当天批次，从当前时间开始，batchStart：{}", batchStart);
            }

            // 获取本周结束时间（本周日23:59:59）
            Calendar batchEndCal = getEndOfWeek(current);
            Date batchEnd = batchEndCal.getTime();
            log.info("循环内，初始batchStart：{}，初始batchEnd：{}", batchStart, batchEnd);

            // 如果批次结束时间超过任务有效期结束时间，以任务有效期结束时间为准
            if (batchEnd.after(endTime)) {
                log.info("batchEnd超过任务结束时间，调整前：{}，任务endTime：{}", batchEnd, endTime);
                batchEnd = endTime;
                log.info("调整后batchEnd：{}", batchEnd);
            }

            log.info("最终批次时间，batchStart：{}，batchEnd：{}，batchStart.before(batchEnd)：{}",
                    batchStart, batchEnd, batchStart.before(batchEnd));
            if (batchStart.before(batchEnd)) {
                // 判断是否需要跳过节假日批次
                if (rule.getHolidayFlag() != null && rule.getHolidayFlag() == 1) {
                    if (isAllDaysHoliday(batchStart, batchEnd)) {
                        log.info("跳过节假日批次（完整周）：taskNo={}，批次时间[{} - {}]整个跨度都在节假日内",
                                taskInfo.getTaskNo(), batchStart, batchEnd);
                    } else {
                        createSingleBatch(taskInfo, batchStart, batchEnd, batches);
                        weekCount++;
                        log.info("创建批次成功，当前批次数：{}", weekCount);
                    }
                } else {
                    createSingleBatch(taskInfo, batchStart, batchEnd, batches);
                    weekCount++;
                    log.info("创建批次成功，当前批次数：{}", weekCount);
                }
            } else {
                log.warn("批次时间无效，batchStart >= batchEnd，跳过该批次");
            }
            current.add(Calendar.WEEK_OF_YEAR, 1);
            log.info("移动到下一周，newCurrent：{}", current.getTime());
        }
        log.info("完整周循环结束");

        log.info("每周批次生成完成，taskNo：{}，生成完整周批次数：{}，总批次数：{}",
                taskInfo.getTaskNo(), weekCount, batches.size());
        saveBatches(batches);
        return batches;
    }

    // 新增工具方法
    private Date parseDateTime(String datetime) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(datetime);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid datetime format");
        }
    }

    private boolean isSameDay(Date date1, Date date2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);
        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    /**
     * 检查当天是否已存在批次
     *
     * @param taskNo 任务编号
     * @param date   指定日期
     * @return true-当天已存在批次，false-当天不存在批次
     */
    private boolean checkTodayBatchExists(String taskNo, Date date) {
        // 获取当天的开始时间 00:00:00
        Calendar startCal = Calendar.getInstance();
        startCal.setTime(date);
        startCal.set(Calendar.HOUR_OF_DAY, 0);
        startCal.set(Calendar.MINUTE, 0);
        startCal.set(Calendar.SECOND, 0);
        startCal.set(Calendar.MILLISECOND, 0);
        Date dayStart = startCal.getTime();

        // 获取当天的结束时间 23:59:59
        Calendar endCal = Calendar.getInstance();
        endCal.setTime(date);
        endCal.set(Calendar.HOUR_OF_DAY, 23);
        endCal.set(Calendar.MINUTE, 59);
        endCal.set(Calendar.SECOND, 59);
        endCal.set(Calendar.MILLISECOND, 999);
        Date dayEnd = endCal.getTime();

        // 查询当天是否有批次（批次开始时间在当天范围内）
        // 注意：编辑任务时会删除"待开始"和"暂停中"的批次，所以这里要排除这两种状态
        // 只检查不会被删除的批次：运行中、已完成、未完成
        Condition<AiTaskBatch> condition = new Condition<>(AiTaskBatch.class);
        condition.and().andEqual(AiTaskBatch::getTaskNo, taskNo);
        condition.and().andGreaterThanEqual(AiTaskBatch::getStartTime, dayStart);
        condition.and().andLessThanEqual(AiTaskBatch::getStartTime, dayEnd);

        // 排除待开始和暂停中的批次（这些会在编辑时被删除）
        List<Integer> excludeStatusList = new ArrayList<>();
        excludeStatusList.add(AiTaskBatchStatusEnum.WAIT.getCode());
        excludeStatusList.add(AiTaskBatchStatusEnum.SUSPENDED.getCode());
        condition.and().andNotIn(AiTaskBatch::getStatus, excludeStatusList);

        List<AiTaskBatch> batches = aiTaskBatchMapper.findAllByCondition(condition);
        boolean exists = CollectionUtils.isNotEmpty(batches);
        log.info("检查当天批次是否存在（排除待开始/暂停中），taskNo：{}，日期：{}，结果：{}", taskNo, date, exists);
        return exists;
    }

    /**
     * 检查本周是否已存在批次
     *
     * @param taskNo 任务编号
     * @param date   指定日期
     * @return true-本周已存在批次，false-本周不存在批次
     */
    private boolean checkWeekBatchExists(String taskNo, Date date) {
        // 获取本周周一的开始时间 00:00:00
        Calendar weekStartCal = getMondayOfWeek(Calendar.getInstance());
        weekStartCal.setTime(date);
        weekStartCal = getMondayOfWeek(weekStartCal);
        weekStartCal.set(Calendar.HOUR_OF_DAY, 0);
        weekStartCal.set(Calendar.MINUTE, 0);
        weekStartCal.set(Calendar.SECOND, 0);
        weekStartCal.set(Calendar.MILLISECOND, 0);
        Date weekStart = weekStartCal.getTime();

        // 获取本周周日的结束时间 23:59:59
        Calendar weekEndCal = (Calendar) weekStartCal.clone();
        weekEndCal.add(Calendar.DAY_OF_MONTH, 6); // 周一 + 6天 = 周日
        weekEndCal.set(Calendar.HOUR_OF_DAY, 23);
        weekEndCal.set(Calendar.MINUTE, 59);
        weekEndCal.set(Calendar.SECOND, 59);
        weekEndCal.set(Calendar.MILLISECOND, 999);
        Date weekEnd = weekEndCal.getTime();

        // 查询本周是否有批次（批次开始时间在本周范围内）
        Condition<AiTaskBatch> condition = new Condition<>(AiTaskBatch.class);
        condition.and().andEqual(AiTaskBatch::getTaskNo, taskNo);
        condition.and().andGreaterThanEqual(AiTaskBatch::getStartTime, weekStart);
        condition.and().andLessThanEqual(AiTaskBatch::getStartTime, weekEnd);

        List<AiTaskBatch> batches = aiTaskBatchMapper.findAllByCondition(condition);
        boolean exists = CollectionUtils.isNotEmpty(batches);
        log.info("检查本周批次是否存在，taskNo：{}，日期：{}，本周范围：{} ~ {}，结果：{}",
                taskNo, date, weekStart, weekEnd, exists);
        return exists;
    }

    private void resetTimeToStartOfDay(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }

    private void saveBatches(List<AiTaskBatch> batches) {
        if (!batches.isEmpty()) {
            aiTaskBatchMapper.saveAllByHints(batches, null);
        }
    }

    // 获取批次结束时间（本周日23:59:59）
    private Calendar getEndOfWeek(Calendar cal) {
        Calendar end = (Calendar) cal.clone();
        int dayOfWeek = end.get(Calendar.DAY_OF_WEEK);

        // 计算到本周日的天数
        // Calendar.SUNDAY = 1, Calendar.MONDAY = 2, ..., SATURDAY = 7
        int daysToAdd;
        if (dayOfWeek == Calendar.SUNDAY) {
            // 如果当前是周日，批次结束时间是本周六23:59:59（6天后，到本周结束）
            // 这样避免首周批次与下一个完整周批次重叠
            daysToAdd = 6;
        } else {
            // 其他情况：到本周日
            // 周一(2): 7 - 2 = 5天到周六, +1天到周日 = 6天
            // 周二(3): 7 - 3 = 4天到周六, +1天到周日 = 5天
            // 周三(4): 7 - 4 = 3天到周六, +1天到周日 = 4天
            // 周四(5): 7 - 5 = 2天到周六, +1天到周日 = 3天
            // 周五(6): 7 - 6 = 1天到周六, +1天到周日 = 2天
            // 周六(7): 7 - 7 = 0天到周六, +1天到周日 = 1天
            daysToAdd = Calendar.SATURDAY - dayOfWeek + 1;
        }

        // 移动到结束日期并设置为23:59:59
        end.add(Calendar.DAY_OF_MONTH, daysToAdd);
        end.set(Calendar.HOUR_OF_DAY, 23);
        end.set(Calendar.MINUTE, 59);
        end.set(Calendar.SECOND, 59);
//        end.set(Calendar.MILLISECOND, 999);
        return end;
    }

    // 获取下一个批次的开始时间（下一个周一的07:00）
    private Calendar getNextMonday(Calendar cal) {
        Calendar nextBatchStart = (Calendar) cal.clone();
        int dayOfWeek = nextBatchStart.get(Calendar.DAY_OF_WEEK);

        // 计算距离下一个周一的天数
        // Calendar.SUNDAY = 1, Calendar.MONDAY = 2, ..., Calendar.SATURDAY = 7
        int daysToAdd;
        if (dayOfWeek == Calendar.MONDAY) {
            // 如果当前就是周一，跳到下周一
            daysToAdd = 7;
        } else if (dayOfWeek == Calendar.SUNDAY) {
            // 如果是周日，下一个周一是明天
            daysToAdd = 1;
        } else {
            // 其他情况：计算到本周后面的周一的天数
            // 周二(3) → 到下周一 = 8 - 3 = 6天
            // 周三(4) → 到下周一 = 8 - 4 = 5天
            // ...
            // 周六(7) → 到下周一 = 8 - 7 = 2天
            daysToAdd = 9 - dayOfWeek;
        }

        // 移动到下一个周一
        nextBatchStart.add(Calendar.DAY_OF_MONTH, daysToAdd);
        // 设置时间为07:00
        nextBatchStart.set(Calendar.HOUR_OF_DAY, 7);
        nextBatchStart.set(Calendar.MINUTE, 0);
        nextBatchStart.set(Calendar.SECOND, 0);
        nextBatchStart.set(Calendar.MILLISECOND, 0);
        return nextBatchStart;
    }

    // 获取指定日期所在周的周一
    private Calendar getMondayOfWeek(Calendar cal) {
        Calendar monday = (Calendar) cal.clone();
        int dayOfWeek = monday.get(Calendar.DAY_OF_WEEK);
        // 如果是周日（值为1），需要回退6天；否则回退 (dayOfWeek - Calendar.MONDAY) 天
        int daysToSubtract = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - Calendar.MONDAY);
        monday.add(Calendar.DAY_OF_MONTH, -daysToSubtract);
        // 设置时间为00:00:00
        monday.set(Calendar.HOUR_OF_DAY, 0);
        monday.set(Calendar.MINUTE, 0);
        monday.set(Calendar.SECOND, 0);
        monday.set(Calendar.MILLISECOND, 0);
        return monday;
    }

    private void createSingleBatch(AiTaskInfo taskInfo, Date batchStart, Date batchEnd, List<AiTaskBatch> aiTaskBatches) {
        AiTaskBatch aiTaskBatch = AiTaskBatch.builder()
                .batchNo(UUID.randomUUID().toString())
                .taskNo(taskInfo.getTaskNo())
                .startTime(batchStart)
                .endTime(batchEnd)
                .createdBy(taskInfo.getCreatedBy())
                .updatedBy(taskInfo.getUpdatedBy())
                .status(CollectionUtils.isEmpty(validateCurrentTimeAgainstTaskDates(batchStart, batchEnd)) ? AiTaskBatchStatusEnum.IN_OPERATION.getCode() : AiTaskBatchStatusEnum.WAIT.getCode())
                .detailFlag(2)
                .build();
        aiTaskBatches.add(aiTaskBatch);
    }

    /**
     * 创建单个批次（指定状态）
     * 用于任务编辑时，根据当前时间与规则时间的关系，指定批次的开始时间和状态
     */
    private void createSingleBatchWithStatus(AiTaskInfo taskInfo, Date batchStart, Date batchEnd, Integer status, List<AiTaskBatch> aiTaskBatches) {
        AiTaskBatch aiTaskBatch = AiTaskBatch.builder()
                .batchNo(UUID.randomUUID().toString())
                .taskNo(taskInfo.getTaskNo())
                .startTime(batchStart)
                .endTime(batchEnd)
                .createdBy(taskInfo.getCreatedBy())
                .updatedBy(taskInfo.getUpdatedBy())
                .status(status)
                .detailFlag(2)
                .build();
        aiTaskBatches.add(aiTaskBatch);
    }

    /**
     * 校验任务日期范围
     *
     * @param startDate 开始日期（必须大于等于当天）
     * @param endDate   结束日期（必须在当前日期+3年内）
     * @return 错误信息集合（空列表表示校验通过）
     */
    private List<String> validateTaskDates(Date startDate, Date endDate) {
        List<String> errors = new ArrayList<>();

        // 转换为 Instant（避免直接使用 toInstant() 的时区问题）
        Instant now = Instant.now();
        Instant start = startDate.toInstant();
        Instant end = endDate.toInstant();

        // 转换为系统默认时区的 LocalDate（只比较日期部分）
        LocalDate today = now.atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate startLocal = start.atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate endLocal = end.atZone(ZoneId.systemDefault()).toLocalDate();

        // 1. 开始日期校验（不能早于当天）
        if (startLocal.isBefore(today)) {
            errors.add("开始日期不能早于当前日期：" + formatDate(today));
        }

        // 2. 结束日期校验（不能超过3年）
        LocalDate maxEndDate = today.plusYears(3);
        if (endLocal.isAfter(maxEndDate)) {
            errors.add("结束日期不能超过" + formatDate(maxEndDate) + "（当前日期+3年）");
        }

        // 3. 逻辑关系校验（结束日期不能早于开始日期）
        if (endLocal.isBefore(startLocal)) {
            errors.add("结束日期不能早于开始日期");
        }

        return errors;
    }

    // 格式化日期输出
    private String formatDate(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    //校验当前时间是否在时间范围内
    private List<String> validateCurrentTimeAgainstTaskDates(Date startDate, Date endDate) {
        List<String> errors = new ArrayList<>();
        Date currentDate = new Date();
        // 1. 参数空值检查
        if (startDate == null) {
            errors.add("开始时间不能为空");
        }
        if (endDate == null) {
            errors.add("结束时间不能为空");
        }
        if (!errors.isEmpty()) {
            return errors;
        }
        // 2. 时间范围有效性检查
        if (startDate.after(endDate)) {
            errors.add("开始时间不能晚于结束时间");
            return errors;
        }
        // 3. 当前时间与范围的比较
        if (currentDate.before(startDate)) {
            errors.add("当前时间早于任务开始时间");
        } else if (currentDate.after(endDate)) {
            errors.add("当前时间晚于任务结束时间");
        }

        return errors;
    }

    /**
     * 分页查询任务信息
     *
     * @param req 查询参数
     * @return ResultDto<PageBean < AiTaskManageListResp>>
     */
    public PageBean<AiTaskManageListResp> queryAiTaskManagerByPage(AiTaskManageListReq req) {
        Integer pageNum = req.getPageNum() == null ? 1 : req.getPageNum();
        Integer pageSize = req.getPageSize() == null ? 10 : req.getPageSize();
        PageHelper.startPage(pageNum, pageSize);
        List<AiTaskManageListResp> aiTaskManageListResps = aiTaskInfoMapper.queryAiTaskManagerByCondition(req);

        // 获取当前用户ID
        String currentUserId = ParameterThreadLocal.getUid();

        // 获取权限码映射（所有租户的角色）
        Map<String, List<AiTaskAuthCodeResp>> authCodeMap = null;
        try {
            ResultDto<Map<String, List<AiTaskAuthCodeResp>>> authCodeResult = aiTaskFeignClient.authCode();
            if (authCodeResult != null && authCodeResult.getData() != null) {
                authCodeMap = authCodeResult.getData();
            } else {
                log.warn("获取权限码映射失败，authCodeResult为空");
            }
        } catch (Exception e) {
            log.error("调用权限服务获取权限码映射失败", e);
        }

        // 使用final变量供lambda使用
        final Map<String, List<AiTaskAuthCodeResp>> finalAuthCodeMap = authCodeMap;

        // 设置每条数据的可见性
        aiTaskManageListResps.forEach(item -> {
            // 根据任务所属租户获取当前用户的角色
            String itemTenant = item.getTenant();
            boolean hasHighLevelRole = false;
            boolean hasLeaderRole = false;

            if (StringUtils.isNotBlank(itemTenant) && finalAuthCodeMap != null) {
                List<AiTaskAuthCodeResp> tenantRoles = finalAuthCodeMap.get(itemTenant);
                if (CollectionUtils.isNotEmpty(tenantRoles)) {
                    for (AiTaskAuthCodeResp role : tenantRoles) {
                        AuthCodeRoleEnum authCodeRoleEnum = role.getRole();
                        if (AuthCodeRoleEnum.ADMIN.getCode().equals(authCodeRoleEnum.getCode()) ||
                                AuthCodeRoleEnum.OPERATOR.getCode().equals(authCodeRoleEnum.getCode()) ||
                                AuthCodeRoleEnum.TRAINER.getCode().equals(authCodeRoleEnum.getCode())) {
                            hasHighLevelRole = true;
                            break;
                        } else if (AuthCodeRoleEnum.LEADER.getCode().equals(authCodeRoleEnum.getCode())) {
                            hasLeaderRole = true;
                        }
                    }
                }
            }

            // 设置可见性
            if (hasHighLevelRole) {
                // 管理员、运营、培训角色可以看该租户的所有任务
                item.setIsVisible(true);
            } else if (hasLeaderRole) {
                // 主管只能看自己创建的任务
                item.setIsVisible(currentUserId != null && currentUserId.equals(item.getCreatedByUid()));
            } else {
                // 没有任何相关角色，不可见
                item.setIsVisible(false);
            }
        });

        PageInfo<AiTaskManageListResp> pageInfo = new PageInfo<>(aiTaskManageListResps);
        if (CollectionUtils.isNotEmpty(aiTaskManageListResps)) {
            PageBean<AiTaskManageListResp> resultPage = new PageBean<>();
            resultPage.setList(pageInfo.getList());
            resultPage.setTotal(pageInfo.getTotal());
            resultPage.setPageNum(pageNum);
            resultPage.setPageSize(pageSize);
            return resultPage;
        }
        return new PageBean<>(new ArrayList<>(), 0);
    }

    /**
     * 查询任务详情
     *
     * @param taskNo 任务编号
     * @return AiTaskCopyResp 任务详情
     */
    public AiTaskCopyResp queryTaskDetailByTaskNo(String taskNo) {
        // 1. 校验任务是否存在
        AiTaskInfo taskInfo = loadAiTaskManageInfoByTaskNo(taskNo);
        if (taskInfo == null) {
            log.warn("任务编号[{}]不存在", taskNo);
            return null;
        }

        Condition<AiTaskObject> objCondition = new Condition<>(AiTaskObject.class);
        objCondition.and().andEqual(AiTaskObject::getTaskNo, taskNo);
        List<AiTaskObject> taskObjects = aiTaskObjectMapper.findAllByCondition(objCondition);

        Condition<AiTaskExecuteRule> ruleCondition = new Condition<>(AiTaskExecuteRule.class);
        ruleCondition.and().andEqual(AiTaskExecuteRule::getTaskNo, taskNo);
        AiTaskExecuteRule taskRule = aiTaskExecuteRuleMapper.findOne(ruleCondition);

        AiTaskCopyResp result = AiTaskCopyResp.builder()
                .tenant(taskInfo.getTenant())
                .taskName(taskInfo.getTaskName())
                .scene(taskInfo.getScene())
                .businessType(taskInfo.getBusinessType())
                .taskObject(taskInfo.getExecutorType())
                .aiBotId(taskRule != null ? taskRule.getExecuteCode() : null)
                .holidayFlag(taskRule != null && taskRule.getHolidayFlag() == 1)
                .validityStartTime(taskInfo.getStartTime())
                .validityEndTime(taskInfo.getEndTime())
                .build();

        if (taskRule != null) {
            result.setFinishRuleInfo(AiTaskCopyResp.FinishRuleInfo.builder()
                    .frequency(taskRule.getFrequency())
                    .startTime(taskRule.getStartTime())
                    .endTime(taskRule.getEndTime())
                    .finishTimes(taskRule.getFinishTime())
                    .totalScore((taskRule.getTotalScoreConfig() != null && taskRule.getTotalScoreConfig().intValue() >= 0) ? taskRule.getTotalScoreConfig() : null)
                    .build());
        } else {
            log.warn("任务[{}]未配置执行规则", taskNo);
        }

        if (CollectionUtils.isNotEmpty(taskObjects)) {
            Integer executorType = result.getTaskObject();
            if (executorType == null) {
                log.warn("任务[{}]执行器类型为空", taskNo);
                return result;
            }

            switch (executorType) {
                case 1:
                    result.setEmployeeList(taskObjects.stream()
                            .map(item -> AiTaskCopyResp.Employee.builder()
                                    .userId(item.getObjectId())
                                    .userName(item.getObjectName())
                                    .build())
                            .collect(Collectors.toList()));
                    break;
                case 2:
                    result.setOrganizationList(taskObjects.stream()
                            .map(item -> AiTaskCopyResp.Organization.builder()
                                    .orgId(item.getObjectId())
                                    .orgName(item.getObjectName())
                                    .build())
                            .collect(Collectors.toList()));
                    break;
                default:
                    log.error("任务[{}]存在非法对象类型: {}", taskNo, executorType);
            }
        }

        // 查询当前任务下是否有运行中的批次，如果有则设置运行中批次的结束时间
        AiTaskBatch runningBatch = aiTaskBatchMapper.queryRunningBatchByTaskNo(taskNo);
        if (runningBatch != null && runningBatch.getEndTime() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            result.setRunningBatchEndTime(sdf.format(runningBatch.getEndTime()));
        }

        return result;
    }

    /**
     * 查询所有任务信息
     *
     * @param aiTaskInfoQueryReq 查询参数
     * @return List<AiTaskInfoResp> 任务信息
     */
    public List<AiTaskInfoResp> queryAllTaskInfos(AiTaskInfoQueryReq aiTaskInfoQueryReq) {
        List<AiTaskInfo> allTaskInfos;
        // 如果传入了租户列表，按租户筛选；否则查询所有
        if (aiTaskInfoQueryReq != null && CollectionUtils.isNotEmpty(aiTaskInfoQueryReq.getTenantList())) {
            allTaskInfos = aiTaskInfoMapper.queryTaskInfosByTenant(aiTaskInfoQueryReq.getTenantList());
        } else {
            allTaskInfos = aiTaskInfoMapper.findAll();
        }
        if (CollectionUtils.isNotEmpty(allTaskInfos)) {
            // 过滤掉 test_flag = 1 的测试任务
            return allTaskInfos.stream()
                    .filter(item -> item.getTestFlag() == null || item.getTestFlag() != 1)
                    .map(item -> AiTaskInfoResp.builder()
                            .taskNo(item.getTaskNo())
                            .taskName(item.getTaskName())
                            .status(item.getStatus())
                            .build())
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    /**
     * 任务编辑
     *
     * @param aiTaskManageEditReq 编辑参数
     * @return 更新结果
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public AiTaskManagerCreatedResp editTask(AiTaskManageEditReq aiTaskManageEditReq) {
        String taskNo = aiTaskManageEditReq.getTaskNo();

        // 1. 校验任务和规则是否存在
        AiTaskInfo existAiTaskManageInfo = validateAndGetTaskInfo(taskNo);
        if (existAiTaskManageInfo == null) {
            return AiTaskManagerCreatedResp.builder().result(false).failReason("未查询到有效任务").build();
        }

        AiTaskExecuteRule existTaskRule = validateAndGetTaskRule(taskNo);
        if (existTaskRule == null) {
            return AiTaskManagerCreatedResp.builder().result(false).failReason("未查询到有效规则").build();
        }

        // 2. 准备编辑数据
        EditTaskContext context = prepareEditContext(aiTaskManageEditReq, existAiTaskManageInfo, existTaskRule);

        // 3. 校验任务名称和日期
        AiTaskManagerCreatedResp validationResult = validateEditRequest(context, existAiTaskManageInfo.getTaskName());
        if (validationResult != null) {
            return validationResult;
        }

        // 4. 更新任务基础信息
        updateTaskBasicInfo(existAiTaskManageInfo, context);

        // 5. 删除旧的任务对象，创建新的任务对象并处理权限
        List<DataAuthorizationCreateReq> newAuthReqs = handleTaskObjects(context, existAiTaskManageInfo);

        // 6. 批量赋予新权限
        if (CollectionUtils.isNotEmpty(newAuthReqs)) {
            log.info("任务编辑-准备赋予{}个对象权限", newAuthReqs.size());
            batchPushAuthorizations(newAuthReqs);
        }

        // 7. 更新任务执行规则
        updateTaskExecuteRule(existTaskRule, aiTaskManageEditReq);

        return regenerateBatches(existAiTaskManageInfo, existTaskRule);

        // 8. 如果时间变更，重新生成批次
//        if (context.generateBatchFlag) {
//            return regenerateBatches(existAiTaskManageInfo, existTaskRule);
//        }
//
//        // 9. 时间未变更，返回现有批次信息
//        return buildResponseWithExistingBatches(existAiTaskManageInfo.getTaskNo());
    }

    /**
     * 校验并获取任务信息
     */
    private AiTaskInfo validateAndGetTaskInfo(String taskNo) {
        Condition<AiTaskInfo> condition = new Condition<>(AiTaskInfo.class);
        condition.and().andEqual(AiTaskInfo::getTaskNo, taskNo);
        AiTaskInfo taskInfo = aiTaskInfoMapper.findOne(condition);

        if (Objects.isNull(taskInfo)) {
            log.warn("任务编号[{}]未查询到有效任务", taskNo);
            return null;
        }

        if (!(AiTaskStatusEnum.WAIT.getCode() == taskInfo.getStatus().intValue())
                && !(AiTaskStatusEnum.SUSPENDED.getCode() == taskInfo.getStatus().intValue())) {
            log.warn("任务编号[{}]状态有误无法更新", taskNo);
            return null;
        }

        return taskInfo;
    }

    /**
     * 校验并获取任务规则
     */
    private AiTaskExecuteRule validateAndGetTaskRule(String taskNo) {
        Condition<AiTaskExecuteRule> ruleCondition = new Condition<>(AiTaskExecuteRule.class);
        ruleCondition.and().andEqual(AiTaskExecuteRule::getTaskNo, taskNo);
        AiTaskExecuteRule taskRule = aiTaskExecuteRuleMapper.findOne(ruleCondition);

        if (Objects.isNull(taskRule)) {
            log.warn("任务编号[{}]未查询到有效规则信息", taskNo);
        }

        return taskRule;
    }

    /**
     * 准备编辑上下文
     */
    private EditTaskContext prepareEditContext(AiTaskManageEditReq req, AiTaskInfo existTaskInfo, AiTaskExecuteRule existRule) {
        EditTaskContext context = new EditTaskContext();

        context.taskNo = req.getTaskNo();
        context.editTaskName = req.getTaskName();
        context.editAiBotId = req.getAiBotId();
        context.oldAiBotId = existRule.getExecuteCode();
        context.editExecutorType = req.getTaskObject();
        context.oldExecutorType = existTaskInfo.getExecutorType();
        context.editEmployeeList = req.getEmployeeList();
        context.editOrganizationList = req.getOrganizationList();
        context.editStartTime = req.getValidityStartTime();
        context.editEndTime = adjustEndTimeTo235959(req.getValidityEndTime());

        // 判断是否需要重新生成批次
        context.generateBatchFlag = !context.editStartTime.equals(existTaskInfo.getStartTime())
                || !context.editEndTime.equals(existTaskInfo.getEndTime());

        // 判断机器人ID或任务对象类型是否变更
        context.aiBotIdChanged = !context.editAiBotId.equals(context.oldAiBotId);
        context.executorTypeChanged = !context.editExecutorType.equals(context.oldExecutorType);

        // 查询旧的任务对象列表
        Condition<AiTaskObject> oldObjectCondition = new Condition<>(AiTaskObject.class);
        oldObjectCondition.and().andEqual(AiTaskObject::getTaskNo, context.taskNo);
        context.oldTaskObjects = aiTaskObjectMapper.findAllByCondition(oldObjectCondition);

        return context;
    }

    /**
     * 将结束时间调整为当天的23:59:59
     */
    private Date adjustEndTimeTo235959(Date endTime) {
        Calendar endTimeCal = Calendar.getInstance();
        endTimeCal.setTime(endTime);
        endTimeCal.set(Calendar.HOUR_OF_DAY, 23);
        endTimeCal.set(Calendar.MINUTE, 59);
        endTimeCal.set(Calendar.SECOND, 59);
//        endTimeCal.set(Calendar.MILLISECOND, 999);
        return endTimeCal.getTime();
    }

    /**
     * 校验编辑请求
     */
    private AiTaskManagerCreatedResp validateEditRequest(EditTaskContext context, String originalTaskName) {
        // 校验日期有效性
        if (context.generateBatchFlag) {
            List<String> validResult = validateTaskDates(context.editStartTime, context.editEndTime);
            if (CollectionUtils.isNotEmpty(validResult)) {
                log.warn("有效期填写有误，更新失败，editStartTime：{}，editEndTime：{}", context.editStartTime, context.editEndTime);
                return AiTaskManagerCreatedResp.builder().result(false).failReason("有效期填写有误").build();
            }
        }

        // 校验任务名称是否与其他任务重复
        if (!context.editTaskName.equals(originalTaskName)) {
            Condition<AiTaskInfo> tempCondition = new Condition<>(AiTaskInfo.class);
            tempCondition.and().andEqual(AiTaskInfo::getTaskName, context.editTaskName);
            AiTaskInfo otherAiTaskManageInfo = aiTaskInfoMapper.findOne(tempCondition);
            if (Objects.nonNull(otherAiTaskManageInfo)) {
                log.warn("任务名称[{}]已存在，更新任务失败", context.editTaskName);
                return AiTaskManagerCreatedResp.builder().result(false).failReason("任务名称已存在").build();
            }
        }

        return null;
    }

    /**
     * 更新任务基础信息
     */
    private void updateTaskBasicInfo(AiTaskInfo taskInfo, EditTaskContext context) {
        taskInfo.setTaskName(context.editTaskName);
        taskInfo.setExecutorType(context.editExecutorType);

        if (context.generateBatchFlag) {
            taskInfo.setStartTime(context.editStartTime);
            taskInfo.setEndTime(context.editEndTime);
        }

        // 更新修改人信息
        String currentUserId = ParameterThreadLocal.getUid();
        taskInfo.setUpdatedBy(currentUserId);
        taskInfo.setUpdatedByName(ParameterThreadLocal.getName());
        taskInfo.setUpdatedAt(new Date());
        aiTaskInfoMapper.updateByPrimaryKey(taskInfo);
    }

    /**
     * 处理任务对象（删除旧的，创建新的，处理权限）
     */
    private List<DataAuthorizationCreateReq> handleTaskObjects(EditTaskContext context, AiTaskInfo taskInfo) {
        // 删除旧的任务对象
        Condition<AiTaskObject> deleteCondition = new Condition<>(AiTaskObject.class);
        deleteCondition.and().andEqual(AiTaskObject::getTaskNo, taskInfo.getTaskNo());
        aiTaskObjectMapper.delete(deleteCondition);

        List<DataAuthorizationCreateReq> newAuthReqs = new ArrayList<>();
        AiBotAuthConfig aiBotAuthConfig = configs.getAiBotAuthConfig();

        // 根据执行者类型创建任务对象
        if (context.editExecutorType == 1) {
            handleUserTaskObjects(context, taskInfo, aiBotAuthConfig, newAuthReqs);
        } else if (context.editExecutorType == 2) {
            handleOrgTaskObjects(context, taskInfo, aiBotAuthConfig, newAuthReqs);
        }

        return newAuthReqs;
    }

    /**
     * 处理用户类型的任务对象
     */
    private void handleUserTaskObjects(EditTaskContext context, AiTaskInfo taskInfo,
                                       AiBotAuthConfig aiBotAuthConfig, List<DataAuthorizationCreateReq> newAuthReqs) {
        List<AiTaskObject> aiTaskObjects = new ArrayList<>();

        // 获取旧的用户ID集合
        Set<String> oldUserIds = context.oldTaskObjects.stream()
                .map(AiTaskObject::getObjectId)
                .collect(Collectors.toSet());

        context.editEmployeeList.forEach(item -> {
            AiTaskObject aiTaskObject = AiTaskObject.builder()
                    .createdBy(ParameterThreadLocal.getUid())
                    .updatedBy(ParameterThreadLocal.getUid())
                    .tenant(taskInfo.getTenant())
                    .taskNo(taskInfo.getTaskNo())
                    .objectId(item.getUserId())
                    .objectName(item.getUserName())
                    .build();
            aiTaskObjects.add(aiTaskObject);

            // 需要赋权的情况：机器人ID变更、任务对象类型变更、新增用户
            boolean needAuth = context.aiBotIdChanged || context.executorTypeChanged || !oldUserIds.contains(item.getUserId());

            if (needAuth) {
                addUserAiBotAuthorizationForEdit(newAuthReqs, item, aiBotAuthConfig, context.editAiBotId);
            }
        });

        aiTaskObjectMapper.saveAllByHints(aiTaskObjects, null);
    }

    /**
     * 处理组织类型的任务对象
     */
    private void handleOrgTaskObjects(EditTaskContext context, AiTaskInfo taskInfo,
                                      AiBotAuthConfig aiBotAuthConfig, List<DataAuthorizationCreateReq> newAuthReqs) {
        List<AiTaskObject> aiTaskObjects = new ArrayList<>();

        // 获取旧的组织ID集合
        Set<String> oldOrgIds = context.oldTaskObjects.stream()
                .map(AiTaskObject::getObjectId)
                .collect(Collectors.toSet());

        context.editOrganizationList.forEach(item -> {
            AiTaskObject aiTaskObject = AiTaskObject.builder()
                    .createdBy(ParameterThreadLocal.getUid())
                    .updatedBy(ParameterThreadLocal.getUid())
                    .tenant(taskInfo.getTenant())
                    .taskNo(taskInfo.getTaskNo())
                    .objectId(item.getOrgId())
                    .objectName(item.getOrgName())
                    .build();
            aiTaskObjects.add(aiTaskObject);

            // 需要赋权的情况：机器人ID变更、任务对象类型变更、新增组织
            boolean needAuth = context.aiBotIdChanged || context.executorTypeChanged || !oldOrgIds.contains(item.getOrgId());

            if (needAuth) {
                addOrgAiBotAuthorizationForEdit(newAuthReqs, item, aiBotAuthConfig, context.editAiBotId);
            }
        });

        aiTaskObjectMapper.saveAllByHints(aiTaskObjects, null);
    }

    /**
     * 更新任务执行规则
     */
    private void updateTaskExecuteRule(AiTaskExecuteRule taskRule, AiTaskManageEditReq req) {
        AiTaskManageEditReq.FinishRuleInfo finishRuleInfo = req.getFinishRuleInfo();

        taskRule.setExecuteCode(req.getAiBotId());
        taskRule.setHolidayFlag(req.isHolidayFlag() ? 1 : 2);
        taskRule.setTotalScoreConfig(finishRuleInfo.getTotalScore() == null ? -1 : finishRuleInfo.getTotalScore());
        taskRule.setStartTime(finishRuleInfo.getStartTime());
        taskRule.setEndTime(finishRuleInfo.getEndTime());
        taskRule.setFinishTime(finishRuleInfo.getFinishTimes());

        aiTaskExecuteRuleMapper.updateByPrimaryKey(taskRule);
    }

    /**
     * 重新生成批次
     */
    private AiTaskManagerCreatedResp regenerateBatches(AiTaskInfo taskInfo, AiTaskExecuteRule taskRule) {
        // 1. 查询并删除待开始和暂停中的批次
        List<AiTaskBatch> batchesToDelete = queryBatchesToDelete(taskInfo.getTaskNo());

        // 2. 删除批次明细并通知下游
        List<String> deleteTaskRecordNos = deleteBatchRecords(batchesToDelete);

        // 3. 通知AI引擎删除明细
        if (CollectionUtils.isNotEmpty(deleteTaskRecordNos)) {
            notifyAiEngineToDeleteRecords(deleteTaskRecordNos);
        }

        // 4. 删除批次记录
        if (CollectionUtils.isNotEmpty(batchesToDelete)) {
            deleteBatches(taskInfo.getTaskNo());
        }

        // 5. 生成新的批次
        List<AiTaskBatch> aiTaskBatches = batchCreate(taskRule, taskInfo, 2);

        return AiTaskManagerCreatedResp.builder()
                .result(Boolean.TRUE)
                .batchSuccessNum(aiTaskBatches.size())
                .batchRecentInvokeTime(CollectionUtils.isEmpty(aiTaskBatches) ? "-" :
                        DateUtils.convert2Str(aiTaskBatches.get(0).getStartTime(), DateUtils.YMDHMS2))
                .build();
    }

    /**
     * 查询需要删除的批次
     */
    private List<AiTaskBatch> queryBatchesToDelete(String taskNo) {
        Condition<AiTaskBatch> deleteCondition = new Condition<>(AiTaskBatch.class);
        deleteCondition.and().andEqual(AiTaskBatch::getTaskNo, taskNo);
        List<Integer> statusList = new ArrayList<>();
        statusList.add(AiTaskStatusEnum.SUSPENDED.getCode());
        statusList.add(AiTaskStatusEnum.WAIT.getCode());
        deleteCondition.and().andIn(AiTaskBatch::getStatus, statusList);

        List<AiTaskBatch> batchesToDelete = aiTaskBatchMapper.findAllByCondition(deleteCondition);
        log.info("任务编辑，查询到{}个待删除批次（待开始/暂停中），taskNo：{}",
                CollectionUtils.isNotEmpty(batchesToDelete) ? batchesToDelete.size() : 0, taskNo);

        return batchesToDelete;
    }

    /**
     * 删除批次明细记录
     */
    private List<String> deleteBatchRecords(List<AiTaskBatch> batchesToDelete) {
        List<String> deleteTaskRecordNos = new ArrayList<>();

        if (CollectionUtils.isNotEmpty(batchesToDelete)) {
            for (AiTaskBatch batch : batchesToDelete) {
                if (batch.getDetailFlag() != null && batch.getDetailFlag().intValue() == 1) {
                    Condition<AiTaskRecord> recordCondition = new Condition<>(AiTaskRecord.class);
                    recordCondition.and().andEqual(AiTaskRecord::getBatchNo, batch.getBatchNo());
                    List<AiTaskRecord> records = aiTaskRecordMapper.findAllByCondition(recordCondition);

                    if (CollectionUtils.isNotEmpty(records)) {
                        deleteTaskRecordNos.addAll(records.stream()
                                .map(AiTaskRecord::getRecordNo)
                                .collect(Collectors.toList()));

                        aiTaskRecordMapper.delete(recordCondition);
                        log.info("任务编辑，删除批次[{}]的{}条明细记录", batch.getBatchNo(), records.size());
                    }
                }
            }
        }

        return deleteTaskRecordNos;
    }

    /**
     * 通知AI引擎删除明细
     */
    private void notifyAiEngineToDeleteRecords(List<String> deleteTaskRecordNos) {
        AiRobotTaskBatchOperateReq operateReq = AiRobotTaskBatchOperateReq.builder()
                .deleteTaskRecordNos(deleteTaskRecordNos)
                .build();
        try {
            aiTaskFeignClient.batchOperateAiTask(operateReq);
            log.info("任务编辑，通知AI引擎删除{}条明细", deleteTaskRecordNos.size());
        } catch (Exception e) {
            log.error("任务编辑，调用AI引擎删除明细失败", e);
            throw new RuntimeException("通知AI引擎删除明细失败", e);
        }
    }

    /**
     * 删除批次
     */
    private void deleteBatches(String taskNo) {
        Condition<AiTaskBatch> deleteCondition = new Condition<>(AiTaskBatch.class);
        deleteCondition.and().andEqual(AiTaskBatch::getTaskNo, taskNo);
        List<Integer> statusList = new ArrayList<>();
        statusList.add(AiTaskStatusEnum.SUSPENDED.getCode());
        statusList.add(AiTaskStatusEnum.WAIT.getCode());
        deleteCondition.and().andIn(AiTaskBatch::getStatus, statusList);

        int deletedCount = aiTaskBatchMapper.delete(deleteCondition);
        log.info("任务编辑，删除{}个批次记录，taskNo：{}", deletedCount, taskNo);
    }

    /**
     * 构建包含现有批次信息的响应
     */
    private AiTaskManagerCreatedResp buildResponseWithExistingBatches(String taskNo) {
        Condition<AiTaskBatch> condition = new Condition<>(AiTaskBatch.class);
        condition.and().andEqual(AiTaskBatch::getTaskNo, taskNo);
        List<AiTaskBatch> existingBatches = aiTaskBatchMapper.findAllByConditionHints(
                condition, new Hints<>().addSort("start_time", Direction.ASC));

        return AiTaskManagerCreatedResp.builder()
                .result(true)
                .batchSuccessNum(existingBatches.size())
                .batchRecentInvokeTime(CollectionUtils.isEmpty(existingBatches) ? "" :
                        DateUtils.convert2Str(existingBatches.get(0).getStartTime(), DateUtils.YMDHMS2))
                .build();
    }

    /**
     * 编辑任务上下文
     */
    private static class EditTaskContext {
        String taskNo;
        String editTaskName;
        String editAiBotId;
        String oldAiBotId;
        Integer editExecutorType;
        Integer oldExecutorType;
        List<AiTaskManageEditReq.Employee> editEmployeeList;
        List<AiTaskManageEditReq.Organization> editOrganizationList;
        Date editStartTime;
        Date editEndTime;
        boolean generateBatchFlag;
        boolean aiBotIdChanged;
        boolean executorTypeChanged;
        List<AiTaskObject> oldTaskObjects;
    }


    /**
     * 测试任务创建
     *
     * @param aiRobotBaseInfo    机器人基础信息
     * @param aiRobotVersionInfo 机器人版本信息
     * @return 创建成功
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void createTestTask(AiRobotBaseInfo aiRobotBaseInfo, AiRobotVersionInfo aiRobotVersionInfo) {
        //检查这个人下面是不是已有此版本任务
        Condition<AiTaskRecord> condition = new Condition<>(AiTaskRecord.class);
        condition.and().andEqual(AiTaskRecord::getObjectId, ParameterThreadLocal.getUid())
                .andEqual(AiTaskRecord::getStatus, AiTaskDetailEnum.IN_OPERATION.getCode())
                .andEqual(AiTaskRecord::getIsDeleted, DeletedEnum.VALID.getCode());
        List<AiTaskRecord> records = aiTaskRecordMapper.findAllByCondition(condition);
        if (CollectionUtils.isNotEmpty(records)) {
            Set<String> taskNos = records.stream().map(AiTaskRecord::getTaskNo).collect(Collectors.toSet());
            Condition<AiTaskInfo> taskInfoCondition = new Condition<>(AiTaskInfo.class);
            taskInfoCondition.and().andIn(AiTaskInfo::getTaskNo, taskNos);
            List<AiTaskInfo> taskInfos = aiTaskInfoMapper.findAllByCondition(taskInfoCondition);
            Map<String, AiTaskInfo> taskInfoMap = taskInfos.stream().collect(Collectors.toMap(AiTaskInfo::getTaskNo, taskInfo -> taskInfo, (taskInfo, taskInfo2) -> taskInfo));
            for (AiTaskRecord record : records) {
                if (taskInfoMap.containsKey(record.getTaskNo()) && Objects.equals(taskInfoMap.get(record.getTaskNo()).getTestFlag(), AiChatTaskTestFlagEnum.TEST.getCode())) {
                    if (StringUtils.isNotEmpty(record.getTaskExecuteRuleSnapshot())) {
                        AiRobotTestChatReq testChatReq = JSON.parseObject(record.getTaskExecuteRuleSnapshot(), AiRobotTestChatReq.class);
                        // 判断此版本数据
                        if (Objects.equals(testChatReq.getVersion(), aiRobotVersionInfo.getVersion())
                                && Objects.equals(testChatReq.getAiRobotId(), aiRobotBaseInfo.getAiRobotId())) {
                            log.info("测试任务已存在[{}]", testChatReq);
                            // 已有测试任务，不重新创建
                            return;
                        }
                    }
                }
            }
        }
        // 创建任务
        String testTaskName = aiRobotBaseInfo.getName() + "(版本" + aiRobotVersionInfo.getVersion() + ")";
        AiTaskInfo aiTaskManageInfo = AiTaskInfo.builder()
                .createdBy(ParameterThreadLocal.getUid())
                .updatedBy(ParameterThreadLocal.getUid())
                .tenant(aiRobotBaseInfo.getTenant())
                .taskNo(idGenerator.generateCaseIds(1).get(0))
                .taskName(testTaskName)
                .scene(aiRobotBaseInfo.getScene())
                .executorType(1)
                .startTime(null)
                .endTime(null)
                .status(AiTaskStatusEnum.IN_OPERATION.getCode())
                .taskServiceProvider(SupplierEnum.HECC.getCode())
                .testFlag(1)
                .build();
        aiTaskInfoMapper.save(aiTaskManageInfo);
        //存一下测试任务的执行人
        AiTaskObject aiTaskObject = AiTaskObject.builder()
                .createdBy(ParameterThreadLocal.getUid())
                .updatedBy(ParameterThreadLocal.getUid())
                .tenant(aiRobotBaseInfo.getTenant())
                .taskNo(aiTaskManageInfo.getTaskNo())
                .objectId(ParameterThreadLocal.getUid())
                .objectName(ParameterThreadLocal.getName())
                .build();
        aiTaskObjectMapper.save(aiTaskObject);
        //创建测试批次
        AiTaskBatch aiTaskBatch = AiTaskBatch.builder()
                .batchNo(UUID.randomUUID().toString())
                .taskNo(aiTaskManageInfo.getTaskNo())
                .startTime(null)
                .endTime(null)
                .createdBy(ParameterThreadLocal.getUid())
                .updatedBy(ParameterThreadLocal.getUid())
                .status(AiTaskBatchStatusEnum.IN_OPERATION.getCode())
                .build();
        aiTaskBatchMapper.save(aiTaskBatch);
        //创建执行规则
        AiTaskExecuteRule aiTaskExecuteRule = AiTaskExecuteRule.builder()
                .createdBy(ParameterThreadLocal.getUid())
                .updatedBy(ParameterThreadLocal.getUid())
                .taskNo(aiTaskManageInfo.getTaskNo())
                .executeCode(aiRobotBaseInfo.getAiRobotId())
                .executeServiceProvider(SupplierEnum.HECC.getCode())
                .taskType(aiRobotBaseInfo.getScene())
                .holidayFlag(2)
                .frequency(0)
                .startTime(Strings.EMPTY)
                .endTime(Strings.EMPTY)
                .totalScoreConfig(0)
                .finishTime(0)
                .build();
        aiTaskExecuteRuleMapper.save(aiTaskExecuteRule);
        String recordNo = UUID.randomUUID().toString();
        // 下发测试任务
        AiRobotTestChatReq aiRobotTestChatReq = AiRobotTestChatReq.builder()
                .aiRobotId(aiRobotBaseInfo.getAiRobotId())
                .version(aiRobotVersionInfo.getVersion())
                .taskName(aiTaskManageInfo.getTaskName())
                .tenant(aiTaskManageInfo.getTenant())
                .taskRecordNo(recordNo)
                .scene(aiTaskManageInfo.getScene())
                .businessType(aiRobotBaseInfo.getBusinessType())
                .robotVersionConfig(JSON.toJSONString(aiRobotVersionInfo))
                .robotConfig(JSON.toJSONString(aiRobotBaseInfo))
                .objectId(aiTaskObject.getObjectId())
                .objectName(aiTaskObject.getObjectName())
                .objectType(aiTaskManageInfo.getExecutorType())
                .build();
        //创建测试任务记录
        AiTaskRecord record = AiTaskRecord.builder()
                .batchNo(aiTaskBatch.getBatchNo())
                .recordNo(recordNo)
                .taskNo(aiTaskManageInfo.getTaskNo())
                .objectType(aiTaskManageInfo.getExecutorType())
                .objectId(aiTaskObject.getObjectId())
                .objectName(aiTaskObject.getObjectName())
                .tenant(aiTaskManageInfo.getTenant())
                .taskExecuteRuleSnapshot(JSON.toJSONString(aiRobotTestChatReq))
                .status(AiTaskDetailEnum.IN_OPERATION.getCode())
                .createdBy(ParameterThreadLocal.getUid())
                .updatedBy(ParameterThreadLocal.getUid())
                .build();
        aiTaskRecordMapper.save(record);
        aiTaskFeignClient.testAiRobotChat(aiRobotTestChatReq);
    }


    /**
     * 测试任务完成
     *
     * @param taskRecordNo 任务记录编号
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void updateTestTaskFinish(String taskRecordNo, Integer status) {
        Condition<AiTaskRecord> recordCondition = new Condition<>(AiTaskRecord.class);
        recordCondition.and().andEqual(AiTaskRecord::getRecordNo, taskRecordNo);
        AiTaskRecord aiTaskRecord = aiTaskRecordMapper.findOne(recordCondition);
        if (aiTaskRecord != null) {
            aiTaskRecord.setStatus(status);
            aiTaskRecord.setUpdatedBy(ParameterThreadLocal.getUid());
            aiTaskRecord.setUpdatedAt(new Date());
            aiTaskRecordMapper.updateByPrimaryKey(aiTaskRecord);

            Condition<AiTaskBatch> taskBatchCondition = new Condition<>(AiTaskBatch.class);
            taskBatchCondition.and().andEqual(AiTaskBatch::getTaskNo, aiTaskRecord.getTaskNo());
            AiTaskBatch aiTaskBatch = aiTaskBatchMapper.findOne(taskBatchCondition);
            if (aiTaskBatch != null) {
                aiTaskBatch.setStatus(AiTaskBatchStatusEnum.FINISH.getCode());
                aiTaskBatch.setUpdatedBy(ParameterThreadLocal.getUid());
                aiTaskBatch.setUpdatedAt(new Date());
                aiTaskBatchMapper.updateByPrimaryKey(aiTaskBatch);
            } else {
                log.warn("测试任务完成，批次不存在，taskNo：{}", aiTaskRecord.getTaskNo());
            }

            Condition<AiTaskInfo> taskCondition = new Condition<>(AiTaskInfo.class);
            taskCondition.and().andEqual(AiTaskInfo::getTaskNo, aiTaskRecord.getTaskNo());
            AiTaskInfo aiTaskInfo = aiTaskInfoMapper.findOne(taskCondition);
            if (aiTaskInfo != null) {
                aiTaskInfo.setStatus(AiTaskStatusEnum.OVER.getCode());
                aiTaskInfo.setUpdatedBy(ParameterThreadLocal.getUid());
                aiTaskInfo.setUpdatedAt(new Date());
                aiTaskInfoMapper.updateByPrimaryKey(aiTaskInfo);
            } else {
                log.warn("测试任务完成，任务不存在，taskNo：{}", aiTaskRecord.getTaskNo());
            }
        } else {
            log.warn("测试任务完成，记录不存在，taskRecordNo：{}", taskRecordNo);
        }
    }


    /**
     * 任务暂停
     *
     * @param taskNo 任务编号
     * @return 暂停结果
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public Boolean pause(String taskNo) {
        AiTaskInfo aiTaskManageInfo = loadAiTaskManageInfoByTaskNo(taskNo);
        if (Objects.isNull(aiTaskManageInfo)) {
            log.warn("任务编号[{}]任务不存在", taskNo);
            return Boolean.FALSE;
        }
        if (AiTaskStatusEnum.WAIT.getCode() != aiTaskManageInfo.getStatus() && AiTaskStatusEnum.IN_OPERATION.getCode() != aiTaskManageInfo.getStatus()) {
            log.warn("任务编号[{}]状态无效，无法暂停", taskNo);
            return Boolean.FALSE;
        }
        aiTaskManageInfo.setStatus(AiTaskStatusEnum.SUSPENDED.getCode());
        // 更新修改人信息
        aiTaskManageInfo.setUpdatedBy(ParameterThreadLocal.getUid());
        aiTaskManageInfo.setUpdatedByName(ParameterThreadLocal.getName());
        aiTaskManageInfo.setUpdatedAt(new Date());
        aiTaskInfoMapper.updateByPrimaryKey(aiTaskManageInfo);
        List<AiTaskBatch> aiTaskBatches = loadAiTaskBatchListByTaskNoAndStatus(taskNo, AiTaskBatchStatusEnum.WAIT.getCode());
        if (CollectionUtils.isNotEmpty(aiTaskBatches)) {
            aiTaskBatches.forEach(item -> item.setStatus(AiTaskBatchStatusEnum.SUSPENDED.getCode()));
            aiTaskBatchMapper.batchUpdateAiTaskBatchStatus(aiTaskBatches);
        }

        // 查询待开始批次下的明细记录，发送MQ通知下游
        try {
            if (CollectionUtils.isNotEmpty(aiTaskBatches)) {
                // 收集待开始批次的batchNo
                List<String> batchNos = aiTaskBatches.stream()
                        .map(AiTaskBatch::getBatchNo)
                        .collect(Collectors.toList());

                // 查询这些批次下的明细记录
                Condition<AiTaskRecord> recordCondition = new Condition<>(AiTaskRecord.class);
                recordCondition.and().andEqual(AiTaskRecord::getTaskNo, taskNo);
                recordCondition.and().andIn(AiTaskRecord::getBatchNo, batchNos);
                List<AiTaskRecord> taskRecords = aiTaskRecordMapper.findAllByCondition(recordCondition);

                if (CollectionUtils.isNotEmpty(taskRecords)) {
                    // 收集所有recordNo
                    List<String> recordNos = taskRecords.stream()
                            .map(AiTaskRecord::getRecordNo)
                            .collect(Collectors.toList());
                    log.info("任务暂停，准备发送MQ通知，任务编号[{}]，待开始批次数[{}]，明细记录数[{}]", taskNo, batchNos.size(), recordNos.size());
                    // 批量发送MQ通知
                    aiBotProducer.sendTaskPauseMsgBatch(recordNos);
                } else {
                    log.info("任务暂停，但待开始批次下未找到任务明细记录，任务编号[{}]，批次数[{}]", taskNo, batchNos.size());
                }
            } else {
                log.info("任务暂停，但未找到待开始批次，任务编号[{}]", taskNo);
            }
        } catch (Exception e) {
            log.error("任务暂停发送MQ通知失败，任务编号[{}]", taskNo, e);
            // 不影响主流程，继续返回成功
        }

        return true;
    }

    /**
     * 任务重启
     *
     * @param taskNo 任务编号
     * @return 重启结果
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public Boolean restart(String taskNo) {
        AiTaskInfo aiTaskManageInfo = loadAiTaskManageInfoByTaskNo(taskNo);
        if (Objects.isNull(aiTaskManageInfo)) {
            log.warn("任务编号[{}]任务不存在", taskNo);
            return Boolean.FALSE;
        }
        if (AiTaskStatusEnum.SUSPENDED.getCode() != aiTaskManageInfo.getStatus()) {
            log.warn("任务编号[{}]状态无效，无法重启", taskNo);
            return Boolean.FALSE;
        }
        aiTaskManageInfo.setStatus(CollectionUtils.isEmpty(validateCurrentTimeAgainstTaskDates(aiTaskManageInfo.getStartTime(), aiTaskManageInfo.getEndTime())) ? AiTaskStatusEnum.IN_OPERATION.getCode() : AiTaskStatusEnum.WAIT.getCode());
        aiTaskInfoMapper.updateByPrimaryKey(aiTaskManageInfo);

        // 查询暂停中的批次并恢复
        List<AiTaskBatch> aiTaskBatches = loadAiTaskBatchListByTaskNoAndStatus(taskNo, AiTaskBatchStatusEnum.SUSPENDED.getCode());
        if (CollectionUtils.isNotEmpty(aiTaskBatches)) {
            aiTaskBatches.forEach(item -> item.setStatus(CollectionUtils.isEmpty(validateCurrentTimeAgainstTaskDates(item.getStartTime(), item.getEndTime())) ? AiTaskBatchStatusEnum.IN_OPERATION.getCode() : AiTaskBatchStatusEnum.WAIT.getCode()));
            aiTaskBatchMapper.batchUpdateAiTaskBatchStatus(aiTaskBatches);
            log.info("任务重启，恢复{}个暂停中批次，taskNo：{}", aiTaskBatches.size(), taskNo);
        }

        // 只发送从暂停状态恢复的批次下的明细记录MQ通知
        try {
            if (CollectionUtils.isNotEmpty(aiTaskBatches)) {
                // 收集从暂停状态恢复的批次batchNo
                List<String> batchNos = aiTaskBatches.stream()
                        .map(AiTaskBatch::getBatchNo)
                        .collect(Collectors.toList());

                // 查询这些批次下的明细记录
                Condition<AiTaskRecord> recordCondition = new Condition<>(AiTaskRecord.class);
                recordCondition.and().andEqual(AiTaskRecord::getTaskNo, taskNo);
                recordCondition.and().andIn(AiTaskRecord::getBatchNo, batchNos);
                List<AiTaskRecord> taskRecords = aiTaskRecordMapper.findAllByCondition(recordCondition);

                if (CollectionUtils.isNotEmpty(taskRecords)) {
                    // 收集recordNo
                    List<String> recordNos = taskRecords.stream()
                            .map(AiTaskRecord::getRecordNo)
                            .collect(Collectors.toList());
                    log.info("任务重启，准备发送MQ通知，任务编号[{}]，从暂停恢复的批次数[{}]，明细记录数[{}]", taskNo, batchNos.size(), recordNos.size());
                    // 批量发送MQ通知
                    aiBotProducer.sendTaskRestartMsgBatch(recordNos);
                } else {
                    log.info("任务重启，从暂停恢复的批次下未找到明细记录，任务编号[{}]，批次数[{}]", taskNo, batchNos.size());
                }
            } else {
                log.info("任务重启，但未找到暂停中的批次，无需发送MQ通知，任务编号[{}]", taskNo);
            }
        } catch (Exception e) {
            log.error("任务重启发送MQ通知失败，任务编号[{}]", taskNo, e);
            // 不影响主流程，继续返回成功
        }

        return true;
    }

    private AiTaskInfo loadAiTaskManageInfoByTaskNo(String taskNo) {
        Condition<AiTaskInfo> aiTaskManageInfoCondition = new Condition<>(AiTaskInfo.class);
        aiTaskManageInfoCondition.and().andEqual(AiTaskInfo::getTaskNo, taskNo);
        return aiTaskInfoMapper.findOne(aiTaskManageInfoCondition);
    }

    private List<AiTaskBatch> loadAiTaskBatchListByTaskNoAndStatus(String taskNo, Integer status) {
        Condition<AiTaskBatch> aiTaskBatchCondition = new Condition<>(AiTaskBatch.class);
        aiTaskBatchCondition.and().andEqual(AiTaskBatch::getTaskNo, taskNo);
        aiTaskBatchCondition.and().andEqual(AiTaskBatch::getStatus, status);
        return aiTaskBatchMapper.findAllByCondition(aiTaskBatchCondition);
    }


    /**
     * 分页查询任务批次信息
     *
     * @param req 查询条件
     * @return ResultDto<PageBean < AiTaskBatchListResp>>
     */
    public PageBean<AiTaskBatchListResp> queryTaskBatchListByTaskNo(AiTaskBatchListReq req) {
        Integer pageNum = req.getPageNum() == null ? 1 : req.getPageNum();
        Integer pageSize = req.getPageSize() == null ? 10 : req.getPageSize();
        PageHelper.startPage(pageNum, pageSize);
        List<AiTaskBatchListResp> aiTaskBatchListResps = aiTaskBatchMapper.queryAiTaskBatchByCondition(req.getTaskNo());
        PageInfo<AiTaskBatchListResp> pageInfo = new PageInfo<>(aiTaskBatchListResps);
        if (CollectionUtils.isNotEmpty(aiTaskBatchListResps)) {
            PageBean<AiTaskBatchListResp> resultPage = new PageBean<>();
            resultPage.setList(pageInfo.getList());
            resultPage.setTotal(pageInfo.getTotal());
            resultPage.setPageNum(pageNum);
            resultPage.setPageSize(pageSize);
            return resultPage;
        }
        return new PageBean<>(new ArrayList<>(), 0);
    }

    /**
     * 更新待开始任务状态为运行中
     *
     * @return 更新的任务数量
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int updatePendingTasksToRunning() {
        int totalUpdatedCount = 0;
        int pageSize = 500;
        int offset = 0;
        boolean hasMore = true;
        Date currentTime = new Date();

        while (hasMore) {
            List<AiTaskInfo> pendingTasks = aiTaskInfoMapper.queryPendingTasksToStart(currentTime, offset, pageSize);

            if (CollectionUtils.isEmpty(pendingTasks)) {
                hasMore = false;
                break;
            }

            List<Long> taskIds = pendingTasks.stream()
                    .map(AiTaskInfo::getId)
                    .collect(Collectors.toList());

            int count = aiTaskInfoMapper.batchUpdateStatus(taskIds, AiTaskStatusEnum.IN_OPERATION.getCode());
            totalUpdatedCount += count;

            log.info("第{}批次：更新{}个待开始任务为运行中，任务编号：{}", offset / pageSize + 1, count,
                    pendingTasks.stream().map(AiTaskInfo::getTaskNo).collect(Collectors.joining(",")));

            if (pendingTasks.size() < pageSize) {
                hasMore = false;
            } else {
                offset += pageSize;
            }
        }

        if (totalUpdatedCount > 0) {
            log.info("更新待开始任务为运行中完成：共更新{}条", totalUpdatedCount);
        } else {
            log.info("没有需要启动的待开始任务");
        }

        return totalUpdatedCount;
    }

    /**
     * 更新运行中任务状态为已结束
     *
     * @return 更新的任务数量
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int updateRunningTasksToFinished() {
        int totalUpdatedCount = 0;
        int pageSize = 500;
        int offset = 0;
        boolean hasMore = true;
        Date currentTime = new Date();

        while (hasMore) {
            List<AiTaskInfo> runningTasks = aiTaskInfoMapper.queryRunningTasksToEnd(currentTime, offset, pageSize);

            if (CollectionUtils.isEmpty(runningTasks)) {
                hasMore = false;
                break;
            }

            List<Long> taskIds = runningTasks.stream()
                    .map(AiTaskInfo::getId)
                    .collect(Collectors.toList());

            int count = aiTaskInfoMapper.batchUpdateStatus(taskIds, AiTaskStatusEnum.OVER.getCode());
            totalUpdatedCount += count;

            log.info("第{}批次：更新{}个运行中任务为已结束，任务编号：{}", offset / pageSize + 1, count,
                    runningTasks.stream().map(AiTaskInfo::getTaskNo).collect(Collectors.joining(",")));

            if (runningTasks.size() < pageSize) {
                hasMore = false;
            } else {
                offset += pageSize;
            }
        }

        if (totalUpdatedCount > 0) {
            log.info("更新运行中任务为已结束完成：共更新{}条", totalUpdatedCount);
        } else {
            log.info("没有需要结束的运行中任务");
        }

        return totalUpdatedCount;
    }

    /**
     * 更新暂停中任务为已结束（状态3->4）
     * 如果暂停中的任务已经超过任务结束时间，则自动将状态更新为已结束
     *
     * @return 更新的任务数量
     */
    public int updateSuspendedTasksToFinished() {
        int totalUpdatedCount = 0;
        int pageSize = 500;
        int offset = 0;
        boolean hasMore = true;
        Date currentTime = new Date();

        while (hasMore) {
            List<AiTaskInfo> suspendedTasks = aiTaskInfoMapper.querySuspendedTasksToEnd(currentTime, offset, pageSize);

            if (CollectionUtils.isEmpty(suspendedTasks)) {
                hasMore = false;
                break;
            }

            List<Long> taskIds = suspendedTasks.stream()
                    .map(AiTaskInfo::getId)
                    .collect(Collectors.toList());

            int count = aiTaskInfoMapper.batchUpdateStatus(taskIds, AiTaskStatusEnum.OVER.getCode());
            totalUpdatedCount += count;

            log.info("第{}批次：更新{}个暂停中任务为已结束，任务编号：{}", offset / pageSize + 1, count,
                    suspendedTasks.stream().map(AiTaskInfo::getTaskNo).collect(Collectors.joining(",")));

            if (suspendedTasks.size() < pageSize) {
                hasMore = false;
            } else {
                offset += pageSize;
            }
        }

        if (totalUpdatedCount > 0) {
            log.info("更新暂停中任务为已结束完成：共更新{}条", totalUpdatedCount);
        } else {
            log.info("没有需要结束的暂停中任务");
        }

        return totalUpdatedCount;
    }

    /**
     * 更新待开始批次状态为运行中
     * <p>
     * 节假日批次处理：
     * 1. 如果批次是节假日批次（任务配置了节假日禁推 且 批次开始日期是节假日）
     * 2. 则直接将批次状态更新为"已完成"，跳过运行中状态
     *
     * @return 更新的批次数量
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int updatePendingBatchesToRunning() {
        int totalUpdatedToRunningCount = 0;
        int totalHolidayBatchCount = 0;
        int pageSize = 500;
        int offset = 0;
        boolean hasMore = true;
        Date currentTime = new Date();

        while (hasMore) {
            List<AiTaskBatch> pendingBatches = aiTaskBatchMapper.queryPendingBatchesToStart(currentTime, offset, pageSize);

            if (CollectionUtils.isEmpty(pendingBatches)) {
                hasMore = false;
                break;
            }

            // 分离节假日批次和普通批次
            List<Long> normalBatchIds = new ArrayList<>();
            List<Long> holidayBatchIds = new ArrayList<>();
            List<String> holidayBatchNos = new ArrayList<>();

            for (AiTaskBatch batch : pendingBatches) {
                // 判断是否为节假日批次
                if (isHolidayBatch(batch, batch.getTaskNo())) {
                    holidayBatchIds.add(batch.getId());
                    holidayBatchNos.add(batch.getBatchNo());
                } else {
                    normalBatchIds.add(batch.getId());
                }
            }

            // 处理普通批次：更新为运行中
            if (!normalBatchIds.isEmpty()) {
                int count = aiTaskBatchMapper.batchUpdateStatus(normalBatchIds, AiTaskBatchStatusEnum.IN_OPERATION.getCode());
                totalUpdatedToRunningCount += count;
                log.info("第{}批次：更新{}个待开始批次为运行中", offset / pageSize + 1, count);
            }

            // 处理节假日批次：直接标记为已完成
            if (!holidayBatchIds.isEmpty()) {
                int count = aiTaskBatchMapper.batchUpdateStatus(holidayBatchIds, AiTaskBatchStatusEnum.FINISH.getCode());
                totalHolidayBatchCount += count;
                log.info("第{}批次：跳过{}个节假日批次并标记为已完成，批次编号：{}",
                        offset / pageSize + 1, count, String.join(",", holidayBatchNos));
            }

            if (pendingBatches.size() < pageSize) {
                hasMore = false;
            } else {
                offset += pageSize;
            }
        }

        if (totalUpdatedToRunningCount > 0 || totalHolidayBatchCount > 0) {
            log.info("更新待开始批次完成：运行中{}条，节假日跳过{}条", totalUpdatedToRunningCount, totalHolidayBatchCount);
        } else {
            log.info("没有需要启动的待开始批次");
        }

        return totalUpdatedToRunningCount + totalHolidayBatchCount;
    }

    /**
     * 更新运行中批次状态（根据任务明细完成情况）
     * <p>
     * 逻辑说明：
     * 1. 节假日批次处理（周批次且整个时间跨度都在节假日范围内）：
     * - 直接标记为已完成，无需检查任务明细完成情况
     * 2. 如果当前时间 <= end_time：只要所有明细完成，就更新为已完成
     * 3. 如果当前时间 > end_time：
     * - 所有明细完成 -> 已完成
     * - 存在未完成 -> 未完成
     *
     * @return 更新的批次数量
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int updateRunningBatchesToFinished() {
        int totalFinishedCount = 0;
        int totalNoFinishedCount = 0;
        int totalHolidayBatchCount = 0;
        int pageSize = 500;
        int offset = 0;
        boolean hasMore = true;
        Date currentTime = new Date();

        while (hasMore) {
            // 查询所有运行中的批次，不限制时间
            List<AiTaskBatch> runningBatches = aiTaskBatchMapper.queryRunningBatches(offset, pageSize);

            if (CollectionUtils.isEmpty(runningBatches)) {
                hasMore = false;
                break;
            }

            log.info("开始处理第{}批次运行中批次，共{}条", offset / pageSize + 1, runningBatches.size());

            int batchFinishedCount = 0;
            int batchNoFinishedCount = 0;
            int batchHolidayCount = 0;

            for (AiTaskBatch batch : runningBatches) {
                // 优先判断是否为节假日批次（周批次且整个时间跨度都在节假日范围内）
                if (isHolidayBatch(batch, batch.getTaskNo())) {
                    // 节假日批次直接标记为已完成
                    aiTaskBatchMapper.batchUpdateStatus(Collections.singletonList(batch.getId()),
                            AiTaskBatchStatusEnum.FINISH.getCode());
                    log.info("批次[{}]是节假日批次（整个时间跨度都在节假日范围内），直接标记为已完成", batch.getBatchNo());
                    batchHolidayCount++;
                    continue;
                }

                AiTaskRecordMapper.RecordStatusCount statusCount = aiTaskRecordMapper.countRecordStatusByBatchNo(batch.getBatchNo());

                if (statusCount == null || statusCount.getTotalCount() == null || statusCount.getTotalCount() == 0) {
                    log.warn("批次[{}]没有关联的任务明细记录，跳过", batch.getBatchNo());
                    continue;
                }

                boolean isExpired = currentTime.after(batch.getEndTime());

                // 判断是否所有明细都已完成
                if (statusCount.isAllFinished()) {
                    // 所有明细都完成，批次状态改为已完成
                    aiTaskBatchMapper.batchUpdateStatus(Collections.singletonList(batch.getId()),
                            AiTaskBatchStatusEnum.FINISH.getCode());
                    log.info("批次[{}]所有明细已完成({}/{}),{}，更新为已完成状态",
                            batch.getBatchNo(), statusCount.getFinishCount(), statusCount.getTotalCount(),
                            isExpired ? "已到期" : "未到期");
                    batchFinishedCount++;
                } else if (isExpired) {
                    // 已到期但存在未完成的明细，批次状态改为未完成
                    aiTaskBatchMapper.batchUpdateStatus(Collections.singletonList(batch.getId()),
                            AiTaskBatchStatusEnum.NO_FINISH.getCode());
                    log.info("批次[{}]已到期且存在未完成明细({}/{}),更新为未完成状态",
                            batch.getBatchNo(), statusCount.getFinishCount(), statusCount.getTotalCount());
                    batchNoFinishedCount++;
                }
                // 如果未到期且存在未完成明细，则保持运行中状态，不做处理
            }

            totalHolidayBatchCount += batchHolidayCount;

            totalFinishedCount += batchFinishedCount;
            totalNoFinishedCount += batchNoFinishedCount;

            log.info("第{}批次处理完成：已完成{}个，未完成{}个", offset / pageSize + 1, batchFinishedCount, batchNoFinishedCount);

            if (runningBatches.size() < pageSize) {
                hasMore = false;
            } else {
                offset += pageSize;
            }
        }

        log.info("更新运行中批次完成：已完成{}个，未完成{}个", totalFinishedCount, totalNoFinishedCount);
        return totalFinishedCount + totalNoFinishedCount;
    }

    /**
     * 更新暂停中批次状态（根据任务明细完成情况）
     *
     * @return 更新的批次数量
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int updateSuspendedBatchesToFinished() {
        int totalFinishedCount = 0;
        int totalNoFinishedCount = 0;
        int pageSize = 500;
        int offset = 0;
        boolean hasMore = true;
        Date currentTime = new Date();

        while (hasMore) {
            List<AiTaskBatch> suspendedBatches = aiTaskBatchMapper.querySuspendedBatchesToEnd(currentTime, offset, pageSize);

            if (CollectionUtils.isEmpty(suspendedBatches)) {
                hasMore = false;
                break;
            }

            log.info("开始处理第{}批次暂停中批次，共{}条", offset / pageSize + 1, suspendedBatches.size());

            int batchFinishedCount = 0;
            int batchNoFinishedCount = 0;

            for (AiTaskBatch batch : suspendedBatches) {
                AiTaskRecordMapper.RecordStatusCount statusCount = aiTaskRecordMapper.countRecordStatusByBatchNo(batch.getBatchNo());

                if (statusCount == null || statusCount.getTotalCount() == null || statusCount.getTotalCount() == 0) {
                    log.warn("批次[{}]没有关联的任务明细记录且已到期，更新状态为已完成", batch.getBatchNo());
                    aiTaskBatchMapper.batchUpdateStatus(Collections.singletonList(batch.getId()),
                            AiTaskBatchStatusEnum.FINISH.getCode());
                    batchFinishedCount++;
                    continue;
                }

                // 判断是否所有明细都已完成
                if (statusCount.isAllFinished()) {
                    // 所有明细都完成，批次状态改为已完成
                    aiTaskBatchMapper.batchUpdateStatus(Collections.singletonList(batch.getId()),
                            AiTaskBatchStatusEnum.FINISH.getCode());
                    log.info("暂停批次[{}]所有明细已完成({}/{}),更新为已完成状态",
                            batch.getBatchNo(), statusCount.getFinishCount(), statusCount.getTotalCount());
                    batchFinishedCount++;
                } else {
                    // 存在未完成的明细，批次状态改为未完成
                    aiTaskBatchMapper.batchUpdateStatus(Collections.singletonList(batch.getId()),
                            AiTaskBatchStatusEnum.NO_FINISH.getCode());
                    log.info("暂停批次[{}]存在未完成明细({}/{}),更新为未完成状态",
                            batch.getBatchNo(), statusCount.getFinishCount(), statusCount.getTotalCount());
                    batchNoFinishedCount++;
                }
            }

            totalFinishedCount += batchFinishedCount;
            totalNoFinishedCount += batchNoFinishedCount;

            log.info("第{}批次处理完成：已完成{}个，未完成{}个", offset / pageSize + 1, batchFinishedCount, batchNoFinishedCount);

            if (suspendedBatches.size() < pageSize) {
                hasMore = false;
            } else {
                offset += pageSize;
            }
        }

        log.info("更新暂停中批次完成：已完成{}个，未完成{}个", totalFinishedCount, totalNoFinishedCount);
        return totalFinishedCount + totalNoFinishedCount;
    }

    /**
     * 更新运行中任务明细状态（根据完成规则判断）
     * <p>
     * 逻辑说明：
     * 1. 查询所有运行中的任务明细（status=1）
     * 2. 根据任务规则的频次类型判断完成情况：
     * - 日批次（frequency=1）：检查今天规则时间范围内（HH:mm:ss）的执行情况
     * - 周批次（frequency=2）：检查批次时间范围内的执行情况
     * 3. 完成条件（任一达标即可，更新status=2）：
     * - 完成次数 >= finishTime OR 最高得分 >= totalScoreConfig
     * 4. 未完成判断（时间到期 + 未达标）：
     * - 未完成原因：如果时间到期时批次状态为暂停，原因为"任务暂停"，否则为"有效期到期"
     *
     * @return 更新的明细数量
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int updateRunningRecordsToFinished() {
        int totalCompletedCount = 0;
        int totalNoFinishCount = 0;
        int pageSize = 500;
        int offset = 0;
        boolean hasMore = true;
        Date currentTime = new Date();

        // 用于缓存已查询的批次信息，避免重复查询
        Map<String, AiTaskBatch> batchCache = new HashMap<>();

        while (hasMore) {
            // 分页查询所有运行中的任务明细
            List<AiTaskRecord> runningRecords = aiTaskRecordMapper.queryRunningRecords(offset, pageSize);

            if (CollectionUtils.isEmpty(runningRecords)) {
                hasMore = false;
                break;
            }

            log.info("开始处理第{}批次运行中任务明细，共{}条", offset / pageSize + 1, runningRecords.size());

            int batchCompletedCount = 0;
            int batchNoFinishCount = 0;

            for (AiTaskRecord record : runningRecords) {
                try {
                    String batchNo = record.getBatchNo();
                    String recordNo = record.getRecordNo();

                    // 从快照中解析执行规则
                    AiTaskExecuteRule rule = null;
                    if (StringUtils.isNotEmpty(record.getTaskExecuteRuleSnapshot())) {
                        try {
                            rule = JSON.parseObject(record.getTaskExecuteRuleSnapshot(), AiTaskExecuteRule.class);
                        } catch (Exception e) {
                            log.error("解析任务执行规则快照失败, recordNo: {}, snapshot: {}", recordNo, record.getTaskExecuteRuleSnapshot(), e);
                        }
                    }

                    if (rule == null) {
                        log.warn("任务明细[{}]未找到执行规则快照，跳过", recordNo);
                        continue;
                    }

                    // 获取批次信息（带缓存）
                    AiTaskBatch batch = batchCache.computeIfAbsent(batchNo, key -> {
                        Condition<AiTaskBatch> batchCondition = new Condition<>(AiTaskBatch.class);
                        batchCondition.and().andEqual(AiTaskBatch::getBatchNo, batchNo);
                        return aiTaskBatchMapper.findOne(batchCondition);
                    });

                    if (batch == null) {
                        log.warn("任务明细[{}]未找到批次信息，跳过", recordNo);
                        continue;
                    }

                    // 根据频次类型确定时间范围
                    Date startTime;
                    Date endTime;

                    if (rule.getFrequency() == 1) {
                        // 日批次：使用批次表的开始和结束时间
                        startTime = batch.getStartTime();
                        endTime = batch.getEndTime();
                    } else if (rule.getFrequency() == 2) {
                        // 周批次：使用批次的完整时间范围
                        startTime = batch.getStartTime();
                        endTime = batch.getEndTime();
                    } else {
                        log.warn("任务明细[{}]频次类型未知: {}", recordNo, rule.getFrequency());
                        continue;
                    }

                    // 查询时间范围内的执行日志统计
                    AiTaskRecordLogMapper.RecordLogStatistics statistics =
                            aiTaskRecordLogMapper.countByRecordNoAndTimeRange(recordNo, startTime);

                    // 获取统计数据（双重保护，既判断对象为空，也判断字段为空）
                    Integer totalCount = (statistics != null && statistics.getTotalCount() != null) ? statistics.getTotalCount() : 0;
                    Integer maxScore = (statistics != null && statistics.getMaxScore() != null) ? statistics.getMaxScore() : 0;
                    Integer requiredFinishTimes = rule.getFinishTime();
                    Integer requiredScore = rule.getTotalScoreConfig();

                    // 判断是否达标（使用安全的比较，totalCount和maxScore已经保证不为null）
                    boolean timesReached = (totalCount >= requiredFinishTimes);

                    // 判断分数是否配置
                    // 当 totalScoreConfig 为 null 或 -1 时，表示没有配置分数要求
                    boolean scoreConfigured = (requiredScore != null && requiredScore >= 0);
                    boolean scoreReached = scoreConfigured && (maxScore >= requiredScore);

                    // 判断是否已过期
                    boolean isExpired = currentTime.after(endTime);

                    // 完成条件：必须存在执行记录（totalCount > 0）且满足以下条件之一：
                    // 1. 没有配置分数要求：只需次数达标
                    // 2. 配置了分数要求：次数达标 OR 分数达标
                    boolean isCompleted = totalCount > 0 && (!scoreConfigured ? timesReached : (timesReached || scoreReached));

                    if (isCompleted) {
                        // 更新状态为已完成（不更新isStandards，由单独的job处理）
                        int updated = aiTaskRecordMapper.batchUpdateRecordStatus(
                                Collections.singletonList(record.getId()),
                                AiTaskDetailEnum.FINISH.getCode(),  // 已完成
                                null,  // 不设置失败原因
                                null);  // 不更新是否达标，由单独的job处理

                        if (updated > 0) {
                            batchCompletedCount++;
                            String scoreInfo = scoreConfigured
                                    ? String.format("最高得分=%d/%d（%s）", maxScore, requiredScore, scoreReached ? "达标" : "未达标")
                                    : "最高得分=不考核";
                            log.info("任务明细[{}]满足完成条件：完成次数={}/{}（{}），{}，频次类型={}",
                                    recordNo, totalCount, requiredFinishTimes, timesReached ? "达标" : "未达标",
                                    scoreInfo,
                                    rule.getFrequency() == 1 ? "日" : "周");

                            // 发送状态变更MQ消息
                            try {
                                AiTaskRecordStatusChangeBo statusChangeBo = AiTaskRecordStatusChangeBo.builder()
                                        .taskRecordNo(recordNo)
                                        .uid(record.getObjectId())
                                        .status(AiTaskDetailEnum.FINISH.getCode())
                                        .build();
                                aiBotProducer.sendStatusChangeMsg(statusChangeBo);
                            } catch (Exception mqEx) {
                                log.error("发送任务明细状态变更MQ消息失败, recordNo={}", recordNo, mqEx);
                            }
                        }
                    } else if (isExpired) {
                        // 未完成：有效期到期
                        // 判断未完成原因：如果时间到期时任务是暂停状态，原因为"任务暂停"，否则为"有效期到期"
                        boolean isSuspended = (batch.getStatus() == AiTaskBatchStatusEnum.SUSPENDED.getCode());
                        String failReason = isSuspended ? "任务暂停" : "有效期到期";

                        int updated = aiTaskRecordMapper.batchUpdateRecordStatus(
                                Collections.singletonList(record.getId()),
                                AiTaskDetailEnum.NO_FINISH.getCode(),  // 未完成
                                failReason,
                                2);  // 未达标

                        if (updated > 0) {
                            batchNoFinishCount++;
                            String scoreInfo = scoreConfigured
                                    ? String.format("最高得分=%d/%d", maxScore, requiredScore)
                                    : "最高得分=不考核";
                            log.info("任务明细[{}]标记为未完成：完成次数={}/{}，{}，原因={}",
                                    recordNo, totalCount, requiredFinishTimes, scoreInfo, failReason);

                            // 发送状态变更MQ消息
                            try {
                                AiTaskRecordStatusChangeBo statusChangeBo = AiTaskRecordStatusChangeBo.builder()
                                        .taskRecordNo(recordNo)
                                        .uid(record.getObjectId())
                                        .status(AiTaskDetailEnum.NO_FINISH.getCode())
                                        .build();
                                aiBotProducer.sendStatusChangeMsg(statusChangeBo);
                            } catch (Exception mqEx) {
                                log.error("发送任务明细状态变更MQ消息失败, recordNo={}", recordNo, mqEx);
                            }
                        }
                    }
                    // 如果未达标且未过期也未暂停，则保持运行中状态，不做处理

                } catch (Exception e) {
                    log.error("处理任务明细[{}]时发生异常", record.getRecordNo(), e);
                }
            }

            totalCompletedCount += batchCompletedCount;
            totalNoFinishCount += batchNoFinishCount;

            log.info("第{}批次处理完成：已完成{}条，未完成{}条", offset / pageSize + 1, batchCompletedCount, batchNoFinishCount);

            // 只有当本批次没有任何记录状态变更时才递增offset
            int updatedInThisBatch = batchCompletedCount + batchNoFinishCount;
            if (runningRecords.size() < pageSize) {
                hasMore = false;
            } else if (updatedInThisBatch == 0) {
                offset += pageSize;
            }
            // 如果有记录被更新，保持offset不变，继续从当前位置查询
        }

        log.info("更新运行中任务明细完成：共处理，已完成{}条，未完成{}条", totalCompletedCount, totalNoFinishCount);
        return totalCompletedCount + totalNoFinishCount;
    }

    /**
     * 刷新任务明细的达标情况
     * <p>
     * 逻辑说明：
     * 1. 分页查询运行中或已完成但未达标的任务明细（status=1或2，且is_standards!=1）
     * 2. 对每条明细，查询其最高得分（不限时间范围）
     * 3. 判断是否达标：最高得分 >= totalScoreConfig
     * 4. 更新isStandards字段：1=已达标，2=未达标
     * 5. 即使任务状态已经是已完成，如果后续有新的更高分数评分，也可以更新达标情况
     * 6. 采用分页处理，避免一次性加载大量数据
     *
     * @return 更新的明细数量
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public int refreshRecordStandards() {
        int totalUpdatedCount = 0;
        int pageSize = 500; // 每页500条
        int offset = 0;
        boolean hasMore = true;
        Date currentTime = new Date();

        // 用于缓存已查询的批次信息，避免重复查询
        Map<String, AiTaskBatch> batchCache = new HashMap<>();

        while (hasMore) {
            // 分页查询需要刷新达标情况的任务明细
            List<AiTaskRecord> records = aiTaskRecordMapper.queryRecordsNeedStandardsRefresh(offset, pageSize);

            if (CollectionUtils.isEmpty(records)) {
                hasMore = false;
                break;
            }

            log.info("开始处理第{}批次，共{}条记录", offset / pageSize + 1, records.size());

            int batchUpdatedCount = 0;

            for (AiTaskRecord record : records) {
                try {
                    String batchNo = record.getBatchNo();
                    String recordNo = record.getRecordNo();

                    // 从快照中解析执行规则
                    AiTaskExecuteRule rule = null;
                    if (StringUtils.isNotEmpty(record.getTaskExecuteRuleSnapshot())) {
                        try {
                            rule = JSON.parseObject(record.getTaskExecuteRuleSnapshot(), AiTaskExecuteRule.class);
                        } catch (Exception e) {
                            log.error("解析任务执行规则快照失败, recordNo: {}, snapshot: {}", recordNo, record.getTaskExecuteRuleSnapshot(), e);
                        }
                    }

                    if (rule == null) {
                        log.warn("任务明细[{}]未找到执行规则快照，跳过", recordNo);
                        continue;
                    }

                    // 如果totalScoreConfig<0，说明没有配置总分限制，不需要刷新达标字段
                    // 更新is_standards为3（不需要达标检查），避免下次查询时再次处理导致死循环
                    if (rule.getTotalScoreConfig() != null && rule.getTotalScoreConfig() < 0) {
                        if (record.getIsStandards() == null || record.getIsStandards() != 3) {
                            aiTaskRecordMapper.batchUpdateRecordStatus(
                                    Collections.singletonList(record.getId()),
                                    record.getStatus(),
                                    null,
                                    3);  // 3表示不需要达标检查
                            batchUpdatedCount++;
                            log.info("任务明细[{}]未配置总分限制(totalScoreConfig={}), 已标记为不需要达标检查",
                                    recordNo, rule.getTotalScoreConfig());
                        }
                        continue;
                    }

                    // 获取批次信息（带缓存）
                    AiTaskBatch batch = batchCache.computeIfAbsent(batchNo, key -> {
                        Condition<AiTaskBatch> batchCondition = new Condition<>(AiTaskBatch.class);
                        batchCondition.and().andEqual(AiTaskBatch::getBatchNo, batchNo);
                        return aiTaskBatchMapper.findOne(batchCondition);
                    });

                    if (batch == null) {
                        log.warn("任务明细[{}]未找到批次信息，跳过", recordNo);
                        continue;
                    }

                    // 获取最高得分（不限时间范围）
                    Integer maxScore = aiTaskRecordLogMapper.getMaxScoreByRecordNo(recordNo);
                    Integer requiredScore = rule.getTotalScoreConfig();

                    // 判断是否达标：分数达到标准即可
                    boolean scoreReached = (maxScore != null && maxScore >= requiredScore);

                    // 判断是否已过期（根据频次类型判断）
                    boolean isExpired = false;
                    if (rule.getFrequency() == 1) {
                        // 日批次：使用批次表的结束时间判断是否已过期
                        isExpired = currentTime.after(batch.getEndTime());
                    } else if (rule.getFrequency() == 2) {
                        // 周批次：判断批次结束时间是否已过期
                        isExpired = currentTime.after(batch.getEndTime());
                    }

                    // 确定是否需要更新 isStandards
                    Integer isStandards = null;
                    boolean shouldUpdate = false;

                    if (scoreReached) {
                        // 已达标：直接更新为1
                        isStandards = 1;
                        shouldUpdate = true;
                    } else if (isExpired) {
                        // 未达标且已过期：更新为2
                        isStandards = 2;
                        shouldUpdate = true;
                    } else {
                        // 未达标但未过期：不更新，让用户继续尝试
                        log.info("任务明细[{}]未达标但尚未过期（最高得分={}/{}），不更新达标状态", recordNo, maxScore, requiredScore);
                        shouldUpdate = false;
                    }

                    // 只有当需要更新且isStandards发生变化时才更新
                    if (shouldUpdate && (record.getIsStandards() == null || !record.getIsStandards().equals(isStandards))) {
                        int updated = aiTaskRecordMapper.batchUpdateRecordStatus(
                                Collections.singletonList(record.getId()),
                                record.getStatus(),  // 不改变状态
                                null,  // 不设置失败原因
                                isStandards);

                        if (updated > 0) {
                            batchUpdatedCount++;
                            log.info("任务明细[{}]达标情况已更新：最高得分={}/{}，是否达标={}，是否过期={}",
                                    recordNo, maxScore, requiredScore, isStandards == 1 ? "已达标" : "未达标", isExpired);

                            // 发送达标情况变更MQ消息
                            // 已达标：总是发送；未达标：只在到期后发送
                            if (isStandards == 1 || (isStandards == 2 && isExpired)) {
                                try {
                                    AiTaskRecordStandardsChangeBo standardsChangeBo = AiTaskRecordStandardsChangeBo.builder()
                                            .taskRecordNo(recordNo)
                                            .uid(record.getObjectId())
                                            .standardStatus(isStandards)
                                            .build();
                                    aiBotProducer.sendStandardsChangeMsg(standardsChangeBo);
                                } catch (Exception mqEx) {
                                    log.error("发送任务明细达标情况变更MQ消息失败, recordNo={}", recordNo, mqEx);
                                }
                            }
                        }
                    } else {
                        log.info("任务明细[{}]达标情况无变化或无需更新，跳过更新", recordNo);
                    }

                } catch (Exception e) {
                    log.error("刷新任务明细[{}]达标情况时发生异常", record.getRecordNo(), e);
                }
            }

            totalUpdatedCount += batchUpdatedCount;
            log.info("第{}批次处理完成，本批更新{}条", offset / pageSize + 1, batchUpdatedCount);

            // 如果本次查询结果少于pageSize，说明已经是最后一页
            if (records.size() < pageSize) {
                hasMore = false;
            } else {
                offset += pageSize;
            }
        }

        log.info("刷新任务明细达标情况完成：共更新{}条", totalUpdatedCount);
        return totalUpdatedCount;
    }

    /**
     * 为编辑任务添加用户的机器人权限
     */
    private void addUserAiBotAuthorizationForEdit(List<DataAuthorizationCreateReq> reqs, AiTaskManageEditReq.Employee employee, AiBotAuthConfig aiBotAuthConfig, String aiBotId) {
        DataAuthorizationCreateReq agentReq = DataAuthorizationCreateReq.builder()
                .dataResourceTypeCode(aiBotAuthConfig.getDataResourceTypeCode())
                .subjectType("USER")
                .subjectCode(employee.getUserId())
                .resourceOperatingMetaCode(aiBotAuthConfig.getResourceOperatingMetaCode())
                .dataResourceOuterCode(aiBotAuthConfig.getDataResourceOuterCodePrefix() + aiBotId)
                .dataResourceOuterName(aiBotAuthConfig.getDataResourceOuterName())
                .build();
        log.info("任务编辑-员工[{}]赋新机器人[{}]权限", employee.getUserId(), aiBotId);
        reqs.add(agentReq);
    }

    /**
     * 为编辑任务添加组织的机器人权限
     */
    private void addOrgAiBotAuthorizationForEdit(List<DataAuthorizationCreateReq> reqs, AiTaskManageEditReq.Organization organization, AiBotAuthConfig aiBotAuthConfig, String aiBotId) {
        DataAuthorizationCreateReq agentReq = DataAuthorizationCreateReq.builder()
                .dataResourceTypeCode(aiBotAuthConfig.getDataResourceTypeCode())
                .subjectType("ORG")
                .subjectCode(organization.getOrgId())
                .resourceOperatingMetaCode(aiBotAuthConfig.getResourceOperatingMetaCode())
                .dataResourceOuterCode(aiBotAuthConfig.getDataResourceOuterCodePrefix() + aiBotId)
                .dataResourceOuterName(aiBotAuthConfig.getDataResourceOuterName())
                .build();
        log.info("任务编辑-团队[{}]赋新机器人[{}]权限", organization.getOrgId(), aiBotId);
        reqs.add(agentReq);
    }

    /**
     * 批量查询用户权限
     *
     * @param userIds 用户ID列表
     * @return 用户权限Map，key为userId，value为该用户的权限列表
     */
    private Map<String, List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo>> batchQueryUserAuth(List<String> userIds) {
        Map<String, List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo>> resultMap = new HashMap<>();

        if (CollectionUtils.isEmpty(userIds)) {
            return resultMap;
        }

        try {
            for (String userId : userIds) {
                if (StringUtils.isEmpty(userId)) {
                    continue;
                }

                cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq checkReq =
                        cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq.builder()
                                .dataResourceTypeCode("drt_jiqiren")
                                .userId(userId)
                                .build();

                List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo> authList =
                        dataAuthorizationApiFeignClient.findEffectiveDataAuth(checkReq);

                if (CollectionUtils.isNotEmpty(authList)) {
                    resultMap.put(userId, authList);
                    log.info("查询用户[{}]机器人权限成功，权限数量：{}", userId, authList.size());
                }
            }
        } catch (Exception e) {
            log.error("批量查询用户权限失败", e);
        }

        return resultMap;
    }

    /**
     * 检查用户是否已拥有指定资源的owner权限
     *
     * @param userId             用户ID
     * @param targetResourceCode 目标资源代码（如：aibot_xxxx）
     * @param userAuthMap        用户权限Map
     * @return true-已有owner权限，false-没有owner权限
     */
    private boolean hasOwnerPermission(String userId, String targetResourceCode,
                                       Map<String, List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo>> userAuthMap) {
        if (StringUtils.isEmpty(userId) || StringUtils.isEmpty(targetResourceCode) || userAuthMap == null) {
            return false;
        }

        List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo> authList = userAuthMap.get(userId);
        if (CollectionUtils.isEmpty(authList)) {
            return false;
        }

        for (cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo auth : authList) {
            if (targetResourceCode.equals(auth.getResourceOuterCode())) {
                String operatingMetaCode = auth.getResourceOperatingMetaCode();
                // 检查是否有 dot_owner 权限
                if ("dot_owner".equals(operatingMetaCode)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * 判断指定日期是否为节假日
     * <p>
     * 支持两种配置格式：
     * 1. 完整格式：yyyy-MM-dd (如：2025-01-01)
     * 2. 简化格式：MM-dd (如：01-01)，会自动拼接指定日期的年份
     *
     * @param date 要判断的日期
     * @return true-是节假日，false-不是节假日
     */
    private boolean isHoliday(Date date) {
        if (date == null) {
            return false;
        }

        try {
            List<String> holidayConf = configs.getHolidayConf();
            if (CollectionUtils.isEmpty(holidayConf)) {
                log.warn("节假日配置为空，默认不是节假日");
                return false;
            }

            // 格式化指定日期
            java.text.SimpleDateFormat fullFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
            String targetDate = fullFormat.format(date);
            String targetYear = new java.text.SimpleDateFormat("yyyy").format(date);

            // 遍历配置，支持两种格式
            for (String holiday : holidayConf) {
                if (holiday == null || holiday.trim().isEmpty()) {
                    continue;
                }

                String trimmedHoliday = holiday.trim();

                // 格式1：完整格式 yyyy-MM-dd
                if (trimmedHoliday.equals(targetDate)) {
                    log.info("日期[{}]是节假日（完整格式匹配：{}）", targetDate, trimmedHoliday);
                    return true;
                }

                // 格式2：简化格式 MM-dd，自动拼接指定日期的年份
                if (trimmedHoliday.length() == 5 && trimmedHoliday.matches("\\d{2}-\\d{2}")) {
                    String fullHoliday = targetYear + "-" + trimmedHoliday;
                    if (fullHoliday.equals(targetDate)) {
                        log.info("日期[{}]是节假日（简化格式匹配：{}）", targetDate, trimmedHoliday);
                        return true;
                    }
                }
            }

            return false;
        } catch (Exception e) {
            log.error("判断日期[{}]是否为节假日时发生异常，默认不是节假日", date, e);
            return false;
        }
    }

    /**
     * 判断指定时间范围内的所有日期是否都是节假日
     * <p>
     * 用于周批次的节假日判断：如果批次开始时间到结束时间整个跨度内的所有日期都是节假日，
     * 则该周批次应被视为节假日批次
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return true-所有日期都是节假日，false-存在非节假日
     */
    private boolean isAllDaysHoliday(Date startTime, Date endTime) {
        if (startTime == null || endTime == null) {
            return false;
        }

        try {
            // 使用Calendar遍历日期范围
            Calendar startCal = Calendar.getInstance();
            startCal.setTime(startTime);
            // 清除时分秒，只保留日期部分
            startCal.set(Calendar.HOUR_OF_DAY, 0);
            startCal.set(Calendar.MINUTE, 0);
            startCal.set(Calendar.SECOND, 0);
            startCal.set(Calendar.MILLISECOND, 0);

            Calendar endCal = Calendar.getInstance();
            endCal.setTime(endTime);
            // 清除时分秒，只保留日期部分
            endCal.set(Calendar.HOUR_OF_DAY, 0);
            endCal.set(Calendar.MINUTE, 0);
            endCal.set(Calendar.SECOND, 0);
            endCal.set(Calendar.MILLISECOND, 0);

            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");

            // 遍历日期范围内的每一天
            while (!startCal.after(endCal)) {
                Date currentDate = startCal.getTime();
                if (!isHoliday(currentDate)) {
                    // 只要有一天不是节假日，就返回false
                    log.info("日期范围[{} ~ {}]内存在非节假日：{}",
                            dateFormat.format(startTime), dateFormat.format(endTime),
                            dateFormat.format(currentDate));
                    return false;
                }
                // 移动到下一天
                startCal.add(Calendar.DAY_OF_MONTH, 1);
            }

            log.info("日期范围[{} ~ {}]内所有日期都是节假日",
                    dateFormat.format(startTime), dateFormat.format(endTime));
            return true;
        } catch (Exception e) {
            log.error("判断日期范围[{} ~ {}]是否全是节假日时发生异常，默认不是",
                    startTime, endTime, e);
            return false;
        }
    }

    /**
     * 判断批次是否为节假日批次（需要同时满足：批次开始日期是节假日 且 任务配置了节假日禁推）
     *
     * @param batch  批次信息
     * @param taskNo 任务编号
     * @return true-是节假日批次，false-不是节假日批次
     */
    private boolean isHolidayBatch(AiTaskBatch batch, String taskNo) {
        if (batch == null || batch.getStartTime() == null) {
            return false;
        }

        try {
            // 1. 查询任务执行规则
            Condition<AiTaskExecuteRule> ruleCondition = new Condition<>(AiTaskExecuteRule.class);
            ruleCondition.and().andEqual(AiTaskExecuteRule::getTaskNo, taskNo);
            AiTaskExecuteRule rule = aiTaskExecuteRuleMapper.findOne(ruleCondition);

            if (rule == null) {
                log.warn("任务[{}]未找到执行规则，默认不是节假日批次", taskNo);
                return false;
            }

            // 2. 检查是否配置了节假日禁推（holidayFlag=1表示节假日禁推）
            if (rule.getHolidayFlag() == null || rule.getHolidayFlag() != 1) {
                log.info("任务[{}]未配置节假日禁推（holidayFlag={}），不是节假日批次",
                        taskNo, rule.getHolidayFlag());
                return false;
            }

            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
            Integer frequency = rule.getFrequency();

            // 3. 根据频率类型判断
            if (frequency != null && frequency == 1) {
                // 日批次：判断批次开始日期是否为节假日
                boolean isHoliday = isHoliday(batch.getStartTime());
                if (isHoliday) {
                    log.info("批次[{}]是节假日批次：任务[{}]配置了节假日禁推，且批次开始日期[{}]是节假日",
                            batch.getBatchNo(), taskNo, dateFormat.format(batch.getStartTime()));
                }
                return isHoliday;
            } else if (frequency != null && frequency == 2) {
                // 周批次：判断批次开始时间到结束时间整个跨度内的所有日期是否都是节假日
                if (batch.getEndTime() == null) {
                    log.warn("周批次[{}]结束时间为空，默认不是节假日批次", batch.getBatchNo());
                    return false;
                }
                boolean allHoliday = isAllDaysHoliday(batch.getStartTime(), batch.getEndTime());
                if (allHoliday) {
                    log.info("批次[{}]是节假日批次：任务[{}]配置了节假日禁推，且批次时间范围[{} ~ {}]内所有日期都是节假日",
                            batch.getBatchNo(), taskNo,
                            dateFormat.format(batch.getStartTime()),
                            dateFormat.format(batch.getEndTime()));
                }
                return allHoliday;
            } else {
                log.info("任务[{}]频率类型无效（frequency={}），不是节假日批次", taskNo, frequency);
                return false;
            }
        } catch (Exception e) {
            log.error("判断批次[{}]是否为节假日批次时发生异常，默认不是节假日批次", batch.getBatchNo(), e);
            return false;
        }
    }

}
