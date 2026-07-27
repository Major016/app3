package cn.caijiajia.collectioncore.service.callback.workphone;

import cn.caijiajia.collectioncore.config.structmap.WorkPhoneCallRecordStructMapper;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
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

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@Ignore
class CallRecordingChangedEventImplTest {

    @Mock
    private WorkPhoneCallRecordStructMapper mockWorkPhoneCallRecordStructMapper;
    @Mock
    private WorkPhoneProducer mockWorkPhoneProducer;
    @Mock
    private WorkPhoneCallRecordBoRepository mockWorkPhoneCallRecordBoRepository;
    @Mock
    private WorkPhoneCallRecordMapper mockWorkPhoneCallRecordMapper;
    @Mock
    private WorkPhoneService mockWorkPhoneService;

    @InjectMocks
    private CallRecordingChangedEventImpl callRecordingChangedEventImplUnderTest;

    @Test
    void testDeal() {
        // Setup
        when(mockWorkPhoneService.loadTenantByTenantId("tenantId")).thenReturn("result");

        // Configure WorkPhoneCallRecordBoRepository.getWorkPhoneCallRecordByExternalCallId(...).
        final WorkPhoneCallRecord workPhoneCallRecord = WorkPhoneCallRecord.builder()
                .callId("callId")
                .uid("uid")
                .build();
        when(mockWorkPhoneCallRecordBoRepository.getWorkPhoneCallRecordByExternalCallId("externalCallId"))
                .thenReturn(workPhoneCallRecord);

        // Configure WorkPhoneCallRecordStructMapper.mapCallRecordResultMsg(...).
        final WorkPhoneCallRecordResultMsg workPhoneCallRecordResultMsg = WorkPhoneCallRecordResultMsg.builder()
                .recordFileUrl("recordFileUrl")
                .build();
        when(mockWorkPhoneCallRecordStructMapper.mapCallRecordResultMsg(WorkPhoneCallRecord.builder()
                .callId("callId")
                .uid("uid")
                .build())).thenReturn(workPhoneCallRecordResultMsg);

        // Run the test
        callRecordingChangedEventImplUnderTest.deal("messageBody");

        // Verify the results
        verify(mockWorkPhoneCallRecordMapper).updateByPrimaryKey(WorkPhoneCallRecord.builder()
                .callId("callId")
                .uid("uid")
                .build());
        verify(mockWorkPhoneProducer).sendCallRecordResultMsg(WorkPhoneCallRecordResultMsg.builder()
                .recordFileUrl("recordFileUrl")
                .build());
    }
}
