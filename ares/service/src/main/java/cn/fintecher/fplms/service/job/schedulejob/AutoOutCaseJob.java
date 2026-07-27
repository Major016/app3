package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.schedulerplus.client.*;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.mt.BatchJobStatusChildRepository;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * @version 1.0 注:若改动业务流程代码,请在头文件注释新增描述
 * 委外案件自动分配外包公司job
 * 业务流程
 * 1.判断前置依赖job()-UPDATE_RULE_CODE是否完成
 * 2.分片扫描出plc_rule_code表中out_source_way=AUTOMATIC(自动委外)的规则码
 * 3.筛出案件表case_info命中第一步rule_code的案件
 *  -- 4.对第三步筛出的委外案件自动分配到外包公司(参考接口/api/outSourceCase/outSourceAllotConfirm)
 * @version 2.0
 * 4.1 未配置算法的规则码,对第三步筛出的委外案件自动分配到外包公司(参考接口/api/outSourceCase/outSourceAllotConfirm)
 * 4.2 配置算法的规则码,进行算法分配,然后才进行分配到外包公司
 */
@Slf4j
@JobInfo(jobName = "autoOutCaseJob")
@Service
//@RestController
public class AutoOutCaseJob extends JobExecutor {

    @Autowired
    private BatchJobStatusRepository batchJobStatusRepository;

    @Autowired
    private BatchJobStatusChildRepository batchJobStatusChildRepository;

    @Autowired
    private AutoOutCaseHandler autoOutCaseHandler;

    @Override
    //@PostMapping("testAutoJob")
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("AutoOutCaseJob success");
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        // 查找最新的批次号
        String batchNo = batchJobStatusRepository.findBatchJobStatus();
        // 更新规则码job完成了才能执行此job
        String status = batchJobStatusRepository.findStatusByCaseAllot(batchNo, DayBatchImportConstant.UPDATE_RULE_CODE);
        if (!Objects.equals(DayBatchImportConstant.DONE, status)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        // 查看是否存在子任务
        String childStatus = batchJobStatusChildRepository.findStatus(batchNo, DayBatchImportConstant.AUTO_OUT_CASE_JOB, String.valueOf(shardingContext.getShardingItem()));
        if (StringUtils.isEmpty(childStatus) && autoOutCaseHandler.judgejobSwitch(batchNo, shardingContext.getShardingItem())) {
            log.info("开始执行委外案件自动分配外包公司job，开始时间：{}", LocalDateUtils.getDateStr());
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            autoOutCaseHandler.runImportResource(shardingContext.getShardingTotal(), shardingContext.getShardingItem());
            stopWatch.stop();
            log.info("结束执行委外案件自动分配外包公司job，结束时间：{},耗时{}秒", LocalDateUtils.getDateStr(), stopWatch.getTotalTimeSeconds());
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


}
