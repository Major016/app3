package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.auth.CaseAuthComponent;
import cn.fintecher.fplms.service.bo.allot.CaseTurnRecordBO;
import cn.fintecher.fplms.service.model.request.CaseBaseSearchRequest;
import cn.fintecher.fplms.service.model.request.CaseDistributeRequest;
import cn.fintecher.fplms.service.model.request.DistributeTransferAmountRequest;
import cn.fintecher.fplms.service.model.response.CaseWaitDistributeResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.resource.SystemParamResource;
import cn.fintecher.fplms.service.service.enums.CaseInfoRecordSourceEnum;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CaseInfoServiceTest {

    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private ModelMapper mockModelMapper;
    @Mock
    private TurnRecordService mockTurnRecordService;
    @Mock
    private SystemParamResource mockManagementClient;
    @Mock
    private CaseFollowupRecordRepository mockCaseFollowupRecordRepository;
    @Mock
    private RuleCodeRepository mockRuleCodeRepository;
    @Mock
    private UploadFileService mockUploadFileService;

    @Mock
    private JdbcTemplate mockJdbcTemplate;
    @Mock
    private LoanInfoRepository mockLoanInfoRepository;
    @Mock
    private ConstantConfigService mockConstantConfigService;
    @Mock
    private AllotCaseService mockAllotCaseService;
    @Mock
    private CaseTurnRecordRepository mockCaseTurnRecordRepository;
    @Mock
    private MonthAllocatedRecRepository mockMonthAllocatedRecRepository;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private CaseAuthComponent mockCaseAuthComponent;
    @Mock
    private RedisTemplate<String, Object> mockJacksonObjectRedisTemplate;

    @InjectMocks
    private CaseInfoService caseInfoServiceUnderTest;

    @Before
    public void setUp() throws Exception {
        caseInfoServiceUnderTest.modelMapper = mockModelMapper;
    }

    @Test
    public void testDistributeCaseInfo() {
        // Setup
        final CaseDistributeRequest caseDistributeRequest = new CaseDistributeRequest();
        caseDistributeRequest.setCaseIds(Arrays.asList(0L));
        caseDistributeRequest.setDistributeType(DepartmentType.WAIT_DISTRIBUTE);
        caseDistributeRequest.setPartCollectionDays(0);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(caseInfos);

        // Configure TurnRecordService.makeTurnRecordList(...).
        final TurnRecord turnRecord = new TurnRecord();
        turnRecord.setId(0L);
        turnRecord.setCaseType(CaseType.WAIT_DISTRIBUTE);
        turnRecord.setTriggerAction(TriggerAction.API);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        turnRecord.setCaseInfo(caseInfo1);
        final List<TurnRecord> turnRecords = Arrays.asList(turnRecord);
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        final CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setId(0L);
        caseInfo2.setCaseNumber("caseNumber");
        caseInfo2.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo2.setOverdueDays(0);
        caseInfo2.setRuleCode("ruleCode");
        caseInfo2.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo2.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo2.setRuleName("ruleName");
        caseInfo2.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo2.setRuleCategory(RuleCategory.SELF);
        caseInfo2.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setCaseInfo(caseInfo2);
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setOperatorRealName("realName");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setSource("name");
        final List<CaseInfoRecord> caseInfoRecordList = Arrays.asList(caseInfoRecord1);
//        when(mockTurnRecordService.makeTurnRecordList(caseInfoRecordList, CaseType.WAIT_DISTRIBUTE,
//                TriggerAction.MANUAL_DISTRIBUTE, "手动分案到内催待分配案件池")).thenReturn(turnRecords);

        // Run the test
        caseInfoServiceUnderTest.distributeCaseInfo(caseDistributeRequest, userModel);


    }

    @Test
    public void testDistributeCaseInfo_CaseInfoRepositoryFindAllReturnsNoItems() {
        // Setup
        final CaseDistributeRequest caseDistributeRequest = new CaseDistributeRequest();
        caseDistributeRequest.setCaseIds(Arrays.asList(0L));
        caseDistributeRequest.setDistributeType(DepartmentType.WAIT_DISTRIBUTE);
        caseDistributeRequest.setPartCollectionDays(0);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();
//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Configure TurnRecordService.makeTurnRecordList(...).
        final TurnRecord turnRecord = new TurnRecord();
        turnRecord.setId(0L);
        turnRecord.setCaseType(CaseType.WAIT_DISTRIBUTE);
        turnRecord.setTriggerAction(TriggerAction.API);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        turnRecord.setCaseInfo(caseInfo);
        final List<TurnRecord> turnRecords = Arrays.asList(turnRecord);
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo1.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo1);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        final List<CaseInfoRecord> caseInfoRecordList = Arrays.asList(caseInfoRecord);
//        when(mockTurnRecordService.makeTurnRecordList(caseInfoRecordList, CaseType.WAIT_DISTRIBUTE,
//                TriggerAction.MANUAL_DISTRIBUTE, "手动分案到内催待分配案件池")).thenReturn(turnRecords);

        // Run the test
        caseInfoServiceUnderTest.distributeCaseInfo(caseDistributeRequest, userModel);


    }

    @Test
    public void testDistributeCaseInfo_TurnRecordServiceMakeTurnRecordListReturnsNoItems() {
        // Setup
        final CaseDistributeRequest caseDistributeRequest = new CaseDistributeRequest();
        caseDistributeRequest.setCaseIds(Arrays.asList(0L));
        caseDistributeRequest.setDistributeType(DepartmentType.WAIT_DISTRIBUTE);
        caseDistributeRequest.setPartCollectionDays(0);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(caseInfos);

        // Configure TurnRecordService.makeTurnRecordList(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo1.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setCaseInfo(caseInfo1);
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setOperatorRealName("realName");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setSource("name");
        final List<CaseInfoRecord> caseInfoRecordList = Arrays.asList(caseInfoRecord1);
//        when(mockTurnRecordService.makeTurnRecordList(caseInfoRecordList, CaseType.WAIT_DISTRIBUTE,
//                TriggerAction.MANUAL_DISTRIBUTE, "手动分案到内催待分配案件池")).thenReturn(Collections.emptyList());

        // Run the test
        caseInfoServiceUnderTest.distributeCaseInfo(caseDistributeRequest, userModel);


    }

    @Test
    public void testGetTotalAmt() {
        // Setup
        final BooleanBuilder qb = new BooleanBuilder(null);

        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        caseInfo.setCaseInfoRecords(Arrays.asList(new CaseInfoRecord()));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        final Iterable<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(caseInfoRecords);

        // Run the test
        final BigDecimal result = caseInfoServiceUnderTest.getTotalAmt(qb);

    }

    @Test
    public void testGetTotalAmt_CaseInfoRecordRepositoryReturnsNoItems() {
        // Setup
        final BooleanBuilder qb = new BooleanBuilder(null);
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        final BigDecimal result = caseInfoServiceUnderTest.getTotalAmt(qb);

    }

    @Test
    public void testGetAllDistributeCaseInfos() {
        // Setup
        final CaseBaseSearchRequest caseSearchRequest = new CaseBaseSearchRequest();
        caseSearchRequest.setCaseIds(Arrays.asList(0L));
        caseSearchRequest.setCaseNumber("caseNumber");
        caseSearchRequest.setPersonalNo("personalNo");
        caseSearchRequest.setPersonalName("personalName");
        caseSearchRequest.setChannelCode(RuleCategory.SELF);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();

        // Configure RuleCodeRepository.findAll(...).
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);
        final Iterable<RuleCode> ruleCodes = Arrays.asList(ruleCode);
//        when(mockRuleCodeRepository.findAll(new BooleanBuilder(null))).thenReturn(ruleCodes);

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseInfo> caseInfoPage = new PageImpl<>(Arrays.asList(caseInfo));
        when(mockCaseInfoRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseInfoPage);

        // Configure ModelMapper.map(...).
        final CaseWaitDistributeResponse caseWaitDistributeResponse = new CaseWaitDistributeResponse();
        caseWaitDistributeResponse.setPrincipalName("principalName");
        caseWaitDistributeResponse.setBatchNumber("batchNumber");
        caseWaitDistributeResponse.setCommissionRate(new BigDecimal("0.00"));
        final List<CaseWaitDistributeResponse> caseWaitDistributeResponses = Arrays.asList(caseWaitDistributeResponse);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setOperatorRealName("realName");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setSource("name");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseInfo> source = Arrays.asList(caseInfo1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(caseWaitDistributeResponses);

        // Run the test
        final Page<CaseWaitDistributeResponse> result = caseInfoServiceUnderTest.getAllDistributeCaseInfos(
                caseSearchRequest, userModel, PageRequest.of(0, 1));

    }

    @Test
    public void testGetAllDistributeCaseInfos_RuleCodeRepositoryReturnsNoItems() {
        // Setup
        final CaseBaseSearchRequest caseSearchRequest = new CaseBaseSearchRequest();
        caseSearchRequest.setCaseIds(Arrays.asList(0L));
        caseSearchRequest.setCaseNumber("caseNumber");
        caseSearchRequest.setPersonalNo("personalNo");
        caseSearchRequest.setPersonalName("personalName");
        caseSearchRequest.setChannelCode(RuleCategory.SELF);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();
//        when(mockRuleCodeRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseInfo> caseInfoPage = new PageImpl<>(Arrays.asList(caseInfo));
        when(mockCaseInfoRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseInfoPage);

        // Configure ModelMapper.map(...).
        final CaseWaitDistributeResponse caseWaitDistributeResponse = new CaseWaitDistributeResponse();
        caseWaitDistributeResponse.setPrincipalName("principalName");
        caseWaitDistributeResponse.setBatchNumber("batchNumber");
        caseWaitDistributeResponse.setCommissionRate(new BigDecimal("0.00"));
        final List<CaseWaitDistributeResponse> caseWaitDistributeResponses = Arrays.asList(caseWaitDistributeResponse);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setOperatorRealName("realName");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setSource("name");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseInfo> source = Arrays.asList(caseInfo1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(caseWaitDistributeResponses);

        // Run the test
        final Page<CaseWaitDistributeResponse> result = caseInfoServiceUnderTest.getAllDistributeCaseInfos(
                caseSearchRequest, userModel, PageRequest.of(0, 1));

    }

    @Test
    public void testGetAllDistributeCaseInfos_CaseInfoRepositoryReturnsNoItems() {
        // Setup
        final CaseBaseSearchRequest caseSearchRequest = new CaseBaseSearchRequest();
        caseSearchRequest.setCaseIds(Arrays.asList(0L));
        caseSearchRequest.setCaseNumber("caseNumber");
        caseSearchRequest.setPersonalNo("personalNo");
        caseSearchRequest.setPersonalName("personalName");
        caseSearchRequest.setChannelCode(RuleCategory.SELF);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();

        // Configure RuleCodeRepository.findAll(...).
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);
        final Iterable<RuleCode> ruleCodes = Arrays.asList(ruleCode);
        when(mockRuleCodeRepository.findAll(any(Predicate.class))).thenReturn(ruleCodes);

        when(mockCaseInfoRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final CaseWaitDistributeResponse caseWaitDistributeResponse = new CaseWaitDistributeResponse();
        caseWaitDistributeResponse.setPrincipalName("principalName");
        caseWaitDistributeResponse.setBatchNumber("batchNumber");
        caseWaitDistributeResponse.setCommissionRate(new BigDecimal("0.00"));
        final List<CaseWaitDistributeResponse> caseWaitDistributeResponses = Arrays.asList(caseWaitDistributeResponse);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseInfo> source = Arrays.asList(caseInfo);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(caseWaitDistributeResponses);

        // Run the test
        final Page<CaseWaitDistributeResponse> result = caseInfoServiceUnderTest.getAllDistributeCaseInfos(
                caseSearchRequest, userModel, PageRequest.of(0, 1));

    }

    @Test
    public void testGetAllDistributeCaseInfos_ModelMapperReturnsNoItems() {
        // Setup
        final CaseBaseSearchRequest caseSearchRequest = new CaseBaseSearchRequest();
        caseSearchRequest.setCaseIds(Arrays.asList(0L));
        caseSearchRequest.setCaseNumber("caseNumber");
        caseSearchRequest.setPersonalNo("personalNo");
        caseSearchRequest.setPersonalName("personalName");
        caseSearchRequest.setChannelCode(RuleCategory.SELF);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();

        // Configure RuleCodeRepository.findAll(...).
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);
        final Iterable<RuleCode> ruleCodes = Arrays.asList(ruleCode);
//        when(mockRuleCodeRepository.findAll(new BooleanBuilder(null))).thenReturn(ruleCodes);

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseInfo> caseInfoPage = new PageImpl<>(Arrays.asList(caseInfo));
        when(mockCaseInfoRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseInfoPage);

        // Configure ModelMapper.map(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setOperatorRealName("realName");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setSource("name");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseInfo> source = Arrays.asList(caseInfo1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<CaseWaitDistributeResponse> result = caseInfoServiceUnderTest.getAllDistributeCaseInfos(
                caseSearchRequest, userModel, PageRequest.of(0, 1));

    }













    @Test
    public void testDistributeCaseInfosExport_CaseInfoRepositoryReturnsNoItems() throws Exception {
        // Setup
        final CaseBaseSearchRequest request = new CaseBaseSearchRequest();
        request.setCaseIds(Arrays.asList(0L));
        request.setCaseNumber("caseNumber");
        request.setPersonalNo("personalNo");
        request.setPersonalName("personalName");
        request.setChannelCode(RuleCategory.SELF);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();
//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Configure ModelMapper.map(...).
        final CaseWaitDistributeResponse caseWaitDistributeResponse = new CaseWaitDistributeResponse();
        caseWaitDistributeResponse.setPrincipalName("principalName");
        caseWaitDistributeResponse.setBatchNumber("batchNumber");
        caseWaitDistributeResponse.setCommissionRate(new BigDecimal("0.00"));
        final List<CaseWaitDistributeResponse> caseWaitDistributeResponses = Arrays.asList(caseWaitDistributeResponse);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseInfo> source = Arrays.asList(caseInfo);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(caseWaitDistributeResponses);

        // Configure UploadFileService.fileUpload(...).
        final UploadFile uploadFile = new UploadFile();
        uploadFile.setId(0L);
        uploadFile.setFileName("fileName");
        uploadFile.setOriginalName("originalName");
        uploadFile.setExtensionName("extensionName");
        uploadFile.setUrl("url");
        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenReturn(uploadFile);

        // Run the test
        final String result = caseInfoServiceUnderTest.distributeCaseInfosExport(request, userModel);

    }

    @Test
    public void testDistributeCaseInfosExport_ModelMapperReturnsNoItems() throws Exception {
        // Setup
        final CaseBaseSearchRequest request = new CaseBaseSearchRequest();
        request.setCaseIds(Arrays.asList(0L));
        request.setCaseNumber("caseNumber");
        request.setPersonalNo("personalNo");
        request.setPersonalName("personalName");
        request.setChannelCode(RuleCategory.SELF);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findAll(any(Predicate.class))).thenReturn(caseInfos);

        // Configure ModelMapper.map(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setOperatorRealName("realName");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setSource("name");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseInfo> source = Arrays.asList(caseInfo1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(Collections.emptyList());

        // Configure UploadFileService.fileUpload(...).
        final UploadFile uploadFile = new UploadFile();
        uploadFile.setId(0L);
        uploadFile.setFileName("fileName");
        uploadFile.setOriginalName("originalName");
        uploadFile.setExtensionName("extensionName");
        uploadFile.setUrl("url");
        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenReturn(uploadFile);

        // Run the test
        final String result = caseInfoServiceUnderTest.distributeCaseInfosExport(request, userModel);

    }

    @Test
    public void testDistributeCaseInfosExport_UploadFileServiceThrowsException() throws Exception {
        // Setup
        final CaseBaseSearchRequest request = new CaseBaseSearchRequest();
        request.setCaseIds(Arrays.asList(0L));
        request.setCaseNumber("caseNumber");
        request.setPersonalNo("personalNo");
        request.setPersonalName("personalName");
        request.setChannelCode(RuleCategory.SELF);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findAll(any(Predicate.class))).thenReturn(caseInfos);

        // Configure ModelMapper.map(...).
        final CaseWaitDistributeResponse caseWaitDistributeResponse = new CaseWaitDistributeResponse();
        caseWaitDistributeResponse.setPrincipalName("principalName");
        caseWaitDistributeResponse.setBatchNumber("batchNumber");
        caseWaitDistributeResponse.setCommissionRate(new BigDecimal("0.00"));
        final List<CaseWaitDistributeResponse> caseWaitDistributeResponses = Arrays.asList(caseWaitDistributeResponse);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setOperatorRealName("realName");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setSource("name");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseInfo> source = Arrays.asList(caseInfo1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(caseWaitDistributeResponses);

        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenThrow(Exception.class);

        // Run the test
        final String result = caseInfoServiceUnderTest.distributeCaseInfosExport(request, userModel);

    }

    @Test
    public void testDistributeCaseInfosExportFollow() throws Exception {
        // Setup
        final CaseBaseSearchRequest request = new CaseBaseSearchRequest();
        request.setCaseIds(Arrays.asList(0L));
        request.setCaseNumber("caseNumber");
        request.setPersonalNo("personalNo");
        request.setPersonalName("personalName");
        request.setChannelCode(RuleCategory.SELF);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(caseInfos);

        // Configure UploadFileService.fileUpload(...).
        final UploadFile uploadFile = new UploadFile();
        uploadFile.setId(0L);
        uploadFile.setFileName("fileName");
        uploadFile.setOriginalName("originalName");
        uploadFile.setExtensionName("extensionName");
        uploadFile.setUrl("url");
        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenReturn(uploadFile);

        // Run the test
        final String result = caseInfoServiceUnderTest.distributeCaseInfosExportFollow(request, userModel);

    }

    @Test
    public void testDistributeCaseInfosExportFollow_CaseInfoRepositoryReturnsNoItems() throws Exception {
        // Setup
        final CaseBaseSearchRequest request = new CaseBaseSearchRequest();
        request.setCaseIds(Arrays.asList(0L));
        request.setCaseNumber("caseNumber");
        request.setPersonalNo("personalNo");
        request.setPersonalName("personalName");
        request.setChannelCode(RuleCategory.SELF);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();
//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Configure UploadFileService.fileUpload(...).
        final UploadFile uploadFile = new UploadFile();
        uploadFile.setId(0L);
        uploadFile.setFileName("fileName");
        uploadFile.setOriginalName("originalName");
        uploadFile.setExtensionName("extensionName");
        uploadFile.setUrl("url");
        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenReturn(uploadFile);

        // Run the test
        final String result = caseInfoServiceUnderTest.distributeCaseInfosExportFollow(request, userModel);

    }

    @Test
    public void testDistributeCaseInfosExportFollow_UploadFileServiceThrowsException() throws Exception {
        // Setup
        final CaseBaseSearchRequest request = new CaseBaseSearchRequest();
        request.setCaseIds(Arrays.asList(0L));
        request.setCaseNumber("caseNumber");
        request.setPersonalNo("personalNo");
        request.setPersonalName("personalName");
        request.setChannelCode(RuleCategory.SELF);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(caseInfos);

        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenThrow(Exception.class);

        // Run the test
        final String result = caseInfoServiceUnderTest.distributeCaseInfosExportFollow(request, userModel);

    }




    @Test
    public void testGetCaseCount() {
        // Setup
        final CaseBaseSearchRequest caseSearchRequest = new CaseBaseSearchRequest();
        caseSearchRequest.setCaseIds(Arrays.asList(0L));
        caseSearchRequest.setCaseNumber("caseNumber");
        caseSearchRequest.setPersonalNo("personalNo");
        caseSearchRequest.setPersonalName("personalName");
        caseSearchRequest.setChannelCode(RuleCategory.SELF);

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(caseInfos);

        // Run the test
        final Integer result = caseInfoServiceUnderTest.getCaseCount(caseSearchRequest);

    }

    @Test
    public void testGetCaseCount_CaseInfoRepositoryReturnsNoItems() {
        // Setup
        final CaseBaseSearchRequest caseSearchRequest = new CaseBaseSearchRequest();
        caseSearchRequest.setCaseIds(Arrays.asList(0L));
        caseSearchRequest.setCaseNumber("caseNumber");
        caseSearchRequest.setPersonalNo("personalNo");
        caseSearchRequest.setPersonalName("personalName");
        caseSearchRequest.setChannelCode(RuleCategory.SELF);

//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final Integer result = caseInfoServiceUnderTest.getCaseCount(caseSearchRequest);

    }

    @Test
    public void testGetOverdueAmount() {
        // Setup
        final CaseBaseSearchRequest caseSearchRequest = new CaseBaseSearchRequest();
        caseSearchRequest.setCaseIds(Arrays.asList(0L));
        caseSearchRequest.setCaseNumber("caseNumber");
        caseSearchRequest.setPersonalNo("personalNo");
        caseSearchRequest.setPersonalName("personalName");
        caseSearchRequest.setChannelCode(RuleCategory.SELF);

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(caseInfos);

        // Run the test
        final BigDecimal result = caseInfoServiceUnderTest.getOverdueAmount(caseSearchRequest);


    }

    @Test
    public void testGetOverdueAmount_CaseInfoRepositoryReturnsNoItems() {
        // Setup
        final CaseBaseSearchRequest caseSearchRequest = new CaseBaseSearchRequest();
        caseSearchRequest.setCaseIds(Arrays.asList(0L));
        caseSearchRequest.setCaseNumber("caseNumber");
        caseSearchRequest.setPersonalNo("personalNo");
        caseSearchRequest.setPersonalName("personalName");
        caseSearchRequest.setChannelCode(RuleCategory.SELF);

//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final BigDecimal result = caseInfoServiceUnderTest.getOverdueAmount(caseSearchRequest);


    }

    @Test
    public void testGetCollectionDays() {
        // Setup
//        when(mockManagementClient.getSystemParamValue("sysParam.telCollectionDays", "companyCode"))
//                .thenReturn("result");

        // Run the test
        final Integer result = caseInfoServiceUnderTest.getCollectionDays(DepartmentType.WAIT_DISTRIBUTE,
                "companyCode");


    }

    @Test
    public void testGetAllDistributeCaseIds() {
        // Setup
        final CaseBaseSearchRequest caseSearchRequest = new CaseBaseSearchRequest();
        caseSearchRequest.setCaseIds(Arrays.asList(0L));
        caseSearchRequest.setCaseNumber("caseNumber");
        caseSearchRequest.setPersonalNo("personalNo");
        caseSearchRequest.setPersonalName("personalName");
        caseSearchRequest.setChannelCode(RuleCategory.SELF);

        // Configure RuleCodeRepository.findAll(...).
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);
        final Iterable<RuleCode> ruleCodes = Arrays.asList(ruleCode);
//        when(mockRuleCodeRepository.findAll(new BooleanBuilder(null))).thenReturn(ruleCodes);

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(caseInfos);

        // Run the test
        final List<Long> result = caseInfoServiceUnderTest.getAllDistributeCaseIds(caseSearchRequest);

    }

    @Test
    public void testGetAllDistributeCaseIds_RuleCodeRepositoryReturnsNoItems() {
        // Setup
        final CaseBaseSearchRequest caseSearchRequest = new CaseBaseSearchRequest();
        caseSearchRequest.setCaseIds(Arrays.asList(0L));
        caseSearchRequest.setCaseNumber("caseNumber");
        caseSearchRequest.setPersonalNo("personalNo");
        caseSearchRequest.setPersonalName("personalName");
        caseSearchRequest.setChannelCode(RuleCategory.SELF);

//        when(mockRuleCodeRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(caseInfos);

        // Run the test
        final List<Long> result = caseInfoServiceUnderTest.getAllDistributeCaseIds(caseSearchRequest);

    }

    @Test
    public void testGetAllDistributeCaseIds_CaseInfoRepositoryReturnsNoItems() {
        // Setup
        final CaseBaseSearchRequest caseSearchRequest = new CaseBaseSearchRequest();
        caseSearchRequest.setCaseIds(Arrays.asList(0L));
        caseSearchRequest.setCaseNumber("caseNumber");
        caseSearchRequest.setPersonalNo("personalNo");
        caseSearchRequest.setPersonalName("personalName");
        caseSearchRequest.setChannelCode(RuleCategory.SELF);

        // Configure RuleCodeRepository.findAll(...).
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);
        final Iterable<RuleCode> ruleCodes = Arrays.asList(ruleCode);
//        when(mockRuleCodeRepository.findAll(new BooleanBuilder(null))).thenReturn(ruleCodes);

//        when(mockCaseInfoRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final List<Long> result = caseInfoServiceUnderTest.getAllDistributeCaseIds(caseSearchRequest);


    }

    @Test
    public void testGetTotalInfoByCaseInfo() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        final Map<String, String> expectedResult = new HashMap<>();

        // Run the test
        final Map<String, String> result = caseInfoServiceUnderTest.getTotalInfoByCaseInfo(caseInfoList);

    }

    @Test
    public void testGetTotalInfoByCaseInfoIds() {
        // Setup
        final Map<String, String> expectedResult = new HashMap<>();
        List<Object[]> list = new ArrayList<>();
        Object[] obj = {1,2,"1","23"};
        list.add(obj);
//        when(mockCaseInfoRepository.findCaseAmountByIds(anyList())).thenReturn(list);

        // Run the test
        final Map<String, String> result = caseInfoServiceUnderTest.getTotalInfoByCaseInfoIds(null);


    }


    @Test
    public void testSaveAllCaseInfo() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseInfo> caseInfos = Arrays.asList(caseInfo);

        // Run the test
        caseInfoServiceUnderTest.saveAllCaseInfo(caseInfos);

    }

    @Test
    public void testCaseNumberExists() {
        // Setup
//        when(mockCaseInfoRepository.exists(new BooleanBuilder(null))).thenReturn(false);

        // Run the test
        final Boolean result = caseInfoServiceUnderTest.caseNumberExists("caseNumber");

    }

    @Test
    public void testCaseNumberExists_CaseInfoRepositoryReturnsTrue() {
        // Setup
//        when(mockCaseInfoRepository.exists(new BooleanBuilder(null))).thenReturn(true);

        // Run the test
        final Boolean result = caseInfoServiceUnderTest.caseNumberExists("caseNumber");

    }

    @Test
    public void testJudgeFeeSplitting() {
        // Setup
        when(mockLoanInfoRepository.findFundChannelByCaseNumber("caseNumber")).thenReturn(Arrays.asList("value"));
        when(mockConstantConfigService.childrenParamValue("frFundSource")).thenReturn(Arrays.asList("value"));

        // Run the test
        final Boolean result = caseInfoServiceUnderTest.judgeFeeSplitting("caseNumber");

    }

    @Test
    public void testJudgeFeeSplitting_LoanInfoRepositoryReturnsNoItems() {
        // Setup
        when(mockLoanInfoRepository.findFundChannelByCaseNumber(anyString())).thenReturn(Collections.emptyList());
        when(mockConstantConfigService.childrenParamValue(anyString())).thenReturn(Arrays.asList("value"));

        // Run the test
        final Boolean result = caseInfoServiceUnderTest.judgeFeeSplitting("caseNumber");

    }

    @Test
    public void testJudgeFeeSplitting_ConstantConfigServiceReturnsNoItems() {
        // Setup
        when(mockLoanInfoRepository.findFundChannelByCaseNumber("caseNumber")).thenReturn(Arrays.asList("value"));
        when(mockConstantConfigService.childrenParamValue("frFundSource")).thenReturn(Collections.emptyList());

        // Run the test
        final Boolean result = caseInfoServiceUnderTest.judgeFeeSplitting("caseNumber");

    }

    @Test
    public void testIsFrFunSource() {
        // Setup
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockJacksonObjectRedisTemplate.hasKey(anyString())).thenReturn(false);
        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mockLoanInfoRepository.findFundChannelByCaseNumber(anyString())).thenReturn(Arrays.asList("value"));
        when(mockConstantConfigService.childrenParamValue(anyString())).thenReturn(Arrays.asList("value"));

        // Run the test
        final String result = caseInfoServiceUnderTest.isFrFunSource("caseNumber");

    }



    @Test
    public void testFindCaseInfo() {
        // Setup
        final CaseInfo expectedResult = new CaseInfo();
        expectedResult.setId(0L);
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        expectedResult.setOverdueDays(0);
        expectedResult.setRuleCode("ruleCode");
        expectedResult.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        expectedResult.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        expectedResult.setRuleName("ruleName");
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setRuleCategory(RuleCategory.SELF);
        expectedResult.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setOperatorRealName("realName");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setSource("name");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
//        when(mockCaseInfoRepository.findOne(new BooleanBuilder(null))).thenReturn(caseInfo);

        // Run the test
        final CaseInfo result = caseInfoServiceUnderTest.findCaseInfo("caseNumber");

    }

    @Test
    public void testFindCaseInfo_CaseInfoRepositoryReturnsAbsent() {
        // Setup
//        when(mockCaseInfoRepository.findOne(new BooleanBuilder(null))).thenReturn(Optional.empty());

        // Run the test
        final CaseInfo result = caseInfoServiceUnderTest.findCaseInfo("caseNumber");

    }

    @Test
    public void testFindCaseInfoByUid() {
        // Setup
        final CaseInfo expectedResult = new CaseInfo();
        expectedResult.setId(0L);
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        expectedResult.setOverdueDays(0);
        expectedResult.setRuleCode("ruleCode");
        expectedResult.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        expectedResult.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        expectedResult.setRuleName("ruleName");
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setRuleCategory(RuleCategory.SELF);
        expectedResult.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Configure CaseInfoRepository.findOne(...).
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo1.setOverdueDays(0);
        caseInfo1.setRuleCode("ruleCode");
        caseInfo1.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setOperatorRealName("realName");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setSource("name");
        caseInfo1.setCaseInfoRecords(Arrays.asList(caseInfoRecord1));
        caseInfo1.setRuleName("ruleName");
        caseInfo1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo1.setRuleCategory(RuleCategory.SELF);
        caseInfo1.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseInfo> caseInfo = Optional.of(caseInfo1);
//        when(mockCaseInfoRepository.findOne(new BooleanBuilder(null))).thenReturn(caseInfo);

        // Run the test
        final CaseInfo result = caseInfoServiceUnderTest.findCaseInfoByUid("uid");

    }

    @Test
    public void testFindCaseInfoByUid_CaseInfoRepositoryReturnsAbsent() {
        // Setup
//        when(mockCaseInfoRepository.findOne(new BooleanBuilder(null))).thenReturn(Optional.empty());

        // Run the test
        final CaseInfo result = caseInfoServiceUnderTest.findCaseInfoByUid("uid");

    }

    @Test
    public void testQueryEntrustEndDate() {
        // Setup
        final JSONObject expectedResult = new JSONObject(0, false);

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

        // Run the test
        final JSONObject result = caseInfoServiceUnderTest.queryEntrustEndDate("uid");

    }

    @Test
    public void testQueryCaseExpireDate() {
        // Setup
        final JSONObject expectedResult = new JSONObject(0, false);

        // Configure CaseInfoRepository.findByUid(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCaseInfoRepository.findByUid("uid")).thenReturn(caseInfo);

        // Run the test
        final JSONObject result = caseInfoServiceUnderTest.queryCaseExpireDate("uid");

    }

    @Test
    public void testAllotCaseToUser() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setRealName("currentCollectorName");
        user.setEmployeeNumber("currentCollectorCode");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptCode("deptCode");
        user.setDepartment(department);

        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo);
        final CaseTurnRecordBO caseTurnRecordBO = new CaseTurnRecordBO();
        caseTurnRecordBO.setTurnTypeIn(TurnType.MANUAL);
        caseTurnRecordBO.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecordBO.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecordBO.setTurnTypeOut(TurnType.MANUAL);
        caseTurnRecordBO.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();

        // Configure RuleCodeRepository.findFirstByRuleCode(...).
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);
        when(mockRuleCodeRepository.findFirstByRuleCode(anyString())).thenReturn(ruleCode);

        // Configure AllotCaseService.calculateExpireDate(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        final RuleCode ruleCode1 = new RuleCode();
        ruleCode1.setId(0L);
        ruleCode1.setRuleCode("ruleCode");
        ruleCode1.setRuleName("ruleName");
        ruleCode1.setRuleCategory(RuleCategory.SELF);
        ruleCode1.setStatus(CommonState.ENABLED);
//        when(mockAllotCaseService.calculateExpireDate(any(RuleCode.class), anyInt())).thenReturn(date);

        // Configure MonthAllocatedRecRepository.findOne(...).
        final MonthAllocatedRecord monthAllocatedRecord1 = new MonthAllocatedRecord();
        monthAllocatedRecord1.setUserId(0L);
        monthAllocatedRecord1.setHandleCode("handleCode");
        monthAllocatedRecord1.setRuleCode("ruleCode");
        monthAllocatedRecord1.setAllocatedYear(2020);
        monthAllocatedRecord1.setAllocatedMonth(1);
        monthAllocatedRecord1.setAllocatedNumber(0);
        monthAllocatedRecord1.setAllocatedAmount(new BigDecimal("0.00"));
        monthAllocatedRecord1.setTurnProperty(TurnProperty.ASSIST);
        monthAllocatedRecord1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        monthAllocatedRecord1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<MonthAllocatedRecord> monthAllocatedRecord = Optional.of(monthAllocatedRecord1);
        when(mockMonthAllocatedRecRepository.findOne(any(Predicate.class))).thenReturn(monthAllocatedRecord);

        // Run the test
        caseInfoServiceUnderTest.allotCaseToUser(user, caseInfo, caseTurnRecordBO, userModel,
                CaseInfoRecordSourceEnum.RECOMMEND);


    }

    @Test
    public void testAllotCaseToUser_MonthAllocatedRecRepositoryFindOneReturnsAbsent() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setRealName("currentCollectorName");
        user.setEmployeeNumber("currentCollectorCode");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptCode("deptCode");
        user.setDepartment(department);

        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
        caseInfo.setOverdueDays(0);
        caseInfo.setRuleCode("ruleCode");
        caseInfo.setTotalOverdueAmount(new BigDecimal("0.00"));
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setOperatorRealName("realName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setSource("name");
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        caseInfo.setRuleName("ruleName");
        caseInfo.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfo.setRuleCategory(RuleCategory.SELF);
        caseInfo.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setCaseInfo(caseInfo);
        final CaseTurnRecordBO caseTurnRecordBO = new CaseTurnRecordBO();
        caseTurnRecordBO.setTurnTypeIn(TurnType.MANUAL);
        caseTurnRecordBO.setTurnGoal(TurnGoal.TEL_TO_TEL);
        caseTurnRecordBO.setTurnProperty(TurnProperty.ASSIST);
        caseTurnRecordBO.setTurnTypeOut(TurnType.MANUAL);
        caseTurnRecordBO.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .deptName("deptName")
                .build();

        // Configure RuleCodeRepository.findFirstByRuleCode(...).
        final RuleCode ruleCode = new RuleCode();
        ruleCode.setId(0L);
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setRuleName("ruleName");
        ruleCode.setRuleCategory(RuleCategory.SELF);
        ruleCode.setStatus(CommonState.ENABLED);
        when(mockRuleCodeRepository.findFirstByRuleCode("ruleCode")).thenReturn(ruleCode);

        // Configure AllotCaseService.calculateExpireDate(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        final RuleCode ruleCode1 = new RuleCode();
        ruleCode1.setId(0L);
        ruleCode1.setRuleCode("ruleCode");
        ruleCode1.setRuleName("ruleName");
        ruleCode1.setRuleCategory(RuleCategory.SELF);
        ruleCode1.setStatus(CommonState.ENABLED);
//        when(mockAllotCaseService.calculateExpireDate(ruleCode1, 1)).thenReturn(date);

        when(mockMonthAllocatedRecRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());
        when(mockUserRepository.findEmployeeNumberById(0L)).thenReturn("handleCode");

        // Run the test
        caseInfoServiceUnderTest.allotCaseToUser(user, caseInfo, caseTurnRecordBO, userModel,
                CaseInfoRecordSourceEnum.RECOMMEND);


    }
}
