package cn.fintecher.fplms.service.job.schedulejob;

import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.entity.domain.RepayResultRecord;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.job.caseinit.EverDayResourceClear;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.MedCaseInfoRepository;
import cn.fintecher.fplms.service.repository.RepayResultRecordRepository;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class UpdateTodayMoneyTest {
    @Mock
    EverDayResourceClear everDayResourceClear;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    BatchJobStatusRepository batchJobStatusRepository;
    @Mock
    RepayResultRecordRepository repayResultRecordRepository;
    @Mock
    Configs configs;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @Mock
    private SwitchConfigs switchConfigs;
    @Mock
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Mock
    private MedCaseInfoRepository medCaseInfoRepository;
    @InjectMocks
    UpdateTodayMoney updateTodayMoney;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        RepayResultRecord repayResultRecord = new RepayResultRecord();
        repayResultRecord.setCaseNumber("repayResultRecord");
        repayResultRecord.setRepayAmount(new BigDecimal(0));
        when(caseInfoRepository.findTodayMoney(anyString())).thenReturn(new BigDecimal(0));
        when(batchJobStatusRepository.findCountByTypeAndStatus(anyString(), anyString())).thenReturn(Integer.valueOf(0));
        when(repayResultRecordRepository.findAllByLimitNum(anyInt())).thenReturn(Arrays.<RepayResultRecord>asList(repayResultRecord));
        when(configs.getRepayResultLimitNum()).thenReturn(Integer.valueOf(0));
        when(switchConfigs.getUpdateTodayMoneySwitch()).thenReturn(Integer.valueOf(1));

        List<String> medCaseNumberList = Arrays.asList("test");
        when(medCaseInfoRepository.findCaseNumberByCustNoAndChannel(any(), any())).thenReturn(medCaseNumberList);

        JobResult result = updateTodayMoney.execute("externalData");
        verify(caseInfoRepository).updateTaDayMoneyByCaseNumber(any(BigDecimal.class), anyString());
        verify(repayResultRecordRepository).updateStatusByIds(anyString(), any(List.class));
        Assert.assertNotNull(result);
    }

    @Test
    public void testExecuteJob() throws Exception {
        updateTodayMoney.executeJob(new DispatchForm());
    }

    @Test
    public void testExecute4() throws Exception {
        JobResult result = updateTodayMoney.execute(null, "externalData", "jobScheduleId");
        Assert.assertNotNull(result);
    }
}
