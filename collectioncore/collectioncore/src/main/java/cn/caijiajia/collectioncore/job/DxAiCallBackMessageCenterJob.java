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
 * 电销ai外呼话务结果回调通知中心兜底job
 * @author liuxiang2640
 * @date 2024/10/08
 */
@Slf4j
@JobInfo(jobName = "dxAiCallBackMessageCenterJob")
public class DxAiCallBackMessageCenterJob extends JobExecutor {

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
            Date beginTime = jobContext.getBeginTime() != null ? jobContext.getBeginTime() :  DateUtil.dateAdd(new Date(),-3);
            Date endTime = jobContext.getEndTime() != null ? jobContext.getEndTime() : new Date();

            List<DxAiCallRecord> callBackFailRecords = dxAiCallRecordRepository.queryCallBackFailRecords(beginTime, endTime);
            log.info("callBackFailRecords,{}条，callBackFailRecords明细,{}", CollectionUtil.isNotEmpty(callBackFailRecords) ? callBackFailRecords.size() : 0, JSON.toJSONString(callBackFailRecords));
            if (CollectionUtil.isNotEmpty(callBackFailRecords)) {
                callBackFailRecords.forEach(item -> {
                    dxAiCallService.callbackMessageCore(item.getRecordLocalUrl(),item,dxAiCallService.getChatLogs(item.getCallSerial()));
                });
            }
        } catch (Exception e) {
            log.warn("dxAiCallBackMessageCenterJob exception", e);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
