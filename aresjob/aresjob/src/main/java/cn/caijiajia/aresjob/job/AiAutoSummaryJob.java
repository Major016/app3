package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.job.context.AiAutoSummaryContext;
import cn.caijiajia.aresjob.job.context.CollectionAchieveContext;
import cn.caijiajia.aresjob.job.impl.AiAutoSummaryService;
import cn.caijiajia.aresjob.job.impl.CollectionAchieveService;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
计算催收达成
 */
@JobInfo(jobName = "aiAutoSummaryJob")
@Slf4j
public class AiAutoSummaryJob extends JobExecutor {

    @Autowired
    private AiAutoSummaryService aiAutoSummaryService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        log.info("aiAutoSummaryJob success");
        return execute(shardingContext, externalData);
    }
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData){
        /*externalData = "{\"tenantCode\":\"zxxj\"}";*/
        log.info("aiAutoSummaryJob start externalData：{}", externalData);
        AiAutoSummaryContext jobContext = new AiAutoSummaryContext();
        jobContext.setShardingTotal(shardingContext.getShardingTotal());
        jobContext.setShardingItem(shardingContext.getShardingItem());
        Optional<JSONObject> optional = Optional.ofNullable(JSONObject.parseObject(externalData));
        if(optional.isPresent()){
            JSONObject jsonObject = optional.get();
            jobContext.setStartTime(jsonObject.containsKey(Constants.START_TIME) ? jsonObject.getDate(Constants.START_TIME) : null);
            jobContext.setEndTime(jsonObject.containsKey(Constants.END_TIME) ? jsonObject.getDate(Constants.END_TIME) : null);
            jobContext.setStartPosition(jsonObject.containsKey(Constants.START_POSITION) ? jsonObject.getInteger(Constants.START_POSITION) : null);
            jobContext.setEndPosition(jsonObject.containsKey(Constants.END_POSITION) ? jsonObject.getInteger(Constants.END_POSITION) : null);
            jobContext.setCallIdList(jsonObject.containsKey(Constants.CALL_ID_LIST) ? jsonObject.getObject(Constants.CALL_ID_LIST, ArrayList.class) : null);
        }
        List<String> callIdList = jobContext.getCallIdList();
        Date startTime = jobContext.getStartTime();
        Date endTime = jobContext.getEndTime();
        if (CollectionUtils.isEmpty(callIdList) && (Objects.isNull(startTime) || Objects.isNull(endTime))) {
            jobContext.setManual(false);
        } else {
            jobContext.setManual(true);
        }

        aiAutoSummaryService.execute(jobContext);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}
