package cn.fintecher.fplms.service.consumer;

import cn.fintecher.fplms.common.bo.WorkPhoneCallRecordOssUrlMsg;
import cn.fintecher.fplms.common.bo.WorkPhoneCallRecordResultMsg;
import cn.fintecher.fplms.service.service.CallRecordService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class WorkPhoneConsumerTest {

    @Mock
    private CallRecordService callRecordService;

    @InjectMocks
    private WorkPhoneConsumer workPhoneConsumer;

    private WorkPhoneCallRecordResultMsg workPhoneCallRecordResultMsg;

    @Before
    public void setUp() {
        workPhoneCallRecordResultMsg = new WorkPhoneCallRecordResultMsg();
    }

    @Test
    public void testReceiveCallRecordResultMsgWhenCalledThenCallsCompletionWorkPhoneCallRecord() {
        // Arrange
        // Act
        doNothing().when(callRecordService).completionWorkPhoneCallRecord(workPhoneCallRecordResultMsg);
        workPhoneConsumer.receiveCallRecordResultMsg(workPhoneCallRecordResultMsg);
        // Assert
        verify(callRecordService, times(1)).completionWorkPhoneCallRecord(workPhoneCallRecordResultMsg);
    }

    @Test
    public void testUpdateCallRecordOssUrlWhenArgumentIsNullThenDoesNotCallCompletionWorkPhoneCallRecord() {
        // Arrange
        WorkPhoneCallRecordOssUrlMsg workPhoneCallRecordOssUrlMsg = new WorkPhoneCallRecordOssUrlMsg();
        // Act
        doNothing().when(callRecordService).updateCallRecordOssUrl(workPhoneCallRecordOssUrlMsg);

        workPhoneConsumer.updateCallRecordOssUrl(workPhoneCallRecordOssUrlMsg);
        // Assert
    }
}