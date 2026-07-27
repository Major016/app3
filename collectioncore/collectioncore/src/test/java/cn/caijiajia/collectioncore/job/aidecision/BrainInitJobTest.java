package cn.caijiajia.collectioncore.job.aidecision;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BizCaseBo;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BizCaseInfo;
import cn.caijiajia.collectioncore.domain.bo.aidecision.CaseScheduleBo;
import cn.caijiajia.collectioncore.domain.config.aidecision.DpOssTableConfigFactory;
import cn.caijiajia.collectioncore.domain.context.aidecision.DpOssContext;
import cn.caijiajia.collectioncore.domain.enums.aidecision.InitStatus;
import cn.caijiajia.collectioncore.repository.aidecision.BizCaseRepository;
import cn.caijiajia.collectioncore.repository.aidecision.CaseScheduleRepository;
import cn.caijiajia.collectioncore.service.aidecision.BrainProxy;
import cn.caijiajia.collectioncore.service.aidecision.DpOssHandler;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class BrainInitJobTest {

    @InjectMocks
    private BrainInitJob brainInitJob;

    @Mock
    private DpOssHandler dpOssHandler;

    @Mock
    private BrainProxy brainProxy;

    @Mock
    private BizCaseRepository bizCaseRepository;

    @Mock
    private CaseScheduleRepository caseScheduleRepository;

    @Mock
    private Configs configs;

    private Date scheduleDate;

    @Before
    public void setUp() {
        scheduleDate = new Date();
        ReflectionTestUtils.setField(brainInitJob, "configs", configs);
        ReflectionTestUtils.setField(brainInitJob, "dpOssHandler", dpOssHandler);
        ReflectionTestUtils.setField(brainInitJob, "brainProxy", brainProxy);
        ReflectionTestUtils.setField(brainInitJob, "bizCaseRepository", bizCaseRepository);
        ReflectionTestUtils.setField(brainInitJob, "caseScheduleRepository", caseScheduleRepository);

        doReturn(1).when(configs).getBrainInitJobPollIntervalSeconds();
        doReturn(200).when(configs).getBrainInitJobCaseBatchLimit();
        doReturn(Boolean.TRUE).when(configs).getBrainInitJobEnableFallback();
    }

    @Test
    public void executeShouldReturnSuccessWhenReadyAndPersistSchedule() {
        BizCaseInfo bizCaseInfo = new BizCaseInfo();
        bizCaseInfo.setCustomerNo("case-1");
        bizCaseInfo.setUid("uid-1");

        BrainProxy.BrainReadyResponse readyResponse = new BrainProxy.BrainReadyResponse();
        readyResponse.setReady(true);

        BrainProxy.BrainScheduleResponse scheduleResponse = new BrainProxy.BrainScheduleResponse();
        scheduleResponse.setCaseId("case-1");
        scheduleResponse.setUid("uid-1");
        scheduleResponse.setScheduleDate("2026-05-20");
        scheduleResponse.setActionSchedule(new ArrayList<BrainProxy.ScheduledActionDto>());

        BizCaseBo pendingCase = new BizCaseBo();
        pendingCase.setCaseId("case-1");
        pendingCase.setUid("uid-1");

        doReturn(1).when(bizCaseRepository).batchResetInitStatus(eq(InitStatus.INITIALIZED.getCode()), eq(InitStatus.PENDING_INIT.getCode()), any(Date.class));
        doReturn(true).when(dpOssHandler).isDpTaskFinish(any(DpOssContext.class));
        doReturn(true).when(brainProxy).isBatchJobDone();
        doReturn(readyResponse).when(brainProxy).checkReady();
        doReturn(Collections.singletonList(bizCaseInfo)).when(dpOssHandler).readCaseListFromOss(any(DpOssContext.class));
        doReturn(1).when(dpOssHandler).writeCasesToDb(anyList(), any(DpOssContext.class));
        doReturn(Collections.singletonList(pendingCase)).when(bizCaseRepository).findPendingByShard(anyString(), any(Date.class), anyInt(), anyInt(), anyInt());
        doReturn(null).when(caseScheduleRepository).findByCaseIdAndDate(eq("case-1"), any(Date.class));
        doReturn(scheduleResponse).when(brainProxy).fetchSchedule(eq("case-1"), eq("uid-1"));
        doReturn(true).when(brainProxy).persistSchedule(any(BrainProxy.BrainScheduleResponse.class));

        JobResult result = brainInitJob.execute(ShardingContext.builder()
                .shardingItem(0)
                .shardingTotal(1)
                .compensationFlag(false)
                .shardingId(null)
                .build(), null);

        assertNotNull(result);
        assertEquals((Object) JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertTrue(result.getMessage().contains("导入=1"));
        assertTrue(result.getMessage().contains("成功=1"));
        verify(dpOssHandler, times(1)).isDpTaskFinish(any(DpOssContext.class));
        verify(brainProxy, times(1)).checkReady();
        verify(brainProxy, times(1)).fetchSchedule("case-1", "uid-1");
        verify(brainProxy, times(1)).persistSchedule(any(BrainProxy.BrainScheduleResponse.class));
        verify(dpOssHandler, times(1)).writeCasesToDb(anyList(), any(DpOssContext.class));
    }

    @Test
    public void executeShouldFallbackWhenDeadlineReachedAndNotReady() {
        DpOssContext context = buildContext();
        BizCaseInfo bizCaseInfo = new BizCaseInfo();
        bizCaseInfo.setCustomerNo("case-2");
        bizCaseInfo.setUid("uid-2");

        BizCaseBo pendingCase = new BizCaseBo();
        pendingCase.setCaseId("case-2");
        pendingCase.setUid("uid-2");

        doReturn(1).when(bizCaseRepository).batchResetInitStatus(eq(InitStatus.INITIALIZED.getCode()), eq(InitStatus.PENDING_INIT.getCode()), any(Date.class));
        doReturn(true).when(dpOssHandler).isDpTaskFinish(any(DpOssContext.class));
        doReturn(true).when(brainProxy).isBatchJobDone();
        doReturn(null).when(brainProxy).checkReady();
        doReturn(Collections.singletonList(bizCaseInfo)).when(dpOssHandler).readCaseListFromOss(any(DpOssContext.class));
        doReturn(1).when(dpOssHandler).writeCasesToDb(anyList(), any(DpOssContext.class));
        doReturn(Collections.singletonList(pendingCase)).when(bizCaseRepository).findPendingByShard(anyString(), any(Date.class), anyInt(), anyInt(), anyInt());
        doReturn(null).when(caseScheduleRepository).findByCaseIdAndDate(eq("case-2"), any(Date.class));
        doReturn(true).when(brainProxy).fallbackToLastSchedule(eq("case-2"), eq("uid-2"), any(Date.class));

        ReflectionTestUtils.setField(brainInitJob, "configs", new DeadlineConfigs());

        JobResult result = brainInitJob.execute(ShardingContext.builder()
                .shardingItem(0)
                .shardingTotal(1)
                .compensationFlag(false)
                .shardingId(null)
                .build(), null);

        assertNotNull(result);
        assertEquals((Object) JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertTrue(result.getMessage().contains("降级=true"));
        verify(brainProxy, times(1)).fallbackToLastSchedule(eq("case-2"), eq("uid-2"), any(Date.class));
    }

    @Test
    public void processShouldSkipWhenScheduleAlreadyExists() {
        BizCaseBo pendingCase = new BizCaseBo();
        pendingCase.setCaseId("case-3");
        pendingCase.setUid("uid-3");

        doReturn(1).when(bizCaseRepository).batchResetInitStatus(eq(InitStatus.INITIALIZED.getCode()), eq(InitStatus.PENDING_INIT.getCode()), any(Date.class));
        doReturn(true).when(dpOssHandler).isDpTaskFinish(any(DpOssContext.class));
        doReturn(true).when(brainProxy).isBatchJobDone();
        BrainProxy.BrainReadyResponse readyResponse = new BrainProxy.BrainReadyResponse();
        readyResponse.setReady(true);
        doReturn(readyResponse).when(brainProxy).checkReady();
        doReturn(Collections.emptyList()).when(dpOssHandler).readCaseListFromOss(any(DpOssContext.class));
        doReturn(Collections.singletonList(pendingCase)).when(bizCaseRepository).findPendingByShard(anyString(), any(Date.class), anyInt(), anyInt(), anyInt());
        CaseScheduleBo scheduleBo = new CaseScheduleBo();
        scheduleBo.setCaseId("case-3");
        scheduleBo.setScheduleDate(new Date());
        doReturn(scheduleBo).when(caseScheduleRepository).findByCaseIdAndDate(eq("case-3"), any(Date.class));
        doReturn(0).when(bizCaseRepository).updateInitStatus(eq("case-3"), eq(InitStatus.INITIALIZED.getCode()));

        JobResult result = brainInitJob.execute(ShardingContext.builder()
                .shardingItem(0)
                .shardingTotal(1)
                .compensationFlag(false)
                .shardingId(null)
                .build(), null);

        assertEquals((Object) JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertTrue(result.getMessage().contains("跳过=1"));
        verify(brainProxy, times(0)).fetchSchedule(anyString(), anyString());
    }

    @Test
    public void importShouldReturnZeroWhenNoCaseFromOss() {
        doReturn(1).when(bizCaseRepository).batchResetInitStatus(eq(InitStatus.INITIALIZED.getCode()), eq(InitStatus.PENDING_INIT.getCode()), any(Date.class));
        doReturn(true).when(dpOssHandler).isDpTaskFinish(any(DpOssContext.class));
        doReturn(true).when(brainProxy).isBatchJobDone();
        BrainProxy.BrainReadyResponse readyResponse = new BrainProxy.BrainReadyResponse();
        readyResponse.setReady(true);
        doReturn(readyResponse).when(brainProxy).checkReady();
        doReturn(Collections.emptyList()).when(dpOssHandler).readCaseListFromOss(any(DpOssContext.class));
        doReturn(Collections.emptyList()).when(bizCaseRepository).findPendingByShard(anyString(), any(Date.class), anyInt(), anyInt(), anyInt());

        JobResult result = brainInitJob.execute(ShardingContext.builder()
                .shardingItem(0)
                .shardingTotal(1)
                .compensationFlag(false)
                .shardingId(null)
                .build(), null);

        assertEquals((Object) JobCodeMessages.SUCCESS_CODE, result.getCode());
        assertTrue(result.getMessage().contains("导入=0"));
    }

    private DpOssContext buildContext() {
        DpOssContext context = new DpOssContext();
        context.setDs("20260520");
        context.setBatchNo("20260520001");
        context.setFlagTable(DpOssTableConfigFactory.buildPushResultTable());
        context.setDataTable(DpOssTableConfigFactory.buildCaseInfoTable());
        context.setShardingTotal(1);
        context.setShardingItem(0);
        return context;
    }

    private static class DeadlineConfigs extends Configs {
        @Override
        public String getBrainInitJobReadyDeadlineTime() {
            return "00:00";
        }
    }
}
