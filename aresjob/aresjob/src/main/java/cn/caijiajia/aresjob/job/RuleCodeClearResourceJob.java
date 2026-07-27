package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.job.context.RuleCodeResourceContext;
import cn.caijiajia.aresjob.job.impl.RuleCodeResourceClearService;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.aresjob.util.LocalDateUtils;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/4/21
 */
@Slf4j
@JobInfo(jobName = "ruleCodeClearResourceJob")
@Service
public class RuleCodeClearResourceJob extends JobExecutor {

    @Autowired
    private RuleCodeResourceClearService ruleCodeResourceClearService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("开始执行规则码清空job，单分片！");
        return execute(shardingContext, externalData);
    }

    //分片
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        log.info("规则码资源清空job开始执行,分片号:{}，时间:{}",shardingContext.getShardingItem(), LocalDateUtils.getDateStr());
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String batchNo = generateBatchNo(currentDate);
        //构建分案上下文
        RuleCodeResourceContext ruleCodeClearDateContext = RuleCodeResourceContext.builder()
                .batchNo(batchNo)
                .currentDate(currentDate)
                .shardingItem(shardingContext.getShardingItem())
                .shardingTotal(shardingContext.getShardingTotal())
                .caseCount(0)
                .caseFailCount(0)
                .build();
        try {
            ruleCodeResourceClearService.run(ruleCodeClearDateContext);
        } catch (Exception e) {
            log.error("dataMigrateJob execute error,e:{}",e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,JobCodeMessages.FAIL_MESSAGE);
        }
        log.info("规则码资源清空job执行结束，分片号:{}，时间:{}",shardingContext.getShardingItem(),LocalDateUtils.getDateStr());
        return new JobResult(JobCodeMessages.SUCCESS_CODE,JobCodeMessages.SUCCESS_MESSAGE);
    }



    /**
     * 生成批次号
     * @param currentDate
     * @return
     */
    public static String generateBatchNo(Date currentDate){
        return DateUtil.convert2Str(currentDate, DateUtil.YMD)+"001";
    }
}
