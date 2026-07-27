package cn.fintecher.fplms.service.job.batchday;

import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.enums.CodeDistributeTypeEnum;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.middletable.QMtBatchJobStatus;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.HandleRepository;
import cn.fintecher.fplms.service.repository.RuleCodeRepository;
import cn.fintecher.fplms.service.repository.mt.MtBatchJobStatusRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CaseHandleJobTest {

    @Mock
    private RuleCodeRepository ruleCodeRepository;

    @Mock
    private HandleRepository handleRepository;

    @Mock
    private DistributedLock distributedLock;
    @Mock
    private MtBatchJobStatusRepository mtBatchJobStatusRepository;

    @Mock
    private BatchJobStatusRepository batchJobStatusRepository;



    @InjectMocks
    private CaseHandleJob caseHandleJob;

    @Before
    public void setUp() {
        caseHandleJob.setBatchNo("20210526001");
    }

    @Test
    public void testGetIndexsWhenRuleCodesNotEmptyAndShardingValuesLeadToNonEmptyIds() {
        RuleCode ruleCode = new RuleCode();
        ruleCode.setId(1l);
        when(ruleCodeRepository.findAll(QRuleCode.ruleCode1.codeDistributeType.eq(CodeDistributeTypeEnum.OFF_LINE_MODEL.name()).
                and(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED)))).thenReturn(Collections.singletonList(ruleCode));
        Handle handle = new Handle();
        handle.setUserId(1l);
        when(handleRepository.findAll(QHandle.handle.ruleId.in(Arrays.asList(1l)))).thenReturn(Collections.singletonList(handle));

        List<Long> result = caseHandleJob.getIndexs("20210526001", 2, 1);

        assertEquals(1, result.size());
    }



    @Test
    public void testJudgejobSwitchWhenPreconditionsNotMetThenReturnFalse() {
        String batchNo = "20210526001";
        QMtBatchJobStatus qMtBatchJobStatus = QMtBatchJobStatus.mtBatchJobStatus;
        when(distributedLock.lock("ares:job:caseHandleJob")).thenReturn(null);
//        when(mtBatchJobStatusRepository.findOne(qMtBatchJobStatus.batchNo.eq(batchNo)
//                .and(qMtBatchJobStatus.jobType.eq(DayBatchImportConstant.MODEL_DECISION_RESULT_JOB)
//                        .and(qMtBatchJobStatus.status.eq(DayBatchImportConstant.DONE))))).thenReturn(Optional.empty());
//        QBatchJobStatus qCaseResultInfo = QBatchJobStatus.batchJobStatus;
//        when(batchJobStatusRepository.findOne(qCaseResultInfo.batchNo.eq(batchNo)
//                .and(qCaseResultInfo.jobType.eq(DayBatchImportConstant.CASE_RESULT_INFO_JOB)
//                        .and(qCaseResultInfo.status.eq(DayBatchImportConstant.DONE))))).thenReturn(Optional.empty());
//        QBatchJobStatus qCaseInfo = QBatchJobStatus.batchJobStatus;
//        when(batchJobStatusRepository.findOne(qCaseInfo.batchNo.eq(batchNo)
//                .and(qCaseInfo.jobType.eq(DayBatchImportConstant.CASE_INFO_JOB)
//                        .and(qCaseInfo.status.eq(DayBatchImportConstant.DONE))))).thenReturn(Optional.empty());
        boolean result = caseHandleJob.judgejobSwitch(1);

        assertFalse(result);
    }
}