package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.*;
import cn.fintecher.fplms.service.job.context.CustTagesContext;
import cn.fintecher.fplms.service.service.CustTagsService;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Slf4j
@JobInfo(jobName = "syncCustTags")
@Component
public class SyncCustTagsJob extends JobExecutor {

    @Autowired
    private CustTagsService custTagsService;

//    @PostMapping("/test")
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("开始执行客户标签同步job，单分片！");
        return execute(shardingContext, externalData);
    }

    //分片
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        log.info("客户标签同步job开始执行,分片号:{}，时间:{}",shardingContext.getShardingItem(),LocalDateUtils.getDateStr());
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String batchNo = this.generateBatchNo(currentDate);
        //构建分案上下文
        CustTagesContext custTagesContext = CustTagesContext.builder()
                .batchNo(batchNo)
                .currentDate(currentDate)
                .shardingItem(shardingContext.getShardingItem())
                .shardingTotal(shardingContext.getShardingTotal())
                .caseCount(0)
                .caseFailCount(0)
                .build();
        try {
            custTagsService.run(custTagesContext);
        } catch (Exception e) {
            log.error("syncCustTags execute error,e:{}",e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,JobCodeMessages.FAIL_MESSAGE);
        }
        log.info("客户标签同步job执行结束，分片号:{}，时间:{}",shardingContext.getShardingItem(),LocalDateUtils.getDateStr());
        return new JobResult(JobCodeMessages.SUCCESS_CODE,JobCodeMessages.SUCCESS_MESSAGE);
    }



    /**
     * 生成批次号
     * @param currentDate
     * @return
     */
    public static String generateBatchNo(Date currentDate){
        return DateUtils.convert2Str(currentDate, DateUtils.YMD)+"001";
    }
}
