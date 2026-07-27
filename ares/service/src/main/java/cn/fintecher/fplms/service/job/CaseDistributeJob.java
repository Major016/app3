package cn.fintecher.fplms.service.job;


import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.common.enums.RunMode;
import cn.fintecher.fplms.entity.domain.BatchJobStatus;
import cn.fintecher.fplms.entity.domain.PlcRuleCodeDistribution;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.PlcRuleCodeDistributionRespository;
import cn.fintecher.fplms.service.utils.BatchUtil;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.*;

/**
 * @author admin
 */
@Slf4j
@JobInfo
@Component
public class CaseDistributeJob extends JobExecutor {

    private static final Logger logger = LoggerFactory.getLogger(CaseDistributeJob.class);

    public final static List jodList = Arrays.asList(DayBatchImportConstant.CASE_INFO_JOB,DayBatchImportConstant.CASE_RESULT_INFO_JOB,DayBatchImportConstant.LONE_INFO_JOB,DayBatchImportConstant.OUT_COLLECTION_JOB,DayBatchImportConstant.PERSONAL_CONTACT_INFO_JOB);


    @Autowired
    private QueueDistributeScheduled queueDistributeScheduled;

    @Autowired
    private BatchJobStatusRepository batchJobStatusRepository;

    /**
     * 分案完成标识  flase未完成  true 已完成
     */
    private Boolean flag = false;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    PlcRuleCodeDistributionRespository plcRuleCodeDistributionRespository;

    @Override
    public JobResult execute(String externalData) {
        try {
            // 当日批次号
            String batchNo = BatchUtil.getBatchNo();
            //案件导入、分案结果导入、订单导入、联系人导入为DONE时，执行分案
            //LONE_INFO_JOB、CASE_INFO_JOB、PERSONAL_CONTACT_INFO_JOB、CASE_RESULT_INFO_JOB
            List<BatchJobStatus> doneCount = batchJobStatusRepository.findByBatchNoAndStatusAndTenantCodeAndJobTypeIn(batchNo, DayBatchImportConstant.DONE, Tenant.SHUHE.getCode(),
                    Lists.newArrayList(DayBatchImportConstant.CASE_INFO_JOB,
                            DayBatchImportConstant.CASE_RESULT_INFO_JOB,
                            DayBatchImportConstant.LONE_INFO_JOB,
                            DayBatchImportConstant.PERSONAL_CONTACT_INFO_JOB));

            if(CollectionUtils.isNotEmpty(doneCount) && doneCount.size()==4){
                String status = batchJobStatusRepository.findStatusByCaseAllot(batchNo, DayBatchImportConstant.CASE_DISTRIBUTE_JOB);
                if (StringUtils.isEmpty(status)){
                        try {
                            batchJobStatusRepository.saveAndFlush(getJobStatus(0L,DayBatchImportConstant.RUN_ING, batchNo, DayBatchImportConstant.CASE_DISTRIBUTE_JOB));
                        }catch (Exception e){
                            logger.error("分案任务JOB记录插入失败");
                        }
                        try {
                            logger.info("开始执行分案JOB，开始时间：{}",LocalDateUtils.getDateStr());
                            StopWatch stopWatch = new StopWatch();
                            stopWatch.start();
                            //串行模式
                            if(switchConfigs.getRuleCodeDistributeSwitch()==0){
                                queueDistributeScheduled.distributeCaseByRuleCodeSerial(batchNo,null, RunMode.JOB.name());
                            }else{
                                //并行模式
                                queueDistributeScheduled.distributeCaseByRuleCode(batchNo,null,RunMode.JOB.name());
                            }

                            List<PlcRuleCodeDistribution> plcRuleCodeDistributions =plcRuleCodeDistributionRespository.findByBatchNo(batchNo);
                            if(CollectionUtils.isEmpty(plcRuleCodeDistributions)){
                                batchJobStatusRepository.updateDoneAndCount(0L,batchNo, DayBatchImportConstant.CASE_DISTRIBUTE_JOB);
                            }else{
                                //发现有未完成的分案任务，则更新为暂停状态
                                batchJobStatusRepository.updateStatusAndCount(0L,batchNo, DayBatchImportConstant.CASE_DISTRIBUTE_JOB,DayBatchImportConstant.PAUSED);

                            }
                            stopWatch.stop();
                            logger.info("分案完成,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
                        } catch (Exception e) {
                            logger.error("规则码执行分案失败",e);
                        }
                }else if(Objects.equals(status,DayBatchImportConstant.PAUSED)) {
                    logger.info("启动开始跑未成功的");
                    List<PlcRuleCodeDistribution> plcRuleCodeDistributions =plcRuleCodeDistributionRespository.findByBatchNo(batchNo);
                    //如果没有未完成的分案任务，则更新为DONE状态
                    if(CollectionUtils.isEmpty(plcRuleCodeDistributions)){
                        batchJobStatusRepository.updateDoneAndCount(0L,batchNo, DayBatchImportConstant.CASE_DISTRIBUTE_JOB);
                        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
                    }
                    //把状态改为RUN_ING
                    batchJobStatusRepository.updateStatusAndCount(0L,batchNo, DayBatchImportConstant.CASE_DISTRIBUTE_JOB,DayBatchImportConstant.RUN_ING);
                    //根据未完成的任务进行分案
                    Set<String> ruleCodeSet = new HashSet<>();
                    for(int i=0;i<plcRuleCodeDistributions.size();i++){
                        if(ruleCodeSet.contains(plcRuleCodeDistributions.get(i).getRuleCode())){
                            continue;
                        }
                        ruleCodeSet.add(plcRuleCodeDistributions.get(i).getRuleCode());
                        //更新分案信息
                        plcRuleCodeDistributionRespository.updatePlcRuleCodeDistributionByBatchNo(batchNo,plcRuleCodeDistributions.get(i).getRuleCode());
                        //进行分案
                        queueDistributeScheduled.distributeCaseByHandRuleCode(batchNo,plcRuleCodeDistributions.get(i).getRuleCode(),null,RunMode.JOB.name());
                    }
                    List<PlcRuleCodeDistribution> plcRuleCodeDistributionList =plcRuleCodeDistributionRespository.findByBatchNo(batchNo);
                    if(CollectionUtils.isEmpty(plcRuleCodeDistributionList)){
                        batchJobStatusRepository.updateDoneAndCount(0L,batchNo, DayBatchImportConstant.CASE_DISTRIBUTE_JOB);
                    }else{
                        //发现有未完成的分案任务，则更新为暂停状态
                        batchJobStatusRepository.updateStatusAndCount(0L,batchNo, DayBatchImportConstant.CASE_DISTRIBUTE_JOB,DayBatchImportConstant.PAUSED);
                    }

                }else if(Objects.equals(status,DayBatchImportConstant.RUN_ING)) {
                    logger.info("正在执行分案JOB");
                }else {
                    logger.info("已完成分案JOB");
                }
            }else {
                logger.info("日批数据导入未完成");
            }
        } catch (Exception e) {
            logger.info("caseDistributeJob,执行分案错误信息，{}",e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


    public BatchJobStatus getJobStatus(Long count, String status, String batchNo, String jobType){
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setStatus(status);
        batchJobStatus.setBatchNo(batchNo);
        batchJobStatus.setJobType(jobType);
        batchJobStatus.setCompleteCount(count);
        batchJobStatus.setDay(new Date());
        batchJobStatus.setCreatedAt(new Date());
        batchJobStatus.setTenantCode(Tenant.SHUHE.getCode());
        batchJobStatus.setUpdatedAt(new Date());
        return batchJobStatus;
    }


}
