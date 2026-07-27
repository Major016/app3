package cn.caijiajia.collectionchannel.application.service.followup;

import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.configuration.FollowupAccount;
import cn.caijiajia.collectionchannel.infrastructure.constant.BaseConstants;
import cn.caijiajia.collectionchannel.infrastructure.constant.RedisConstant;
import cn.caijiajia.collectionchannel.infrastructure.dao.AdsAppCollectFollowupRecordFeedbackDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.AdsAppCollectPushFollowupRecordResultDfDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.PlcBatchJobStatusDAO;
import cn.caijiajia.collectionchannel.infrastructure.enums.CollectionJobStatusEnum;
import cn.caijiajia.collectionchannel.infrastructure.po.*;
import cn.caijiajia.collectionchannel.infrastructure.util.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import com.csvreader.CsvWriter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.*;

/**
 * The type Followup push service.
 */
@Service
@Slf4j
public class FollowupPushService {

    private static final String[] followupHead={"批次号","客户号","案件号","入催时间","催收时间","呼叫方式","呼叫号码","催收员","催收机构","联系人姓名","联系人类型"
            ,"联系电话","社会关系","电话状态","结果代码","结果代码描述","备注","录音地址","短信内容","短信发送时间","短信触达状态"};

    @Autowired
    private AdsAppCollectFollowupRecordFeedbackDAO adsAppCollectFollowupRecordFeedbackDAO;
    @Autowired
    private AdsAppCollectPushFollowupRecordResultDfDAO adsAppCollectPushFollowupRecordResultDfDAO;
    @Autowired
    private PlcBatchJobStatusDAO plcBatchJobStatusDAO;
    @Autowired
    private Configs configs;
    @Autowired
    private DistributedLock distributedLock;

    /**
     * Run job.
     *
     * @param jobContext the job context
     */
    public void runJob(FollowUpJobContext jobContext) {
        String tenantCode = jobContext.getTenantCode();
        Date executeDate = jobContext.getExecuteDate();
        String jobType ="TENANT_FOLLOWUP_PUSH_JOB";
        String key = RedisConstant.REDIS_KEY_PREFIX + jobType + tenantCode;
        String simpleBatchNo = BatchNoUtil.getSimpleBatchNo(executeDate);
        try{
            distributedLock.lock(key);
            //任务校验
            AdsAppCollectPushFollowupRecordResultDfExample recordExample =new AdsAppCollectPushFollowupRecordResultDfExample();
            recordExample.createCriteria().andBatchNoEqualTo(simpleBatchNo).andTenantCodeEqualTo(tenantCode);
            List<AdsAppCollectPushFollowupRecordResultDf> resultDfs = adsAppCollectPushFollowupRecordResultDfDAO.selectByExample(recordExample);
            if(CollectionUtils.isEmpty(resultDfs)){
                log.info("{}今日回传催记标识未完成", tenantCode);
                return ;
            }
            PlcBatchJobStatusExample example =  new PlcBatchJobStatusExample();
            example.createCriteria().andJobTypeEqualTo(jobType).andBatchNoEqualTo(simpleBatchNo);
            List<PlcBatchJobStatus> plcBatchJobStatuses = plcBatchJobStatusDAO.selectByExample(example);
            if(!CollectionUtils.isEmpty(plcBatchJobStatuses)){
                PlcBatchJobStatus plcBatchJobStatus = plcBatchJobStatuses.get(0);
                if(Arrays.asList("DONE","RUN_NING").contains(plcBatchJobStatus.getStatus())){
                    log.info("{}今日回传催记任务已存在", tenantCode);
                    return ;
                }
            }
            List<Long> ids = adsAppCollectFollowupRecordFeedbackDAO.selectIds(simpleBatchNo,tenantCode);
//            if(CollectionUtils.isEmpty(ids)){
//                log.info("今日无需回传催记内容");
//                return ;
//            }
            checkMkdir(BaseConstants.TMP_FOLLOWUP_FOLDER);
            if(CollectionUtils.isEmpty(plcBatchJobStatuses)){
                PlcBatchJobStatus batchJobStatus = new PlcBatchJobStatus();
                batchJobStatus.setStatus(CollectionJobStatusEnum.RUN_NING.name());
                batchJobStatus.setBatchNo(simpleBatchNo);
                batchJobStatus.setJobType(jobType);
                batchJobStatus.setCompleteCount(0L);
                batchJobStatus.setDay(new Date());
                batchJobStatus.setCreatedAt(new Date());
                batchJobStatus.setUpdatedAt(new Date());
                batchJobStatus.setTenantCode(tenantCode);
                plcBatchJobStatusDAO.insert(batchJobStatus);
            }else{
                PlcBatchJobStatus plcBatchJobStatus = plcBatchJobStatuses.get(0);
                plcBatchJobStatus.setStatus(CollectionJobStatusEnum.RUN_NING.name());
                plcBatchJobStatus.setCompleteCount(0L);
                plcBatchJobStatus.setUpdatedAt(new Date());
                plcBatchJobStatusDAO.updateByPrimaryKey(plcBatchJobStatus);
            }
            Calendar instance = Calendar.getInstance();
            instance.setTime(new Date());
            instance.add(Calendar.DATE,-1);
            Date time = instance.getTime();
            String fileName = "Followup" + DateUtils.convert2Str(time,DateUtils.YMD) +".csv";
            String zipfileName =  DateUtils.convert2Str(time, DateUtils.YMD) + ".zip";
            String filepath= BaseConstants.TMP_FOLLOWUP_FOLDER + "/"+fileName;
            String zipfilepath= BaseConstants.TMP_FOLLOWUP_FOLDER + "/"+zipfileName;
            CsvWriter csvWriter = null;
            try{
                File dataFile = new File(filepath);
                csvWriter = new CsvWriter(dataFile.getCanonicalPath(), ',', Charset.forName("UTF-8"));
                csvWriter.writeRecord(followupHead);
                if (CollectionUtils.isEmpty(ids)) {
                    log.info("今日无需回传催记内容");
                }else{
                    List<List<Long>> lists = SplitIndexUtil.groupListByQuantity(ids, configs.getCollectionChannelFollowupSplitNum());
                    List<AdsAppCollectFollowupRecordFeedback> adsAppCollectFollowupRecordFeedbacks;
                    for (List<Long> list : lists) {
                        AdsAppCollectFollowupRecordFeedbackExample feedexample = new AdsAppCollectFollowupRecordFeedbackExample();
                        feedexample.createCriteria().andIdIn(list);
                        adsAppCollectFollowupRecordFeedbacks = adsAppCollectFollowupRecordFeedbackDAO.selectByExample(feedexample);
                        for (AdsAppCollectFollowupRecordFeedback feedback : adsAppCollectFollowupRecordFeedbacks) {
                            if (StringUtils.isNotBlank(feedback.getSmsContent())) {
                                feedback.setSmsContent(feedback.getSmsContent().replaceAll(",", "#^^#"));
                            }
                            if (StringUtils.isNotBlank(feedback.getFollowContent())) {
                                feedback.setFollowContent(feedback.getFollowContent().replaceAll(",", "#^^#"));
                            }
                            String[] record = {feedback.getBatchNo(), feedback.getCustomerNo(), feedback.getCaseNumber(),
                                    DateUtils.convert2Str(feedback.getBatchTime(), DateUtils.YMDHMS2), DateUtils.convert2Str(feedback.getCollectStartTime(), DateUtils.YMDHMS2),
                                    feedback.getCallType(), feedback.getCallNumber(), feedback.getCollectorId(), feedback.getCollectOrg(), feedback.getContactName(),
                                    feedback.getContactRelation(), feedback.getContactValue(), feedback.getSocialRelation(), feedback.getCallStatus(), feedback.getPhoneCode(),
                                    feedback.getPhoneCodeDesc(), feedback.getFollowContent(), feedback.getRecordFileUrl(), feedback.getSmsContent(), DateUtils.convert2Str(feedback.getSmsSendTime(), DateUtils.YMDHMS2),
                                    feedback.getSmsSendStatus()};
                            csvWriter.writeRecord(record);
                        }
                    }
                }
            }catch (Exception e){
                log.error("{}:生成csv文件失败",zipfileName,e);
                PlcBatchJobStatus endjob = new PlcBatchJobStatus();
                endjob.setStatus(CollectionJobStatusEnum.FAIL.name());
                endjob.setUpdatedAt(new Date());
                PlcBatchJobStatusExample ex = new PlcBatchJobStatusExample();
                ex.createCriteria().andBatchNoEqualTo(simpleBatchNo).andJobTypeEqualTo(jobType).andTenantCodeEqualTo(tenantCode);
                plcBatchJobStatusDAO.updateByExampleSelective(endjob,ex);
                throw new CjjClientException(1,"生成csv文件失败："+fileName);
            }finally {
                if (csvWriter != null) {
                    csvWriter.close();
                }
            }
            String pwd = configs.getCollectionChannelFollowupPassword();
            Zip4jUtil.zipFileWithPassword(filepath, zipfilepath, pwd);
            Map<String, FollowupAccount> collectionChannelFollowupAccount = configs.getCollectionChannelFollowupAccount();
            FollowupAccount followupAccount = collectionChannelFollowupAccount.get(tenantCode);
            SftpServer sftpServer = SftpServer.builder()
                    .host(followupAccount.getHost())
                    .port(followupAccount.getPort())
                    .username(followupAccount.getUsername())
                    .password(followupAccount.getPassword())
                    .build();
            SFTPUtil sftp = new SFTPUtil(sftpServer);
            try {
                InputStream zipInput = new FileInputStream(zipfilepath);
                sftp.login();
                sftp.upload(followupAccount.getPath(), zipfileName, zipInput);
            } catch (Exception e) {
                PlcBatchJobStatus endjob = new PlcBatchJobStatus();
                endjob.setStatus(CollectionJobStatusEnum.FAIL.name());
                endjob.setUpdatedAt(new Date());
                PlcBatchJobStatusExample ex = new PlcBatchJobStatusExample();
                ex.createCriteria().andBatchNoEqualTo(simpleBatchNo).andJobTypeEqualTo(jobType).andTenantCodeEqualTo(tenantCode);
                plcBatchJobStatusDAO.updateByExampleSelective(endjob,ex);
                log.error("{}:sftp文件上传失败,error",zipfileName,e);
                throw new CjjClientException(1,"sftp文件上传失败："+fileName);
            } finally {
                sftp.logout();
            }
            PlcBatchJobStatus endjob = new PlcBatchJobStatus();
            endjob.setStatus(CollectionJobStatusEnum.DONE.name());
            endjob.setCompleteCount(Long.valueOf(ids.size()));
            endjob.setUpdatedAt(new Date());
            PlcBatchJobStatusExample ex = new PlcBatchJobStatusExample();
            ex.createCriteria().andBatchNoEqualTo(simpleBatchNo).andJobTypeEqualTo(jobType).andTenantCodeEqualTo(tenantCode);
            plcBatchJobStatusDAO.updateByExampleSelective(endjob,ex);
            cleanDir(BaseConstants.TMP_FOLLOWUP_FOLDER);
            log.info("催记回传文件已完成");
        }finally {
            distributedLock.unlock(key);
        }

    }

    private void checkMkdir(String path){
        File folder = new File(path);
        if (!folder.exists()) {
            try {
                folder.mkdirs();
            } catch (Exception e) {
                throw new CjjServerException(e);
            }
        }
    }

    /**
     * Clean dir.
     *
     * @param path the path
     */
    public void cleanDir(String path){
        try{
            File directory = new File( path);
            FileUtils.cleanDirectory(directory);
        }catch (Exception e){
            log.warn("清理文件失败");
        }

    }
}
