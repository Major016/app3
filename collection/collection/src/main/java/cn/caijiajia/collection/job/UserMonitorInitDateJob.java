package cn.caijiajia.collection.job;


import cn.caijiajia.collection.service.UserMonitoringService;
import cn.caijiajia.schedulerplus.client.*;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/6/16 17:07
 * 主要包括的指标：新进案件数，新进案件总金额，在催案件数，在催案件总金额
 */
@Slf4j
@JobInfo(jobName = "userMonitorInitDateJob")
@Service
//@RestController
public class UserMonitorInitDateJob extends JobExecutor {

    @Autowired
    private UserMonitoringService userMonitoringService;
//    @GetMapping("testUserMonitorInitDateJob")
    @Override
    public JobResult execute( String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("开始用户监控数据初始化job，单分片！");
        return execute(shardingContext, externalData);
    }

    //分片
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        log.info("开始用户监控数据初始化job,分片号:{}，时间:{}",shardingContext.getShardingItem(), DateUtil.now());
        try {
            userMonitoringService.initDate();
        } catch (Exception e) {
            log.error("结束用户监控数据初始化job execute error,e:{}",e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,JobCodeMessages.FAIL_MESSAGE);
        }
        log.info("用户监控初始化job执行结束，分片号:{}，时间:{}",shardingContext.getShardingItem(),DateUtil.now());
        return new JobResult(JobCodeMessages.SUCCESS_CODE,JobCodeMessages.SUCCESS_MESSAGE);
    }
}
