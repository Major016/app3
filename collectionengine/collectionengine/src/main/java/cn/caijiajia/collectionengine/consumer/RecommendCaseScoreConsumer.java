package cn.caijiajia.collectionengine.consumer;

import cn.caijiajia.collectionengine.bo.RecommendJobConfigBo;
import cn.caijiajia.collectionengine.bo.RecommendModelMsg;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendScoreInfo;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendScoreInfoExample;
import cn.caijiajia.collectionengine.mapper.collectionengine.RecommendScoreInfoMapper;
import cn.caijiajia.kafka.api.MQAutoConsumer;
import cn.caijiajia.kafka.api.MQConsumerFactory;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/22
 */
@Slf4j
@Component
public class RecommendCaseScoreConsumer {
    @Resource
    private RecommendScoreInfoMapper recommendScoreInfoMapper;
    @Autowired
    private MQConsumerFactory factory;
    @Autowired
    private Configs configs;

    @Bean(name = "recommendConsumer")
    public MQAutoConsumer recommendConsumer() throws Exception {
        RecommendJobConfigBo recommendJobConfigBo = configs.getRecommendJobConfigBo();
        String topic = recommendJobConfigBo.getTopic();
        String groupId = recommendJobConfigBo.getGroupId();
        String clusterName = recommendJobConfigBo.getClusterName();
        MQAutoConsumer mqAutoConsumer = factory.buildMQAutoConsumer(clusterName, topic, groupId, msg -> {
            String value = msg.getMsgBodyAsString();
            Integer partition = msg.getPartition();
            log.info("【RecommendCaseScoreConsumer】消费消息: {},partition:{},threadName:{}", value,partition,Thread.currentThread().getName());
            try {
                RecommendModelMsg recommendModelMsg = JSON.parseObject(value, RecommendModelMsg.class);
                if (Objects.isNull(recommendModelMsg)) {
                    return true;
                }
                List<RecommendModelMsg.RecommendScoreInfoBo> data = recommendModelMsg.getData();
                Long createTime = recommendModelMsg.getCreateTime();
                if (CollectionUtils.isEmpty(recommendModelMsg.getData()) || Objects.isNull(createTime)) {
                    return true;
                }
                Date date = new Date(createTime);
                for (RecommendModelMsg.RecommendScoreInfoBo recommendScoreInfoBo : data) {
                    Double score = recommendScoreInfoBo.getScore();
                    Long collectorId = recommendScoreInfoBo.getAgent();
                    String caseNumber = recommendScoreInfoBo.getCaseNumber();
                    if (Objects.isNull(caseNumber) || Objects.isNull(collectorId) || Objects.isNull(score)) {
                        continue;
                    }
                    RecommendScoreInfoExample recommendScoreInfoExample = new RecommendScoreInfoExample();
                    recommendScoreInfoExample.createCriteria()
                            .andCollectorIdEqualTo(collectorId)
                            .andCaseNumberEqualTo(caseNumber)
                            .andMessageTimeLessThan(date);
                    RecommendScoreInfo recommendScoreInfo = new RecommendScoreInfo();
                    recommendScoreInfo.setCollectorId(collectorId);
                    recommendScoreInfo.setCaseNumber(caseNumber);
                    recommendScoreInfo.setScore(score);
                    recommendScoreInfo.setMessageTime(date);
                    int i = recommendScoreInfoMapper.updateByExampleSelective(recommendScoreInfo, recommendScoreInfoExample);
                    log.info("【RecommendCaseScoreConsumer】更新推荐模型分 caseNumber:{} agent:{} score:{},msgtime:{},更新条数：{}", caseNumber, collectorId, score, date, i);
                }

            } catch (Exception e) {
                log.error("【RecommendCaseScoreConsumer】消息转换异常{}", e.getMessage());
            }
            return true;
        });
        return mqAutoConsumer;
    }

}
