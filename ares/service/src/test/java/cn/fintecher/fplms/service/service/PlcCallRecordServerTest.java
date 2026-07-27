package cn.fintecher.fplms.service.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.constant.DataSourceEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import cn.caijiajia.infoconverter.common.req.FakeMobileGenerateReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.job.ForecastDistributeScheduled;
import cn.fintecher.fplms.service.model.request.AddCallRecordRequest;
import cn.fintecher.fplms.service.model.request.AiCallRecordReq;
import cn.fintecher.fplms.service.model.request.IdRequest;
import cn.fintecher.fplms.service.model.request.ModifyCallRecordRequest;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class PlcCallRecordServerTest {
    @Mock
    PlcCallRecordReposittory plcCallRecordReposittory;
    @Mock
    PlcCallRecordHistoryReposittory plcCallRecordHistoryReposittory;
    @Mock
    ConstantConfigRepository constantConfigRepository;
    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    PersonalContactRepository personalContactRepository;
    @Mock
    PlcCaseDaycallRepository plcCaseDaycallRepository;
    @Mock
    CaseFollowupRecordRepository caseFollowupRecordRepository;
    @Mock
    PlcRedAlertRepository plcRedAlertRepository;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    PlcCallNoAnswerRecordRepository plcCallNoAnswerRecordRepository;
    @Mock
    LoanInfoRepository loanInfoRepository;
    @Mock
    PlcCallRecordExtRepository plcCallRecordExtRepository;
    @Mock
    OssService ossService;
    @Mock
    Configs configs;
    @Mock
    CallRecordService callRecordService;
    @Mock
    PlcMultiCallStatusRepository plcMultiCallStatusRepository;
    @Mock
    ForecastDistributeScheduled forecastDistributeScheduled;
    @Mock
    PlcCallNoAnswerService plcCallNoAnswerService;
    @Mock
    CallAssistService callAssistService;
    @Mock
    SwitchConfigs switchConfigs;
    @Mock
    PhoneCircuitService phoneCircuitService;
    @Mock
    ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Mock
    CreditcoreFeignClient creditcoreFeignClient;
    @Mock
    InfoconverterFeignClient infoconverterFeignClient;
    @Mock
    PlcRedAlertService plcRedAlertService;
    @Mock
    PlcUserAgentRecordRepository plcUserAgentRecordRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    PlcAICallRecordRepository plcAICallRecordRepository;
    @Mock
    AllotCaseService allotCaseService;
    @Mock
    RuleCodeRepository ruleCodeRepository;
    @Mock
    ManualAllotForMajorService manualAllotForMajorService;
    @Mock
    MonthAllocatedRecRepository monthAllocatedRecRepository;
    @Mock
    MonthAllotRecordService monthAllotRecordService;
    @Mock
    PlcCallRecordExtendService plcCallRecordExtendService;
    @InjectMocks
    PlcCallRecordServer plcCallRecordServer;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSaveCallRecord() throws Exception {
        plcCallRecordServer.saveCallRecord(new AddCallRecordRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testGetMonthAllocatedRecord() throws Exception {
        when(monthAllocatedRecRepository.findFirstByUserIdAndAllocatedYearAndAllocatedMonthAndRuleCode(anyLong(), anyInt(), anyInt(), anyString())).thenReturn(new MonthAllocatedRecord());
        when(monthAllotRecordService.getAmountByRuleCode(anyString(), any(CaseInfo.class))).thenReturn(new BigDecimal(0));

        MonthAllocatedRecord result = plcCallRecordServer.getMonthAllocatedRecord(new CaseInfo(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), AlgorithmAmountTypeEnum.TOTAL_AMOUNT);
    }

    @Test
    public void testDataCollect() throws Exception {
        when(constantConfigRepository.findByParamCode(anyString())).thenReturn("findByParamCodeResponse");
        when(configs.getCreditToken()).thenReturn("getCreditTokenResponse");
        when(configs.getCreditCacheDay()).thenReturn(Integer.valueOf(0));
        CreditDataCollectResp creditDataCollectResp = new CreditDataCollectResp();
        creditDataCollectResp.setUid("uid");

        when(creditcoreFeignClient.dataCollect(any(CreditDataCollectReq.class))).thenReturn(creditDataCollectResp);

        plcCallRecordServer.dataCollect("phone", "callId");
    }

    @Test
    public void testCallinfo() throws Exception {
        plcCallRecordServer.callinfo(new ModifyCallRecordRequest());
    }

    @Test
    public void testNumberVirtualCode() throws Exception {
        when(infoconverterFeignClient.generateFakeMobile(any(FakeMobileGenerateReq.class))).thenReturn("generateFakeMobileResponse");

        String result = plcCallRecordServer.numberVirtualCode("phone");
    }

    @Test
    public void testVirtualCodeNumber() throws Exception {
        String result = plcCallRecordServer.virtualCodeNumber("phone");
    }

    @Test(expected = CjjClientException.class)
    public void testSeetwo() throws Exception {
        when(constantConfigRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        AddCallRecordRequest request = new AddCallRecordRequest();
        request.setParamCode("");
        ConstantConfig result = plcCallRecordServer.seetwo(request);
        Assert.assertEquals(new ConstantConfig(), result);
    }

    @Test
    public void testGetCallRecordFileToIdHistory() throws Exception {
        IdRequest req = new IdRequest();
        req.setId(0L);
        // when
        PlcCallRecordHistory plcCallRecordHistory = new PlcCallRecordHistory();
        when(plcCallRecordHistoryReposittory.findById(req.getId())).thenReturn(Optional.of(plcCallRecordHistory));
        // act
        plcCallRecordServer.getCallRecordFileToId(req, null);
    }

    @Test
    public void testGetCallRecordFileToId() throws Exception {
        IdRequest req = new IdRequest();
        req.setId(0L);
        // when
        PlcCallRecord plcCallRecord = new PlcCallRecord();
        when(plcCallRecordReposittory.findById(req.getId())).thenReturn(Optional.of(plcCallRecord));
        // act
        plcCallRecordServer.getCallRecordFileToId(req, null);
    }

    @Test
    public void testGetCallRecordFileToIdCallIdHistory() throws Exception {
        IdRequest req = new IdRequest();
        req.setCallId("123");
        // when
        PlcCallRecordHistory plcCallRecordHistory = new PlcCallRecordHistory();
        when(plcCallRecordHistoryReposittory.findFirstByCallIdOrderByCreatedAtDesc(req.getCallId())).thenReturn(plcCallRecordHistory);
        // act
        plcCallRecordServer.getCallRecordFileToId(req, null);
    }

    @Test
    public void testGetCallRecordFileToIdCallId() throws Exception {
        IdRequest req = new IdRequest();
        req.setCallId("123");
        // when
        PlcCallRecord plcCallRecord = new PlcCallRecord();
        when(plcCallRecordReposittory.findByCallId(req.getCallId())).thenReturn(plcCallRecord);
        // act
        plcCallRecordServer.getCallRecordFileToId(req, null);
    }

    @Test
    public void testSaveAiCallRecord() throws Exception {
        plcCallRecordServer.saveAiCallRecord(new AiCallRecordReq(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

}
//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme