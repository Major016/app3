package cn.caijiajia.collectionmeasure.controller;


import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.collectionmeasure.application.service.consumer.BadgeConsumerMsgService;
import cn.caijiajia.collectionmeasure.application.service.fees.FeeFinalStatementInfoService;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.application.utils.FileUtil;
import cn.caijiajia.collectionmeasure.application.utils.OssUtil;
import cn.caijiajia.collectionmeasure.domain.message.PerformanceTaskCompleteMsg;
import cn.caijiajia.collectionmeasure.job.fees.CalculateStatementAccountJob;
import cn.caijiajia.collectionmeasure.job.fees.CheckInfoImportJob;
import cn.caijiajia.collectionmeasure.job.fees.CompensateFeeCheckInfoJob;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Date;

/**
 * TestController
 *
 * @author shijianpeng
 */
@Slf4j
@RestController
public class TestController {
//    @Resource(name = "stringObjectRedis")
//    private IRedisClient<String, Object> stringObjectRedisClient;
//    @Resource(name = "stringStringRedis")
//    private IRedisClient<String, String> stringStringRedisClient;
    @Resource
    private OssUtil ossUtil;
    @Resource
    private CalculateStatementAccountJob calculateStatementAccountJob;
    @Resource
    private CheckInfoImportJob checkInfoImportJob;
    @Resource
    private CompensateFeeCheckInfoJob compensateFeeCheckInfoJob;
    @Resource
    private ApplicationContext applicationContext;
    @Resource
    private FeeFinalStatementInfoService feeFinalStatementInfoService;
    @Resource
    private BadgeConsumerMsgService badgeConsumerMsgService;

    /**
     * 测试job
     * @param ex ex
     */
    @GetMapping("/calculateStatementAccountJob")
    public void calculateStatementAccountJob(String ex) {
        calculateStatementAccountJob.execute(ex);
    }

    /**
     * 测试job
     * @param ex ex
     */
    @GetMapping("/checkInfoImportJob")
    public void checkInfoImportJob(String ex, int total, int current) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(total).shardingItem(current).build();
        checkInfoImportJob.execute(shardingContext, ex);
    }

    /**
     * 测试job
     * @param ex ex
     */
    @GetMapping("/compensateFeeCheckInfoJob")
    public void compensateFeeCheckInfoJob(String ex) {
        compensateFeeCheckInfoJob.execute(ex);
    }

    @GetMapping("/fileList")
    public ObjectListing getFileList(String account, String bucketName, String prefix) {
        return ossUtil.tryListObjects(account, bucketName, prefix);
    }

    @GetMapping("/fileInfo")
    public Object getFileInfo(String account, String bucketName, String keyName) {
        try (InputStream inputStream = ossUtil.tryDownloadFile(account, bucketName, keyName)) {
            return FileUtil.readFileInput(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @PostMapping("/upload")
    public boolean upload(@RequestPart(value = "file") MultipartFile file, String account, String bucketName, String folderName) {
        return ossUtil.tryUploadFile(account, bucketName, folderName, file);
    }

    @PostMapping("/delete")
    public void deleteObjects(String account, String bucketName, String keyNames) {
        ossUtil.tryDeleteObjects(account, bucketName, Collections.singletonList(keyNames));
    }

    @GetMapping("/test")
    public void test() {
//        feeFinalStatementInfoService.getSettleAccountCode();
    }

    /**
     * 测试job
     * @param jobName jobName
     * @param ex ex
     */
    @GetMapping("/job/{jobName}")
    public void checkInfoImportJob(@PathVariable String jobName, String ex) {
        JobExecutor bean = applicationContext.getBean(jobName, JobExecutor.class);
        bean.execute(ex);
    }

    /**
     * 测试job
     * @param planCode      planCode
     * @param tenantCode    tenantCode
     * @param date           date
     */
    @GetMapping("/processBadgeMeasureMsg")
    public void processBadgeMeasureMsg(String planCode, String tenantCode, String date) {
        PerformanceTaskCompleteMsg msg = new PerformanceTaskCompleteMsg();
        msg.setPlanCode(planCode);
        msg.setTenantCode(tenantCode);
        //把时间转换成date
        Date executeDate = DateUtils.getExecuteDate(date, DateUtils.YMDHMSS_FORMATTER2);
        msg.setCompleteTime(executeDate);
        badgeConsumerMsgService.processBadgeMeasureMsg(msg);
    }

}

