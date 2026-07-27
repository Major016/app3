package cn.caijiajia.collection.producer;

import cn.caijiajia.collection.common.constant.RabbitMqConstants;
import cn.caijiajia.collection.domain.batch.AvayaRecordExportBatch;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class AvayaRecordExportProducer {
    @Resource(name = "rabbitTemplate") private CjjRabbitTemplate rabbitTemplate;

    /**
     * 发送“文件导出成功”消息
     * @param exportBatch “导出批次”消息详情
     */
    public void sendExportSuccessMsg(AvayaRecordExportBatch exportBatch){
        String exchange = RabbitMqConstants.EXCHANGE_AVAYA_RECORDS_EXPORT_TOPIC;

        try {
            rabbitTemplate.convertAndSend(exchange, null, exportBatch);
        } catch (Exception e) {
            log.error("Failed to send msg into queue: " + exchange + ",msg:" + JSON.toJSONString(exportBatch), e);
        }
    }
}

