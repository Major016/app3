package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.collectionbase.resp.PageCommonResponse;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseInfoReq;
import cn.caijiajia.collectionchannel.dto.req.loan.LoanReq;
import cn.caijiajia.collectionchannel.dto.req.loan.LoanStageReq;
import cn.caijiajia.collectionchannel.dto.req.person.PersonReq;
import cn.caijiajia.collectionchannel.dto.req.repay.RepayPageReq;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanStageResp;
import cn.caijiajia.collectionchannel.dto.resp.log.LoginLogPageResp;
import cn.caijiajia.collectionchannel.dto.resp.person.PersonResp;
import cn.caijiajia.collectionchannel.dto.resp.repay.RepayPageResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.listhub.feignclient.ListhubApiFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.QueryDeductBillReq;
import cn.caijiajia.repayengine.common.resp.QueryDeductBillResp;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.model.response.CaseStopRecordResponse;
import cn.fintecher.fplms.common.model.response.DebtCaseInfoResponse;
import cn.fintecher.fplms.common.model.response.KFInboundRecordResp;
import cn.fintecher.fplms.common.model.response.PersonalAddressResponse;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.domain.PlcCallRecordHistory;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.FundBackConfig;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.feign.CustomerSystemFeignClient;
import cn.fintecher.fplms.service.feign.FundCoreFeignClient;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.featurehub.FeaturehubService;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;

import java.lang.reflect.Method;
import javax.validation.Validator;
import java.lang.reflect.Type;
import java.util.*;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class CaseOperatorPageServiceTest2 {
    @Mock
    PlcCallRecordHistoryReposittory plcCallRecordHistoryReposittory;
    @Mock
    CaseFollowupRecordHistoryRepository caseFollowupRecordHistoryRepository;
    @Mock
    ModelMapper modelMapper;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    CaseFollowupRecordRepository caseFollowupRecordRepository;
//    @Mock
//    CaseTelRecordRepository caseTelRecordRepository;
    @Mock
    PersonalContactRepository personalContactRepository;
    @Mock
    PersonalAddressRepository personalAddressRepository;
    @Mock
    CaseRemarkRepository caseRemarkRepository;
    @Mock
    LoanInfoRepository loanInfoRepository;
    @Mock
    OutsourceSyncService outsourceSyncService;
    @Mock
    CaseActionRepository caseActionRepository;
    @Mock
    PlcCallRecordReposittory plcCallRecordReposittory;
    @Mock
    ConstantConfigRepository constantConfigRepository;
    @Mock
    StopCollectionRecordRepository stopCollectionRecordRepository;
    @Mock
    CaseInfoService caseInfoService;
    @Mock
    RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Mock
    TnqBillClientV2 tnqBillClientV2;
    @Mock
    Configs configs;
    @Mock
    Validator validator;
    @Mock
    LoanInfoService loanInfoService;
    @Mock
    SystemLoginLogRepository systemLoginLogRepository;
    @Mock
    RepayFeignClient repayFeignClient;
    @Mock
    PlcCaseDaycallRepository plcCaseDaycallRepository;
    @Mock
    PhoneCodeRepository phoneCodeRepository;
    @Mock
    CaseFollowupAttributeRepository caseFollowupAttributeRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    ListhubApiFeignClient listhubApiFeignClient;
    @Mock
    SwitchConfigs switchConfigs;
    @Mock
    StopCollectionRepository stopCollectionRepository;
    @Mock
    InfoconverterFeignClient infoconverterFeignClient;
    @Mock
    CustomerCardFeignClientProxy customerCardFeignClientProxy;
    @Mock
    PersonalContactService personalContactService;
    @Mock
    FundCoreFeignClient fundCoreFeignClient;
    @Mock
    ConstantConfigService constantConfigService;
    @Mock
    CollectionChannelFeignClient collectionChannelFeignClient;
    @Mock
    CreditcoreFeignClient creditcoreFeignClient;
    @Mock
    MessageSource messageSource;
    @Mock
    CustomerSystemFeignClient customerSystemFeignClient;
    @Mock
    PlcRedAlertService plcRedAlertService;
    @Mock
    ContactInfoRepository contactInfoRepository;
    @Mock
    DistributedLock distributedLock;
    @Mock
    FeaturehubService featurehubService;
    @Mock
    PortraitFeatureConfRepository portraitFeatureConfRepository;
    @Mock
    CallAssistService callAssistService;
    @Mock
    PlcRedAlertRepository plcRedAlertRepository;
    @Mock
    private CaseInfoExtRepository caseInfoExtRepository;
    @Mock
    private MedCaseInfoRepository medCaseInfoRepository;
    @Mock
    private CaseInfoFeignClient caseInfoFeignClient;
    @Mock
    private PlcLostContactDetailRepository plcLostContactDetailRepository;
    @InjectMocks
    CaseOperatorPageService caseOperatorPageService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void testQueryPersonalInfo() throws Exception {
        when(caseInfoRepository.findOneByCaseNumber(anyString())).thenReturn(new HashMap<String, Object>() {{
            put("findOneByCaseNumberResponse", "findOneByCaseNumberResponse");
        }});
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(new PersonResp());

        CasePersonalResponse result = caseOperatorPageService.queryPersonalInfo("caseNumber", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testQueryPersonalInfoNoSensitive() throws Exception {
        when(caseInfoRepository.findOneByCaseNumber(anyString())).thenReturn(new HashMap<String, Object>() {{
            put("findOneByCaseNumberResponse", "findOneByCaseNumberResponse");
        }});
        when(collectionChannelFeignClient.getPerson(any(PersonReq.class))).thenReturn(new PersonResp());

        PersonInfoResponse result = caseOperatorPageService.queryPersonalInfoNoSensitive("", "", "", UserModel.builder().build());
        Assert.assertEquals(new PersonInfoResponse(), result);
    }

    @Test
    public void testHasDigit() throws Exception {
        boolean result = CaseOperatorPageService.hasDigit("content");
    }

    @Test
    public void testToEncord() throws Exception {
        String result = CaseOperatorPageService.toEncord("str");
    }

    @Test
    public void testGetLostContactRepairFlag() throws Exception {
        when(plcLostContactDetailRepository.existsByCaseNumberAndStatus("caseNumber", "PROCESSING")).thenReturn(true);

        Method method = CaseOperatorPageService.class
                .getDeclaredMethod("getLostContactRepairFlag", String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(caseOperatorPageService, "caseNumber", "uid");

        Assert.assertEquals("Y", result);
    }

    @Test
    public void testGetAgeByCertId() throws Exception {
        String result = CaseOperatorPageService.getAgeByCertId("certId");
    }

    @Test(expected = Exception.class)
    public void testQueryCaseDetailInfo() throws Exception {
        when(plcCallRecordHistoryReposittory.findOne(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findOneByCaseNumber(anyString())).thenReturn(new HashMap<String, Object>() {{
            put("findOneByCaseNumberResponse", "findOneByCaseNumberResponse");
        }});
        when(caseInfoRepository.findRecordByCaseNumber(anyString())).thenReturn(new HashMap<String, Object>() {{
            put("findRecordByCaseNumberResponse", "findRecordByCaseNumberResponse");
        }});
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(personalContactRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(personalAddressRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseRemarkRepository.findBycaseNumber(anyString())).thenReturn("findBycaseNumberResponse");
        when(caseRemarkRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(loanInfoRepository.findLoanNoByCaseNumber(anyString())).thenReturn(Arrays.asList("findLoanNoByCaseNumberResponse"));
        when(loanInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseActionRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(plcCallRecordReposittory.findOne(any(Predicate.class))).thenReturn(null);
        when(constantConfigRepository.findByParentParamCode(anyString())).thenReturn(Arrays.<ConstantConfig>asList(new ConstantConfig()));
        when(constantConfigRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoService.isFrFunSource(anyString())).thenReturn("isFrFunSourceResponse");
        when(systemLoginLogRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(phoneCodeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(userRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(collectionChannelFeignClient.getCaseInfo(any(CaseInfoReq.class))).thenReturn(new CaseInfoResp());
        when(portraitFeatureConfRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(plcRedAlertRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(medCaseInfoRepository.findByCaseNumber(anyString())).thenReturn(null);
        when(plcLostContactDetailRepository.existsByCaseNumberAndStatus(anyString(), anyString())).thenReturn(false);
        when(plcLostContactDetailRepository.existsByUidAndStatus(anyString(), anyString())).thenReturn(false);

        CaseDetailInfoResponse result = caseOperatorPageService.queryCaseDetailInfo("caseNumber", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(new CaseDetailInfoResponse(), result);
    }

    @Test
    public void testSetDetailInfoResponse() throws Exception {
        when(constantConfigRepository.findByParentParamCode(anyString())).thenReturn(Arrays.<ConstantConfig>asList(new ConstantConfig()));

        caseOperatorPageService.setDetailInfoResponse(new CaseDetailInfoResponse(), new CaseInfoResp());
    }

    @Test
    public void testQueryCaseInfo() throws Exception {
        when(caseInfoRepository.findOneByCaseNumber(anyString(), anyString())).thenReturn(new HashMap<String, Object>() {{
            put("findOneByCaseNumberResponse", "findOneByCaseNumberResponse");
        }});

        CaseDetailInfoResponse result = caseOperatorPageService.queryCaseInfo("caseNumber", "tenantCode");
        Assert.assertEquals(new CaseDetailInfoResponse(), result);
    }

    @Test
    public void testQueryCaseOverdueInfo() throws Exception {
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(new CaseInfo());

        CaseOverdueInfoResponse result = caseOperatorPageService.queryCaseOverdueInfo(Long.valueOf(1));
        Assert.assertEquals(new CaseOverdueInfoResponse(), result);
    }

    @Test
    public void testQueryCaseEntityInfo() throws Exception {
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(new CaseInfo());

        CaseEntityInfoResponse result = caseOperatorPageService.queryCaseEntityInfo(Long.valueOf(1));
        Assert.assertEquals(new CaseEntityInfoResponse(), result);
    }

    @Test(expected = Exception.class)
    public void testQueryCaseRepaymentInfo() throws Exception {
        when(plcCallRecordHistoryReposittory.findById(any())).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findById(any())).thenReturn(null);
        when(caseInfoRepository.findById(any())).thenReturn(null);
        when(caseInfoRecordRepository.findById(any())).thenReturn(null);
        when(caseFollowupRecordRepository.findById(any())).thenReturn(null);
        when(personalContactRepository.findById(any())).thenReturn(null);
        when(personalAddressRepository.findById(any())).thenReturn(null);
        when(caseRemarkRepository.findById(any())).thenReturn(null);
        when(loanInfoRepository.findById(any())).thenReturn(null);
        when(caseActionRepository.findById(any())).thenReturn(null);
        when(plcCallRecordReposittory.findById(any())).thenReturn(null);
        when(constantConfigRepository.findById(any())).thenReturn(null);
        when(stopCollectionRecordRepository.findById(any())).thenReturn(null);
        when(systemLoginLogRepository.findById(any())).thenReturn(null);
        when(plcCaseDaycallRepository.findById(any())).thenReturn(null);
        when(phoneCodeRepository.findById(any())).thenReturn(null);
        when(caseFollowupAttributeRepository.findById(any())).thenReturn(null);
        when(userRepository.findById(any())).thenReturn(null);
        when(stopCollectionRepository.findById(any())).thenReturn(null);
        when(contactInfoRepository.findById(any())).thenReturn(null);
        when(portraitFeatureConfRepository.findById(any())).thenReturn(null);
        when(plcRedAlertRepository.findById(any())).thenReturn(null);

        CaseRepaymentInfoResponse result = caseOperatorPageService.queryCaseRepaymentInfo(Long.valueOf(1));
        Assert.assertEquals(new CaseRepaymentInfoResponse(), result);
    }

    @Test(expected = Exception.class)
    public void testQueryLoanInfo() throws Exception {
        when(plcCallRecordHistoryReposittory.findOne(any(Predicate.class))).thenReturn(null);
        when(plcCallRecordHistoryReposittory.findAll(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(personalContactRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(personalContactRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(personalAddressRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(personalAddressRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseRemarkRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseRemarkRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(loanInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(loanInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseActionRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseActionRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(plcCallRecordReposittory.findOne(any(Predicate.class))).thenReturn(null);
        when(plcCallRecordReposittory.findAll(any(Predicate.class))).thenReturn(null);
        when(constantConfigRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(constantConfigRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(systemLoginLogRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(systemLoginLogRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(phoneCodeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(phoneCodeRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(userRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(userRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(portraitFeatureConfRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(portraitFeatureConfRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(plcRedAlertRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(plcRedAlertRepository.findAll(any(Predicate.class))).thenReturn(null);

        LoanInfoResponse result = caseOperatorPageService.queryLoanInfo("accountNo", "loanNo");
        Assert.assertEquals(new LoanInfoResponse(), result);
    }

    @Test(expected = Exception.class)
    public void testQueryLoanInfoList() throws Exception {
        when(plcCallRecordHistoryReposittory.findAll(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(personalContactRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(personalAddressRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseRemarkRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(loanInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseActionRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(plcCallRecordReposittory.findAll(any(Predicate.class))).thenReturn(null);
        when(constantConfigRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(systemLoginLogRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(phoneCodeRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(userRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(portraitFeatureConfRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(plcRedAlertRepository.findAll(any(Predicate.class))).thenReturn(null);

        List<LoanInfoResponse> result = caseOperatorPageService.queryLoanInfoList("caseNumber");
        Assert.assertEquals(Arrays.<LoanInfoResponse>asList(new LoanInfoResponse()), result);
    }

    @Test(expected = Exception.class)
    public void testQueryLoanInfo2() throws Exception {
        when(plcCallRecordHistoryReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
//        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new D());
        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalContactRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalAddressRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseRemarkRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(loanInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseActionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCallRecordReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(constantConfigRepository.findParamNameByCode(anyString())).thenReturn("findParamNameByCodeResponse");
        when(constantConfigRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(tnqBillClientV2.tnqBillV2(any(TNQBillReqFeign.class))).thenReturn(new TnqBillRespFeignV2());
        when(configs.getLegalListingConfigCode()).thenReturn("getLegalListingConfigCodeResponse");
        when(configs.getOverLoanListingConfigCode()).thenReturn("getOverLoanListingConfigCodeResponse");
        when(configs.getAresPreStatusFunds()).thenReturn(new HashMap<String, FundBackConfig>() {{
            put("getAresPreStatusFundsResponse", new FundBackConfig(Arrays.asList("assetId"), "fundBackMsg"));
        }});
        when(loanInfoService.isHighLight(anyString())).thenReturn(true);
        when(systemLoginLogRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(phoneCodeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(userRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        //when(listhubApiFeignClient.queryListContent(anyString(), anyString(), anyString())).thenReturn(new ListContentBo());
        when(stopCollectionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(collectionChannelFeignClient.getLoanList(any(LoanReq.class))).thenReturn(new LoanResp());
        when(messageSource.getMessage(anyString(), any(Object[].class), any(Locale.class))).thenReturn("getMessageResponse");
        when(portraitFeatureConfRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcRedAlertRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);

        Page<LoanInfoResponse> result = caseOperatorPageService.queryLoanInfo(null, "caseNumber", "uid", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(null, result);
    }

    @Test(expected = Exception.class)
    public void testQueryApp() throws Exception {
        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new ArrayList<>());
        when(caseInfoRepository.findOneByCaseNumber(anyString())).thenReturn(new HashMap<String, Object>() {{
            put("findOneByCaseNumberResponse", "findOneByCaseNumberResponse");
        }});
        when(collectionChannelFeignClient.getLoginLogList(anyString(), anyString(), anyString(), anyInt(), anyInt(), anyString(), anyString())).thenReturn(new LoginLogPageResp());

        Page<AppResponse> result = caseOperatorPageService.queryApp(null, "caseNumber", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), "uid");
        Assert.assertEquals(null, result);
    }

    @Test(expected = Exception.class)
    public void testLawyerLetterList() throws Exception {
        when(caseInfoRepository.findOneByCaseNumber(anyString())).thenReturn(new HashMap<String, Object>() {{
            put("findOneByCaseNumberResponse", "findOneByCaseNumberResponse");
        }});

        Page<LawyerLetterResponse> result = caseOperatorPageService.lawyerLetterList(null, "caseNumber", "uid");
        Assert.assertEquals(null, result);
    }

    @Test
    public void testCredit() throws Exception {
        when(caseInfoRepository.findOneByCaseNumber(anyString())).thenReturn(new HashMap<String, Object>() {{
            put("findOneByCaseNumberResponse", "findOneByCaseNumberResponse");
        }});

        Map<String, Object> result = caseOperatorPageService.credit("caseNumber");
    }

    @Test(expected = Exception.class)
    public void testStrToUtilDate() throws Exception {
        String result = CaseOperatorPageService.strToUtilDate("strDate", "dateFormat");
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

    @Test(expected = Exception.class)
    public void testQueryStopList() throws Exception {
        when(plcCallRecordHistoryReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalContactRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalAddressRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseRemarkRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(loanInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseActionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCallRecordReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(constantConfigRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(systemLoginLogRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(phoneCodeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(userRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(stopCollectionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(portraitFeatureConfRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcRedAlertRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);

        Page<CaseStopRecordResponse> result = caseOperatorPageService.queryStopList(null, "caseNumber", new GregorianCalendar(2024, Calendar.JUNE, 27, 9, 44).getTime(), new GregorianCalendar(2024, Calendar.JUNE, 27, 9, 44).getTime(), StopCollectionCategory.CASE, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(null, result);
    }

    @Test(expected = Exception.class)
    public void testQueryRepayLoanInfo() throws Exception {
        when(plcCallRecordHistoryReposittory.findOne(any(Predicate.class))).thenReturn(null);
        when(plcCallRecordHistoryReposittory.findAll(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(personalContactRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(personalContactRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(personalAddressRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(personalAddressRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseRemarkRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseRemarkRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(loanInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(loanInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseActionRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseActionRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(plcCallRecordReposittory.findOne(any(Predicate.class))).thenReturn(null);
        when(plcCallRecordReposittory.findAll(any(Predicate.class))).thenReturn(null);
        when(constantConfigRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(constantConfigRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(systemLoginLogRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(systemLoginLogRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(phoneCodeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(phoneCodeRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(userRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(userRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(portraitFeatureConfRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(portraitFeatureConfRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(plcRedAlertRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(plcRedAlertRepository.findAll(any(Predicate.class))).thenReturn(null);

        LoanInfoResponse result = caseOperatorPageService.queryRepayLoanInfo("accountNo", "loanNo");
        Assert.assertEquals(new LoanInfoResponse(), result);
    }

    @Test
    public void testSetListHubTagValue() throws Exception {
        when(configs.getAresListHubTag()).thenReturn("getAresListHubTagResponse");
        when(configs.getAresListHubTagContact()).thenReturn("getAresListHubTagContactResponse");
        //when(listhubApiFeignClient.queryListContent(anyString(), anyString(), anyString())).thenReturn(new ListContentBo());

        caseOperatorPageService.setListHubTagValue(Arrays.<PersonalContactsResponse>asList(new PersonalContactsResponse()), "tenantCode");
    }

    @Test
    public void testExecListHub() throws Exception {
        when(configs.getAresListHubTagContact()).thenReturn("getAresListHubTagContactResponse");
        //when(listhubApiFeignClient.queryListContent(anyString(), anyString(), anyString()))
//                .thenReturn(new ListContentBo());

        String result = caseOperatorPageService.execListHub("mobiles");
    }

    @Test
    public void testGetLoanStage() throws Exception {
//        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new D());
        when(collectionChannelFeignClient.getLoanStage(any(LoanStageReq.class))).thenReturn(new LoanStageResp());

        List<StagePlansResponse> result = caseOperatorPageService.getLoanStage("orderNo", "uid", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testGetCaseInfo() throws Exception {
        when(plcCallRecordHistoryReposittory.findById(any())).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findById(any())).thenReturn(null);
        when(caseInfoRepository.findById(any())).thenReturn(null);
        when(caseInfoRecordRepository.findById(any())).thenReturn(null);
        when(caseFollowupRecordRepository.findById(any())).thenReturn(null);
        when(personalContactRepository.findById(any())).thenReturn(null);
        when(personalAddressRepository.findById(any())).thenReturn(null);
        when(caseRemarkRepository.findById(any())).thenReturn(null);
        when(loanInfoRepository.findById(any())).thenReturn(null);
        when(caseActionRepository.findById(any())).thenReturn(null);
        when(plcCallRecordReposittory.findById(any())).thenReturn(null);
        when(constantConfigRepository.findById(any())).thenReturn(null);
        when(stopCollectionRecordRepository.findById(any())).thenReturn(null);
        when(systemLoginLogRepository.findById(any())).thenReturn(null);
        when(plcCaseDaycallRepository.findById(any())).thenReturn(null);
        when(phoneCodeRepository.findById(any())).thenReturn(null);
        when(caseFollowupAttributeRepository.findById(any())).thenReturn(null);
        when(userRepository.findById(any())).thenReturn(null);
        when(stopCollectionRepository.findById(any())).thenReturn(null);
        when(contactInfoRepository.findById(any())).thenReturn(null);
        when(portraitFeatureConfRepository.findById(any())).thenReturn(null);
        when(plcRedAlertRepository.findById(any())).thenReturn(null);

        CaseInfo result = caseOperatorPageService.getCaseInfo(Long.valueOf(1));
        Assert.assertEquals(new CaseInfo(), result);
    }

    @Test
    public void testGetCaseInfoByCaseInfoId() throws Exception {
        when(caseInfoRepository.findByCaseNumber(anyString())).thenReturn(new CaseInfo());

        CaseInfo result = caseOperatorPageService.getCaseInfoByCaseInfoId(Long.valueOf(1));
        Assert.assertEquals(new CaseInfo(), result);
    }

    @Test
    public void testGetCaseInfoByCaseNumber() throws Exception {
        when(caseInfoRepository.findOneByCaseNumber(anyString())).thenReturn(new HashMap<String, Object>() {{
            put("findOneByCaseNumberResponse", "findOneByCaseNumberResponse");
        }});

        CaseInfo result = caseOperatorPageService.getCaseInfoByCaseNumber("caseNumber");
    }

    @Test
    public void testGetCaseInfoByCaseNumber2() throws Exception {
        when(caseInfoRepository.findOneByCaseNumber(anyString(), anyString())).thenReturn(new HashMap<String, Object>() {{
            put("findOneByCaseNumberResponse", "findOneByCaseNumberResponse");
        }});

        CaseInfo result = caseOperatorPageService.getCaseInfoByCaseNumber("caseNumber", "tenantCode");
        Assert.assertEquals(new CaseInfo(), result);
    }

    @Test(expected = Exception.class)
    public void testQueryDebtCaseInfo() throws Exception {
        when(plcCallRecordHistoryReposittory.findById(any())).thenReturn(null);
        when(plcCallRecordHistoryReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findById(any())).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
//        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new D());
        when(caseInfoRepository.findById(any())).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseInfoRecordRepository.findById(any())).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findById(any())).thenReturn(null);
        when(caseFollowupRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalContactRepository.findById(any())).thenReturn(null);
        when(personalContactRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalAddressRepository.findById(any())).thenReturn(null);
        when(personalAddressRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseRemarkRepository.findById(any())).thenReturn(null);
        when(caseRemarkRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(loanInfoRepository.findById(any())).thenReturn(null);
        when(loanInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseActionRepository.findById(any())).thenReturn(null);
        when(caseActionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCallRecordReposittory.findById(any())).thenReturn(null);
        when(plcCallRecordReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(constantConfigRepository.findById(any())).thenReturn(null);
        when(constantConfigRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findById(any())).thenReturn(null);
        when(stopCollectionRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(systemLoginLogRepository.findById(any())).thenReturn(null);
        when(systemLoginLogRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findById(any())).thenReturn(null);
        when(plcCaseDaycallRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(phoneCodeRepository.findById(any())).thenReturn(null);
        when(phoneCodeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findById(any())).thenReturn(null);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(userRepository.findById(any())).thenReturn(null);
        when(userRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(stopCollectionRepository.findById(any())).thenReturn(null);
        when(stopCollectionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(contactInfoRepository.findById(any())).thenReturn(null);
        when(portraitFeatureConfRepository.findById(any())).thenReturn(null);
        when(portraitFeatureConfRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcRedAlertRepository.findById(any())).thenReturn(null);
        when(plcRedAlertRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);

        Page<DebtCaseInfoResponse> result = caseOperatorPageService.queryDebtCaseInfo(null, Long.valueOf(1));
        Assert.assertEquals(null, result);
    }

    @Test(expected = Exception.class)
    public void testAddPersonalAddress() throws Exception {
        PersonalAddressResponse result = caseOperatorPageService.addPersonalAddress(new PersonalAddressRequest());
        verify(outsourceSyncService).addressToOutsource(any(PersonalAddressSyncRequest.class));
        Assert.assertEquals(new PersonalAddressResponse(), result);
    }

    @Test
    public void testDeletePersonalAddress() throws Exception {
        caseOperatorPageService.deletePersonalAddress(Long.valueOf(1));
    }

    @Test
    public void testDeletePersonalContact() throws Exception {
        caseOperatorPageService.deletePersonalContact(Long.valueOf(1));
    }

    @Test(expected = Exception.class)
    public void testQueryCaseFollowupRecord() throws Exception {
        when(plcCallRecordHistoryReposittory.findFirstByCallIdOrderByCreatedAtDesc(anyString())).thenReturn(new PlcCallRecordHistory());
        when(plcCallRecordHistoryReposittory.findById(any())).thenReturn(null);
        when(plcCallRecordHistoryReposittory.findOne(any(Predicate.class))).thenReturn(null);
        when(plcCallRecordHistoryReposittory.findAll(any(Predicate.class))).thenReturn(null);
        when(plcCallRecordHistoryReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findById(any())).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
//        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new D());
        when(caseInfoRepository.findById(any())).thenReturn(null);
        when(caseInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseInfoRecordRepository.findById(any())).thenReturn(null);
        when(caseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findById(any())).thenReturn(null);
        when(caseFollowupRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalContactRepository.findById(any())).thenReturn(null);
        when(personalContactRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(personalContactRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(personalContactRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalAddressRepository.findById(any())).thenReturn(null);
        when(personalAddressRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(personalAddressRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(personalAddressRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseRemarkRepository.findById(any())).thenReturn(null);
        when(caseRemarkRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseRemarkRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseRemarkRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(loanInfoRepository.findById(any())).thenReturn(null);
        when(loanInfoRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(loanInfoRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(loanInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseActionRepository.findById(any())).thenReturn(null);
        when(caseActionRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseActionRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseActionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCallRecordReposittory.findFirstByCallIdOrderByCreatedAtDesc(anyString())).thenReturn(new PlcCallRecord());
        when(plcCallRecordReposittory.findById(any())).thenReturn(null);
        when(plcCallRecordReposittory.findOne(any(Predicate.class))).thenReturn(null);
        when(plcCallRecordReposittory.findAll(any(Predicate.class))).thenReturn(null);
        when(plcCallRecordReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(constantConfigRepository.findById(any())).thenReturn(null);
        when(constantConfigRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(constantConfigRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(constantConfigRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findById(any())).thenReturn(null);
        when(stopCollectionRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(configs.getAresPersonContactSpecialSymbols()).thenReturn(Arrays.asList("getAresPersonContactSpecialSymbolsResponse"));
        when(configs.getAresCallRecordHistoryDay()).thenReturn(Integer.valueOf(0));
        when(systemLoginLogRepository.findById(any())).thenReturn(null);
        when(systemLoginLogRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(systemLoginLogRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(systemLoginLogRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findById(any())).thenReturn(null);
        when(plcCaseDaycallRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(phoneCodeRepository.queryTelephoneCode(anyString())).thenReturn(Arrays.asList("queryTelephoneCodeResponse"));
        when(phoneCodeRepository.findById(any())).thenReturn(null);
        when(phoneCodeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(phoneCodeRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(phoneCodeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findById(any())).thenReturn(null);
        when(caseFollowupAttributeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(userRepository.findById(any())).thenReturn(null);
        when(userRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(userRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(userRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(stopCollectionRepository.findById(any())).thenReturn(null);
        when(stopCollectionRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(stopCollectionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(contactInfoRepository.findById(any())).thenReturn(null);
        when(portraitFeatureConfRepository.findById(any())).thenReturn(null);
        when(portraitFeatureConfRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(portraitFeatureConfRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(portraitFeatureConfRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcRedAlertRepository.findById(any())).thenReturn(null);
        when(plcRedAlertRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(plcRedAlertRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(plcRedAlertRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);

        Pageable pageable = new PageRequest(0, 20, Sort.Direction.ASC, "id");
        Page<CaseFollowupRecordQueryResponse> result = caseOperatorPageService.queryCaseFollowupRecord(pageable, new CaseFollowupRecordQueryRequestBase(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(null, result);
    }

    @Test(expected = Exception.class)
    public void testQueryCaseAction() throws Exception {
        when(plcCallRecordHistoryReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
//        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new D());
        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalContactRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalAddressRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseRemarkRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(loanInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseActionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCallRecordReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(constantConfigRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(systemLoginLogRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(phoneCodeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(userRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(switchConfigs.getAresOutSourceSwitch()).thenReturn(Integer.valueOf(0));
        when(stopCollectionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(portraitFeatureConfRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcRedAlertRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);

        Page<CaseActionQueryResponse> result = caseOperatorPageService.queryCaseAction(null, new CaseActionQueryRequestBase(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(null, result);
    }

    @Test(expected = Exception.class)
    public void testAddCaseRemark() throws Exception {
        caseOperatorPageService.addCaseRemark(new CaseRemarkAddRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testUpdateCaseRemarkTop() throws Exception {
        caseOperatorPageService.updateCaseRemarkTop(new CaseRemarkUpdateRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testModifyRiskFlag() throws Exception {
        when(plcRedAlertRepository.findById(any())).thenReturn(null);

        caseOperatorPageService.modifyRiskFlag(Long.valueOf(1), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testGetCaseInfoRecordIdById() throws Exception {
        when(plcCallRecordHistoryReposittory.findById(any())).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findById(any())).thenReturn(null);
        when(caseInfoRepository.findById(any())).thenReturn(null);
        when(caseInfoRecordRepository.findById(any())).thenReturn(null);
        when(caseFollowupRecordRepository.findById(any())).thenReturn(null);
        when(personalContactRepository.findById(any())).thenReturn(null);
        when(personalAddressRepository.findById(any())).thenReturn(null);
        when(caseRemarkRepository.findById(any())).thenReturn(null);
        when(loanInfoRepository.findById(any())).thenReturn(null);
        when(caseActionRepository.findById(any())).thenReturn(null);
        when(plcCallRecordReposittory.findById(any())).thenReturn(null);
        when(constantConfigRepository.findById(any())).thenReturn(null);
        when(stopCollectionRecordRepository.findById(any())).thenReturn(null);
        when(systemLoginLogRepository.findById(any())).thenReturn(null);
        when(plcCaseDaycallRepository.findById(any())).thenReturn(null);
        when(phoneCodeRepository.findById(any())).thenReturn(null);
        when(caseFollowupAttributeRepository.findById(any())).thenReturn(null);
        when(userRepository.findById(any())).thenReturn(null);
        when(stopCollectionRepository.findById(any())).thenReturn(null);
        when(contactInfoRepository.findById(any())).thenReturn(null);
        when(portraitFeatureConfRepository.findById(any())).thenReturn(null);
        when(plcRedAlertRepository.findById(any())).thenReturn(null);

        Boolean result = caseOperatorPageService.getCaseInfoRecordIdById(Long.valueOf(1), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testGetPhoneRankList() throws Exception {
        when(personalContactRepository.getPhoneRankList()).thenReturn(Arrays.asList("getPhoneRankListResponse"));

        List result = caseOperatorPageService.getPhoneRankList();
    }

    @Test
    public void testSaveCaseQueryOperation() throws Exception {

        caseOperatorPageService.saveCaseQueryOperation(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), "caseNumber", "type", "eventType", "ip");
    }

    @Test(expected = Exception.class)
    public void testOneContacts() throws Exception {
        when(plcCallRecordHistoryReposittory.findById(any())).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findById(any())).thenReturn(null);
        when(caseInfoRepository.findById(any())).thenReturn(null);
        when(caseInfoRecordRepository.findById(any())).thenReturn(null);
        when(caseFollowupRecordRepository.findById(any())).thenReturn(null);
        when(personalContactRepository.findById(any())).thenReturn(null);
        when(personalAddressRepository.findById(any())).thenReturn(null);
        when(caseRemarkRepository.findById(any())).thenReturn(null);
        when(loanInfoRepository.findById(any())).thenReturn(null);
        when(caseActionRepository.findById(any())).thenReturn(null);
        when(plcCallRecordReposittory.findById(any())).thenReturn(null);
        when(constantConfigRepository.findById(any())).thenReturn(null);
        when(stopCollectionRecordRepository.findById(any())).thenReturn(null);
        when(systemLoginLogRepository.findById(any())).thenReturn(null);
        when(plcCaseDaycallRepository.findById(any())).thenReturn(null);
        when(phoneCodeRepository.findById(any())).thenReturn(null);
        when(caseFollowupAttributeRepository.findById(any())).thenReturn(null);
        when(userRepository.findById(any())).thenReturn(null);
        when(stopCollectionRepository.countBySmsPhoneDateUid(any(Date.class), anyString(), anyString())).thenReturn(0);
        when(stopCollectionRepository.findById(any())).thenReturn(null);
        when(plcRedAlertService.redAlertExists(anyString())).thenReturn(true);
        when(contactInfoRepository.findById(any())).thenReturn(null);
        when(portraitFeatureConfRepository.findById(any())).thenReturn(null);
        when(plcRedAlertRepository.findById(any())).thenReturn(null);

        String result = caseOperatorPageService.oneContacts(Long.valueOf(1));
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

    @Test
    public void testCheckStopContact() throws Exception {
        when(stopCollectionRepository.countBySmsPhoneDateUid(any(Date.class), anyString(), anyString())).thenReturn(0);
        when(plcRedAlertService.redAlertExists(anyString())).thenReturn(true);

        caseOperatorPageService.checkStopContact(new PersonalContact());
    }

    @Test
    public void testQueryRepayApply() {
        when(collectionChannelFeignClient.getRepayList(any(RepayPageReq.class))).thenReturn(new RepayPageResp());

        QueryRepayApplyRequest request = new QueryRepayApplyRequest();
        request.setPageNum(1);
        request.setPageSize(20);
        request.setTimeStart(new Date());
        request.setTimeEnd(new Date());
        request.setUid("");
        request.setRepayStatusList(new ArrayList<>());
        caseOperatorPageService.queryRepayApply(request, new UserModel());
    }

    @Test
    public void testQueryDeductBill() throws Exception {

        when(configs.getRepayChannel()).thenReturn(new HashMap<String, String>() {{
            put("getRepayChannelResponse", "getRepayChannelResponse");
        }});
        when(configs.getFundsPartnerConfig()).thenReturn(new HashMap<String, FundsPartner>() {{
            put("getFundsPartnerConfigResponse", new FundsPartner("bankName", "bankCode", "assetName", "assetId", "funderAttribute", "assetsAttribute", true, true, new HashMap<String, Object>() {{
                put("filterResults", "filterResults");
            }}, "cooperateModel", "ext"));
        }});
        List<DeductBillVo> deductBillVoList = new ArrayList<>();
        DeductBillVo deductBillVo = new DeductBillVo();
        deductBillVo.setPayInstrumentNo("test");
        deductBillVo.setStageOrderNoList(Arrays.asList("1", "2"));
        deductBillVo.setDeductAmount(1);
        deductBillVo.setRealDeductAmount(1);
        deductBillVo.setPayType(PayType.DEBIT_CARD);
        deductBillVo.setDeductStatus(DeductStatus.DEDUCT_SUCCESS);
        deductBillVo.setPayChannel("test");
        deductBillVoList.add(deductBillVo);
        QueryDeductBillResp queryDeductBillResp = new QueryDeductBillResp();
        queryDeductBillResp.setDeductBillVoList(deductBillVoList);
        when(repayFeignClient.queryDeductBillForDataManage(any(QueryDeductBillReq.class))).thenReturn(queryDeductBillResp);

        QueryDeductBillResponse result = caseOperatorPageService.queryDeductBill(new QueryDeductBillRequest(), new UserModel());
    }

    @Test
    public void testTransPayChannel() throws Exception {
        String result = caseOperatorPageService.transPayChannel("payChannel");
    }

    @Test(expected = Exception.class)
    public void testQueryCaseRemark() throws Exception {
        when(plcCallRecordHistoryReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
//        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new D());
        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalContactRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalAddressRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseRemarkRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(loanInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseActionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCallRecordReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(constantConfigRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(systemLoginLogRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(phoneCodeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(userRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(stopCollectionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(portraitFeatureConfRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcRedAlertRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);

        Page<CaseRemarkResponse> result = caseOperatorPageService.queryCaseRemark(null, "caseNumber");
        Assert.assertEquals(null, result);
    }

    @Test(expected = Exception.class)
    public void testQueryRecentCaseRemark() throws Exception {
        when(plcCallRecordHistoryReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordHistoryRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
//        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new D());
        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalContactRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(personalAddressRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseRemarkRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(loanInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseActionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCallRecordReposittory.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(constantConfigRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(stopCollectionRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(systemLoginLogRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcCaseDaycallRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(phoneCodeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(caseFollowupAttributeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(userRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(stopCollectionRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(constantConfigService.findByParamCode(anyString())).thenReturn(new ConstantConfig());
        when(portraitFeatureConfRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(plcRedAlertRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);

        Page<CaseRemarkResponse> result = caseOperatorPageService.queryRecentCaseRemark(null, "caseNumber");
        Assert.assertEquals(null, result);
    }

    @Test
    public void testGetKFInboundRecord2() throws Exception {
        when(customerSystemFeignClient.getInboundRecords(anyString(), anyLong(), anyLong())).thenReturn("getInboundRecordsResponse");

        PageCommonResponse<KFInboundRecordResp> result = caseOperatorPageService.getKFInboundRecord(new KfInboundRequest());
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme
