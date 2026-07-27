package cn.fintecher.fplms.service.web;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.SplitIndexUtil;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.BatchJobStatus;
import cn.fintecher.fplms.entity.managentment.DayJobLog;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.job.asyncjob.AsyncProcessQueue;
import cn.fintecher.fplms.service.job.caseinit.EverDayResourceClear;
import cn.fintecher.fplms.service.job.caseinit.OuterDateResourceClear;
import cn.fintecher.fplms.service.job.caseinit.ResourceClearConstant;
import cn.fintecher.fplms.service.job.sendmessage.SendTask;
import cn.fintecher.fplms.service.model.request.DayBatchJobMonitorRequest;
import cn.fintecher.fplms.service.repository.*;
import com.google.gson.Gson;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;


@RestController
@RequestMapping("/api/dayBatch")
@Api(value = "日批导入手动调用")
public class DayBatchJobController {
    private static final Logger logger = LoggerFactory.getLogger(DayBatchJobController.class);
    @Autowired
    private BatchJobStatusRepository batchJobStatusRepository;
    @Autowired
    EverDayResourceClear everDayResourceClear;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private RepayResultRecordRepository repayResultRecordRepository;

    @Autowired
    private ConstantConfigRepository constantConfigRepository;
    @Autowired
    DayJobLogRepository dayJobLogRepository;
    @Autowired
    private SendTask sendTask;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private OuterDateResourceClear outerDateResourceClear;
    @ApiOperation(value = "日切", notes = "日切")
    @PostMapping(value = "/runCaseInfoRecord")
    public ResponseEntity<String> runCaseInfoRecord(@RequestParam int shardingTotal, @RequestParam int shardingItem) {
        batchJobStatusRepository.deleteDayClear(DayBatchImportConstant.DAY_CLEAR_JOB);
//        assistOverDateResourceClear.initCaseInfoByRuleCode();
        outerDateResourceClear.initOuterDateOver();
        String date = ZwDateUtil.getDate();
        try {
            batchJobStatusRepository.saveAndFlush(getJobStatus(0L, DayBatchImportConstant.DONE, date, DayBatchImportConstant.DAY_CLEAR_JOB));
        } catch (Exception e) {

        }
        return ResponseEntity.ok("");
    }

    @ApiOperation(value = "每日清空", notes = "每日清空")
    @PostMapping(value = "/runEverClear")
    public ResponseEntity<String> runEverClear() {
        everDayResourceClear.initTodayMoney();
        return ResponseEntity.ok("");
    }

    @ApiOperation(value = "获取redis", notes = "获取redis")
    @PostMapping(value = "/runGetRedis")
    public ResponseEntity<String> getRedis(String key) {
        Long queryCase = redisTemplate.opsForValue().increment(key, 0);
        return ResponseEntity.ok().body(null != queryCase ? queryCase.toString() : null);
    }

    @ApiOperation(value = "删除redis", notes = "删除redis")
    @PostMapping(value = "/runSetRedis")
    public ResponseEntity<String> setRedis(String key) {
        redisTemplate.delete(key);
        return ResponseEntity.ok("");
    }

    @ApiOperation(value = "开始短信律师函发送", notes = "开始短信律师函发送")
    @PostMapping(value = "/runSendMsg")
    public ResponseEntity<String> sendMsg() {
        sendTask.startCron("sendMsg");
        return ResponseEntity.ok("");
    }

    @ApiOperation(value = "开始发送实时还款数据", notes = "开始发送实时还款数据")
    @PostMapping(value = "/runTodayMoney")
    public ResponseEntity<String> todayMoney(String s) {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
//        MessageProperties messageProperties = new MessageProperties();
//        Message message = new Message(bytes, messageProperties);
        //repayResultListener.onMessage(message);
        return ResponseEntity.ok("");
    }

    @ApiOperation(value = "跑批监控", notes = "跑批监控")
    @PostMapping(value = "/monitoring")
    public ResponseEntity<Iterable<DayJobLog>> dayBatch(@RequestBody DayBatchJobMonitorRequest dayBatchJobMonitorRequest) {
        String beginDatePre = dayBatchJobMonitorRequest.getBeginDatePre();
        String beginDateAft = dayBatchJobMonitorRequest.getBeginDateAf();
        String endDatePre = dayBatchJobMonitorRequest.getEndDatePre();
        String endDateAft = dayBatchJobMonitorRequest.getEndDateAf();
        //注意月份是MM
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(Constants.DATE_TIME_PATTERN);
        if ((!StringUtils.isEmpty(beginDatePre) && !StringUtils.isEmpty(beginDateAft))) {
            try {
                Date beginDate = simpleDateFormat.parse(beginDatePre);
                Date endDate = simpleDateFormat.parse(beginDateAft);
                if (beginDate.after(endDate)) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "开始日期不能大于结束日期");
                }
            } catch (ParseException e) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "日期格式错误");
            }
        }
        if (!StringUtils.isEmpty(endDatePre) && !StringUtils.isEmpty(endDateAft)) {
            try {
                Date parse = simpleDateFormat.parse(endDatePre);
                Date parse1 = simpleDateFormat.parse(endDateAft);
                if (parse1.after(parse)) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "开始日期不能大于结束日期");
                }
            } catch (ParseException e) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "日期格式错误");
            }
        }
        BooleanBuilder booleanBuilder = dayBatchJobMonitorRequest.generateQueryBuilder();
        Integer page = dayBatchJobMonitorRequest.getPage();
        Integer size = dayBatchJobMonitorRequest.getSize();
        PageRequest pageRequest = PageRequest.of(page, size, new Sort(Sort.Direction.DESC, "beginTime"));
        Page<DayJobLog> all = dayJobLogRepository.findAll(booleanBuilder, pageRequest);
        List<DayJobLog> content = all.getContent();
        content.forEach(dayJobLog -> {
            if (DayBatchImportConstant.DAY_CLEAR_JOB.equals(dayJobLog.getJobName())) {
                try {
                    if (!StringUtils.isEmpty(dayJobLog.getRunJobLog())) {
                        dayJobLog.setRunJobLog(getJobLog(dayJobLog.getRunJobLog()));
                    }
                } catch (Exception e) {
                    logger.error("查询日期日志异常", e);
                }
            }
        });
        return ResponseEntity.ok().body(all);
    }

    /**
     * 记录跑批详情
     */
    public String getJobLog(String json) {
        Gson gson = new Gson();
        Map<String, Long[]> resourceMap = gson.fromJson(json, new TypeToken<Map<String, Long[]>>() {
        }.getType());

        StringBuilder stringBuffer = new StringBuilder();
        Long[] arr = new Long[2];
        arr[0] = 0L;
        arr[1] = 0L;
        Long[] ruleCodeResource = resourceMap.get(ResourceClearConstant.RULE_CODE_RESOURCE) == null ? arr : resourceMap.get(ResourceClearConstant.RULE_CODE_RESOURCE);
        Long[] leaveDueDateSource = resourceMap.get(ResourceClearConstant.LEAVE_DUE_DATERE_SOURCE) == null ? arr : resourceMap.get(ResourceClearConstant.LEAVE_DUE_DATERE_SOURCE);
        Long[] outerDateResource = resourceMap.get(ResourceClearConstant.OUTER_DATE_RESOURCE) == null ? arr : resourceMap.get(ResourceClearConstant.OUTER_DATE_RESOURCE);
        Long[] stopOverDueResource = resourceMap.get(ResourceClearConstant.STOP_OVER_DUE_RESOURCE) == null ? arr : resourceMap.get(ResourceClearConstant.STOP_OVER_DUE_RESOURCE);
        Long[] phoneStopOverDueResource = resourceMap.get(ResourceClearConstant.PHONE_STOP_OVER_DUE_RESOURCE) == null ? arr : resourceMap.get(ResourceClearConstant.PHONE_STOP_OVER_DUE_RESOURCE);
        Long[] smsStopOverDueResource = resourceMap.get(ResourceClearConstant.SMS_STOP_OVER_DUE_RESOURCE) == null ? arr : resourceMap.get(ResourceClearConstant.SMS_STOP_OVER_DUE_RESOURCE);
        Long[] assistOverDate = resourceMap.get(ResourceClearConstant.ASSIST_OVER_DATE) == null ? arr : resourceMap.get(ResourceClearConstant.ASSIST_OVER_DATE);
        Long[] notConnectedFlowUpdate = resourceMap.get(ResourceClearConstant.CASE_STOP_CALL_RECORD) == null ? arr : resourceMap.get(ResourceClearConstant.CASE_STOP_CALL_RECORD);
        Long[] ptpStatusUpdate = resourceMap.get(ResourceClearConstant.PTP_STATUS_UPDATE) == null ? arr : resourceMap.get(ResourceClearConstant.PTP_STATUS_UPDATE);

        stringBuffer
                .append("催收资源到期案件处理成功数:").append(ruleCodeResource[0]).append("，处理失败数:").append(ruleCodeResource[1]).append(";")
                .append("留存到期案件处理成功数:").append(leaveDueDateSource[0]).append("，处理失败数:").append(leaveDueDateSource[1]).append(";")
                .append("委外到期案件处理成功数:").append(outerDateResource[0]).append("，处理失败数:").append(outerDateResource[1]).append(";")
                .append("客户停催案件处理成功数:").append(stopOverDueResource[0]).append("，处理失败数:").append(stopOverDueResource[1]).append(";")
                .append("电话停催案件处理成功数:").append(phoneStopOverDueResource[0]).append("，处理失败数:").append(phoneStopOverDueResource[1]).append(";")
                .append("短信停催案件处理成功数:").append(smsStopOverDueResource[0]).append("，处理失败数:").append(smsStopOverDueResource[1]).append(";")
                .append("协催到期案件处理成功数:").append(assistOverDate[0]).append("，处理失败数:").append(assistOverDate[1]).append(";")
                .append("预测外呼未接通流水更新:").append(notConnectedFlowUpdate[0]).append("，处理失败数:").append(notConnectedFlowUpdate[1]).append(";")
                .append("预测外呼PTP状态更新:").append(ptpStatusUpdate[0]).append("，处理失败数:").append(ptpStatusUpdate[1]).append(";")
                .append("每日还款金额数据重置成功;")
                .append("每日每个电话外呼次数重置成功;")
                .append("每日客户短信模板使用次数重置成功;");
        return stringBuffer.toString();
    }

    @ApiOperation(value = "批量更新实时还款", notes = "批量更新实时还款")
    @PostMapping(value = "/runUpdateTodayMoney")
    public ResponseEntity<String> updateTodayMoney(String key) {
        try {
            Integer running = batchJobStatusRepository.findCountByTypeAndStatus(DayBatchImportConstant.CASE_INFO_JOB, DayBatchImportConstant.RUN_ING);
            if (running == 0) {
                List<Object[]> list = repayResultRecordRepository.findSumAllByStatus();
                if (!CollectionUtils.isEmpty(list)) {
                    logger.info("开始更新今日还款金额");
                    String tadayMoneyCount = constantConfigRepository.findParamValueByCode("todayMoneyCount");
                    int count = 10000;
                    if (!StringUtils.isEmpty(tadayMoneyCount)) {
                        count = Integer.parseInt(tadayMoneyCount);
                    }
                    List<Object[]> subList = null;
                    if (list.size() >= count) {
                        subList = list.subList(0, count);
                    } else {
                        subList = list;
                    }
                    logger.info("本次处理案件量：{}", subList.size());
                    List<List<Object[]>> lists = SplitIndexUtil.groupListByQuantity(subList, 2000);
                    CountDownLatch countDownLatch = new CountDownLatch(lists.size());
                    lists.forEach(obj -> {
                        AsyncProcessQueue.executeHalf(() -> {
                            ArrayList<String> caseNos = new ArrayList<>();
                            for (int i = 0; i < obj.size(); i++) {
                                try {
                                    Object[] objects = obj.get(i);
                                    String caseNo = (String) objects[0];
                                    BigDecimal sum = (BigDecimal) objects[1];
                                    String orderNos = (String) objects[2];
                                    String[] split = orderNos.split(",");
                                    caseNos.add(caseNo);
                                    logger.info("开始累加当前还款金额caseNO为:{},金额为{}", caseNo, sum);
                                    caseInfoRepository.updateTaDayMoneyByCaseNumber(sum, caseNo);
                                    String status = caseInfoRepository.findCaseNumber(caseNo) == 0 ? "2" : "1";
                                    logger.info("实时还款记录表客户号为{},状态为{}:", caseNo, status);
                                    repayResultRecordRepository.updateStatusByOrderNo(status, split, caseNo);
                                } catch (Exception e) {
                                    logger.error("更新实时还款金额异常{},具体id为：{}", e, caseNos);
                                }
                            }
                            countDownLatch.countDown();
                        });
                    });
                    try {
                        countDownLatch.await();
                    } catch (InterruptedException e) {
                        logger.error(e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            logger.error("updateTodayMoney错误,{}", e.getMessage());
        }
        return ResponseEntity.ok("");
    }

    /**
     * 获取任务实体
     *
     * @param count
     * @param batchNo
     * @param jobType
     * @return
     */
    public BatchJobStatus getJobStatus(Long count, String status, String batchNo, String jobType) {
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setStatus(status);
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setCompleteCount(count);
        batchJobStatus.setDay(new Date());
        batchJobStatus.setCreatedAt(new Date());
        batchJobStatus.setUpdatedAt(new Date());
        return batchJobStatus;
    }
}
