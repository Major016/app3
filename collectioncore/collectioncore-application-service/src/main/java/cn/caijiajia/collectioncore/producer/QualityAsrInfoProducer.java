package cn.caijiajia.collectioncore.producer;


import cn.caijiajia.collectioncore.domain.bo.QualityAsrCompletedMq;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author andone1024
 * @date 2022/4/11
 * description: QualityAsrInfoProducer
 */
@Component
@Slf4j
public class QualityAsrInfoProducer {


    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * 处理ASR（自动语音识别）完成的消息，将质量数据发送到指定的MQ交换机
     *
     * @param qualityDataId 质量数据的唯一标识符，用于跟踪和管理质量数据
     * @param qualityDataSource 质量数据的来源，表明数据的原始出处
     */
    public void asrCompletedMq(String qualityDataId, String qualityDataSource) {
        // 记录ASR完成消息的接收日志
        log.info("QualityAsrCompletedMq:qualityDataId,{},qualityDataSource,{}", qualityDataId,qualityDataSource);

        // 检查输入参数是否为空，如果任一参数为空，则记录警告日志并返回
        if (StringUtils.isAnyBlank(qualityDataId, qualityDataSource)) {
            log.warn("QualityAsrCompletedMq fail,qualityDataId,{},qualityDataSource,{}", qualityDataId,qualityDataSource);
            return;
        }
        QualityAsrCompletedMq asrCompletedMq = QualityAsrCompletedMq.builder()
                .qualitySourceKey(qualityDataId)
                .source(qualityDataSource)
                .build();
        try {
            rabbitTemplate.convertAndSend(RabbitMqConstants.ASR_COMPLETED_EXCHANGE, null, asrCompletedMq);
            log.info("QualityAsrCompletedMq success,msg:{}", JSON.toJSONString(asrCompletedMq));
        } catch (Exception e) {
            // 如果发送过程中发生异常，记录错误日志
            log.error("QualityAsrCompletedMq fail,msg:{}", JSON.toJSONString(asrCompletedMq), e);
        }
    }
}
