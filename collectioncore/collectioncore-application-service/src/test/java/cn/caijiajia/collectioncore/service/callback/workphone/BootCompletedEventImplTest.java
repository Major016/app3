package cn.caijiajia.collectioncore.service.callback.workphone;

import cn.caijiajia.collectioncore.common.req.WorkPhoneShutdownOrRestartBackReq;
import cn.caijiajia.collectioncore.config.structmap.WorkPhoneShutdownOrRestartRecordStructMapper;
import cn.caijiajia.collectioncore.domain.bo.ShutdownOrRestartResultMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneShutdownOrRestartRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneShutdownOrRestartRecord;
import cn.caijiajia.collectioncore.producer.WorkPhoneProducer;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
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
class BootCompletedEventImplTest {

    @Mock
    private WorkPhoneShutdownOrRestartRecordMapper mockRestartRecordMapper;
    @Mock
    private WorkPhoneShutdownOrRestartRecordStructMapper mockShutdownOrRestartRecordStructMapper;
    @Mock
    private WorkPhoneProducer mockWorkPhoneProducer;

    @InjectMocks
    private BootCompletedEventImpl bootCompletedEventImplUnderTest;

    @Test
    void testDeal() {
        // Setup
        // Configure WorkPhoneShutdownOrRestartRecordMapper.findOne(...).
        final WorkPhoneShutdownOrRestartRecord workPhoneShutdownOrRestartRecord = WorkPhoneShutdownOrRestartRecord.builder()
                .id(0L)
                .bizId("bizId")
                .taskId("taskId")
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build();
        when(mockRestartRecordMapper.findOne(new Condition<>(String.class)))
                .thenReturn(workPhoneShutdownOrRestartRecord);

        // Configure WorkPhoneShutdownOrRestartRecordStructMapper.mapShutdownOrRestartRecord(...).
        final WorkPhoneShutdownOrRestartRecord workPhoneShutdownOrRestartRecord1 = WorkPhoneShutdownOrRestartRecord.builder()
                .id(0L)
                .bizId("bizId")
                .taskId("taskId")
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build();
        when(mockShutdownOrRestartRecordStructMapper.mapShutdownOrRestartRecord(
                WorkPhoneShutdownOrRestartBackReq.builder()
                        .taskId("taskId")
                        .rebootReason("rebootReason")
                        .status("status")
                        .build())).thenReturn(workPhoneShutdownOrRestartRecord1);

        // Run the test
        bootCompletedEventImplUnderTest.deal("messageBody");

        // Verify the results
        verify(mockRestartRecordMapper).updateByPrimaryKey(WorkPhoneShutdownOrRestartRecord.builder()
                .id(0L)
                .bizId("bizId")
                .taskId("taskId")
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build());
        verify(mockWorkPhoneProducer).sendShutdownOrRestartResult(ShutdownOrRestartResultMsg.builder()
                .bizId("bizId")
                .status("status")
                .build());
    }

    @Test
    void testDeal_WorkPhoneShutdownOrRestartRecordMapperFindOneReturnsNull() {
        // Setup
        when(mockRestartRecordMapper.findOne(new Condition<>(String.class))).thenReturn(null);

        // Configure WorkPhoneShutdownOrRestartRecordStructMapper.mapShutdownOrRestartRecord(...).
        final WorkPhoneShutdownOrRestartRecord workPhoneShutdownOrRestartRecord = WorkPhoneShutdownOrRestartRecord.builder()
                .id(0L)
                .bizId("bizId")
                .taskId("taskId")
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build();
        when(mockShutdownOrRestartRecordStructMapper.mapShutdownOrRestartRecord(
                WorkPhoneShutdownOrRestartBackReq.builder()
                        .taskId("taskId")
                        .rebootReason("rebootReason")
                        .status("status")
                        .build())).thenReturn(workPhoneShutdownOrRestartRecord);

        // Run the test
        bootCompletedEventImplUnderTest.deal("messageBody");

        // Verify the results
        verify(mockRestartRecordMapper).save(WorkPhoneShutdownOrRestartRecord.builder()
                .id(0L)
                .bizId("bizId")
                .taskId("taskId")
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build());
        verify(mockWorkPhoneProducer).sendShutdownOrRestartResult(ShutdownOrRestartResultMsg.builder()
                .bizId("bizId")
                .status("status")
                .build());
    }
}
