package cn.caijiajia.collection.job;


import cn.caijiajia.collection.service.UserMonitoringService;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/6/16 17:07
 * 主要包括的指标：新进案件数，新进案件总金额，在催案件数，在催案件总金额
 */
@Slf4j
@JobInfo(jobName = "userMonitorFullDateJob2")
@Service
public class UserMonitorFullDateJob2 extends JobExecutor {

    @Autowired
    private UserMonitoringService userMonitoringService;

    @Override
    public JobResult execute( String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    //分片
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            userMonitoringService.fullDate2(shardingContext.getShardingTotal(),shardingContext.getShardingItem());
        } catch (Exception e) {
            log.error("开始执行用户监控数据填充2 execute error,e:{}",e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE,JobCodeMessages.SUCCESS_MESSAGE);
    }
}
