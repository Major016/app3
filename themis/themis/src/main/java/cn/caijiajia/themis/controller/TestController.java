package cn.caijiajia.themis.controller;

import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.redis.client.IRedisClient;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.themis.application.manager.file.OssManager;
import cn.caijiajia.themis.application.utils.FileUtil;
import cn.caijiajia.themis.consumer.repay.RepayResultConsumer;
import cn.caijiajia.themis.domain.constant.RedisCacheKey;
import cn.caijiajia.themis.infrastructure.themis.dao.BatchJobStatusChildDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.BatchJobStatusDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.SftpPushRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.BatchJobStatus;
import cn.caijiajia.themis.infrastructure.themis.pojo.BatchJobStatusChild;
import cn.caijiajia.themis.infrastructure.themis.pojo.SftpPushRecord;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * TestController
 *
 * @author shijianpeng
 */
@SuppressWarnings("all")
@Slf4j
@RestController
@RequestMapping("/test")
public class TestController {
    @Resource(name = "stringObjectRedis")
    private IRedisClient<String, Object> stringObjectRedisClient;
    @Resource(name = "stringStringRedis")
    private IRedisClient<String, String> stringStringRedisClient;
    @Resource
    private OssManager ossManager;
    @Resource
    private BatchJobStatusChildDAO batchJobStatusChildDAO;
    @Resource
    private BatchJobStatusDAO batchJobStatusDAO;
    @Resource
    private SftpPushRecordDAO sftpPushRecordDAO;
    @Autowired
    private ApplicationContext context;
    @Resource
    private RepayResultConsumer repayResultConsumer;

    /**
     * 文件操作
     *
     * @param account    account
     * @param bucketName bucketName
     * @param prefix     prefix
     * @return ObjectListing
     */
    @GetMapping("/fileList")
    public ObjectListing getFileList(String account, String bucketName, String prefix) {
        return ossManager.tryListObjects(account, bucketName, prefix);
    }

    /**
     * 文件信息
     *
     * @param account
     * @param bucketName
     * @param keyName
     * @return
     */
    @GetMapping("/fileInfo")
    public Object getFileInfo(String account, String bucketName, String keyName) {
        try (InputStream inputStream = ossManager.tryDownloadFile(account, bucketName, keyName)) {
            return FileUtil.readFileInput(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 文件上传
     *
     * @param file
     * @param account
     * @param bucketName
     * @param folderName
     * @return
     */
    @PostMapping("/upload")
    public boolean upload(@RequestPart(value = "file") MultipartFile file, String account, String bucketName, String folderName) {
        return ossManager.tryUploadFile(account, bucketName, folderName, file);
    }

    /**
     * 文件删除
     *
     * @param account
     * @param bucketName
     * @param keyNames
     */
    @PostMapping("/delete")
    public void deleteObjects(String account, String bucketName, String keyNames) {
        ossManager.tryDeleteObjects(account, bucketName, Collections.singletonList(keyNames));
    }

    /**
     * 更新Job数据
     *
     * @param batchJobStatus
     * @return
     */
    @PostMapping("/updateBatchJobStatus")
    public int updateBatchJobStatus(@RequestBody BatchJobStatus batchJobStatus) {
        return batchJobStatusDAO.updateByPrimaryKeySelective(batchJobStatus);
    }

    /**
     * 更新JobChild数据
     *
     * @param batchJobStatus
     * @return
     */
    @PostMapping("/updateBatchJobStatusChild")
    public int updateBatchJobStatusChild(@RequestBody BatchJobStatusChild batchJobStatusChild) {
        return batchJobStatusChildDAO.updateByPrimaryKeySelective(batchJobStatusChild);
    }

    /**
     * 更新SftpPushRecord数据
     *
     * @param batchJobStatus
     * @return
     */
    @PostMapping("/updateSftpPushRecord")
    public int updateSftpPushRecord(@RequestBody SftpPushRecord sftpPushRecord) {
        return sftpPushRecordDAO.updateByPrimaryKeySelective(sftpPushRecord);
    }

    /**
     * 手动触发跑批任务
     *
     * @param jobName  jobName
     * @param batchNo   batchNo
     */
    @GetMapping("/runJob")
    @ApiOperation(value = "手动触发跑批任务")
    public void runJob(String jobName, String batchNo){

//        List<String> dpBatchNos = Lists.newArrayList("202510-SHUHE-01", "202510-SHUHE-02", "202510-SHUHE-03", "202510-SHUHE-04");
//        String redisKey = RedisCacheKey.THEMIS_ASSET_DP_BATCH_NO_LIST;
//        stringObjectRedisClient.getRedisOps().opsForSet().add(redisKey, dpBatchNos.toArray(new String[0]));
        JobExecutor bean = context.getBean(jobName, JobExecutor.class);
        Map<String, String> req = new HashMap();
        req.put("batchNo", batchNo);
        bean.execute(JSON.toJSONString(req));
    }
}