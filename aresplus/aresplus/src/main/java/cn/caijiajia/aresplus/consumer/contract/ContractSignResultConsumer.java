package cn.caijiajia.aresplus.consumer.contract;

import cn.caijiajia.aresplus.application.service.login.FaceRecognizeService;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;

/**
 * 协议签署结果
 *
 * @author shijianpeng
 */
@Component
@Slf4j
public class ContractSignResultConsumer implements MessageListener {
    @Resource
    private FaceRecognizeService faceRecognizeService;

    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("message:{}", messageBody);
        ContractCreatedRespV2 contractCreatedRespV2 = JsonUtil.readValue(messageBody, new TypeReference<ContractCreatedRespV2>() {
        });
        if (contractCreatedRespV2 == null) {
            log.error("read json error:{}", messageBody);
            return;
        }
        try {
            // 是否是人脸协议签署结果
            if (faceRecognizeService.isFaceAgreement(contractCreatedRespV2)) {
                // 人脸协议签署结果处理
                faceRecognizeService.tryDealDataAfterSign(contractCreatedRespV2);
            }
        } catch (CjjClientException e) {
            log.warn("warn,contractCreatedRespV2:{}", contractCreatedRespV2, e);
        } catch (Exception e) {
            log.error("error,contractCreatedRespV2:{}", contractCreatedRespV2, e);
        }
    }

}
