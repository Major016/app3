package cn.fintecher.fplms.service.job;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.TaskLog;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.*;
import cn.fintecher.fplms.service.service.casedistribute.AllocatedCaseService;
import cn.fintecher.fplms.service.service.casedistribute.impl.NumberAverageSliceNoStockAlgorithmImpl;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class ForecastDistributeScheduledTest {
    @Mock
    RuleCodeRepository ruleCodeRepository;
    @Mock
    AllotCaseService allotCaseService;
    @Mock
    CaseTaskLogService caseTaskLogService;
    @Mock
    UserService userService;
    @Mock
    DayJobLogService dayJobLogService;
    @Mock
    ManualDayJobLogService manualDayJobLogService;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    PlcCasePtpCheckRecordRepository casePtpCheckRecordRepository;
    @Mock
    RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Mock
    BatchJobStatusRepository batchJobStatusRepository;
    @Mock
    CaseInfoRecordService caseInfoRecordService;
    @Mock
    NumberAverageSliceNoStockAlgorithmImpl numberAverageSliceNoStockAlgorithm;
    @Mock
    AllocatedCaseService allocatedCaseService;
    @Mock
    RepayResultRecordRepository repayResultRecordRepository;
    @Mock
    SwitchConfigs switchConfigs;
    @InjectMocks
    ForecastDistributeScheduled forecastDistributeScheduled;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInitForecastCampaign() throws Exception {
        when(jacksonObjectRedisTemplate.hasKey(anyString())).thenReturn(Boolean.TRUE);
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(null);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

        forecastDistributeScheduled.initForecastCampaign("campaign");
    }

    @Test
    public void testSurplusQuery() throws Exception {
        when(ruleCodeRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseTaskLogService.insertTaskLog(any(TaskType.class))).thenReturn(new TaskLog());
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(casePtpCheckRecordRepository.findTodayPtpCase(anyString(), anyString())).thenReturn(Arrays.<String>asList("findTodayPtpCaseResponse"));
        when(casePtpCheckRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(jacksonObjectRedisTemplate.delete(anyString())).thenReturn(Boolean.TRUE);
        when(jacksonObjectRedisTemplate.hasKey(anyString())).thenReturn(Boolean.TRUE);
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(null);
        when(batchJobStatusRepository.findBatchJobStatus()).thenReturn("findBatchJobStatusResponse");
        when(batchJobStatusRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(repayResultRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(switchConfigs.getCaseSwitch()).thenReturn(Integer.valueOf(0));

        int result = forecastDistributeScheduled.surplusQuery();
    }

    @Test
    public void testDistributeCaseByRuleCode() throws Exception {
        when(ruleCodeRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseTaskLogService.insertTaskLog(any(TaskType.class))).thenReturn(new TaskLog());
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(casePtpCheckRecordRepository.findTodayPtpCase(anyString(), anyString())).thenReturn(Arrays.<String>asList("findTodayPtpCaseResponse"));
        when(casePtpCheckRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(null);
        when(batchJobStatusRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(repayResultRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(switchConfigs.getCaseSwitch()).thenReturn(Integer.valueOf(0));

        forecastDistributeScheduled.distributeCaseByRuleCode("batchNo", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, null, CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", null), "forecastRuleCode");
    }
}