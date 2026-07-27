package cn.caijiajia.collectionengine.job;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collectionengine.bo.MigrateDateContext;
import cn.caijiajia.collectionengine.common.constant.JobStatusEnum;
import cn.caijiajia.collectionengine.common.constant.JobTypeEnum;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.ares.MtPhoneRelationExample;
import cn.caijiajia.collectionengine.domain.datahub.PhnNumRelationModelM1m2DailyTop5Example;
import cn.caijiajia.collectionengine.mapper.ares.MtPhoneRelationMapper;
import cn.caijiajia.collectionengine.mapper.datahub.PhnNumRelationModelM1m2DailyTop5Mapper;
import cn.caijiajia.collectionengine.service.BatchJobStatusService;
import cn.caijiajia.collectionengine.service.DataHubService;
import cn.caijiajia.collectionengine.service.MtBatchJobStatusService;
import cn.caijiajia.collectionengine.service.executor.PhoneRelationMigrateExecutor;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import static cn.caijiajia.collectionengine.common.constant.JobTypeEnum.PHONE_RELATION_JOB;

/**
 * @Author dengyuanshuai
 * @Description 亲密度同步至ares中间表
 * @Date 2021/12/22
 */
@Slf4j
@JobInfo(jobName = "phoneRelationMigrateJob")
public class PhoneRelationMigrateJob extends JobExecutor {
    @Autowired
    private Configs configs;

    @Autowired
    private BatchJobStatusService batchJobStatusService;

    @Autowired
    private BatchExecutorService batchExecutorService;

    @Autowired
    private MtBatchJobStatusService mtBatchJobStatusService;

    @Resource
    private PhnNumRelationModelM1m2DailyTop5Mapper phnNumRelationModelM1m2DailyTop5Mapper;

    @Resource
    private MtPhoneRelationMapper mtPhoneRelationMapper;

    @Autowired
    private PhoneRelationMigrateExecutor phoneRelationMigrateExecutor;

    @Override
    public JobResult execute(String externalData) {
        //批次号构建，该任务t-2,批次号取昨天的
        Date date = null;
        if (StringUtils.isNotBlank(externalData)) {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMdd");
            try {
                date = simpleDateFormat.parse(externalData);
            } catch (ParseException e) {
                log.error("传参错误", e);
                throw new CjjServerException(e);
            }
        } else {
            date = LocalDateTime.now().minusDays(2).toDate();
        }
        String batchNo = DataHubService.generateBatchNo(date);

        //datahub是否产出数据
        PhnNumRelationModelM1m2DailyTop5Example phnNumRelationModelM1m2DailyTop5Example = new PhnNumRelationModelM1m2DailyTop5Example();
        phnNumRelationModelM1m2DailyTop5Example.createCriteria()
                .andBatchNoEqualTo(batchNo);
        int batchSum = phnNumRelationModelM1m2DailyTop5Mapper.countByExample(phnNumRelationModelM1m2DailyTop5Example);
        if (batchSum < 1) {
            log.info("【phoneRelationMigrateJob】jobType:{} batchNo: {} 不可以运行,datahub数据未产出", PHONE_RELATION_JOB.name(), batchNo);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        // 判断是否在处理中或已完成,处理中或已完成则直接返回
        if (!batchJobStatusService.jobCanStart(batchNo, PHONE_RELATION_JOB.name())) {
            log.info("【phoneRelationMigrateJob】jobType:{} batchNo: {} job状态已完成 不可以运行", PHONE_RELATION_JOB.name(), batchNo);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        //构建上下文信息
        MigrateDateContext migrateDateContext = MigrateDateContext.builder()
                .batchNo(batchNo)
                .pageSize(configs.getCaseMigrateConfigBo().getCaseNum())
                .build();
        migrateDateContext.setContactInfoBatchSum(batchSum);
        log.info("【phoneRelationMigrateJob】 开始在执行jobType:{} migrateDateContext:{}", PHONE_RELATION_JOB.name(), migrateDateContext);

        // 更新job状态为running
        batchJobStatusService.updateBatchJobStatus(batchNo, PHONE_RELATION_JOB.name(), JobStatusEnum.RUNNING, batchSum, 0, 0);

        // 批量执行
        try {
            batchExecutorService.execute(phoneRelationMigrateExecutor, migrateDateContext);
        } catch (Exception e) {
            log.error("联系人亲密度数据同步指旺中间表执行异常,{}", e);
            batchJobStatusService.updateBatchJobStatus(batchNo, PHONE_RELATION_JOB.name(), JobStatusEnum.PAUSED);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }

        //执行完的后置操作
        MtPhoneRelationExample mtPhoneRelationExample = new MtPhoneRelationExample();
        mtPhoneRelationExample.createCriteria().andBatchNoEqualTo(batchNo);
        int count = mtPhoneRelationMapper.countByExample(mtPhoneRelationExample);
        // 将job状态改为完成
        batchJobStatusService.updateBatchJobStatus(batchNo, PHONE_RELATION_JOB.name(), JobStatusEnum.DONE, batchSum, count, batchSum - count);
        // 中间表插入完成标识
        mtBatchJobStatusService.insertMtBatchJobDone(batchNo, PHONE_RELATION_JOB.name());
        log.info("【phoneRelationMigrateJob】 执行完成 jobType:{} batchSum:{} count:{} ", PHONE_RELATION_JOB.name(), batchSum, count);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
