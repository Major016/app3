package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CallCenter;
import cn.fintecher.fplms.entity.domain.CaseFollowupRecord;
import cn.fintecher.fplms.entity.domain.QCallCenter;
import cn.fintecher.fplms.service.repository.CallCenterRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CallCenterServiceTest {

    @Mock
    private CallCenterRepository mockCallCenterRepository;

    @InjectMocks
    private CallCenterService callCenterServiceUnderTest;

    @Test
    public void testGetCallUrl() {
        // Setup
        // Configure CallCenterRepository.findOne(...).
        final CallCenter callCenter1 = new CallCenter();
        callCenter1.setCallId("callId");
        final CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setId(0L);
        caseFollowupRecord.setCallId("callId");
        callCenter1.setCaseFollowupRecord(caseFollowupRecord);
        callCenter1.setRecordFile("");
        final Optional<CallCenter> callCenter = Optional.of(callCenter1);
        when(mockCallCenterRepository.findOne(QCallCenter.callCenter.callId.eq(callCenter1.getCallId()))).thenReturn(callCenter);

        // Run the test
        final String result = callCenterServiceUnderTest.getCallUrl(callCenter1.getCallId());

        // Verify the results
    }

    @Test
    public void testGetCallUrl_CallCenterRepositoryReturnsAbsent() {
        // Setup
        String callId="123";
        when(mockCallCenterRepository.findOne(QCallCenter.callCenter.callId.eq(callId))).thenReturn(Optional.empty());

        // Run the test
        final String result = callCenterServiceUnderTest.getCallUrl(callId);

        // Verify the results
    }
}
