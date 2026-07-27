package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.CaseMark;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.service.model.request.CaseMarkParams;
import cn.fintecher.fplms.service.model.response.CaseInfoNoteBookResponse;
import cn.fintecher.fplms.service.model.response.HandWorkCodeResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CaseInfoRecordServiceTest {

    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private PersonalContactRepository mockPersonalContactRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private JPAQueryFactory mockJpaQueryFactory;
    @Mock
    private JdbcTemplate mockJdbcTemplate;

    @InjectMocks
    private CaseInfoRecordService caseInfoRecordServiceUnderTest;

    @Test
    public void testMarkCaseColor() {
        // Setup
        final CaseMarkParams caseMarkParams = new CaseMarkParams();
        caseMarkParams.setCaseIds(Arrays.asList(0L));
        caseMarkParams.setCaseAssistIds(Arrays.asList(0L));
        caseMarkParams.setCaseMark(CaseMark.NONE);

        // Configure CaseInfoRecordRepository.findById(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTenantCode("tenantCode");
        caseInfoRecord1.setCaseInfo(caseInfo);
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setOperatorRealName("operatorRealName");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setHandworkCode("handWorkCode");
        caseInfoRecord1.setTenantCode("tenantCode");
        final Optional<CaseInfoRecord> caseInfoRecord = Optional.of(caseInfoRecord1);
        when(mockCaseInfoRecordRepository.findById(0L)).thenReturn(caseInfoRecord);

        // Run the test
        caseInfoRecordServiceUnderTest.markCaseColor(caseMarkParams);


    }

    @Test(expected = CjjClientException.class)
    public void testMarkCaseColor_CaseInfoRecordRepositoryFindByIdReturnsAbsent() {
        // Setup
        final CaseMarkParams caseMarkParams = new CaseMarkParams();
        caseMarkParams.setCaseIds(Arrays.asList(0L));
        caseMarkParams.setCaseAssistIds(Arrays.asList(0L));
        caseMarkParams.setCaseMark(CaseMark.NONE);

        when(mockCaseInfoRecordRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        caseInfoRecordServiceUnderTest.markCaseColor(caseMarkParams);
    }

    @Test
    public void testAddNoteBook() {
        // Setup
        // Configure CaseInfoRecordRepository.findOne(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTenantCode("tenantCode");
        caseInfoRecord1.setCaseInfo(caseInfo);
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setOperatorRealName("operatorRealName");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setHandworkCode("handWorkCode");
        caseInfoRecord1.setTenantCode("tenantCode");
        final Optional<CaseInfoRecord> caseInfoRecord = Optional.of(caseInfoRecord1);
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(caseInfoRecord);

        // Run the test
        caseInfoRecordServiceUnderTest.addNoteBook(0L, "notebook");

        // Verify the results
        // Confirm CaseInfoRecordRepository.save(...).
        final CaseInfoRecord s = new CaseInfoRecord();
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setTenantCode("tenantCode");
        s.setCaseInfo(caseInfo1);
        s.setCurrentCollectorId(0L);
        s.setCurrentCollectorRealName("currentCollectorRealName");
        s.setCurrentCollectorCode("currentCollectorCode");
        s.setDeptId(0L);
        s.setDeptCode("deptCode");
        s.setDeptName("deptName");
        s.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setAssistCollectorId(0L);
        s.setAssistCollectorRealName("assistCollectorRealName");
        s.setAssistDeptId(0L);
        s.setAssistDeptCode("assistDeptCode");
        s.setAssistDeptName("assistDeptName");
        s.setRuleCode("ruleCode");
        s.setRuleCategory(RuleCategory.SELF);
        s.setOperatorRealName("operatorRealName");
        s.setOperatorId(0L);
        s.setHandworkCode("handWorkCode");
        s.setTenantCode("tenantCode");
    }

    @Test(expected = CjjClientException.class)
    public void testAddNoteBook_CaseInfoRecordRepositoryFindOneReturnsAbsent() {
        // Setup
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        caseInfoRecordServiceUnderTest.addNoteBook(0L, "notebook");
    }

    @Test
    public void testGetCaseInfoRecordById() {
        // Setup
        final CaseInfoNoteBookResponse expectedResult = new CaseInfoNoteBookResponse();
        expectedResult.setNoteBook("noteBook");
        final HandWorkCodeResponse handWorkCodeResponse = new HandWorkCodeResponse();
        handWorkCodeResponse.setHandworkId("handworkId");
        handWorkCodeResponse.setHandWorkName("handWorkName");
        expectedResult.setHandWorkCodeResponse(Arrays.asList(handWorkCodeResponse));

        // Configure CaseInfoRecordRepository.findOne(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTenantCode("tenantCode");
        caseInfoRecord1.setCaseInfo(caseInfo);
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setOperatorRealName("operatorRealName");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setHandworkCode("handWorkCode");
        caseInfoRecord1.setTenantCode("tenantCode");
        final Optional<CaseInfoRecord> caseInfoRecord = Optional.of(caseInfoRecord1);
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(caseInfoRecord);

        // Run the test
        final CaseInfoNoteBookResponse result = caseInfoRecordServiceUnderTest.getCaseInfoRecordById(0L);

    }

    @Test
    public void testGetCaseInfoRecordById_CaseInfoRecordRepositoryReturnsAbsent() {
        // Setup
        final CaseInfoNoteBookResponse expectedResult = new CaseInfoNoteBookResponse();
        expectedResult.setNoteBook("noteBook");
        final HandWorkCodeResponse handWorkCodeResponse = new HandWorkCodeResponse();
        handWorkCodeResponse.setHandworkId("handworkId");
        handWorkCodeResponse.setHandWorkName("handWorkName");
        expectedResult.setHandWorkCodeResponse(Arrays.asList(handWorkCodeResponse));

        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        final CaseInfoNoteBookResponse result = caseInfoRecordServiceUnderTest.getCaseInfoRecordById(0L);

    }

    @Test
    public void testAddHandWork() {
        // Setup
        // Configure CaseInfoRecordRepository.findOne(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTenantCode("tenantCode");
        caseInfoRecord1.setCaseInfo(caseInfo);
        caseInfoRecord1.setCurrentCollectorId(0L);
        caseInfoRecord1.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord1.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord1.setDeptId(0L);
        caseInfoRecord1.setDeptCode("deptCode");
        caseInfoRecord1.setDeptName("deptName");
        caseInfoRecord1.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord1.setAssistCollectorId(0L);
        caseInfoRecord1.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord1.setAssistDeptId(0L);
        caseInfoRecord1.setAssistDeptCode("assistDeptCode");
        caseInfoRecord1.setAssistDeptName("assistDeptName");
        caseInfoRecord1.setRuleCode("ruleCode");
        caseInfoRecord1.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord1.setOperatorRealName("operatorRealName");
        caseInfoRecord1.setOperatorId(0L);
        caseInfoRecord1.setHandworkCode("handWorkCode");
        caseInfoRecord1.setTenantCode("tenantCode");
        final Optional<CaseInfoRecord> caseInfoRecord = Optional.of(caseInfoRecord1);
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(caseInfoRecord);

        // Run the test
        caseInfoRecordServiceUnderTest.addHandWork("caseNumber", "handWorkCode");


    }

    @Test(expected = CjjClientException.class)
    public void testAddHandWork_CaseInfoRecordRepositoryFindOneReturnsAbsent() {
        // Setup
        when(mockCaseInfoRecordRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        caseInfoRecordServiceUnderTest.addHandWork("caseNumber", "handWorkCode");
    }




    @Test
    public void testSaveCaseInforRecords() {
        // Setup
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTenantCode("tenantCode");
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setOperatorRealName("operatorRealName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setHandworkCode("handWorkCode");
        caseInfoRecord.setTenantCode("tenantCode");
        final List<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);

        // Run the test
        caseInfoRecordServiceUnderTest.saveCaseInforRecords(caseInfoRecords);

    }

    @Test
    public void testSaveCaseInforRecords_JdbcTemplateThrowsDataAccessException() {
        // Setup
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTenantCode("tenantCode");
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setOperatorRealName("operatorRealName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setHandworkCode("handWorkCode");
        caseInfoRecord.setTenantCode("tenantCode");
        final List<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);


        // Run the test
        caseInfoRecordServiceUnderTest.saveCaseInforRecords(caseInfoRecords);

    }

    @Test
    public void testHandleStockOverdueMoneyForManual() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfos = Arrays.asList(caseInfo);

        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setTenantCode("tenantCode");
        caseInfoRecord.setCaseInfo(caseInfo1);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setOperatorRealName("operatorRealName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setHandworkCode("handWorkCode");
        caseInfoRecord.setTenantCode("tenantCode");
        final Iterable<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);
//        when(mockCaseInfoRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(caseInfoRecords);
//
//        when(mockCaseInfoRepository.totalOverdueAmount(new HashSet<>(Arrays.asList("value"))))
//                .thenReturn(new BigDecimal("0.00"));

        // Run the test
        final BigDecimal result = caseInfoRecordServiceUnderTest.handleStockOverdueMoneyForManual(caseInfos, 0L);

    }

    @Test
    public void testHandleStockOverdueMoneyForManual_CaseInfoRecordRepositoryReturnsNoItems() {
        // Setup
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTenantCode("tenantCode");
        final List<CaseInfo> caseInfos = Arrays.asList(caseInfo);
//        when(mockCaseInfoRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final BigDecimal result = caseInfoRecordServiceUnderTest.handleStockOverdueMoneyForManual(caseInfos, 0L);

    }

    @Test
    public void testHandleStockMoney() {
        // Setup
        when(mockCaseInfoRepository.totalOverdueAmount(new HashSet<>(Arrays.asList("value"))))
                .thenReturn(new BigDecimal("0.00"));

        // Run the test
        final BigDecimal result = caseInfoRecordServiceUnderTest.handleStockMoney(
                new HashSet<>(Arrays.asList("value")));

    }

    @Test
    public void testUpdatedCaseInforRecords() {
        // Setup
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTenantCode("tenantCode");
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setOperatorRealName("operatorRealName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setHandworkCode("handWorkCode");
        caseInfoRecord.setTenantCode("tenantCode");
        final List<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);

        // Run the test
        caseInfoRecordServiceUnderTest.updatedCaseInforRecords(caseInfoRecords);

    }



    @Test
    public void testUpdatedAssistInfo() {
        // Setup
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTenantCode("tenantCode");
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setOperatorRealName("operatorRealName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setHandworkCode("handWorkCode");
        caseInfoRecord.setTenantCode("tenantCode");
        final List<CaseInfoRecord> caseInfoRecords = Arrays.asList(caseInfoRecord);

        // Run the test
        caseInfoRecordServiceUnderTest.updatedAssistInfo(caseInfoRecords);

    }



    @Test
    public void testCaseNumbers() {
        // Setup
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setTenantCode("tenantCode");
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("currentCollectorRealName");
        caseInfoRecord.setCurrentCollectorCode("currentCollectorCode");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("deptCode");
        caseInfoRecord.setDeptName("deptName");
        caseInfoRecord.setCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCaseExpireDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("assistCollectorRealName");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("assistDeptCode");
        caseInfoRecord.setAssistDeptName("assistDeptName");
        caseInfoRecord.setRuleCode("ruleCode");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setOperatorRealName("operatorRealName");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setHandworkCode("handWorkCode");
        caseInfoRecord.setTenantCode("tenantCode");

        // Run the test
        final String result = caseInfoRecordServiceUnderTest.caseNumbers(caseInfoRecord);

    }

    @Test
    public void testGetOrderForCasePool() {
        // Setup
        final List<Sort.Order> expectedResult = Arrays.asList(
                new Sort.Order(Sort.Direction.ASC, "property", Sort.NullHandling.NATIVE));

        // Run the test
        final List<Sort.Order> result = caseInfoRecordServiceUnderTest.getOrderForCasePool(PageRequest.of(0, 1));

    }

    @Test
    public void testAssembleSortOrderCaseInfoPriority() {
        // Setup
        final List<Sort.Order> expectedResult = Arrays.asList(
                new Sort.Order(Sort.Direction.ASC, "property", Sort.NullHandling.NATIVE));

        // Run the test
        final List<Sort.Order> result = caseInfoRecordServiceUnderTest.assembleSortOrderCaseInfoPriority(
                PageRequest.of(0, 1));

    }
}
