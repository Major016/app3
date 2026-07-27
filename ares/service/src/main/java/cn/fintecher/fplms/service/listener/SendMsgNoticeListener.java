package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.service.dto.SendMsgNoticeDTO;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;

@Component
@Slf4j
public class SendMsgNoticeListener implements MessageListener {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private MsgNoticeService msgNoticeService;

    @Override
    public void onMessage(Message message) {
        log.info("发送消息 message body:{}", message);
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        SendMsgNoticeDTO sendMsgNoticeDTO = JSONObject.parseObject(messageBody, SendMsgNoticeDTO.class);
        try {
            MsgNotice msgNotice = modelMapper.map(sendMsgNoticeDTO, new TypeToken<MsgNotice>() {
            }.getType());
            // 补充案件信息
            boolean isSupplementFinish = false;
            String uid = sendMsgNoticeDTO.getUid();
            if (StringUtils.isNotBlank(uid)) {
                CaseInfo caseInfo = caseInfoRepository.findByUid(uid);
                if (caseInfo != null) {
                    msgNotice.setCaseNumber(caseInfo.getCaseNumber());
                    msgNotice.setUid(caseInfo.getUid());
                    msgNotice.setCustomerName(caseInfo.getCustomerName());
                    isSupplementFinish = true;
                }
            }
            String caseNumber = sendMsgNoticeDTO.getCaseNumber();
            if (!isSupplementFinish && StringUtils.isNotBlank(caseNumber)) {
                CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
                if (caseInfo != null) {
                    msgNotice.setCaseNumber(caseInfo.getCaseNumber());
                    msgNotice.setUid(caseInfo.getUid());
                    msgNotice.setCustomerName(caseInfo.getCustomerName());
                }
            }
            msgNoticeService.saveMsgNotice(msgNotice);
        } catch (Exception e) {
            log.warn("消息发送失败,{}", sendMsgNoticeDTO, e);
        }
    }
}
