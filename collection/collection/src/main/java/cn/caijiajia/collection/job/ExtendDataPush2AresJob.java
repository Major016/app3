package cn.caijiajia.collection.job;

import cn.caijiajia.collection.context.ExtendDataPush2AresContext;
import cn.caijiajia.collection.service.ExtendDataPush2AresService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.schedulerplus.client.*;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2022/7/20 10:40
 */
@Slf4j
@JobInfo(jobName = "extendDataPush2AresJob")
@Service
//@RestController
public class ExtendDataPush2AresJob extends JobExecutor {

    @Autowired
    private ExtendDataPush2AresService extendDataPush2AresService;

    //@GetMapping("testExtendDataPush2AresJob")
    @Override
    public JobResult execute( String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("开始执行扩展字段推送至指望job，单分片！");
        return execute(shardingContext, externalData);
    }

    //分片
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        log.info("推送扩展字段到指望系统job开始执行,分片号:{}，时间:{}",shardingContext.getShardingItem(), DateUtil.now());
        Date currentDate = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        if(StringUtils.isBlank(externalData)){
            log.error("扩展字段推送异常，trigger参数缺失！");
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,JobCodeMessages.FAIL_MESSAGE);
        }
        String aresBatchNo = this.generateAresBatchNo(currentDate);
        String batchNo=externalData+"_"+aresBatchNo;
        //构建分案上下文
        ExtendDataPush2AresContext ruleCodeClearDateContext = ExtendDataPush2AresContext.builder()
                .batchNo(batchNo)
                .aresBatchNo(aresBatchNo)
                .currentDate(currentDate)
                .extendKey(externalData)
                .shardingItem(shardingContext.getShardingItem())
                .shardingTotal(shardingContext.getShardingTotal())
                .caseCount(0)
                .caseFailCount(0)
                .build();
        try {
            extendDataPush2AresService.run(ruleCodeClearDateContext);
        } catch (Exception e) {
            log.error("dataMigrateJob execute error,e:{}",e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,JobCodeMessages.FAIL_MESSAGE);
        }
        log.info("推送扩展字段到指望系统job执行结束，分片号:{}，时间:{}",shardingContext.getShardingItem(),DateUtil.now());
        return new JobResult(JobCodeMessages.SUCCESS_CODE,JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 生成批次号
     * @param currentDate
     * @return
     */
    public static String generateAresBatchNo(Date currentDate){
        return DateUtils.convert2Str(currentDate, DateUtils.YMD)+"001";
    }
}
