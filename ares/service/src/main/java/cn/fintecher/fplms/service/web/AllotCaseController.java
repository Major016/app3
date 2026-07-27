package cn.fintecher.fplms.service.web;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.BatchJobStatus;
import cn.fintecher.fplms.entity.domain.QRuleCode;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.job.ForecastDistributeScheduled;
import cn.fintecher.fplms.service.job.QueueDistributeScheduled;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.RuleCodeRepository;
import cn.fintecher.fplms.service.service.ManualDayJobLogService;
import cn.fintecher.fplms.service.service.TryToRunService;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * The type Allot case controller.
 *
 * @Author: chenyuhu
 * @Date: 2021 /6/16 10:39
 * @Description:
 */
@RestController
@RequestMapping("/api/allotCase")
@Api(value = "规则码分案逻辑")
public class AllotCaseController {

    private static final Logger logger = LoggerFactory.getLogger(AllotCaseController.class);

    /**
     * The constant jodList.
     */
    public final static List jodList = Arrays.asList(DayBatchImportConstant.CASE_INFO_JOB,DayBatchImportConstant.CASE_RESULT_INFO_JOB,DayBatchImportConstant.LONE_INFO_JOB,DayBatchImportConstant.OUT_COLLECTION_JOB,DayBatchImportConstant.PERSONAL_CONTACT_INFO_JOB);

    @Autowired
    private QueueDistributeScheduled queueDistributeScheduled;

    @Autowired
    private BatchJobStatusRepository batchJobStatusRepository;


    @Autowired
    private TryToRunService tryToRunService;

    @Autowired
    private ManualDayJobLogService manualDayJobLogService;

    @Autowired
    private ForecastDistributeScheduled forecastDistributeScheduled;

    /**
     * Allot case by rule code.
     *
     * @param batchNo the batch no
     */
    @GetMapping("/allotCaseByRuleCode")
    @ApiOperation(value = "规则码分案", notes = "规则码分案")
    public void allotCaseByRuleCode(String batchNo) {
        logger.info("开始执行分案JOB，开始时间：{}", LocalDateUtils.getDateStr());
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        try {
            batchJobStatusRepository.saveAndFlush(getJobStatus(0L, DayBatchImportConstant.RUN_ING, batchNo, DayBatchImportConstant.CASE_DISTRIBUTE_JOB));
        } catch (Exception e) {
            logger.error("分案任务JOB记录插入失败");
        }
        queueDistributeScheduled.distributeCaseByRuleCode(batchNo, null,null);
        batchJobStatusRepository.updateDoneAndCount(0L, batchNo, DayBatchImportConstant.CASE_DISTRIBUTE_JOB);
        logger.info("分案完成,耗时:{}秒", stopWatch.getTotalTimeSeconds());
        stopWatch.stop();
    }

    @Autowired
    private RuleCodeRepository ruleCodeRepository;

    /**
     * Forecast.
     *
     * @param batchNo the batch no
     */
    @GetMapping("/forecast")
    @ApiOperation(value = "预测外呼规则码分案", notes = "预测外呼规则码分案")
    public void forecast(String batchNo) {
        logger.info("开始执行分案JOB，开始时间：{}", LocalDateUtils.getDateStr());
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        BooleanBuilder queueBuilder = new BooleanBuilder();
        queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.eq(RuleCategory.FORECAST)).and(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED));
        List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
        if (!ruleCodeList.isEmpty()) {
            ruleCodeList.forEach(ruleCode -> forecastDistributeScheduled.distributeCaseByRuleCode(batchNo, null, ruleCode.getRuleCode()));
        }
        stopWatch.stop();
        logger.info("分案完成,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
    }


    /**
     * Manual rule code boolean.
     *
     * @param userModel the user model
     * @return the boolean
     */
    @GetMapping("/manualRuleCode")
    @ApiOperation(value = "手动运行规则码", notes = "手动运行规则码")
    public boolean manualRuleCode(@ApiIgnore @CurrentOperator UserModel userModel) {
        Boolean flag = true;
        // 查找最新的批次号
        String batchNo = batchJobStatusRepository.findBatchJobStatus();
        //清除最新批次号的分案JOB
        batchJobStatusRepository.deleteJobByBatchNo(DayBatchImportConstant.CASE_DISTRIBUTE_JOB, batchNo);
        if (StringUtils.isNotEmpty(batchNo)) {
            //日批数据为5个JOB，当5个job状态都为DONE时，执行分案
            Integer doneCount = batchJobStatusRepository.findJobStatus(jodList,batchNo);
            if (doneCount == 5) {
                try {
                    batchJobStatusRepository.saveAndFlush(getJobStatus(0L, DayBatchImportConstant.RUN_ING, batchNo, DayBatchImportConstant.CASE_DISTRIBUTE_JOB));
                } catch (Exception e) {
                    flag = false;
                    logger.error("分案任务JOB记录插入失败");
                }
                try {
                    logger.info("开始执行手动运行规则码，开始时间：{}", LocalDateUtils.getDateStr());
                    StopWatch stopWatch = new StopWatch();
                    stopWatch.start();
                    queueDistributeScheduled.distributeCaseByRuleCode(batchNo, userModel,null);
                    batchJobStatusRepository.updateDoneAndCount(0L, batchNo, DayBatchImportConstant.CASE_DISTRIBUTE_JOB);
                    stopWatch.stop();
                    logger.info("分案完成,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
                } catch (Exception e) {
                    flag = false;
                    manualDayJobLogService.saveManualDayJob(userModel, TaskStatus.FAILURE, null, null, null, "手动运行规则码操作失败," + e, OperatorType.MANUAL_RULE_CODE);
                    logger.info("手动运行规则码失败：{}, 时间：{} ", e, LocalDateUtils.getDateStr());
                }
            } else {
                logger.info("日批数据导入未完成");
                throw new CjjClientException(ErrorResponseConstant.MANUAL_DAY_NOT_COMPLETE_CODE,
                        ErrorResponseConstant.MANUAL_DAY_NOT_COMPLETE_MSG);
            }
        } else {
            logger.info("未找到对应的批次号");
            throw new CjjClientException(ErrorResponseConstant.MANUAL_BATCH_NO_IS_NOT_EXIST_CODE,
                    ErrorResponseConstant.MANUAL_BATCH_NO_IS_NOT_EXIST_MSG);
        }
        return flag;
    }

    /**
     * Gets job status.
     *
     * @param count   the count
     * @param status  the status
     * @param batchNo the batch no
     * @param jobType the job type
     * @return the job status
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


    /**
     * Distribute case by hand rule code string.
     *
     * @param ruleCodes the rule codes
     * @param batchNo   the batch no
     * @param userModel the user model
     * @return the string
     */
    @GetMapping(value = "/distributeCaseByHandRuleCode")
    @ApiOperation(value = "手工执行规则码分案", notes = "手工执行规则码分案")
    public String distributeCaseByHandRuleCode(String ruleCodes,String batchNo,
                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        queueDistributeScheduled.distributeCaseByHandRuleCode(batchNo,ruleCodes,userModel, RunMode.MANUAL.name());
        return "SUCCESS";
    }


    /**
     * Try to run for allot case.
     *
     * @param ruleCodes the rule codes
     * @param userModel the user model
     */
    @GetMapping(value = "/tryToRunForAllotCase")
    @ApiOperation(value = "试跑 - 分案", notes = "试跑 - 分案")
    public void tryToRunForAllotCase(String ruleCodes,
                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        if (StringUtils.isBlank(ruleCodes)){
            throw new CjjClientException(ErrorResponseConstant.TRYTORUN_RULE_CODE_IS_NULL_CODE,
                    ErrorResponseConstant.TRYTORUN_RULE_CODE_IS_NULL_MSG);
        }
        tryToRunService.tryToRunAllotCase(ruleCodes, userModel);
    }



}

