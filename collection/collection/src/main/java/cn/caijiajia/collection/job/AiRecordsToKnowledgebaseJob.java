package cn.caijiajia.collection.job;


import cn.caijiajia.collection.common.constant.CollectionTypeEnum;
import cn.caijiajia.collection.common.constant.RedisConstants;
import cn.caijiajia.collection.common.req.ColRecordCallbackReq;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.RealTimeOutsourcedCollectionRecords;
import cn.caijiajia.collection.mapper.RealTimeOutsourcedCollectionRecordsMapper;
import cn.caijiajia.collection.service.RecordInfoService;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Slf4j
@JobInfo(jobName = "aiRecordsToKnowledgebaseJob")
@Service
public class AiRecordsToKnowledgebaseJob extends JobExecutor {

    @Autowired
    private Configs configs;

    @Resource(name = "amqueHistory")
    private RedisClient redisClient;

    @Autowired
    private RecordInfoService recordInfoService;

    @Autowired
    private RealTimeOutsourcedCollectionRecordsMapper realTimeOutsourcedCollectionRecordsMapper;

    @Override
    public JobResult execute(String externalData) {
        Long startId;
        Long endId;
        Map<String, Long> recordsMinMaxId = configs.getRealtimeAiRecordsMinMaxId();
        String callBackUrl = configs.getRealtimeAiRecordsCallBackUrl();
        if (StringUtils.isNotBlank(externalData)) {
            JSONObject jsonObject = JSONObject.parseObject(externalData);
            startId = jsonObject.getLong("startId");
            endId = jsonObject.getLong("endId");
        }else {
            String minId = redisClient.getRedisOps().opsForValue().get(RedisConstants.AI_RECORDS_TO_KNOWLEDGEBASE_MIN_ID);
            endId = recordsMinMaxId.get("endId");
            startId = StringUtils.isBlank(minId) ? recordsMinMaxId.get("startId") : Long.parseLong(minId);
        }
        Long limit = recordsMinMaxId.get("limit");
        log.info("AI录音同步录音库，开始ID:{}， 结束ID:{}， limit:{}", startId, endId, limit);
        List<RealTimeOutsourcedCollectionRecords> records =  realTimeOutsourcedCollectionRecordsMapper.findAllByStartId(startId, endId, limit);
        if (CollectionUtils.isNotEmpty(records)) {
            records.forEach(v -> recordInfoService.sendMsg(v, callBackUrl));
        }else {
            log.info("AI录音未查询到数据");
        }
        if (StringUtils.isBlank(externalData)&&CollectionUtils.isNotEmpty(records)) {
            RealTimeOutsourcedCollectionRecords lastRecords = records.get(records.size() - 1);
            redisClient.getRedisOps().opsForValue().set(RedisConstants.AI_RECORDS_TO_KNOWLEDGEBASE_MIN_ID, lastRecords.getId().toString());
            log.info("AI录音当前最后一条录音ID:{}", lastRecords.getId().toString());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


}
