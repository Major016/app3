package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.FollowupBack;
import cn.fintecher.fplms.common.enums.TurnSource;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.lang.reflect.Type;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class VisitCaseManageServiceTest {

    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private ModelMapper mockModelMapper;

    @InjectMocks
    private VisitCaseManageService visitCaseManageServiceUnderTest;

    @Test
    public void testVisitWaitDistribution() {
        // Setup
        final VisitWaitDistributionRequestBaseBase visitWaitDistributionRequest = new VisitWaitDistributionRequestBaseBase();

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();

        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final Page<CaseInfoRecord> caseInfoRecords = new PageImpl<>(Arrays.asList(caseInfoRecord));
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseInfoRecords);

        // Configure ModelMapper.map(...).
        final VisitWaitDistributionResponse visitWaitDistributionResponse = new VisitWaitDistributionResponse();
        visitWaitDistributionResponse.setFollowInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        visitWaitDistributionResponse.setTurnSource(TurnSource.TEL);
        final List<VisitWaitDistributionResponse> visitWaitDistributionResponses = Arrays.asList(
                visitWaitDistributionResponse);
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfoRecord1.setCaseInfo(caseInfo1);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(visitWaitDistributionResponses);

        // Run the test
        final Page<VisitWaitDistributionResponse> result = visitCaseManageServiceUnderTest.visitWaitDistribution(
                PageRequest.of(0, 1), visitWaitDistributionRequest, userModel);

    }

    @Test
    public void testVisitWaitDistribution_CaseInfoRecordRepositoryReturnsNoItems() {
        // Setup
        final VisitWaitDistributionRequestBaseBase visitWaitDistributionRequest = new VisitWaitDistributionRequestBaseBase();

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final VisitWaitDistributionResponse visitWaitDistributionResponse = new VisitWaitDistributionResponse();
        visitWaitDistributionResponse.setFollowInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        visitWaitDistributionResponse.setTurnSource(TurnSource.TEL);
        final List<VisitWaitDistributionResponse> visitWaitDistributionResponses = Arrays.asList(
                visitWaitDistributionResponse);
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(visitWaitDistributionResponses);

        // Run the test
        final Page<VisitWaitDistributionResponse> result = visitCaseManageServiceUnderTest.visitWaitDistribution(
                PageRequest.of(0, 1), visitWaitDistributionRequest, userModel);

    }

    @Test
    public void testVisitWaitDistribution_ModelMapperReturnsNoItems() {
        // Setup
        final VisitWaitDistributionRequestBaseBase visitWaitDistributionRequest = new VisitWaitDistributionRequestBaseBase();

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();

        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final Page<CaseInfoRecord> caseInfoRecords = new PageImpl<>(Arrays.asList(caseInfoRecord));
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseInfoRecords);

        // Configure ModelMapper.map(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfoRecord1.setCaseInfo(caseInfo1);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<VisitWaitDistributionResponse> result = visitCaseManageServiceUnderTest.visitWaitDistribution(
                PageRequest.of(0, 1), visitWaitDistributionRequest, userModel);

    }

    @Test
    public void testVisitPersonalCasePool() {
        // Setup
        final VisitPersonalCasePoolRequestBaseBase visitPersonalCasePoolRequest = new VisitPersonalCasePoolRequestBaseBase();
        visitPersonalCasePoolRequest.setFollowupBack(FollowupBack.PTP);

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();

        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final Page<CaseInfoRecord> caseInfoRecords = new PageImpl<>(Arrays.asList(caseInfoRecord));
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseInfoRecords);

        // Configure ModelMapper.map(...).
        final VisitPersonalCasePoolResponse visitPersonalCasePoolResponse = new VisitPersonalCasePoolResponse();
        visitPersonalCasePoolResponse.setAddressDetail("addressDetail");
        visitPersonalCasePoolResponse.setCurrentCollectorRealName("currentCollectorRealName");
        visitPersonalCasePoolResponse.setTempCollectorRealName("tempCollectorRealName");
        visitPersonalCasePoolResponse.setLockCollectorRealName("lockCollectorRealName");
        visitPersonalCasePoolResponse.setTurnSource(TurnSource.TEL);
        final List<VisitPersonalCasePoolResponse> visitPersonalCasePoolResponses = Arrays.asList(
                visitPersonalCasePoolResponse);
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfoRecord1.setCaseInfo(caseInfo1);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(visitPersonalCasePoolResponses);

        // Run the test
        final Page<VisitPersonalCasePoolResponse> result = visitCaseManageServiceUnderTest.visitPersonalCasePool(
                PageRequest.of(0, 1), visitPersonalCasePoolRequest, userModel);

    }

    @Test
    public void testVisitPersonalCasePool_CaseInfoRecordRepositoryReturnsNoItems() {
        // Setup
        final VisitPersonalCasePoolRequestBaseBase visitPersonalCasePoolRequest = new VisitPersonalCasePoolRequestBaseBase();
        visitPersonalCasePoolRequest.setFollowupBack(FollowupBack.PTP);

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final VisitPersonalCasePoolResponse visitPersonalCasePoolResponse = new VisitPersonalCasePoolResponse();
        visitPersonalCasePoolResponse.setAddressDetail("addressDetail");
        visitPersonalCasePoolResponse.setCurrentCollectorRealName("currentCollectorRealName");
        visitPersonalCasePoolResponse.setTempCollectorRealName("tempCollectorRealName");
        visitPersonalCasePoolResponse.setLockCollectorRealName("lockCollectorRealName");
        visitPersonalCasePoolResponse.setTurnSource(TurnSource.TEL);
        final List<VisitPersonalCasePoolResponse> visitPersonalCasePoolResponses = Arrays.asList(
                visitPersonalCasePoolResponse);
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(visitPersonalCasePoolResponses);

        // Run the test
        final Page<VisitPersonalCasePoolResponse> result = visitCaseManageServiceUnderTest.visitPersonalCasePool(
                PageRequest.of(0, 1), visitPersonalCasePoolRequest, userModel);

    }

    @Test
    public void testVisitPersonalCasePool_ModelMapperReturnsNoItems() {
        // Setup
        final VisitPersonalCasePoolRequestBaseBase visitPersonalCasePoolRequest = new VisitPersonalCasePoolRequestBaseBase();
        visitPersonalCasePoolRequest.setFollowupBack(FollowupBack.PTP);

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();

        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final Page<CaseInfoRecord> caseInfoRecords = new PageImpl<>(Arrays.asList(caseInfoRecord));
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseInfoRecords);

        // Configure ModelMapper.map(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfoRecord1.setCaseInfo(caseInfo1);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<VisitPersonalCasePoolResponse> result = visitCaseManageServiceUnderTest.visitPersonalCasePool(
                PageRequest.of(0, 1), visitPersonalCasePoolRequest, userModel);

    }

    @Test
    public void testVisitTeamCasePool() {
        // Setup
        final VisitTeamCasePoolRequestBaseBase visitTeamCasePoolRequest = new VisitTeamCasePoolRequestBaseBase();

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();

        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final Page<CaseInfoRecord> caseInfoRecords = new PageImpl<>(Arrays.asList(caseInfoRecord));
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseInfoRecords);

        // Configure ModelMapper.map(...).
        final VisitTeamCasePoolResponse visitTeamCasePoolResponse = new VisitTeamCasePoolResponse();
        visitTeamCasePoolResponse.setCurrentCollectorRealName("currentCollectorRealName");
        visitTeamCasePoolResponse.setTempCollectorRealName("tempCollectorRealName");
        visitTeamCasePoolResponse.setLockCollectorRealName("lockCollectorRealName");
        visitTeamCasePoolResponse.setTurnSource(TurnSource.TEL);
        visitTeamCasePoolResponse.setFollowInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<VisitTeamCasePoolResponse> visitTeamCasePoolResponses = Arrays.asList(visitTeamCasePoolResponse);
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfoRecord1.setCaseInfo(caseInfo1);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(visitTeamCasePoolResponses);

        // Run the test
        final Page<VisitTeamCasePoolResponse> result = visitCaseManageServiceUnderTest.visitTeamCasePool(
                PageRequest.of(0, 1), visitTeamCasePoolRequest, userModel);

    }

    @Test
    public void testVisitTeamCasePool_CaseInfoRecordRepositoryReturnsNoItems() {
        // Setup
        final VisitTeamCasePoolRequestBaseBase visitTeamCasePoolRequest = new VisitTeamCasePoolRequestBaseBase();

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final VisitTeamCasePoolResponse visitTeamCasePoolResponse = new VisitTeamCasePoolResponse();
        visitTeamCasePoolResponse.setCurrentCollectorRealName("currentCollectorRealName");
        visitTeamCasePoolResponse.setTempCollectorRealName("tempCollectorRealName");
        visitTeamCasePoolResponse.setLockCollectorRealName("lockCollectorRealName");
        visitTeamCasePoolResponse.setTurnSource(TurnSource.TEL);
        visitTeamCasePoolResponse.setFollowInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<VisitTeamCasePoolResponse> visitTeamCasePoolResponses = Arrays.asList(visitTeamCasePoolResponse);
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(visitTeamCasePoolResponses);

        // Run the test
        final Page<VisitTeamCasePoolResponse> result = visitCaseManageServiceUnderTest.visitTeamCasePool(
                PageRequest.of(0, 1), visitTeamCasePoolRequest, userModel);

    }

    @Test
    public void testVisitTeamCasePool_ModelMapperReturnsNoItems() {
        // Setup
        final VisitTeamCasePoolRequestBaseBase visitTeamCasePoolRequest = new VisitTeamCasePoolRequestBaseBase();

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();

        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final Page<CaseInfoRecord> caseInfoRecords = new PageImpl<>(Arrays.asList(caseInfoRecord));
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseInfoRecords);

        // Configure ModelMapper.map(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfoRecord1.setCaseInfo(caseInfo1);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<VisitTeamCasePoolResponse> result = visitCaseManageServiceUnderTest.visitTeamCasePool(
                PageRequest.of(0, 1), visitTeamCasePoolRequest, userModel);

    }

    @Test
    public void testVisitPauseCasePool() {
        // Setup
        final VisitPauseCasePoolRequestBaseBase visitPauseCasePoolRequest = new VisitPauseCasePoolRequestBaseBase();
        visitPauseCasePoolRequest.setCurrentCollectorRealName("currentCollectorRealName");
        visitPauseCasePoolRequest.setFollowupBack(FollowupBack.PTP);
        visitPauseCasePoolRequest.setTurnSource(TurnSource.TEL);
        visitPauseCasePoolRequest.setDistributeTimeMax(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        visitPauseCasePoolRequest.setDistributeTimeMin(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();

        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final Page<CaseInfoRecord> caseInfoRecords = new PageImpl<>(Arrays.asList(caseInfoRecord));
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseInfoRecords);

        // Configure ModelMapper.map(...).
        final VisitPauseCasePoolResponse visitPauseCasePoolResponse = new VisitPauseCasePoolResponse();
        visitPauseCasePoolResponse.setCurrentCollectorRealName("currentCollectorRealName");
        visitPauseCasePoolResponse.setTurnSource(TurnSource.TEL);
        visitPauseCasePoolResponse.setPauseDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        visitPauseCasePoolResponse.setRecordFollowInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        visitPauseCasePoolResponse.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<VisitPauseCasePoolResponse> visitPauseCasePoolResponses = Arrays.asList(visitPauseCasePoolResponse);
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfoRecord1.setCaseInfo(caseInfo1);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(visitPauseCasePoolResponses);

        // Run the test
        final Page<VisitPauseCasePoolResponse> result = visitCaseManageServiceUnderTest.visitPauseCasePool(
                PageRequest.of(0, 1), visitPauseCasePoolRequest, userModel);

    }

    @Test
    public void testVisitPauseCasePool_CaseInfoRecordRepositoryReturnsNoItems() {
        // Setup
        final VisitPauseCasePoolRequestBaseBase visitPauseCasePoolRequest = new VisitPauseCasePoolRequestBaseBase();
        visitPauseCasePoolRequest.setCurrentCollectorRealName("currentCollectorRealName");
        visitPauseCasePoolRequest.setFollowupBack(FollowupBack.PTP);
        visitPauseCasePoolRequest.setTurnSource(TurnSource.TEL);
        visitPauseCasePoolRequest.setDistributeTimeMax(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        visitPauseCasePoolRequest.setDistributeTimeMin(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final VisitPauseCasePoolResponse visitPauseCasePoolResponse = new VisitPauseCasePoolResponse();
        visitPauseCasePoolResponse.setCurrentCollectorRealName("currentCollectorRealName");
        visitPauseCasePoolResponse.setTurnSource(TurnSource.TEL);
        visitPauseCasePoolResponse.setPauseDueTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        visitPauseCasePoolResponse.setRecordFollowInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        visitPauseCasePoolResponse.setDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<VisitPauseCasePoolResponse> visitPauseCasePoolResponses = Arrays.asList(visitPauseCasePoolResponse);
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(visitPauseCasePoolResponses);

        // Run the test
        final Page<VisitPauseCasePoolResponse> result = visitCaseManageServiceUnderTest.visitPauseCasePool(
                PageRequest.of(0, 1), visitPauseCasePoolRequest, userModel);

    }

    @Test
    public void testVisitPauseCasePool_ModelMapperReturnsNoItems() {
        // Setup
        final VisitPauseCasePoolRequestBaseBase visitPauseCasePoolRequest = new VisitPauseCasePoolRequestBaseBase();
        visitPauseCasePoolRequest.setCurrentCollectorRealName("currentCollectorRealName");
        visitPauseCasePoolRequest.setFollowupBack(FollowupBack.PTP);
        visitPauseCasePoolRequest.setTurnSource(TurnSource.TEL);
        visitPauseCasePoolRequest.setDistributeTimeMax(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        visitPauseCasePoolRequest.setDistributeTimeMin(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();

        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final Page<CaseInfoRecord> caseInfoRecords = new PageImpl<>(Arrays.asList(caseInfoRecord));
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseInfoRecords);

        // Configure ModelMapper.map(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfoRecord1.setCaseInfo(caseInfo1);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<VisitPauseCasePoolResponse> result = visitCaseManageServiceUnderTest.visitPauseCasePool(
                PageRequest.of(0, 1), visitPauseCasePoolRequest, userModel);

    }

    @Test
    public void testVisitRecoverCasePool() {
        // Setup
        final VisitRecoverCasePoolRequestBaseBase visitRecoverCasePoolRequest = new VisitRecoverCasePoolRequestBaseBase();

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();

        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final Page<CaseInfoRecord> caseInfoRecords = new PageImpl<>(Arrays.asList(caseInfoRecord));
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseInfoRecords);

        // Configure ModelMapper.map(...).
        final VisitRecoverCasePoolResponse visitRecoverCasePoolResponse = new VisitRecoverCasePoolResponse();
        visitRecoverCasePoolResponse.setRecordFollowInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        visitRecoverCasePoolResponse.setPersonalCollectionRemainingDays(0);
        final List<VisitRecoverCasePoolResponse> visitRecoverCasePoolResponses = Arrays.asList(
                visitRecoverCasePoolResponse);
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfoRecord1.setCaseInfo(caseInfo1);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(visitRecoverCasePoolResponses);

        // Run the test
        final Page<VisitRecoverCasePoolResponse> result = visitCaseManageServiceUnderTest.visitRecoverCasePool(
                PageRequest.of(0, 1), visitRecoverCasePoolRequest, userModel);

    }

    @Test
    public void testVisitRecoverCasePool_CaseInfoRecordRepositoryReturnsNoItems() {
        // Setup
        final VisitRecoverCasePoolRequestBaseBase visitRecoverCasePoolRequest = new VisitRecoverCasePoolRequestBaseBase();

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final VisitRecoverCasePoolResponse visitRecoverCasePoolResponse = new VisitRecoverCasePoolResponse();
        visitRecoverCasePoolResponse.setRecordFollowInTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        visitRecoverCasePoolResponse.setPersonalCollectionRemainingDays(0);
        final List<VisitRecoverCasePoolResponse> visitRecoverCasePoolResponses = Arrays.asList(
                visitRecoverCasePoolResponse);
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(visitRecoverCasePoolResponses);

        // Run the test
        final Page<VisitRecoverCasePoolResponse> result = visitCaseManageServiceUnderTest.visitRecoverCasePool(
                PageRequest.of(0, 1), visitRecoverCasePoolRequest, userModel);

    }

    @Test
    public void testVisitRecoverCasePool_ModelMapperReturnsNoItems() {
        // Setup
        final VisitRecoverCasePoolRequestBaseBase visitRecoverCasePoolRequest = new VisitRecoverCasePoolRequestBaseBase();

        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .deptId(0L)
                .build();

        // Configure CaseInfoRecordRepository.findAll(...).
        final CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfoRecord.setCaseInfo(caseInfo);
        final Page<CaseInfoRecord> caseInfoRecords = new PageImpl<>(Arrays.asList(caseInfoRecord));
        when(mockCaseInfoRecordRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseInfoRecords);

        // Configure ModelMapper.map(...).
        final CaseInfoRecord caseInfoRecord1 = new CaseInfoRecord();
        caseInfoRecord1.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        caseInfoRecord1.setCaseInfo(caseInfo1);
        final List<CaseInfoRecord> source = Arrays.asList(caseInfoRecord1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<VisitRecoverCasePoolResponse> result = visitCaseManageServiceUnderTest.visitRecoverCasePool(
                PageRequest.of(0, 1), visitRecoverCasePoolRequest, userModel);

    }
}
