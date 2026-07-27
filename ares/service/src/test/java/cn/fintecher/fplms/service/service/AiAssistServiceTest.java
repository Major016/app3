package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.MessageType;
import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.domain.PlcLostContactDetail;
import cn.fintecher.fplms.entity.domain.PlcLostContactVirtualId;
import cn.fintecher.fplms.entity.domain.PlcUserAgentRecord;
import cn.fintecher.fplms.service.dto.AIAssistMqDTO;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.repository.PlcLostContactDetailRepository;
import cn.fintecher.fplms.service.repository.PlcLostContactVirtualIdRepository;
import cn.fintecher.fplms.service.repository.PlcUserAgentRecordRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@SpringBootTest
public class AiAssistServiceTest {
	@InjectMocks
	private AiAssistService aiAssistService;

	@Mock
	private MsgNoticeService msgNoticeService;

	@Mock
	private CaseInfoRecordRepository caseInfoRecordRepository;
	@Mock
	private PlcUserAgentRecordRepository plcUserAgentRecordRepository;
	@Mock
	private PlcCallRecordReposittory plcCallRecordRepository;
	@Mock
	private PlcLostContactDetailRepository plcLostContactDetailRepository;
	@Mock
	private PlcLostContactVirtualIdRepository plcLostContactVirtualIdRepository;


	@Test
	public void mqSendNotice() {
		AIAssistMqDTO aiAssistMqDTO = new AIAssistMqDTO();
		aiAssistMqDTO.setMsgType(NoticeMsgType.TRANSFER_TO_MANUAL.toString());
		aiAssistMqDTO.setCaseNumber("123");
		aiAssistMqDTO.setAgentId("123");
		CaseInfoRecord caseInfoRecord = new CaseInfoRecord();

		CaseInfo caseInfo = new CaseInfo();
		caseInfo.setCaseNumber("123");
		caseInfo.setUid("123");
		caseInfo.setCustomerName("123");
		caseInfoRecord.setCaseInfo(caseInfo);

		when(caseInfoRecordRepository.queryByCaseNumber(aiAssistMqDTO.getCaseNumber())).thenReturn(caseInfoRecord);
		PlcUserAgentRecord plcUserAgentRecord = new PlcUserAgentRecord();
		plcUserAgentRecord.setUserId(1L);

		when(plcUserAgentRecordRepository.findByAgentId(aiAssistMqDTO.getAgentId())).thenReturn(plcUserAgentRecord);

		aiAssistService.mqSendNotice(aiAssistMqDTO);
		verify(msgNoticeService).sendAsyncMsg(anyList());

		aiAssistMqDTO.setMsgType(MessageType.AI_ASSIST_CALL_NOTICE.toString());
		aiAssistMqDTO.setStatus("fail");
		aiAssistMqDTO.setMsg("123");
		aiAssistMqDTO.setUid(123L);

		aiAssistService.mqSendNotice(aiAssistMqDTO);
		verify(msgNoticeService).sendAsyncMsg(anyList());

	}

	@Test
	public void sendAiNoticeLostContactRepair() {
		AIAssistMqDTO aiAssistMqDTO = new AIAssistMqDTO();
		aiAssistMqDTO.setCaseNumber("013162489437");
		aiAssistMqDTO.setStatus("success");
		aiAssistMqDTO.setMsg("summary");
		aiAssistMqDTO.setUid(123L);

		CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
		caseInfoRecord.setAssistCollectorId(456L);
		when(caseInfoRecordRepository.queryByCaseNumber(aiAssistMqDTO.getCaseNumber())).thenReturn(caseInfoRecord);

		PlcCallRecord plcCallRecord = new PlcCallRecord();
		plcCallRecord.setCaseNumber(aiAssistMqDTO.getCaseNumber());
		plcCallRecord.setContId(20296612993L);
		plcCallRecord.setPhoneType("失联辅助");
		when(plcCallRecordRepository.findByCaseNumber(aiAssistMqDTO.getCaseNumber()))
				.thenReturn(Collections.singletonList(plcCallRecord));

		PlcLostContactDetail lostContactDetail = new PlcLostContactDetail();
		lostContactDetail.setId(1L);
		when(plcLostContactDetailRepository.findValidByCaseNumberAndContactId(aiAssistMqDTO.getCaseNumber(), plcCallRecord.getContId()))
				.thenReturn(Collections.singletonList(lostContactDetail));

		PlcLostContactVirtualId virtualId = new PlcLostContactVirtualId();
		when(plcLostContactVirtualIdRepository.findByDetailId(1L)).thenReturn(Optional.of(virtualId));

		aiAssistService.sendAiNotice(aiAssistMqDTO);

		verify(msgNoticeService).sendMessageToWeb(eq(123L), eq(MessageType.AI_ASSIST_CALL_NOTICE), eq(MsgNoticeType.BUSINESS));
		verify(msgNoticeService).sendAsyncMsg(anyList());
		verify(plcLostContactVirtualIdRepository).save(virtualId);
	}
}
