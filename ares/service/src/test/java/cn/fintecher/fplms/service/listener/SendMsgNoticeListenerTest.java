package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.service.dto.SendMsgNoticeDTO;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.amqp.core.Message;
import org.springframework.beans.BeanUtils;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
public class SendMsgNoticeListenerTest {
    @Mock
    private CaseInfoRepository caseInfoRepository;

    @InjectMocks
    private SendMsgNoticeListener sendMsgNoticeListener;

    @Mock
    private MsgNoticeService msgNoticeService;

    @Mock
    private ModelMapper modelMapper;

    @Test
    public void testOnMessage() {
        // Arrange

        SendMsgNoticeDTO sendMsgNoticeDTO = new SendMsgNoticeDTO();
        sendMsgNoticeDTO.setCaseNumber("123");
        sendMsgNoticeDTO.setMsgType(NoticeMsgType.APP_LOGIN);
        sendMsgNoticeDTO.setNoticeType(MsgNoticeType.BUSINESS);
        sendMsgNoticeDTO.setMsgName(NoticeMsgName.APP_LOGIN);
        sendMsgNoticeDTO.setMsgContent("123");
        sendMsgNoticeDTO.setNoticeTime(new Date());
        sendMsgNoticeDTO.setUid("123");
        sendMsgNoticeDTO.setUserId(95l);
        MsgNotice msgNotice = new MsgNotice();
        BeanUtils.copyProperties(sendMsgNoticeDTO, msgNotice);

        Message message = new Message(JSONObject.toJSONString(sendMsgNoticeDTO).getBytes(StandardCharsets.UTF_8),null);

        CaseInfo caseInfo = new CaseInfo();
        when(caseInfoRepository.findByUid(sendMsgNoticeDTO.getUid())).thenReturn(caseInfo);
        when(modelMapper.map(sendMsgNoticeDTO, new TypeToken<MsgNotice>() {
        }.getType())).thenReturn(msgNotice);
        doNothing().when(msgNoticeService).saveMsgNotice(any());
        sendMsgNoticeListener.onMessage(message);

    }




    @Test
    public void testOnMessage1() {
        // Arrange

        SendMsgNoticeDTO sendMsgNoticeDTO = new SendMsgNoticeDTO();
        sendMsgNoticeDTO.setCaseNumber("123");
        sendMsgNoticeDTO.setMsgType(NoticeMsgType.APP_LOGIN);
        sendMsgNoticeDTO.setNoticeType(MsgNoticeType.BUSINESS);
        sendMsgNoticeDTO.setMsgName(NoticeMsgName.APP_LOGIN);
        sendMsgNoticeDTO.setMsgContent("123");
        sendMsgNoticeDTO.setNoticeTime(new Date());
        sendMsgNoticeDTO.setUserId(95l);
        MsgNotice msgNotice = new MsgNotice();
        BeanUtils.copyProperties(sendMsgNoticeDTO, msgNotice);

        Message message = new Message(JSONObject.toJSONString(sendMsgNoticeDTO).getBytes(StandardCharsets.UTF_8),null);

        CaseInfo caseInfo = new CaseInfo();
        when(caseInfoRepository.findByCaseNumber(sendMsgNoticeDTO.getCaseNumber())).thenReturn(caseInfo);
        when(modelMapper.map(sendMsgNoticeDTO, new TypeToken<MsgNotice>() {
        }.getType())).thenReturn(msgNotice);
        doNothing().when(msgNoticeService).saveMsgNotice(any());
        sendMsgNoticeListener.onMessage(message);

    }


}
