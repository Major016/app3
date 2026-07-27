package cn.fintecher.fplms.service.aspect;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.fintecher.fplms.entity.domain.CaseFollowupRecord;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.job.sendmessage.CaseFollowUpRecordMsg;
import cn.fintecher.fplms.service.service.CaseFollowupRecordService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CaseFollowUpAopTest {

    @Mock
    private EventProducer mockEventProducer;
    @Mock
    private Configs mockConfigs;
    @Mock
    private CaseFollowupRecordService mockCaseFollowupRecordService;
    @Mock
    private ThreadPoolTaskExecutor mockSendMessageExecutor;
    @Mock
    private ProceedingJoinPoint proceedingJoinPoint;

    @InjectMocks
    private CaseFollowUpAop caseFollowUpAopUnderTest;

    @Test
    public void testSaveFollowupRecord() {
        caseFollowUpAopUnderTest.saveFollowupRecord();
    }

    @Test
    public void testSendmessage() throws Throwable {
        // Setup
        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockSendMessageExecutor).execute(any(Runnable.class));

        // Configure CaseFollowupRecordService.generateCaseFollowUpRecordMsg(...).
        final CaseFollowUpRecordMsg caseFollowUpRecordMsg = CaseFollowUpRecordMsg.builder()
                .uid("uid")
                .build();
        final CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setId(0L);
        caseFollowupRecord.setCallId("callId");
        caseFollowupRecord.setCaseNumber("caseNumber");
        caseFollowupRecord.setRelationShip("relationShip");
        caseFollowupRecord.setContName("contName");
        when(mockCaseFollowupRecordService.generateCaseFollowUpRecordMsg(caseFollowupRecord))
                .thenReturn(caseFollowUpRecordMsg);

        when(mockConfigs.getSendSaveFollowupRecordEvent()).thenReturn("result");
        when(proceedingJoinPoint.getArgs()).thenReturn(new Object[]{caseFollowupRecord});

        // Run the test
        final Object result = caseFollowUpAopUnderTest.sendmessage(proceedingJoinPoint);

        // Verify the results
        verify(mockSendMessageExecutor).execute(any(Runnable.class));
    }

    @Test(expected = TaskRejectedException.class)
    public void testSendmessage_ThreadPoolTaskExecutorThrowsTaskRejectedException() throws Throwable {
        // Setup
        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        doThrow(TaskRejectedException.class).when(mockSendMessageExecutor).execute(any(Runnable.class));
        // Run the test
        caseFollowUpAopUnderTest.sendmessage(proceedingJoinPoint);
    }
}
