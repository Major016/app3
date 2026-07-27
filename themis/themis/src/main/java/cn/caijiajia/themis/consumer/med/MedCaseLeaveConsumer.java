package cn.caijiajia.themis.consumer.med;


import cn.caijiajia.collectionbase.bo.MedCaseLeaveMsgBo;
import cn.caijiajia.themis.application.service.mediate.MediateCaseInfoService;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.application.utils.OldDateUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.util.Date;

/**
 * 调解留案消息
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class MedCaseLeaveConsumer implements MessageListener {
    @Resource
    private MediateCaseInfoService mediateCaseInfoService;

    @Override
    public void onMessage(Message message) {
        // 消息体
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("med case leave msg,message:{}", messageBody);
        // 解析消息体
        MedCaseLeaveMsgBo medCaseLeaveMsgBo = JsonUtil.readValue(messageBody, new TypeReference<MedCaseLeaveMsgBo>() {
        });
        // 判断消息体是否为空
        if (medCaseLeaveMsgBo == null) {
            // 打印日志
            log.error("med case leave error,message:{}", messageBody);
            return;
        }
        try {
            String medNo = medCaseLeaveMsgBo.getMedNo();
            Date medLeaveDate = OldDateUtil.convert2Date(medCaseLeaveMsgBo.getMedLeaveDate(), OldDateUtil.YMDHMS2);
            String applyRealName = medCaseLeaveMsgBo.getApplyRealName();
            mediateCaseInfoService.caseLeave(medNo, medLeaveDate, applyRealName);
        } catch (Exception e) {
            log.error("error,medCaseLeaveMsgBo:{}", medCaseLeaveMsgBo, e);
        }
    }


}
