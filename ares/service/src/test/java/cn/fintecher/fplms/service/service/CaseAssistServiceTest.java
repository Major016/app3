package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.AssistStatus;
import cn.fintecher.fplms.common.enums.AssistType;
import cn.fintecher.fplms.common.enums.CaseMark;
import cn.fintecher.fplms.common.enums.DistributeCategory;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseAssist;
import cn.fintecher.fplms.service.model.request.CaseAssistRequestBase;
import cn.fintecher.fplms.service.model.request.CaseManualDistributionRequest;
import cn.fintecher.fplms.service.model.request.CaseMarkParams;
import cn.fintecher.fplms.service.model.request.SynergisticDistributionRequestBase;
import cn.fintecher.fplms.service.model.response.CaseAssistResponse;
import cn.fintecher.fplms.service.model.response.SynergisticDistributionResponse;
import cn.fintecher.fplms.service.repository.CaseAssistRepository;
import cn.fintecher.fplms.service.resource.UserResource;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CaseAssistServiceTest {

    @Mock
    private CaseAssistRepository mockCaseAssistRepository;
    @Mock
    private ModelMapper mockModelMapper;
    @Mock
    private UserResource mockUserResource;

    @InjectMocks
    private CaseAssistService caseAssistServiceUnderTest;

    @Before
    public void setUp() throws Exception {
        caseAssistServiceUnderTest.modelMapper = mockModelMapper;
    }

    @Test
    public void testDistributeCaseAssistInfos() {
        // Setup
        final CaseManualDistributionRequest caseManualDistributionRequest = new CaseManualDistributionRequest();
        caseManualDistributionRequest.setCaseAssistIds(Arrays.asList(0L));
        caseManualDistributionRequest.setUserIds(Arrays.asList(0L));
        caseManualDistributionRequest.setDistributeNumber(Arrays.asList(0));
        caseManualDistributionRequest.setDeptIds(Arrays.asList(0L));
        caseManualDistributionRequest.setDistributeCategory(DistributeCategory.TO_DEPARTMENT);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseAssist> caseAssists = Arrays.asList(caseAssist);
        when(mockCaseAssistRepository.findAll(any(Predicate.class))).thenReturn(caseAssists);

        // Configure UserResource.getUserById(...).
        final UserModel userModel1 = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
//        when(mockUserResource.getUserById(0L)).thenReturn(userModel1);

        // Run the test
        caseAssistServiceUnderTest.distributeCaseAssistInfos(caseManualDistributionRequest, userModel);


    }


    @Test
    public void testNewdistributeCaseAssistInfos() {
        // Setup
        final CaseManualDistributionRequest caseManualDistributionRequest = new CaseManualDistributionRequest();
        caseManualDistributionRequest.setCaseAssistIds(Arrays.asList(0L));
        caseManualDistributionRequest.setUserIds(Arrays.asList(0L));
        caseManualDistributionRequest.setDistributeNumber(Arrays.asList(0));
        caseManualDistributionRequest.setDeptIds(Arrays.asList(0L));
        caseManualDistributionRequest.setDistributeCategory(DistributeCategory.TO_DEPARTMENT);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseAssist> caseAssists = Arrays.asList(caseAssist);
        when(mockCaseAssistRepository.findAll(any(Predicate.class))).thenReturn(caseAssists);

        // Configure UserResource.getUserById(...).
        final UserModel userModel1 = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
//        when(mockUserResource.getUserById(0L)).thenReturn(userModel1);

        // Run the test
        caseAssistServiceUnderTest.newdistributeCaseAssistInfos(caseManualDistributionRequest, userModel);

    }

    @Test
    public void testNewdistributeCaseAssistInfos_CaseAssistRepositoryFindAllReturnsNoItems() {
        // Setup
        final CaseManualDistributionRequest caseManualDistributionRequest = new CaseManualDistributionRequest();
        caseManualDistributionRequest.setCaseAssistIds(Arrays.asList(0L));
        caseManualDistributionRequest.setUserIds(Arrays.asList(0L));
        caseManualDistributionRequest.setDistributeNumber(Arrays.asList(0));
        caseManualDistributionRequest.setDeptIds(Arrays.asList(0L));
        caseManualDistributionRequest.setDistributeCategory(DistributeCategory.TO_DEPARTMENT);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        when(mockCaseAssistRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Configure UserResource.getUserById(...).
        final UserModel userModel1 = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
//        when(mockUserResource.getUserById(0L)).thenReturn(userModel1);

        // Run the test
        caseAssistServiceUnderTest.newdistributeCaseAssistInfos(caseManualDistributionRequest, userModel);

    }

    @Test
    public void testConfirmDistributeCase() {
        // Setup
        final CaseManualDistributionRequest request = new CaseManualDistributionRequest();
        request.setCaseAssistIds(Arrays.asList(0L));
        request.setUserIds(Arrays.asList(0L));
        request.setDistributeNumber(Arrays.asList(0));
        request.setDeptIds(Arrays.asList(0L));
        request.setDistributeCategory(DistributeCategory.TO_DEPARTMENT);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseAssist> caseAssists = Arrays.asList(caseAssist);
        when(mockCaseAssistRepository.findAll(any(Predicate.class))).thenReturn(caseAssists);

        // Configure UserResource.getUserById(...).
        final UserModel userModel1 = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
//        when(mockUserResource.getUserById(0L)).thenReturn(userModel1);

        // Run the test
        caseAssistServiceUnderTest.confirmDistributeCase(request, userModel);

    }

    @Test
    public void testConfirmDistributeCase_CaseAssistRepositoryFindAllReturnsNoItems() {
        // Setup
        final CaseManualDistributionRequest request = new CaseManualDistributionRequest();
        request.setCaseAssistIds(Arrays.asList(0L));
        request.setUserIds(Arrays.asList(0L));
        request.setDistributeNumber(Arrays.asList(0));
        request.setDeptIds(Arrays.asList(0L));
        request.setDistributeCategory(DistributeCategory.TO_DEPARTMENT);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        when(mockCaseAssistRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Configure UserResource.getUserById(...).
        final UserModel userModel1 = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
//        when(mockUserResource.getUserById(0L)).thenReturn(userModel1);

        // Run the test
        caseAssistServiceUnderTest.confirmDistributeCase(request, userModel);

    }

    @Test
    public void testConfirmDistributeCaseOut() {
        // Setup
        final CaseManualDistributionRequest request = new CaseManualDistributionRequest();
        request.setCaseAssistIds(Arrays.asList(0L));
        request.setUserIds(Arrays.asList(0L));
        request.setDistributeNumber(Arrays.asList(0));
        request.setDeptIds(Arrays.asList(0L));
        request.setDistributeCategory(DistributeCategory.TO_DEPARTMENT);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Iterable<CaseAssist> caseAssists = Arrays.asList(caseAssist);
        when(mockCaseAssistRepository.findAll(any(Predicate.class))).thenReturn(caseAssists);

        // Configure UserResource.getUserById(...).
        final UserModel userModel1 = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
//        when(mockUserResource.getUserById(0L)).thenReturn(userModel1);

        // Run the test
        caseAssistServiceUnderTest.confirmDistributeCaseOut(request, userModel);

    }

    @Test
    public void testConfirmDistributeCaseOut_CaseAssistRepositoryFindAllReturnsNoItems() {
        // Setup
        final CaseManualDistributionRequest request = new CaseManualDistributionRequest();
        request.setCaseAssistIds(Arrays.asList(0L));
        request.setUserIds(Arrays.asList(0L));
        request.setDistributeNumber(Arrays.asList(0));
        request.setDeptIds(Arrays.asList(0L));
        request.setDistributeCategory(DistributeCategory.TO_DEPARTMENT);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        when(mockCaseAssistRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Configure UserResource.getUserById(...).
        final UserModel userModel1 = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
//        when(mockUserResource.getUserById(0L)).thenReturn(userModel1);

        // Run the test
        caseAssistServiceUnderTest.confirmDistributeCaseOut(request, userModel);

    }

    @Test
    public void testMarkCaseAssistColor() {
        // Setup
        final CaseMarkParams caseMarkParams = new CaseMarkParams();
        caseMarkParams.setCaseIds(Arrays.asList(0L));
        caseMarkParams.setCaseAssistIds(Arrays.asList(0L));
        caseMarkParams.setCaseMark(CaseMark.NONE);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();

        // Configure CaseAssistRepository.findById(...).
        final CaseAssist caseAssist1 = new CaseAssist();
        caseAssist1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist1.setOperatorId(0L);
        caseAssist1.setOperatorRealName("realName");
        caseAssist1.setDepartId(0L);
        caseAssist1.setCaseMark(CaseMark.NONE);
        caseAssist1.setCompanyCode("companyCode");
        caseAssist1.setAssistType(AssistType.CHEAT);
        caseAssist1.setAssistCollector(0L);
        caseAssist1.setAssistCollectorName("realName");
        caseAssist1.setDeptName("deptName");
        caseAssist1.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist1.setAssistDeptCode("deptCode");
        caseAssist1.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<CaseAssist> caseAssist = Optional.of(caseAssist1);
        when(mockCaseAssistRepository.findById(0L)).thenReturn(caseAssist);

        // Run the test
        caseAssistServiceUnderTest.markCaseAssistColor(caseMarkParams, userModel);


    }

    @Test(expected = CjjClientException.class)
    public void testMarkCaseAssistColor_CaseAssistRepositoryFindByIdReturnsAbsent() {
        // Setup
        final CaseMarkParams caseMarkParams = new CaseMarkParams();
        caseMarkParams.setCaseIds(Arrays.asList(0L));
        caseMarkParams.setCaseAssistIds(Arrays.asList(0L));
        caseMarkParams.setCaseMark(CaseMark.NONE);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        when(mockCaseAssistRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        caseAssistServiceUnderTest.markCaseAssistColor(caseMarkParams, userModel);
    }

    @Test
    public void testGetAllWaitVisitCaseAssist() {
        // Setup
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseAssist> caseAssists = new PageImpl<>(Arrays.asList(caseAssist));
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseAssists);

        // Configure ModelMapper.map(...).
        final CaseAssistResponse caseAssistResponse = new CaseAssistResponse();
        caseAssistResponse.setCaseId(0L);
        caseAssistResponse.setId(0L);
        caseAssistResponse.setCaseNumber("caseNumber");
        caseAssistResponse.setPersonalName("personalName");
        caseAssistResponse.setIdCard("idCard");
        final List<CaseAssistResponse> caseAssistResponses = Arrays.asList(caseAssistResponse);
        final CaseAssist caseAssist1 = new CaseAssist();
        caseAssist1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist1.setOperatorId(0L);
        caseAssist1.setOperatorRealName("realName");
        caseAssist1.setDepartId(0L);
        caseAssist1.setCaseMark(CaseMark.NONE);
        caseAssist1.setCompanyCode("companyCode");
        caseAssist1.setAssistType(AssistType.CHEAT);
        caseAssist1.setAssistCollector(0L);
        caseAssist1.setAssistCollectorName("realName");
        caseAssist1.setDeptName("deptName");
        caseAssist1.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist1.setAssistDeptCode("deptCode");
        caseAssist1.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist1);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(caseAssistResponses);

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllWaitVisitCaseAssist(caseAssistRequest,
                userModel, PageRequest.of(0, 1));

    }

    @Test
    public void testGetAllWaitVisitCaseAssist_CaseAssistRepositoryReturnsNoItems() {
        // Setup
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final CaseAssistResponse caseAssistResponse = new CaseAssistResponse();
        caseAssistResponse.setCaseId(0L);
        caseAssistResponse.setId(0L);
        caseAssistResponse.setCaseNumber("caseNumber");
        caseAssistResponse.setPersonalName("personalName");
        caseAssistResponse.setIdCard("idCard");
        final List<CaseAssistResponse> caseAssistResponses = Arrays.asList(caseAssistResponse);
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(caseAssistResponses);

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllWaitVisitCaseAssist(caseAssistRequest,
                userModel, PageRequest.of(0, 1));

    }

    @Test
    public void testGetAllWaitVisitCaseAssist_ModelMapperReturnsNoItems() {
        // Setup
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseAssist> caseAssists = new PageImpl<>(Arrays.asList(caseAssist));
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseAssists);

        // Configure ModelMapper.map(...).
        final CaseAssist caseAssist1 = new CaseAssist();
        caseAssist1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist1.setOperatorId(0L);
        caseAssist1.setOperatorRealName("realName");
        caseAssist1.setDepartId(0L);
        caseAssist1.setCaseMark(CaseMark.NONE);
        caseAssist1.setCompanyCode("companyCode");
        caseAssist1.setAssistType(AssistType.CHEAT);
        caseAssist1.setAssistCollector(0L);
        caseAssist1.setAssistCollectorName("realName");
        caseAssist1.setDeptName("deptName");
        caseAssist1.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist1.setAssistDeptCode("deptCode");
        caseAssist1.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist1);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllWaitVisitCaseAssist(caseAssistRequest,
                userModel, PageRequest.of(0, 1));

    }

    @Test
    public void testGetAllVisitCaseAssist() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseAssist> caseAssists = new PageImpl<>(Arrays.asList(caseAssist));
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseAssists);

        // Configure ModelMapper.map(...).
        final CaseAssistResponse caseAssistResponse = new CaseAssistResponse();
        caseAssistResponse.setCaseId(0L);
        caseAssistResponse.setId(0L);
        caseAssistResponse.setCaseNumber("caseNumber");
        caseAssistResponse.setPersonalName("personalName");
        caseAssistResponse.setIdCard("idCard");
        final List<CaseAssistResponse> caseAssistResponses = Arrays.asList(caseAssistResponse);
        final CaseAssist caseAssist1 = new CaseAssist();
        caseAssist1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist1.setOperatorId(0L);
        caseAssist1.setOperatorRealName("realName");
        caseAssist1.setDepartId(0L);
        caseAssist1.setCaseMark(CaseMark.NONE);
        caseAssist1.setCompanyCode("companyCode");
        caseAssist1.setAssistType(AssistType.CHEAT);
        caseAssist1.setAssistCollector(0L);
        caseAssist1.setAssistCollectorName("realName");
        caseAssist1.setDeptName("deptName");
        caseAssist1.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist1.setAssistDeptCode("deptCode");
        caseAssist1.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist1);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(caseAssistResponses);

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllVisitCaseAssist(PageRequest.of(0, 1),
                userModel, caseAssistRequest);

    }


    @Test
    public void testGetAllVisitCaseAssist_ModelMapperReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseAssist> caseAssists = new PageImpl<>(Arrays.asList(caseAssist));
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseAssists);

        // Configure ModelMapper.map(...).
        final CaseAssist caseAssist1 = new CaseAssist();
        caseAssist1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist1.setOperatorId(0L);
        caseAssist1.setOperatorRealName("realName");
        caseAssist1.setDepartId(0L);
        caseAssist1.setCaseMark(CaseMark.NONE);
        caseAssist1.setCompanyCode("companyCode");
        caseAssist1.setAssistType(AssistType.CHEAT);
        caseAssist1.setAssistCollector(0L);
        caseAssist1.setAssistCollectorName("realName");
        caseAssist1.setDeptName("deptName");
        caseAssist1.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist1.setAssistDeptCode("deptCode");
        caseAssist1.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist1);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllVisitCaseAssist(PageRequest.of(0, 1),
                userModel, caseAssistRequest);

    }

    @Test
    public void testSearchPendingList() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        final SynergisticDistributionRequestBase request = new SynergisticDistributionRequestBase();

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseAssist> caseAssists = new PageImpl<>(Arrays.asList(caseAssist));
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseAssists);

        // Configure ModelMapper.map(...).
        final SynergisticDistributionResponse synergisticDistributionResponse = new SynergisticDistributionResponse();
        synergisticDistributionResponse.setId(0L);
        synergisticDistributionResponse.setLawNumber("lawNumber");
        synergisticDistributionResponse.setCaseId(0L);
        synergisticDistributionResponse.setCaseNumber("caseNumber");
        synergisticDistributionResponse.setBatchNumber("batchNumber");
        final CaseAssist source = new CaseAssist();
        source.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        source.setOperatorId(0L);
        source.setOperatorRealName("realName");
        source.setDepartId(0L);
        source.setCaseMark(CaseMark.NONE);
        source.setCompanyCode("companyCode");
        source.setAssistType(AssistType.CHEAT);
        source.setAssistCollector(0L);
        source.setAssistCollectorName("realName");
        source.setDeptName("deptName");
        source.setAssistStatus(AssistStatus.ASSISTING);
        source.setAssistDeptCode("deptCode");
        source.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockModelMapper.map(source, SynergisticDistributionResponse.class))
                .thenReturn(synergisticDistributionResponse);

        // Run the test
        final Page<SynergisticDistributionResponse> result = caseAssistServiceUnderTest.searchPendingList(
                PageRequest.of(0, 1), userModel, request);

    }

    @Test
    public void testSearchPendingList_CaseAssistRepositoryReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        final SynergisticDistributionRequestBase request = new SynergisticDistributionRequestBase();

        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final SynergisticDistributionResponse synergisticDistributionResponse = new SynergisticDistributionResponse();
        synergisticDistributionResponse.setId(0L);
        synergisticDistributionResponse.setLawNumber("lawNumber");
        synergisticDistributionResponse.setCaseId(0L);
        synergisticDistributionResponse.setCaseNumber("caseNumber");
        synergisticDistributionResponse.setBatchNumber("batchNumber");
        final CaseAssist source = new CaseAssist();
        source.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        source.setOperatorId(0L);
        source.setOperatorRealName("realName");
        source.setDepartId(0L);
        source.setCaseMark(CaseMark.NONE);
        source.setCompanyCode("companyCode");
        source.setAssistType(AssistType.CHEAT);
        source.setAssistCollector(0L);
        source.setAssistCollectorName("realName");
        source.setDeptName("deptName");
        source.setAssistStatus(AssistStatus.ASSISTING);
        source.setAssistDeptCode("deptCode");
        source.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

//        doNothing().when(mockModelMapper).map(any(CaseAssist.class), any(SynergisticDistributionResponse.class));
        // Run the test
        final Page<SynergisticDistributionResponse> result = caseAssistServiceUnderTest.searchPendingList(
                PageRequest.of(0, 1), userModel, request);

    }

    @Test
    public void testGetAllWaitTelCaseAssist() {
        // Setup
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseAssist> caseAssists = new PageImpl<>(Arrays.asList(caseAssist));
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseAssists);

        // Configure ModelMapper.map(...).
        final CaseAssistResponse caseAssistResponse = new CaseAssistResponse();
        caseAssistResponse.setCaseId(0L);
        caseAssistResponse.setId(0L);
        caseAssistResponse.setCaseNumber("caseNumber");
        caseAssistResponse.setPersonalName("personalName");
        caseAssistResponse.setIdCard("idCard");
        final List<CaseAssistResponse> caseAssistResponses = Arrays.asList(caseAssistResponse);
        final CaseAssist caseAssist1 = new CaseAssist();
        caseAssist1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist1.setOperatorId(0L);
        caseAssist1.setOperatorRealName("realName");
        caseAssist1.setDepartId(0L);
        caseAssist1.setCaseMark(CaseMark.NONE);
        caseAssist1.setCompanyCode("companyCode");
        caseAssist1.setAssistType(AssistType.CHEAT);
        caseAssist1.setAssistCollector(0L);
        caseAssist1.setAssistCollectorName("realName");
        caseAssist1.setDeptName("deptName");
        caseAssist1.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist1.setAssistDeptCode("deptCode");
        caseAssist1.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist1);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(caseAssistResponses);

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllWaitTelCaseAssist(caseAssistRequest,
                userModel, PageRequest.of(0, 1));

    }

    @Test
    public void testGetAllWaitTelCaseAssist_CaseAssistRepositoryReturnsNoItems() {
        // Setup
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final CaseAssistResponse caseAssistResponse = new CaseAssistResponse();
        caseAssistResponse.setCaseId(0L);
        caseAssistResponse.setId(0L);
        caseAssistResponse.setCaseNumber("caseNumber");
        caseAssistResponse.setPersonalName("personalName");
        caseAssistResponse.setIdCard("idCard");
        final List<CaseAssistResponse> caseAssistResponses = Arrays.asList(caseAssistResponse);
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(caseAssistResponses);

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllWaitTelCaseAssist(caseAssistRequest,
                userModel, PageRequest.of(0, 1));

    }

    @Test
    public void testGetAllWaitTelCaseAssist_ModelMapperReturnsNoItems() {
        // Setup
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseAssist> caseAssists = new PageImpl<>(Arrays.asList(caseAssist));
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseAssists);

        // Configure ModelMapper.map(...).
        final CaseAssist caseAssist1 = new CaseAssist();
        caseAssist1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist1.setOperatorId(0L);
        caseAssist1.setOperatorRealName("realName");
        caseAssist1.setDepartId(0L);
        caseAssist1.setCaseMark(CaseMark.NONE);
        caseAssist1.setCompanyCode("companyCode");
        caseAssist1.setAssistType(AssistType.CHEAT);
        caseAssist1.setAssistCollector(0L);
        caseAssist1.setAssistCollectorName("realName");
        caseAssist1.setDeptName("deptName");
        caseAssist1.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist1.setAssistDeptCode("deptCode");
        caseAssist1.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist1);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllWaitTelCaseAssist(caseAssistRequest,
                userModel, PageRequest.of(0, 1));

    }

    @Test
    public void testGetAllTelCaseAssist() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseAssist> caseAssists = new PageImpl<>(Arrays.asList(caseAssist));
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseAssists);

        // Configure ModelMapper.map(...).
        final CaseAssistResponse caseAssistResponse = new CaseAssistResponse();
        caseAssistResponse.setCaseId(0L);
        caseAssistResponse.setId(0L);
        caseAssistResponse.setCaseNumber("caseNumber");
        caseAssistResponse.setPersonalName("personalName");
        caseAssistResponse.setIdCard("idCard");
        final List<CaseAssistResponse> caseAssistResponses = Arrays.asList(caseAssistResponse);
        final CaseAssist caseAssist1 = new CaseAssist();
        caseAssist1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist1.setOperatorId(0L);
        caseAssist1.setOperatorRealName("realName");
        caseAssist1.setDepartId(0L);
        caseAssist1.setCaseMark(CaseMark.NONE);
        caseAssist1.setCompanyCode("companyCode");
        caseAssist1.setAssistType(AssistType.CHEAT);
        caseAssist1.setAssistCollector(0L);
        caseAssist1.setAssistCollectorName("realName");
        caseAssist1.setDeptName("deptName");
        caseAssist1.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist1.setAssistDeptCode("deptCode");
        caseAssist1.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist1);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(caseAssistResponses);

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllTelCaseAssist(PageRequest.of(0, 1),
                userModel, caseAssistRequest);

    }

    @Test
    public void testGetAllTelCaseAssist_CaseAssistRepositoryReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final CaseAssistResponse caseAssistResponse = new CaseAssistResponse();
        caseAssistResponse.setCaseId(0L);
        caseAssistResponse.setId(0L);
        caseAssistResponse.setCaseNumber("caseNumber");
        caseAssistResponse.setPersonalName("personalName");
        caseAssistResponse.setIdCard("idCard");
        final List<CaseAssistResponse> caseAssistResponses = Arrays.asList(caseAssistResponse);
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(caseAssistResponses);

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllTelCaseAssist(PageRequest.of(0, 1),
                userModel, caseAssistRequest);

    }

    @Test
    public void testGetAllTelCaseAssist_ModelMapperReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseAssist> caseAssists = new PageImpl<>(Arrays.asList(caseAssist));
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseAssists);

        // Configure ModelMapper.map(...).
        final CaseAssist caseAssist1 = new CaseAssist();
        caseAssist1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist1.setOperatorId(0L);
        caseAssist1.setOperatorRealName("realName");
        caseAssist1.setDepartId(0L);
        caseAssist1.setCaseMark(CaseMark.NONE);
        caseAssist1.setCompanyCode("companyCode");
        caseAssist1.setAssistType(AssistType.CHEAT);
        caseAssist1.setAssistCollector(0L);
        caseAssist1.setAssistCollectorName("realName");
        caseAssist1.setDeptName("deptName");
        caseAssist1.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist1.setAssistDeptCode("deptCode");
        caseAssist1.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist1);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(Collections.emptyList());
        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllTelCaseAssist(PageRequest.of(0, 1),
                userModel, caseAssistRequest);

    }

    @Test
    public void testGetAllWaitLegalCaseAssist() {
        // Setup
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseAssist> caseAssists = new PageImpl<>(Arrays.asList(caseAssist));
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseAssists);

        // Configure ModelMapper.map(...).
        final CaseAssistResponse caseAssistResponse = new CaseAssistResponse();
        caseAssistResponse.setCaseId(0L);
        caseAssistResponse.setId(0L);
        caseAssistResponse.setCaseNumber("caseNumber");
        caseAssistResponse.setPersonalName("personalName");
        caseAssistResponse.setIdCard("idCard");
        final List<CaseAssistResponse> caseAssistResponses = Arrays.asList(caseAssistResponse);
        final CaseAssist caseAssist1 = new CaseAssist();
        caseAssist1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist1.setOperatorId(0L);
        caseAssist1.setOperatorRealName("realName");
        caseAssist1.setDepartId(0L);
        caseAssist1.setCaseMark(CaseMark.NONE);
        caseAssist1.setCompanyCode("companyCode");
        caseAssist1.setAssistType(AssistType.CHEAT);
        caseAssist1.setAssistCollector(0L);
        caseAssist1.setAssistCollectorName("realName");
        caseAssist1.setDeptName("deptName");
        caseAssist1.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist1.setAssistDeptCode("deptCode");
        caseAssist1.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist1);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(caseAssistResponses);

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllWaitLegalCaseAssist(caseAssistRequest,
                userModel, PageRequest.of(0, 1));

    }

    @Test
    public void testGetAllWaitLegalCaseAssist_CaseAssistRepositoryReturnsNoItems() {
        // Setup
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final CaseAssistResponse caseAssistResponse = new CaseAssistResponse();
        caseAssistResponse.setCaseId(0L);
        caseAssistResponse.setId(0L);
        caseAssistResponse.setCaseNumber("caseNumber");
        caseAssistResponse.setPersonalName("personalName");
        caseAssistResponse.setIdCard("idCard");
        final List<CaseAssistResponse> caseAssistResponses = Arrays.asList(caseAssistResponse);
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(caseAssistResponses);

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllWaitLegalCaseAssist(caseAssistRequest,
                userModel, PageRequest.of(0, 1));

    }

    @Test
    public void testGetAllWaitLegalCaseAssist_ModelMapperReturnsNoItems() {
        // Setup
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseAssist> caseAssists = new PageImpl<>(Arrays.asList(caseAssist));
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseAssists);

        // Configure ModelMapper.map(...).
        final CaseAssist caseAssist1 = new CaseAssist();
        caseAssist1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist1.setOperatorId(0L);
        caseAssist1.setOperatorRealName("realName");
        caseAssist1.setDepartId(0L);
        caseAssist1.setCaseMark(CaseMark.NONE);
        caseAssist1.setCompanyCode("companyCode");
        caseAssist1.setAssistType(AssistType.CHEAT);
        caseAssist1.setAssistCollector(0L);
        caseAssist1.setAssistCollectorName("realName");
        caseAssist1.setDeptName("deptName");
        caseAssist1.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist1.setAssistDeptCode("deptCode");
        caseAssist1.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist1);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllWaitLegalCaseAssist(caseAssistRequest,
                userModel, PageRequest.of(0, 1));

    }

    @Test
    public void testGetAllLegalCaseAssist() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        // Configure CaseAssistRepository.findAll(...).
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CaseAssist> caseAssists = new PageImpl<>(Arrays.asList(caseAssist));
        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(caseAssists);

        // Configure ModelMapper.map(...).
        final CaseAssistResponse caseAssistResponse = new CaseAssistResponse();
        caseAssistResponse.setCaseId(0L);
        caseAssistResponse.setId(0L);
        caseAssistResponse.setCaseNumber("caseNumber");
        caseAssistResponse.setPersonalName("personalName");
        caseAssistResponse.setIdCard("idCard");
        final List<CaseAssistResponse> caseAssistResponses = Arrays.asList(caseAssistResponse);
        final CaseAssist caseAssist1 = new CaseAssist();
        caseAssist1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist1.setOperatorId(0L);
        caseAssist1.setOperatorRealName("realName");
        caseAssist1.setDepartId(0L);
        caseAssist1.setCaseMark(CaseMark.NONE);
        caseAssist1.setCompanyCode("companyCode");
        caseAssist1.setAssistType(AssistType.CHEAT);
        caseAssist1.setAssistCollector(0L);
        caseAssist1.setAssistCollectorName("realName");
        caseAssist1.setDeptName("deptName");
        caseAssist1.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist1.setAssistDeptCode("deptCode");
        caseAssist1.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist1);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(caseAssistResponses);

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllLegalCaseAssist(PageRequest.of(0, 1),
                userModel, caseAssistRequest);

    }

    @Test
    public void testGetAllLegalCaseAssist_CaseAssistRepositoryReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .build();
        final CaseAssistRequestBase caseAssistRequest = new CaseAssistRequestBase();
        caseAssistRequest.setFlag(false);

        when(mockCaseAssistRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final CaseAssistResponse caseAssistResponse = new CaseAssistResponse();
        caseAssistResponse.setCaseId(0L);
        caseAssistResponse.setId(0L);
        caseAssistResponse.setCaseNumber("caseNumber");
        caseAssistResponse.setPersonalName("personalName");
        caseAssistResponse.setIdCard("idCard");
        final List<CaseAssistResponse> caseAssistResponses = Arrays.asList(caseAssistResponse);
        final CaseAssist caseAssist = new CaseAssist();
        caseAssist.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        caseAssist.setOperatorId(0L);
        caseAssist.setOperatorRealName("realName");
        caseAssist.setDepartId(0L);
        caseAssist.setCaseMark(CaseMark.NONE);
        caseAssist.setCompanyCode("companyCode");
        caseAssist.setAssistType(AssistType.CHEAT);
        caseAssist.setAssistCollector(0L);
        caseAssist.setAssistCollectorName("realName");
        caseAssist.setDeptName("deptName");
        caseAssist.setAssistStatus(AssistStatus.ASSISTING);
        caseAssist.setAssistDeptCode("deptCode");
        caseAssist.setCaseDistributeTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<CaseAssist> source = Arrays.asList(caseAssist);
        when(mockModelMapper.map(any(List.class), any(Type.class))).thenReturn(caseAssistResponses);

        // Run the test
        final Page<CaseAssistResponse> result = caseAssistServiceUnderTest.getAllLegalCaseAssist(PageRequest.of(0, 1),
                userModel, caseAssistRequest);

    }

}
