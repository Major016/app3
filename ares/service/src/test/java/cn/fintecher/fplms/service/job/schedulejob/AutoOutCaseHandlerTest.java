package cn.fintecher.fplms.service.job.schedulejob;

import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.middletable.MtBatchJobStatus;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.repository.jdbc.OutAllotResultExtRepository;
import cn.fintecher.fplms.service.repository.mt.BatchJobStatusChildRepository;
import cn.fintecher.fplms.service.service.OutSourceAllotService;
import cn.fintecher.fplms.service.service.RuleCodeService;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerFactory;
import org.apache.poi.ss.formula.functions.T;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class AutoOutCaseHandlerTest {
    @Mock
    BatchJobStatusRepository batchJobStatusRepository;
    @Mock
    BatchJobStatusChildRepository batchJobStatusChildRepository;
    @Mock
    CaseResultInfoRepository caseResultInfoRepository;
    @Mock
    RedisTemplate redisTemplate;
    @Mock
    RuleCodeRepository ruleCodeRepository;
    @Mock
    RuleCodeService ruleCodeService;
    @Mock
    OutSourceAllotService outSourceAllotService;
    @Mock
    OutSourceCompanyRepository outSourceCompanyRepository;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    AlgorithmHandlerFactory algorithmHandlerFactory;
    @Mock
    OutCompanyDistributeConfigRepository outCompanyDistributeConfigRepository;
    @Mock
    OutAllotResultRepository outAllotResultRepository;
    @Mock
    DayJobLogRepository dayJobLogRepository;
    @Mock
    OutAllotResultExtRepository outAllotResultExtRepository;
    @Mock
    ConstantConfigRepository constantConfigRepository;
    @Mock
    private ValueOperations<String, Object> mockValueOps;
    @Mock
    Configs configs;
    @InjectMocks
    AutoOutCaseHandler autoOutCaseHandler;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testIncrementRedis() throws Exception {
        when(redisTemplate.opsForValue()).thenReturn(mockValueOps);

        autoOutCaseHandler.incrementRedis("batchNo", Arrays.<Long>asList(Long.valueOf(1)));
    }

    @Test
    public void testGetIndexs() throws Exception {
        when(batchJobStatusChildRepository.findDoneStatusByType(anyString(), anyString(), anyString())).thenReturn(Long.valueOf(1));
        when(caseResultInfoRepository.findIdsByBatchNoAndRuleCode(anyString(), any(List.class))).thenReturn(Arrays.<Long>asList(Long.valueOf(1)));
        when(redisTemplate.delete(any(Object.class))).thenReturn(Boolean.TRUE);
        when(redisTemplate.opsForValue()).thenReturn(mockValueOps);
        when(ruleCodeRepository.findByOutSourceWayAndTenantCode(anyString(), anyString())).thenReturn(Arrays.<RuleCode>asList(new RuleCode()));
//        when(ruleCodeRepository.findAutomaticBySharding(anyInt(), anyInt(),"shuhe")).thenReturn(Arrays.asList("findAutomaticByShardingResponse"));

        List<Long> result = autoOutCaseHandler.getIndexs("batchNo", 0, 0);
    }

    @Test
    public void testJudgejobSwitch() throws Exception {
        when(batchJobStatusRepository.findStatus(anyString(), anyString())).thenReturn("findStatusResponse");
        when(batchJobStatusRepository.findStatusByCaseAllot(anyString(), anyString())).thenReturn("findStatusByCaseAllotResponse");

        boolean result = autoOutCaseHandler.judgejobSwitch("batchNo", 0);
        Assert.assertEquals(true, result);
    }

    @Test
    public void testJudgejobSwitch2() throws Exception {
        boolean result = autoOutCaseHandler.judgejobSwitch(Arrays.<MtBatchJobStatus>asList(new MtBatchJobStatus()), 0);
        Assert.assertEquals(false, result);
    }


    @Test
    public void testImportResourceByIds() throws Exception {
        when(constantConfigRepository.findParamValueByCode(anyString())).thenReturn("findParamValueByCodeResponse");
        when(constantConfigRepository.findAllById(any(Iterable.class))).thenReturn(Arrays.<T>asList(new T()));

        autoOutCaseHandler.importResourceByIds(Arrays.<Long>asList(Long.valueOf(1)));
    }

    @Test
    public void testGetJobStatus() throws Exception {
        autoOutCaseHandler.getJobStatus(Long.valueOf(1), "status", "batchNo", "jobType");
    }

    @Test
    public void testGetChildJobStatus() throws Exception {
        autoOutCaseHandler.getChildJobStatus(Long.valueOf(1), "status", "batchNo", "jobType", Integer.valueOf(0));
    }

    @Test
    public void testGetIds2() throws Exception {
        List<Long> result = autoOutCaseHandler.getIds(Arrays.<Long>asList(Long.valueOf(1)), 0, 0);
        Assert.assertEquals(Arrays.<Long>asList(Long.valueOf(1)), result);
    }

    @Test
    public void testGenerateBatchNo() throws Exception {
        String result = AutoOutCaseHandler.generateBatchNo();
    }
}