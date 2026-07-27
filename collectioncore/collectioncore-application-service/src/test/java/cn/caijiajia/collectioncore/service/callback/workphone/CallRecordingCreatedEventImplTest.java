package cn.caijiajia.collectioncore.service.callback.workphone;

import cn.caijiajia.collectioncore.common.req.WorkPhoneCallBackReq;
import cn.caijiajia.collectioncore.config.structmap.WorkPhoneCallRecordStructMapper;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.producer.WorkPhoneProducer;
import cn.caijiajia.collectioncore.repository.WorkPhoneCallRecordBoRepository;
import cn.caijiajia.collectioncore.service.workphone.WorkPhoneService;
import org.junit.Ignore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@Ignore
class CallRecordingCreatedEventImplTest {

    @Mock
    private WorkPhoneCallRecordBoRepository mockWorkPhoneCallRecordBoRepository;
    @Mock
    private WorkPhoneCallRecordStructMapper mockWorkPhoneCallRecordStructMapper;
    @Mock
    private WorkPhoneProducer mockWorkPhoneProducer;
    @Mock
    private WorkPhoneService mockWorkPhoneService;

    @InjectMocks
    private CallRecordingCreatedEventImpl callRecordingCreatedEventImplUnderTest;

    @Test
    void testDeal() {
        // Setup
        when(mockWorkPhoneService.loadTenantByTenantId("tenantId")).thenReturn("result");

        // Configure WorkPhoneCallRecordStructMapper.mapCallRecord(...).
        final WorkPhoneCallRecord workPhoneCallRecord = WorkPhoneCallRecord.builder()
                .callId("callId")
                .callMode(0)
                .callType(0)
                .ringingResult("ringingResult")
                .callTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .answerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .endTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .talkLength("talkLength")
                .build();
        when(mockWorkPhoneCallRecordStructMapper.mapCallRecord(WorkPhoneCallBackReq.builder()
                .tenantId("tenantId")
                .build())).thenReturn(workPhoneCallRecord);

        // Configure WorkPhoneCallRecordStructMapper.mapCallRecordResultMsg(...).
        final WorkPhoneCallRecordResultMsg workPhoneCallRecordResultMsg = WorkPhoneCallRecordResultMsg.builder()
                .callId("callId")
                .recordFileUrl("recordFileUrl")
                .build();
        when(mockWorkPhoneCallRecordStructMapper.mapCallRecordResultMsg(WorkPhoneCallRecord.builder()
                .callId("callId")
                .callMode(0)
                .callType(0)
                .ringingResult("ringingResult")
                .callTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .answerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .endTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .talkLength("talkLength")
                .build())).thenReturn(workPhoneCallRecordResultMsg);

        // Configure WorkPhoneCallRecordBoRepository.getWorkPhoneCallRecordByCallId(...).
        final WorkPhoneCallRecord workPhoneCallRecord1 = WorkPhoneCallRecord.builder()
                .callId("callId")
                .callMode(0)
                .callType(0)
                .ringingResult("ringingResult")
                .callTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .answerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .endTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .talkLength("talkLength")
                .build();
        when(mockWorkPhoneCallRecordBoRepository.getWorkPhoneCallRecordByCallId("callId"))
                .thenReturn(workPhoneCallRecord1);

        // Run the test
        callRecordingCreatedEventImplUnderTest.deal("messageBody");

        // Verify the results
        verify(mockWorkPhoneCallRecordBoRepository).saveOrUpdateCallRecord(WorkPhoneCallRecord.builder()
                .callId("callId")
                .callMode(0)
                .callType(0)
                .ringingResult("ringingResult")
                .callTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .answerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .endTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .talkLength("talkLength")
                .build());
        verify(mockWorkPhoneProducer).sendDxWorkPhoneCallbackMsg(WorkPhoneCallRecord.builder()
                .callId("callId")
                .callMode(0)
                .callType(0)
                .ringingResult("ringingResult")
                .callTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .answerTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .endTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .talkLength("talkLength")
                .build());
        verify(mockWorkPhoneProducer).sendCallRecordResultMsg(WorkPhoneCallRecordResultMsg.builder()
                .callId("callId")
                .recordFileUrl("recordFileUrl")
                .build());
    }
}
