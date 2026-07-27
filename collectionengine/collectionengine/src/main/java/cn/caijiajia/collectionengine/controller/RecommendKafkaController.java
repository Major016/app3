package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.bo.RecommendJobConfigBo;
import cn.caijiajia.collectionengine.bo.RecommendModelMsg;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendScoreInfo;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendScoreInfoExample;
import cn.caijiajia.collectionengine.mapper.collectionengine.RecommendScoreInfoMapper;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/26
 */
@RestController
@Slf4j
public class RecommendKafkaController {
    @Resource
    private RecommendScoreInfoMapper recommendScoreInfoMapper;
    @Autowired
    private Configs configs;

    @GetMapping("/recommend/consumer")
    public Object recommendConsumer() {
        RecommendJobConfigBo recommendJobConfigBo = configs.getRecommendJobConfigBo();
        String topic = recommendJobConfigBo.getTopic();
        String groupId = recommendJobConfigBo.getGroupId();
        String bootstrapServer = recommendJobConfigBo.getBootstrapServer();
        String clusterName = recommendJobConfigBo.getClusterName();
        ArrayList<Object> objects = new ArrayList<>();
        Properties properties = new Properties();
        properties.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        properties.put("value.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        properties.put("bootstrap.servers", bootstrapServer);
        properties.put("group.id", groupId);
        // 创建消费者客户端
        KafkaConsumer<String, String> kafkaConsumer = new KafkaConsumer<>(properties);
        // 订阅主题
        kafkaConsumer.subscribe(Collections.singletonList(topic));
        try {
            while (true) {
                ConsumerRecords<String, String> consumerRecords = kafkaConsumer.poll(1000);
                int count = consumerRecords.count();
                if (count > 0) {
                    log.info("消费到{}条消息", count);
                }
                for (ConsumerRecord<String, String> consumerRecord : consumerRecords) {
                    String value = consumerRecord.value();
                    log.info("recommendConsumer消费消息: {}", value);
                    objects.add(value);
                    try {
                        RecommendModelMsg recommendModelMsg = JSON.parseObject(value, RecommendModelMsg.class);
                        if (Objects.isNull(recommendModelMsg)) {
                            continue;
                        }
                        List<RecommendModelMsg.RecommendScoreInfoBo> data = recommendModelMsg.getData();
                        Long createTime = recommendModelMsg.getCreateTime();
                        if (CollectionUtils.isEmpty(recommendModelMsg.getData()) || Objects.isNull(createTime)) {
                            continue;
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
                            log.info("更新推荐模型分 caseNumber:{} agent:{} score:{},msgtime:{},更新条数：{}", caseNumber, collectorId, score, date, i);
                        }

                    } catch (Exception e) {
                        log.error("recommendConsumer消息转换异常{}", e.getMessage());
                    }
                }

                if (count > 0) {
                    break;
                }
            }
        } catch (Exception e) {
            log.error("消费异常{}", e.getMessage());
        } finally {
            kafkaConsumer.close();
        }
        return objects;
    }

}
