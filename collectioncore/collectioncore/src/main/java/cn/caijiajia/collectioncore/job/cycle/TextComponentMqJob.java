package cn.caijiajia.collectioncore.job.cycle;

import cn.caijiajia.collectioncore.domain.enums.cycle.QualityDataTypeEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.SmsChatRecordMain;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.WechatChatRecordMain;
import cn.caijiajia.collectioncore.repository.cycle.SmsChatRecordMainBORepository;
import cn.caijiajia.collectioncore.repository.cycle.WechatChatRecordMainBORepository;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/08/29
 */
@Slf4j
@JobInfo(jobName = "textComponentMqJob")
public class TextComponentMqJob extends JobExecutor {

    @Autowired
    private QualityComponentMqJob qualityComponentMqJob;

    @Autowired
    private SmsChatRecordMainBORepository smsChatRecordMainBORepository;

    @Autowired
    private WechatChatRecordMainBORepository wechatChatRecordMainBORepository;

    @Override
    public JobResult execute(String externalData) {
        Map<String, List<String>> componentMap = new HashMap<>();
        List<SmsChatRecordMain> smsChatRecordMainList = smsChatRecordMainBORepository.loadTodayDatas();
        if (CollectionUtils.isNotEmpty(smsChatRecordMainList)) {
            List<String> smsIds = smsChatRecordMainList.stream().map(item -> item.getId().toString()).collect(Collectors.toList());
            componentMap.put(QualityDataTypeEnum.SMS.getCode(), smsIds);
        }
        List<WechatChatRecordMain> weChatChatRecordMainList = wechatChatRecordMainBORepository.loadTodayDatas();
        if (CollectionUtils.isNotEmpty(weChatChatRecordMainList)) {
            List<String> weChatIds = weChatChatRecordMainList.stream().map(item -> item.getId().toString()).collect(Collectors.toList());
            componentMap.put(QualityDataTypeEnum.WECHAT.getCode(), weChatIds);
        }
        qualityComponentMqJob.execute(JSON.toJSONString(componentMap));
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
