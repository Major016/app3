package cn.caijiajia.collectioncore.job;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallRecord;
import cn.caijiajia.collectioncore.repository.dxaicall.DxAiCallRecordRepository;
import cn.caijiajia.collectioncore.service.aicall.dx.DxAiCallService;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * 电销录音下载补偿job
 * @author liuxiang2640
 * @date 2024/09/18
 * description: 电销录音下载补偿job
 */
@Slf4j
@JobInfo(jobName = "dxSoundRecordDownLoadJob")
public class DxSoundRecordDownLoadJob extends JobExecutor {

    @Autowired
    private DxAiCallRecordRepository dxAiCallRecordRepository;

    @Autowired
    private DxAiCallService dxAiCallService;

    @Override
    public JobResult execute(String externalData) {
        try {
            JobCommonContext jobContext = new JobCommonContext();
            if (StringUtils.isNotEmpty(externalData)) {
                jobContext = JSON.parseObject(externalData, JobCommonContext.class);
            }
            Date beginTime = jobContext.getBeginTime() != null ? jobContext.getBeginTime() : DateUtil.dateAdd(new Date(),-3);
            Date endTime = jobContext.getEndTime() != null ? jobContext.getEndTime() : new Date();

            List<DxAiCallRecord> aiCallRecordList = dxAiCallRecordRepository.queryNotDownloadRecord(beginTime, endTime);
            log.info("今日（按更新时间）录音未下载或实时下载失败的录音有,{}条，明细,{}", CollectionUtil.isNotEmpty(aiCallRecordList) ? aiCallRecordList.size() : 0, JSON.toJSONString(aiCallRecordList));
            if (CollectionUtil.isNotEmpty(aiCallRecordList)) {
                aiCallRecordList.forEach(item -> {
                    // 录音下载
                    dxAiCallService.dxUpLoadSoundRecord(item.getBizSerial(),item.getId(),item.getRecordUrl(),item.getCallSerial(),item.getChannelCode());
                });
            }
        } catch (Exception e) {
            log.warn("DxSoundRecordDownLoadJob exception", e);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
