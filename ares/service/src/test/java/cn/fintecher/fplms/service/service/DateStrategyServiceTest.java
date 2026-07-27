package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.OperateType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.DateStrategy;
import cn.fintecher.fplms.entity.domain.DateStrategyLog;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.request.DateStrategyRequest;
import cn.fintecher.fplms.service.repository.CaseApplyRecordHistoryRepository;
import cn.fintecher.fplms.service.repository.DateStrategyLogRepository;
import cn.fintecher.fplms.service.repository.DateStrategyRepository;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.*;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DateStrategyServiceTest {

    @Mock
    private DateStrategyRepository mockDateStrategyRepository;
    @Mock
    private CaseApplyRecordService mockCaseApplyRecordService;
    @Mock
    private DateStrategyLogRepository mockDateStrategyLogRepository;
    @Mock
    private CaseApplyRecordHistoryRepository mockCaseApplyRecordHistoryRepository;

    private DateStrategyService dateStrategyServiceUnderTest;

    @Before
    public void setUp() throws Exception {
        dateStrategyServiceUnderTest = new DateStrategyService();
        dateStrategyServiceUnderTest.dateStrategyRepository = mockDateStrategyRepository;
        dateStrategyServiceUnderTest.caseApplyRecordService = mockCaseApplyRecordService;
        dateStrategyServiceUnderTest.dateStrategyLogRepository = mockDateStrategyLogRepository;
        dateStrategyServiceUnderTest.caseApplyRecordHistoryRepository = mockCaseApplyRecordHistoryRepository;
    }

    @Test
    public void testQueryDateStrategyPage() {
        // Setup
        final DateStrategyRequest request = new DateStrategyRequest();
        request.setStrategyNo("strategyNo");
        request.setStrategyName("strategyName");
        request.setState(CommonState.ENABLED);
        request.setUpdateName("updateName");
        request.setApplyName("applyName");

        // Configure DateStrategyRepository.findAll(...).
        final DateStrategy dateStrategy = new DateStrategy();
        dateStrategy.setId(0L);
        dateStrategy.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy.setOperatorId(0L);
        dateStrategy.setOperatorRealName("realName");
        dateStrategy.setOperatorCode("userCode");
        dateStrategy.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy.setStrategyNo("relationId");
        dateStrategy.setStrategyName("strategyName");
        dateStrategy.setState(CommonState.ENABLED);
        dateStrategy.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategy.setUpdateId(0L);
        dateStrategy.setUpdateName("realName");
        dateStrategy.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<DateStrategy> dateStrategies = new PageImpl<>(Arrays.asList(dateStrategy));
//        when(mockDateStrategyRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
//                .thenReturn(dateStrategies);

        // Run the test
        final Page<DateStrategy> result = dateStrategyServiceUnderTest.queryDateStrategyPage(PageRequest.of(0, 1),
                request);

    }

    @Test
    public void testQueryDateStrategyPage_DateStrategyRepositoryReturnsNoItems() {
        // Setup
        final DateStrategyRequest request = new DateStrategyRequest();
        request.setStrategyNo("strategyNo");
        request.setStrategyName("strategyName");
        request.setState(CommonState.ENABLED);
        request.setUpdateName("updateName");
        request.setApplyName("applyName");

//        when(mockDateStrategyRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
//                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Run the test
        final Page<DateStrategy> result = dateStrategyServiceUnderTest.queryDateStrategyPage(PageRequest.of(0, 1),
                request);

    }

    @Test
    public void testQueryDateStrategyLogList() {
        // Setup
        final DateStrategyLog dateStrategyLog = new DateStrategyLog();
        dateStrategyLog.setId(0L);
        dateStrategyLog.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog.setOperatorId(0L);
        dateStrategyLog.setOperatorRealName("realName");
        dateStrategyLog.setOperatorCode("userCode");
        dateStrategyLog.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog.setParentId(0L);
        dateStrategyLog.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategyLog.setRemark("applyDescription");
        dateStrategyLog.setChangeType(OperateType.CREATE);
        final List<DateStrategyLog> expectedResult = Arrays.asList(dateStrategyLog);

        // Configure DateStrategyLogRepository.findAll(...).
        final DateStrategyLog dateStrategyLog1 = new DateStrategyLog();
        dateStrategyLog1.setId(0L);
        dateStrategyLog1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog1.setOperatorId(0L);
        dateStrategyLog1.setOperatorRealName("realName");
        dateStrategyLog1.setOperatorCode("userCode");
        dateStrategyLog1.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog1.setParentId(0L);
        dateStrategyLog1.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategyLog1.setRemark("applyDescription");
        dateStrategyLog1.setChangeType(OperateType.CREATE);
        final Iterable<DateStrategyLog> dateStrategyLogs = Arrays.asList(dateStrategyLog1);
        when(mockDateStrategyLogRepository.findAll(any(Predicate.class), any(Sort.class))).thenReturn(
                dateStrategyLogs);

        // Run the test
        final List<DateStrategyLog> result = dateStrategyServiceUnderTest.queryDateStrategyLogList(0L);

    }

    @Test
    public void testQueryDateStrategyLogList_DateStrategyLogRepositoryReturnsNoItems() {
        // Setup
        when(mockDateStrategyLogRepository.findAll(any(Predicate.class), any(Sort.class))).thenReturn(
                Collections.emptyList());

        // Run the test
        final List<DateStrategyLog> result = dateStrategyServiceUnderTest.queryDateStrategyLogList(0L);

    }

    @Test
    public void testQueryResponseEntityPassLogList() {
        // Setup
        final DateStrategyLog dateStrategyLog = new DateStrategyLog();
        dateStrategyLog.setId(0L);
        dateStrategyLog.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog.setOperatorId(0L);
        dateStrategyLog.setOperatorRealName("realName");
        dateStrategyLog.setOperatorCode("userCode");
        dateStrategyLog.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog.setParentId(0L);
        dateStrategyLog.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategyLog.setRemark("applyDescription");
        dateStrategyLog.setChangeType(OperateType.CREATE);
        final List<DateStrategyLog> expectedResult = Arrays.asList(dateStrategyLog);

        // Configure DateStrategyLogRepository.findAll(...).
        final DateStrategyLog dateStrategyLog1 = new DateStrategyLog();
        dateStrategyLog1.setId(0L);
        dateStrategyLog1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog1.setOperatorId(0L);
        dateStrategyLog1.setOperatorRealName("realName");
        dateStrategyLog1.setOperatorCode("userCode");
        dateStrategyLog1.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog1.setParentId(0L);
        dateStrategyLog1.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategyLog1.setRemark("applyDescription");
        dateStrategyLog1.setChangeType(OperateType.CREATE);
        final Iterable<DateStrategyLog> dateStrategyLogs = Arrays.asList(dateStrategyLog1);
        when(mockDateStrategyLogRepository.findAll(any(Predicate.class), any(Sort.class))).thenReturn(
                dateStrategyLogs);

        // Run the test
        final List<DateStrategyLog> result = dateStrategyServiceUnderTest.queryResponseEntityPassLogList(0L);

    }

    @Test
    public void testQueryResponseEntityPassLogList_DateStrategyLogRepositoryReturnsNoItems() {
        // Setup
        when(mockDateStrategyLogRepository.findAll(any(Predicate.class), any(Sort.class))).thenReturn(
                Collections.emptyList());

        // Run the test
        final List<DateStrategyLog> result = dateStrategyServiceUnderTest.queryResponseEntityPassLogList(0L);

    }

    @Test
    public void testQueryDateStrategyLogInfo() {
        // Setup
        final DateStrategyLog expectedResult = new DateStrategyLog();
        expectedResult.setId(0L);
        expectedResult.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setOperatorId(0L);
        expectedResult.setOperatorRealName("realName");
        expectedResult.setOperatorCode("userCode");
        expectedResult.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setParentId(0L);
        expectedResult.setApplyStatus(ApplyStatus.NOTAPPLY);
        expectedResult.setRemark("applyDescription");
        expectedResult.setChangeType(OperateType.CREATE);

        // Configure DateStrategyLogRepository.findById(...).
        final DateStrategyLog dateStrategyLog1 = new DateStrategyLog();
        dateStrategyLog1.setId(0L);
        dateStrategyLog1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog1.setOperatorId(0L);
        dateStrategyLog1.setOperatorRealName("realName");
        dateStrategyLog1.setOperatorCode("userCode");
        dateStrategyLog1.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog1.setParentId(0L);
        dateStrategyLog1.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategyLog1.setRemark("applyDescription");
        dateStrategyLog1.setChangeType(OperateType.CREATE);
        final Optional<DateStrategyLog> dateStrategyLog = Optional.of(dateStrategyLog1);
        when(mockDateStrategyLogRepository.findById(0L)).thenReturn(dateStrategyLog);

        // Run the test
        final DateStrategyLog result = dateStrategyServiceUnderTest.queryDateStrategyLogInfo(0L);

    }

    @Test(expected = NoSuchElementException.class)
    public void testQueryDateStrategyLogInfo_DateStrategyLogRepositoryReturnsAbsent() {
        // Setup
        when(mockDateStrategyLogRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        dateStrategyServiceUnderTest.queryDateStrategyLogInfo(0L);
    }

    @Test
    public void testSaveDateStrategy() {
        // Setup
        final DateStrategy dateStrategy = new DateStrategy();
        dateStrategy.setId(0L);
        dateStrategy.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy.setOperatorId(0L);
        dateStrategy.setOperatorRealName("realName");
        dateStrategy.setOperatorCode("userCode");
        dateStrategy.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy.setStrategyNo("relationId");
        dateStrategy.setStrategyName("strategyName");
        dateStrategy.setState(CommonState.ENABLED);
        dateStrategy.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategy.setUpdateId(0L);
        dateStrategy.setUpdateName("realName");
        dateStrategy.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .build();
        final DateStrategy expectedResult = new DateStrategy();
        expectedResult.setId(0L);
        expectedResult.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setOperatorId(0L);
        expectedResult.setOperatorRealName("realName");
        expectedResult.setOperatorCode("userCode");
        expectedResult.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setStrategyNo("relationId");
        expectedResult.setStrategyName("strategyName");
        expectedResult.setState(CommonState.ENABLED);
        expectedResult.setApplyStatus(ApplyStatus.NOTAPPLY);
        expectedResult.setUpdateId(0L);
        expectedResult.setUpdateName("realName");
        expectedResult.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Configure DateStrategyRepository.findOne(...).
        final DateStrategy dateStrategy2 = new DateStrategy();
        dateStrategy2.setId(0L);
        dateStrategy2.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy2.setOperatorId(0L);
        dateStrategy2.setOperatorRealName("realName");
        dateStrategy2.setOperatorCode("userCode");
        dateStrategy2.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy2.setStrategyNo("relationId");
        dateStrategy2.setStrategyName("strategyName");
        dateStrategy2.setState(CommonState.ENABLED);
        dateStrategy2.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategy2.setUpdateId(0L);
        dateStrategy2.setUpdateName("realName");
        dateStrategy2.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<DateStrategy> dateStrategy1 = Optional.of(dateStrategy2);
        when(mockDateStrategyRepository.findOne(any(Predicate.class))).thenReturn(dateStrategy1);

        // Configure DateStrategyRepository.findById(...).
        final DateStrategy dateStrategy4 = new DateStrategy();
        dateStrategy4.setId(0L);
        dateStrategy4.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy4.setOperatorId(0L);
        dateStrategy4.setOperatorRealName("realName");
        dateStrategy4.setOperatorCode("userCode");
        dateStrategy4.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy4.setStrategyNo("relationId");
        dateStrategy4.setStrategyName("strategyName");
        dateStrategy4.setState(CommonState.ENABLED);
        dateStrategy4.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategy4.setUpdateId(0L);
        dateStrategy4.setUpdateName("realName");
        dateStrategy4.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<DateStrategy> dateStrategy3 = Optional.of(dateStrategy4);
        when(mockDateStrategyRepository.findById(0L)).thenReturn(dateStrategy3);

        // Configure DateStrategyLogRepository.save(...).
        final DateStrategyLog dateStrategyLog = new DateStrategyLog();
        dateStrategyLog.setId(0L);
        dateStrategyLog.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog.setOperatorId(0L);
        dateStrategyLog.setOperatorRealName("realName");
        dateStrategyLog.setOperatorCode("userCode");
        dateStrategyLog.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog.setParentId(0L);
        dateStrategyLog.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategyLog.setRemark("applyDescription");
        dateStrategyLog.setChangeType(OperateType.CREATE);
        final DateStrategyLog s = new DateStrategyLog();
        s.setId(0L);
        s.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setOperatorId(0L);
        s.setOperatorRealName("realName");
        s.setOperatorCode("userCode");
        s.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setParentId(0L);
        s.setApplyStatus(ApplyStatus.NOTAPPLY);
        s.setRemark("applyDescription");
        s.setChangeType(OperateType.CREATE);
        when(mockDateStrategyLogRepository.save(any(DateStrategyLog.class))).thenReturn(dateStrategyLog);

        // Run the test
        final DateStrategy result = dateStrategyServiceUnderTest.saveDateStrategy(dateStrategy, userModel);


    }

    @Test
    public void testSaveDateStrategy_DateStrategyRepositoryFindOneReturnsAbsent() {
        // Setup
        final DateStrategy dateStrategy = new DateStrategy();
        dateStrategy.setId(0L);
        dateStrategy.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy.setOperatorId(0L);
        dateStrategy.setOperatorRealName("realName");
        dateStrategy.setOperatorCode("userCode");
        dateStrategy.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy.setStrategyNo("relationId");
        dateStrategy.setStrategyName("strategyName");
        dateStrategy.setState(CommonState.ENABLED);
        dateStrategy.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategy.setUpdateId(0L);
        dateStrategy.setUpdateName("realName");
        dateStrategy.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .build();
        final DateStrategy expectedResult = new DateStrategy();
        expectedResult.setId(0L);
        expectedResult.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setOperatorId(0L);
        expectedResult.setOperatorRealName("realName");
        expectedResult.setOperatorCode("userCode");
        expectedResult.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setStrategyNo("relationId");
        expectedResult.setStrategyName("strategyName");
        expectedResult.setState(CommonState.ENABLED);
        expectedResult.setApplyStatus(ApplyStatus.NOTAPPLY);
        expectedResult.setUpdateId(0L);
        expectedResult.setUpdateName("realName");
        expectedResult.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        when(mockDateStrategyRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Configure DateStrategyRepository.findById(...).
        final DateStrategy dateStrategy2 = new DateStrategy();
        dateStrategy2.setId(0L);
        dateStrategy2.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy2.setOperatorId(0L);
        dateStrategy2.setOperatorRealName("realName");
        dateStrategy2.setOperatorCode("userCode");
        dateStrategy2.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy2.setStrategyNo("relationId");
        dateStrategy2.setStrategyName("strategyName");
        dateStrategy2.setState(CommonState.ENABLED);
        dateStrategy2.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategy2.setUpdateId(0L);
        dateStrategy2.setUpdateName("realName");
        dateStrategy2.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<DateStrategy> dateStrategy1 = Optional.of(dateStrategy2);
        when(mockDateStrategyRepository.findById(0L)).thenReturn(dateStrategy1);

        // Configure DateStrategyLogRepository.save(...).
        final DateStrategyLog dateStrategyLog = new DateStrategyLog();
        dateStrategyLog.setId(0L);
        dateStrategyLog.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog.setOperatorId(0L);
        dateStrategyLog.setOperatorRealName("realName");
        dateStrategyLog.setOperatorCode("userCode");
        dateStrategyLog.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategyLog.setParentId(0L);
        dateStrategyLog.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategyLog.setRemark("applyDescription");
        dateStrategyLog.setChangeType(OperateType.CREATE);
        final DateStrategyLog s = new DateStrategyLog();
        s.setId(0L);
        s.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setOperatorId(0L);
        s.setOperatorRealName("realName");
        s.setOperatorCode("userCode");
        s.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setParentId(0L);
        s.setApplyStatus(ApplyStatus.NOTAPPLY);
        s.setRemark("applyDescription");
        s.setChangeType(OperateType.CREATE);
        when(mockDateStrategyLogRepository.save(any(DateStrategyLog.class))).thenReturn(dateStrategyLog);

        // Run the test
        final DateStrategy result = dateStrategyServiceUnderTest.saveDateStrategy(dateStrategy, userModel);


    }

    @Test(expected = NoSuchElementException.class)
    public void testSaveDateStrategy_DateStrategyRepositoryFindByIdReturnsAbsent() {
        // Setup
        final DateStrategy dateStrategy = new DateStrategy();
        dateStrategy.setId(0L);
        dateStrategy.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy.setOperatorId(0L);
        dateStrategy.setOperatorRealName("realName");
        dateStrategy.setOperatorCode("userCode");
        dateStrategy.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy.setStrategyNo("relationId");
        dateStrategy.setStrategyName("strategyName");
        dateStrategy.setState(CommonState.ENABLED);
        dateStrategy.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategy.setUpdateId(0L);
        dateStrategy.setUpdateName("realName");
        dateStrategy.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .build();

        // Configure DateStrategyRepository.findOne(...).
        final DateStrategy dateStrategy2 = new DateStrategy();
        dateStrategy2.setId(0L);
        dateStrategy2.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy2.setOperatorId(0L);
        dateStrategy2.setOperatorRealName("realName");
        dateStrategy2.setOperatorCode("userCode");
        dateStrategy2.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy2.setStrategyNo("relationId");
        dateStrategy2.setStrategyName("strategyName");
        dateStrategy2.setState(CommonState.ENABLED);
        dateStrategy2.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategy2.setUpdateId(0L);
        dateStrategy2.setUpdateName("realName");
        dateStrategy2.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<DateStrategy> dateStrategy1 = Optional.of(dateStrategy2);
        when(mockDateStrategyRepository.findOne(any(Predicate.class))).thenReturn(dateStrategy1);

        when(mockDateStrategyRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        dateStrategyServiceUnderTest.saveDateStrategy(dateStrategy, userModel);
    }

    @Test
    public void testStopOrStartDateStrategy() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .build();

        // Configure DateStrategyRepository.findById(...).
        final DateStrategy dateStrategy1 = new DateStrategy();
        dateStrategy1.setId(0L);
        dateStrategy1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy1.setOperatorId(0L);
        dateStrategy1.setOperatorRealName("realName");
        dateStrategy1.setOperatorCode("userCode");
        dateStrategy1.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        dateStrategy1.setStrategyNo("relationId");
        dateStrategy1.setStrategyName("strategyName");
        dateStrategy1.setState(CommonState.ENABLED);
        dateStrategy1.setApplyStatus(ApplyStatus.NOTAPPLY);
        dateStrategy1.setUpdateId(0L);
        dateStrategy1.setUpdateName("realName");
        dateStrategy1.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<DateStrategy> dateStrategy = Optional.of(dateStrategy1);
        when(mockDateStrategyRepository.findById(0L)).thenReturn(dateStrategy);

        // Run the test
        dateStrategyServiceUnderTest.stopOrStartDateStrategy(0L, userModel);


    }

    @Test(expected = CjjClientException.class)
    public void testStopOrStartDateStrategy_DateStrategyRepositoryFindByIdReturnsAbsent() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .userCode("userCode")
                .build();
        when(mockDateStrategyRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        dateStrategyServiceUnderTest.stopOrStartDateStrategy(0L, userModel);
    }
}
