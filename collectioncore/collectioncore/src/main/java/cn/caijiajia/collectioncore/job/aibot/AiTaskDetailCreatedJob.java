package cn.caijiajia.collectioncore.job.aibot;

import cn.caijiajia.aibotengine.common.req.deepspeaker.AiRobotTaskBatchCreateReq;
import cn.caijiajia.aibotengine.common.req.deepspeaker.AiRobotTaskBatchOperateReq;
import cn.caijiajia.aibotengine.feignclient.AiTaskFeignClient;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiEmployeeReq;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiTaskDetailEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.*;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.*;
import cn.caijiajia.collectioncore.service.aibot.AiTaskManagerService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.common.resp.vo.UserV2Vo;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;


/**
 * 任务明细生成job
 *
 * @author sukailiang
 * @version 1.0
 * @date 2025/10/23
 */
@Slf4j
@JobInfo(jobName = "aiTaskDetailCreatedJob")
public class AiTaskDetailCreatedJob extends JobExecutor {

    @Autowired
    private AiTaskInfoMapper aiTaskInfoMapper;

    @Autowired
    private AiTaskRecordMapper aiTaskRecordMapper;

    @Autowired
    private AiTaskObjectMapper aiTaskObjectMapper;

    @Autowired
    private AiTaskBatchMapper aiTaskBatchMapper;

    @Autowired
    private AiTaskExecuteRuleMapper aiTaskExecuteRuleMapper;

    @Qualifier("aiBotBatchDetailExecutor")
    @Autowired
    protected TaskExecutor aiBotBatchDetailExecutor;

    @Autowired
    private AiTaskManagerService aiTaskManagerService;

    @Autowired
    private Configs configs;

    @Autowired
    private AiTaskFeignClient aiTaskFeignClient;

    @Autowired
    private AiRobotBaseInfoMapper aiRobotBaseInfoMapper;


    @Override
    public JobResult execute(String externalData) {
        long jobStartTime = System.currentTimeMillis();
        log.info("========== AI任务明细生成Job开始执行 ==========");
        log.info("Job外部参数: {}", externalData);

        // 1. 节假日判断 - 如果是节假日则不生成明细
        if (isHoliday()) {
            String message = "今天是节假日,跳过任务明细生成";
            log.info(message);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, message);
        }

        // 2. 时间范围计算
        Calendar todayStart = Calendar.getInstance();
        todayStart.set(Calendar.HOUR_OF_DAY, 0);
        todayStart.set(Calendar.MINUTE, 0);
        todayStart.set(Calendar.SECOND, 0);
        todayStart.set(Calendar.MILLISECOND, 0);
        Date todayZero = todayStart.getTime();

        Calendar todayEnd = Calendar.getInstance();
        todayEnd.set(Calendar.HOUR_OF_DAY, 23);
        todayEnd.set(Calendar.MINUTE, 59);
        todayEnd.set(Calendar.SECOND, 59);
        todayEnd.set(Calendar.MILLISECOND, 0);
        Date todayLast = todayEnd.getTime();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        log.info("任务时间范围: {} ~ {}", sdf.format(todayZero), sdf.format(todayLast));

        // 3.分页处理
        int pageSize = 500;
        int pageNum = 1;
        boolean hasMore = true;
        int totalTaskCount = 0;
        int successTaskCount = 0;
        int failedTaskCount = 0;

        while (hasMore) {
            long pageStartTime = System.currentTimeMillis();
            // 分页查询任务
            int offset = (pageNum - 1) * pageSize;
            log.info("---------- 开始查询第{}页任务, offset={}, pageSize={} ----------", pageNum, offset, pageSize);

            List<AiTaskInfo> taskPage = aiTaskInfoMapper.queryAiTaskManageInfoByCondition(todayZero, todayLast, pageSize, offset);
            log.info("第{}页查询完成, 查询到任务数: {}, 耗时: {}ms", pageNum, taskPage.size(), System.currentTimeMillis() - pageStartTime);

            if (taskPage.isEmpty()) {
                log.info("第{}页无数据, 分页查询结束", pageNum);
                hasMore = false;
                break;
            }

            totalTaskCount += taskPage.size();
            List<String> taskNos = taskPage.stream().map(AiTaskInfo::getTaskNo).collect(Collectors.toList());
            log.info("第{}页任务列表: {}", pageNum, taskNos);

            CountDownLatch countDownLatch = new CountDownLatch(taskPage.size());
            Map<String, Boolean> taskResultMap = new ConcurrentHashMap<>();

            taskPage.forEach(task -> {
                String traceId = MDC.get("traceId");
                aiBotBatchDetailExecutor.execute(() -> {
                    MDC.put("traceId", traceId);
                    try {
                        log.info("开始处理任务: taskNo={}, taskName={}", task.getTaskNo(), task.getTaskName());
                        processTask(task);
                        taskResultMap.put(task.getTaskNo(), true);
                        log.info("任务处理成功: taskNo={}", task.getTaskNo());
                    } catch (Exception e) {
                        taskResultMap.put(task.getTaskNo(), false);
                        log.error("任务[{}]生成明细失败, taskName={}, executorType={}",
                            task.getTaskNo(), task.getTaskName(), task.getExecutorType(), e);
                    } finally {
                        countDownLatch.countDown();
                    }
                });
            });

            try {
                countDownLatch.await();
                log.info("第{}页所有任务处理完成, 耗时: {}ms", pageNum, System.currentTimeMillis() - pageStartTime);

                // 统计本页成功失败数
                long pageSuccessCount = taskResultMap.values().stream().filter(v -> v).count();
                long pageFailedCount = taskResultMap.size() - pageSuccessCount;
                successTaskCount += pageSuccessCount;
                failedTaskCount += pageFailedCount;
                log.info("第{}页统计: 成功={}, 失败={}", pageNum, pageSuccessCount, pageFailedCount);
            } catch (InterruptedException e) {
                log.error("第{}页任务处理等待异常", pageNum, e);
                Thread.currentThread().interrupt();
            }

            pageNum++;
        }

        long jobEndTime = System.currentTimeMillis();
        log.info("========== AI任务明细生成Job执行完成 ==========");
        log.info("总计: 处理任务总数={}, 成功={}, 失败={}, 总耗时={}ms",
            totalTaskCount, successTaskCount, failedTaskCount, jobEndTime - jobStartTime);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 判断今天是否为节假日
     * <p>
     * 支持两种配置格式：
     * 1. 完整格式：yyyy-MM-dd (如：2025-01-01)
     * 2. 简化格式：MM-dd (如：01-01)，会自动拼接当前年份
     *
     * @return true-是节假日，false-不是节假日
     */
    private boolean isHoliday() {
        try {
            List<String> holidayConf = configs.getHolidayConf();
            if (CollectionUtils.isEmpty(holidayConf)) {
                log.warn("节假日配置为空，默认今天不是节假日");
                return false;
            }

            // 获取当前年份和今天的日期
            Date now = new Date();
            SimpleDateFormat fullFormat = new SimpleDateFormat("yyyy-MM-dd");
            String today = fullFormat.format(now);
            String currentYear = new SimpleDateFormat("yyyy").format(now);

            // 遍历配置，支持两种格式
            for (String holiday : holidayConf) {
                if (holiday == null || holiday.trim().isEmpty()) {
                    continue;
                }

                String trimmedHoliday = holiday.trim();

                // 格式1：完整格式 yyyy-MM-dd
                if (trimmedHoliday.equals(today)) {
                    log.info("今天[{}]是节假日（完整格式匹配：{}），跳过任务明细生成", today, trimmedHoliday);
                    return true;
                }

                // 格式2：简化格式 MM-dd，自动拼接当前年份
                if (trimmedHoliday.length() == 5 && trimmedHoliday.matches("\\d{2}-\\d{2}")) {
                    String fullHoliday = currentYear + "-" + trimmedHoliday;
                    if (fullHoliday.equals(today)) {
                        log.info("今天[{}]是节假日（简化格式匹配：{}），跳过任务明细生成", today, trimmedHoliday);
                        return true;
                    }
                }
            }

            log.info("今天[{}]不是节假日，继续执行任务明细生成", today);
            return false;
        } catch (Exception e) {
            log.error("判断节假日时发生异常，默认今天不是节假日", e);
            return false;
        }
    }

    // 分离的任务处理逻辑
    private void processTask(AiTaskInfo task) {
        long taskStartTime = System.currentTimeMillis();
        log.info("===== 开始处理任务: taskNo={}, taskName={}, executorType={} =====",
            task.getTaskNo(), task.getTaskName(), task.getExecutorType());

        // 1. 查询当前任务下所有批次
        Condition<AiTaskBatch> batchCondition = new Condition<>(AiTaskBatch.class);
        batchCondition.and().andEqual(AiTaskBatch::getTaskNo, task.getTaskNo());
        List<AiTaskBatch> batches = aiTaskBatchMapper.findAllByCondition(batchCondition);

        // 批次为空，直接返回
        if (CollectionUtils.isEmpty(batches)) {
            log.warn("任务[{}]无有效批次", task.getTaskNo());
            return;
        }
        log.info("任务[{}]查询到批次数: {}", task.getTaskNo(), batches.size());

        // 2. 规则查询 - 提前加载，避免在循环中重复查询
        Condition<AiTaskExecuteRule> ruleCondition = new Condition<>(AiTaskExecuteRule.class);
        ruleCondition.and().andEqual(AiTaskExecuteRule::getTaskNo, task.getTaskNo());
        AiTaskExecuteRule rule = aiTaskExecuteRuleMapper.findOne(ruleCondition);
        if (rule == null) {
            log.error("任务[{}]未找到执行规则", task.getTaskNo());
            return;
        }
        log.info("任务[{}]加载执行规则成功: executeCode={}", task.getTaskNo(), rule.getExecuteCode());

        // 3. 加载机器人信息 - 提前加载，避免在循环中重复查询
        AiRobotBaseInfo robotInfo = aiRobotBaseInfoMapper.selectByAiRobotId(rule.getExecuteCode());
        if (robotInfo == null) {
            log.error("任务[{}]未找到机器人信息，aiRobotId={}", task.getTaskNo(), rule.getExecuteCode());
            return;
        }
        String businessType = robotInfo.getBusinessType();
        log.info("任务[{}]加载机器人信息成功: aiRobotId={}, businessType={}",
            task.getTaskNo(), rule.getExecuteCode(), businessType);

        Date currentTime = new Date();

        // 4. 遍历处理每个批次
        int processBatchCount = 0;
        int skipBatchCount = 0;
        for (AiTaskBatch batch : batches) {
            try {
                // 批次基本校验
                if (batch.getStartTime() == null || batch.getEndTime() == null) {
                    log.warn("任务[{}]批次[{}]时间配置不完整，跳过", task.getTaskNo(), batch.getBatchNo());
                    skipBatchCount++;
                    continue;
                }

                // 将批次的startTime转为当天00:00:00
                Calendar batchStartCal = Calendar.getInstance();
                batchStartCal.setTime(batch.getStartTime());
                batchStartCal.set(Calendar.HOUR_OF_DAY, 0);
                batchStartCal.set(Calendar.MINUTE, 0);
                batchStartCal.set(Calendar.SECOND, 0);
                batchStartCal.set(Calendar.MILLISECOND, 0);
                Date batchStartZero = batchStartCal.getTime();

                // 判断当前时间是否在批次有效期内：当前时间 >= startTime的0点 且 当前时间 < endTime
                if (currentTime.before(batchStartZero) || !currentTime.before(batch.getEndTime())) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    log.warn("任务[{}]批次[{}]不在有效时间范围内，批次时间: {} ~ {}, 当前时间: {}, 跳过",
                        task.getTaskNo(), batch.getBatchNo(),
                        sdf.format(batchStartZero), sdf.format(batch.getEndTime()), sdf.format(currentTime));
                    skipBatchCount++;
                    continue;
                }

                // 判断是否已生成明细
                if (batch.getDetailFlag() != null && batch.getDetailFlag().intValue() == 1) {
                    log.warn("批次[{}]已生成明细无需再生成，跳过", batch.getBatchNo());
                    skipBatchCount++;
                    continue;
                }

                // 处理当前批次
                processBatch(task, batch, rule, businessType);
                processBatchCount++;

            } catch (Exception e) {
                log.error("任务[{}]批次[{}]处理失败", task.getTaskNo(), batch.getBatchNo(), e);
                // 继续处理下一个批次，不中断整个任务
            }
        }

        log.info("===== 任务处理完成: taskNo={}, 批次总数={}, 处理数={}, 跳过数={}, 耗时: {}ms =====",
            task.getTaskNo(), batches.size(), processBatchCount, skipBatchCount,
            System.currentTimeMillis() - taskStartTime);
    }

    /**
     * 处理单个批次的明细生成
     */
    private void processBatch(AiTaskInfo task, AiTaskBatch batch, AiTaskExecuteRule rule, String businessType) {
        long batchStartTime = System.currentTimeMillis();
        log.info("***** 开始处理批次: batchNo={}, taskNo={} *****", batch.getBatchNo(), task.getTaskNo());

        // 对象分页处理
        int objectPageSize = 1000; // 每批处理对象数
        int objectPageNum = 1;
        boolean hasMoreObjects = true;
        int totalObjectCount = 0;
        int totalRecordCount = 0;

        while (hasMoreObjects) {
            long objectPageStartTime = System.currentTimeMillis();
            // 分页查询对象
            int objectOffset = (objectPageNum - 1) * objectPageSize;
            log.info("查询批次[{}]对象第{}页, offset={}, pageSize={}", batch.getBatchNo(), objectPageNum, objectOffset, objectPageSize);

            List<AiTaskObject> objectList = aiTaskObjectMapper.queryAiTaskObjectByCondition(task.getTaskNo(), objectPageSize, objectOffset);
            log.info("批次[{}]对象第{}页查询完成, 查询到对象数: {}, 耗时: {}ms",
                batch.getBatchNo(), objectPageNum, objectList.size(), System.currentTimeMillis() - objectPageStartTime);

            if (objectList.isEmpty()) {
                hasMoreObjects = false;
                break;
            }

            totalObjectCount += objectList.size();

            // 批量记录生成
            List<AiTaskRecord> records = new ArrayList<>(objectPageSize);

            // 从任务信息中获取创建人和更新人信息
            String updatedBy = task.getUpdatedBy();
            String updatedByName = task.getUpdatedByName();

            //用户类型
            if (task.getExecutorType() != null && task.getExecutorType() == 1) {
                log.info("批次[{}]对象第{}页为用户类型, 直接生成记录", batch.getBatchNo(), objectPageNum);
                for (AiTaskObject obj : objectList) {
                    records.add(AiTaskRecord.builder()
                            .batchNo(batch.getBatchNo())
                            .recordNo(UUID.randomUUID().toString())
                            .taskNo(task.getTaskNo())
                            .objectType(task.getExecutorType())
                            .objectId(obj.getObjectId())
                            .objectName(obj.getObjectName())
                            .tenant(task.getTenant())
                            .taskExecuteRuleSnapshot(JSON.toJSONString(rule))
                            .status(AiTaskDetailEnum.IN_OPERATION.getCode())
                            .createdBy(updatedBy)
                            .createdByName(updatedByName)
                            .updatedBy(updatedBy)
                            .updatedByName(updatedByName)
                            .build());
                }
            }

            // 组织类型
            if (task.getExecutorType() != null && task.getExecutorType() == 2) {
                log.info("批次[{}]对象第{}页为组织类型, 需要展开员工", batch.getBatchNo(), objectPageNum);
                for (AiTaskObject obj : objectList) {
                    // 构建组织ID列表
                    List<String> orgIdList = Collections.singletonList(obj.getObjectId());
                    log.info("批次[{}]开始查询组织[{}]下的员工", batch.getBatchNo(), obj.getObjectId());

                    int pageNum = 1;
                    boolean hasMoreData = true;
                    int orgEmployeeCount = 0;

                    while (hasMoreData) {
                        // 构建分页请求，添加orgIdList参数
                        AiEmployeeReq req = AiEmployeeReq.builder()
                                .orgIdList(orgIdList)
                                .pageNum(pageNum)
                                .pageSize(500)
                                .build();

                        // 调用服务获取员工信息
                        List<UserV2Vo> userInfoList = aiTaskManagerService.loadEmployeeInfoByOrgId(req);
                        if (CollectionUtils.isEmpty(userInfoList)) {
                            hasMoreData = false;
                        } else {
                            orgEmployeeCount += userInfoList.size();
                            log.info("批次[{}]组织[{}]第{}页查询到员工数: {}", batch.getBatchNo(), obj.getObjectId(), pageNum, userInfoList.size());

                            // 处理当前页数据
                            for (UserV2Vo userInfo : userInfoList) {
                                records.add(AiTaskRecord.builder()
                                        .batchNo(batch.getBatchNo())
                                        .recordNo(UUID.randomUUID().toString())
                                        .taskNo(task.getTaskNo())
                                        .objectType(task.getExecutorType())
                                        .objectId(userInfo.getUserId())
                                        .objectName(StringUtils.isNotBlank(userInfo.getNickname()) ? userInfo.getNickname() : userInfo.getName())
                                        .tenant(task.getTenant())
                                        .taskExecuteRuleSnapshot(JSON.toJSONString(rule))
                                        .status(AiTaskDetailEnum.IN_OPERATION.getCode())
                                        .createdBy(updatedBy)
                                        .createdByName(updatedByName)
                                        .updatedBy(updatedBy)
                                        .updatedByName(updatedByName)
                                        .build());
                            }

                            // 判断是否还有下一页
                            if (userInfoList.size() < 500) {
                                hasMoreData = false;
                            } else {
                                pageNum++;
                            }
                        }
                    }
                    log.info("批次[{}]组织[{}]展开完成, 员工总数: {}", batch.getBatchNo(), obj.getObjectId(), orgEmployeeCount);
                }
            }

            // 分批次插入（每500条插一次）
            if (!records.isEmpty()) {
                log.info("批次[{}]对象第{}页生成记录总数: {}, 开始分批插入", batch.getBatchNo(), objectPageNum, records.size());
                totalRecordCount += records.size();

                int batchSize = 500;
                int subBatchCount = 0;
                for (int i = 0; i < records.size(); i += batchSize) {
                    long insertStartTime = System.currentTimeMillis();
                    int end = Math.min(i + batchSize, records.size());
                    List<AiTaskRecord> subListAiTaskRecords = records.subList(i, end);

                    log.info("批次[{}]第{}批插入, 记录数: {} (索引: {} ~ {})", batch.getBatchNo(), ++subBatchCount, subListAiTaskRecords.size(), i, end - 1);

                    // 插入数据库
                    aiTaskRecordMapper.saveAllByHints(subListAiTaskRecords, null);

                    // 构造Feign客户端请求
                    AiRobotTaskBatchOperateReq aiRobotTaskBatchOperateReq = AiRobotTaskBatchOperateReq.builder()
                            .build();
                    List<AiRobotTaskBatchCreateReq> batchCreateReqs = subListAiTaskRecords.stream().map(item -> AiRobotTaskBatchCreateReq.builder()
                            .aiRobotId(rule.getExecuteCode())
                            .taskRecordNo(item.getRecordNo())
                            .taskName(task.getTaskName())
                            .scene(task.getScene())
                            .tenant(task.getTenant())
                            .objectId(item.getObjectId())
                            .objectName(item.getObjectName())
                            .objectType(task.getExecutorType())
                            .startTime(batch.getStartTime())
                            .endTime(batch.getEndTime())
                            .businessType(businessType)
                            .taskExecuteRuleSnapshot(item.getTaskExecuteRuleSnapshot())
                            .build()).collect(Collectors.toList());
                    aiRobotTaskBatchOperateReq.setBatchCreateReqs(batchCreateReqs);

                    // 调用远程服务
                    aiTaskFeignClient.batchOperateAiTask(aiRobotTaskBatchOperateReq);
                    log.info("批次[{}]第{}批插入完成, 耗时: {}ms", batch.getBatchNo(), subBatchCount, System.currentTimeMillis() - insertStartTime);
                }
            }

            objectPageNum++;
        }

        log.info("***** 批次处理完成: batchNo={}, 对象总数={}, 记录总数={}, 耗时: {}ms *****",
            batch.getBatchNo(), totalObjectCount, totalRecordCount, System.currentTimeMillis() - batchStartTime);

        // 更新批次明细生成标志
        batch.setDetailFlag(1);
        aiTaskBatchMapper.updateByPrimaryKey(batch);
        log.info("批次[{}]明细标志已更新", batch.getBatchNo());
    }

}
