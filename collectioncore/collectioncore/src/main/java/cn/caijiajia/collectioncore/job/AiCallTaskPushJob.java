package cn.caijiajia.collectioncore.job;

import cn.caijiajia.collectioncore.common.req.AiCallSendGetwayRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallTaskPushResp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.AiCallTaskPushConfigBo;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleStatusStringEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecordPush;
import cn.caijiajia.collectioncore.repository.AiCallRecordPushRepository;
import cn.caijiajia.collectioncore.service.supplier.client.JieTongSupplierClient;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liuxiang2640
 * @date 2023/8/4
 * description: 背景：AI外呼名单批量推送供应商job
 */
@Slf4j
@JobInfo(jobName = "aiCallTaskPushJob")
public class AiCallTaskPushJob extends JobExecutor {

    @Autowired
    private AiCallRecordPushRepository aiCallRecordPushRepository;

    @Autowired
    private Configs config;

    @Resource
    private DistributedLock distributedLock;

    @Resource
    private JieTongSupplierClient supplierClient;

    @Override
    public JobResult execute(String externalData) {
        Date endTime = new Date();
        Date startTime = DateUtil.getStartOfDay(endTime);
        if (StringUtils.isNotBlank(externalData)) {
            JobParam jobParam = JSON.parseObject(externalData, JobParam.class);
            startTime = jobParam.startTime;
            endTime = jobParam.endTime;
        }
        Map<String, AiCallTaskPushConfigBo> aiCallTaskPushMapping = config.getAiCallTaskPushMapping();
        for (Map.Entry<String, AiCallTaskPushConfigBo> channelInfo : aiCallTaskPushMapping.entrySet()) {
            String channelCode = channelInfo.getKey();
            AiCallTaskPushConfigBo channelInfoValue = channelInfo.getValue();
            Date finalStartTime = startTime;
            Date finalEndTime = endTime;
            new Thread(() ->
                    this.handle(finalStartTime, finalEndTime, channelCode, channelInfoValue)
            ).start();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void handle(Date finalStartTime, Date finalEndTime, String channelCode, AiCallTaskPushConfigBo channelInfoValue) {
        String redisKey = channelCode + "AI_BATCH_TASK_PUSH_JOB";
        try {
            boolean isLock = distributedLock.tryLock(redisKey, 30, 7200);
            if (!isLock) {
                log.info("当前供应商:{}外呼任务正在推送", channelCode);
                return;
            }
            //捞取当前供应商下未推送或推送失败的外呼任务记录
            Long id = aiCallRecordPushRepository.selectMaxId(finalStartTime, finalEndTime, channelCode);
            if (id == null) {
                log.info("当前job轮次，供应商:{}，无初始化或失败的推送记录，结束本轮次轮询", channelCode);
                return;
            }
            Long maxId=id+1;
            while (true) {
                List<AiCallRecordPush> pushList = aiCallRecordPushRepository.queryByTimeAndChannel(maxId, finalStartTime, finalEndTime, channelCode, channelInfoValue.getPushLimitCount());
                log.info("channelCode:{},pushList:{}", channelCode, JSON.toJSONString(pushList));
                if (CollectionUtils.isEmpty(pushList)) {
                    log.info("渠道:{},当前job轮次外呼任务已推送完毕", channelCode);
                    break;
                }
                List<AiCallSendGetwayRequest> requestList = pushList.stream().map(aiCallRecordPush ->
                        JSON.parseObject(aiCallRecordPush.getParam(), AiCallSendGetwayRequest.class)
                ).collect(Collectors.toList());

                AiCallTaskPushResp aiCallTaskPushResp = supplierClient.pushAiCallSupplier(requestList, channelInfoValue);
                updatePushStatus(aiCallTaskPushResp, pushList);
                maxId = pushList.get(pushList.size() - 1).getId();
            }
        } catch (Exception e) {
            log.warn("当前供应商:{}外呼任务推送异常", channelCode, e);
        } finally {
            distributedLock.unlock(redisKey);
        }

    }

    private void updatePushStatus(AiCallTaskPushResp aiCallTaskPushResp, List<AiCallRecordPush> pushList) {
        //成功
        if (aiCallTaskPushResp != null && "000".equals(aiCallTaskPushResp.getCode()) && CollectionUtils.isEmpty(aiCallTaskPushResp.getData())) {
            aiCallRecordPushRepository.updatePushStatus(CycleStatusStringEnum.SUCCESS, pushList);
        } else {
            //失败
            Map<String, AiCallTaskPushResp.FailData> failDataMap = null;
            if (null != aiCallTaskPushResp && CollectionUtils.isNotEmpty(aiCallTaskPushResp.getData())) {
                failDataMap = aiCallTaskPushResp.getData().stream().collect(Collectors.toMap(AiCallTaskPushResp.FailData::getBizSerial, Function.identity(), (key1, key2) -> key1));
            }
            Map<String, AiCallTaskPushResp.FailData> finalFailDataMap = failDataMap;
            log.info("failDataMap:{}", JSON.toJSONString(finalFailDataMap));
            List<AiCallRecordPush> pushResult = pushList.stream().map(aiCallRecordPush ->
                    AiCallRecordPush.builder()
                            .id(aiCallRecordPush.getId())
                            .pushStatus(finalFailDataMap != null && null == finalFailDataMap.get(aiCallRecordPush.getBizSerial()) ? CycleStatusStringEnum.SUCCESS.getCode() : CycleStatusStringEnum.FAIL.getCode())
                            .pushCount(aiCallRecordPush.getPushCount() + 1)
                            .lastPushFailReason(finalFailDataMap != null && null != finalFailDataMap.get(aiCallRecordPush.getBizSerial()) ? finalFailDataMap.get(aiCallRecordPush.getBizSerial()).getFailureReason() : null)
                            .updatedAt(new Date())
                            .build()
            ).collect(Collectors.toList());
            aiCallRecordPushRepository.updateListByPrimaryKey(pushResult);
        }


    }



    @Data
    static class JobParam {
        Date startTime;
        Date endTime;
    }


}
