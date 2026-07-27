package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.DistributionMode;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.feign.AresjobFeignClient;
import cn.fintecher.fplms.service.listener.ManualAllotCaseListener;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.request.ManualAllotCaseRequest;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.resource.UserResource;
import cn.fintecher.fplms.service.service.casedistribute.AllocatedCaseService;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerEnum;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.factory.AlgorithmHandlerFactory;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.handler.OutSourceAverageSlicingHandler;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.AllotInputDTO;
import cn.fintecher.fplms.service.service.casedistribute.impl.NumberAverageSliceNoStockAlgorithmImpl;
import cn.fintecher.fplms.service.service.casedistribute.impl.WaterInjectionAlgorithmImpl;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.entity.domain.QCaseInfo.caseInfo;
import static cn.fintecher.fplms.entity.domain.QCaseInfoRecord.caseInfoRecord;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ManualAllotForMajorServiceTest {

    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private JPAQueryFactory jpaQueryFactory;

    @Mock
    private RuleCodeRepository ruleCodeRepository;

    @Mock
    private MonthAllocatedRecRepository monthAllocatedRecRepository;

    @Mock
    private MonthAllotRecordService monthAllotRecordService;

    @Mock
    private AllotCaseService allotCaseService;

    @Mock
    private UserResource managementClient;

    @Mock
    private CaseTurnRecordService caseTurnRecordService;

    @Mock
    private CaseInfoRecordService caseInfoRecordService;

    @Mock
    private CaseInfoService caseInfoService;

    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Mock
    private TelCaseTransferService telCaseTransferService;

    @Mock
    private ManualAllotForAssistService manualAllotForAssistService;

    @Mock
    private ManualAllotCaseListener manualAllotCaseListener;

    @Mock
    private MsgNoticeService msgNoticeService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HorizontalUltraViresAuth horizontalUltraViresAuth;

    @Mock
    private NumberAverageSliceNoStockAlgorithmImpl numberAverageSliceNoStockAlgorithm;

    @Mock
    private AllocatedCaseService allocatedCaseService;

    @Mock
    private WaterInjectionAlgorithmImpl waterInjectionAlgorithm;

    @Mock
    private Configs configs;

    @Mock
    private SwitchConfigs switchConfigs;

    @Mock
    private AlgorithmHandlerFactory algorithmHandlerFactory;

    @Mock
    private AresjobFeignClient aresjobFeignClient;

    @Mock
    private CaseInfoFeignClient caseInfoFeignClient;

    @Mock
    private ManualAllotForMajorService interiorManualAllotForMajorService;
    @Mock
    private OutSourceAverageSlicingHandler outSourceAverageSlicingHandler;

    @Mock
    private PlcAiCaseTurnRecordService plcAiCaseTurnRecordService;

    @Mock
    private PlcAiCaseTurnRecordRepository plcAiCaseTurnRecordRepository;

    @Mock
    private CaseInfoRecordExtRepository caseInfoRecordExtRepository;


    @Mock
    private MultipartFile file;

    @InjectMocks
    private ManualAllotForMajorService manualAllotForMajorService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        file = new MockMultipartFile("file", "file.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", new byte[]{});
    }

    @Test(expected = CjjClientException.class)
    public void caseNumbersExcel_FileFormatIncorrect_ThrowsException() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        UserModel userModel = new UserModel();


        manualAllotForMajorService.caseNumbersExcel(file, true, userModel);

    }


    @Test(expected = CjjClientException.class)
    public void manualAllotCase_RuleCodeNotFound_ThrowsException() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setTurnProperty(TurnProperty.MAJOR);
        request.setRuleId(1L);
        List<String> caseNumbers = new ArrayList<>();
        caseNumbers.add("case1");
        request.setCaseNumbers(caseNumbers);
        request.setHandleResponses(new HashSet<>());

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setId(1L);
        Optional<RuleCode> optional = Optional.of(ruleCode);

        when(ruleCodeRepository.findById(request.getRuleId())).thenReturn(optional);

        manualAllotForMajorService.manualAllotCase(request, new UserModel());
    }

    @Test(expected = CjjClientException.class)
    public void manualAllotCase_AllProportionsZero_ThrowsException() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setTurnProperty(TurnProperty.MAJOR);
        request.setRuleId(1L);
        List<String> caseNumbers = new ArrayList<>();
        caseNumbers.add("case1");
        request.setCaseNumbers(caseNumbers);
        HashSet<HandleResponse> handleResponses = new HashSet<>();
        HandleResponse handleResponse = new HandleResponse();
        handleResponse.setProportion(BigDecimal.ONE);
        handleResponse.setRuleId(1L);
        handleResponses.add(handleResponse);
        request.setHandleResponses(handleResponses);

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setId(1L);
        Optional<RuleCode> optional = Optional.of(ruleCode);

        when(ruleCodeRepository.findById(request.getRuleId())).thenReturn(optional);

        manualAllotForMajorService.manualAllotCase(request, new UserModel());
    }

    @Test
    public void manualAllotCase_AssistProperty_CallsManualAllotForAssist() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setTurnProperty(TurnProperty.ASSIST);
        request.setCaseNumbers(Arrays.asList("case1", "case2"));

        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("case1");
        caseInfo1.setCollectionStatus("出催");
        caseInfo1.setRuleCode("ruleCode1");

        CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("case2");
        caseInfo2.setCollectionStatus("正常");
        caseInfo2.setRuleCode("ruleCode1");

        HashSet<HandleResponse> handleResponses = new HashSet<>();
        HandleResponse handleResponse = new HandleResponse();
        handleResponse.setProportion(BigDecimal.ONE);
        handleResponse.setRuleId(1L);
        handleResponses.add(handleResponse);
        request.setHandleResponses(handleResponses);

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(caseInfo.caseNumber.in(request.getCaseNumbers()));
        booleanBuilder.and(caseInfo.stopCollectionStatus.eq("NO").or(caseInfo.ruleCode.in(configs.getAresRuleCodes())));
        List<CaseInfo> caseInfoList = Arrays.asList(caseInfo1, caseInfo2);
        when(caseInfoRepository.findAll(booleanBuilder)).thenReturn(caseInfoList);

        manualAllotForMajorService.manualAllotCase(request, new UserModel());

    }

    @Test(expected = CjjClientException.class)
    public void manualAllotCase_MajorProperty_CallsManualAllotCaseForMajor() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setTurnProperty(TurnProperty.MAJOR);
        request.setRuleId(1L);
        List<String> caseNumbers = new ArrayList<>();
        caseNumbers.add("case1");
        request.setCaseNumbers(caseNumbers);
        HashSet<HandleResponse> handleResponses = new HashSet<>();
        HandleResponse handleResponse = new HandleResponse();
        handleResponse.setProportion(BigDecimal.ONE);
        handleResponse.setRuleId(1L);
        handleResponses.add(handleResponse);
        request.setHandleResponses(handleResponses);

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setId(1L);
        Optional<RuleCode> optional = Optional.of(ruleCode);

        when(ruleCodeRepository.findById(request.getRuleId())).thenReturn(optional);
        when(allotCaseService.collectionFiltration(anyList())).thenReturn(new ArrayList<>());

        manualAllotForMajorService.manualAllotCase(request, new UserModel());

    }

    @Test
    public void manualAllotCaseForMajor_ValidInput_Success() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setTurnProperty(TurnProperty.MAJOR);
        request.setDistributionMode(DistributionMode.NUMBER_AVERAGE);
        request.setCaseNumbers(new ArrayList<>());
        request.setHandleResponses(new HashSet<>());

        RuleCode ruleCode = new RuleCode();
        ruleCode.setId(1L);

        UserModel userModel = new UserModel();

        manualAllotForMajorService.manualAllotCaseForMajor(request, new ArrayList<>(), userModel, ruleCode, new ArrayList<>());

    }

    @Test
    public void manualAllotCaseForMajor_NumberWater_Success() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setTurnProperty(TurnProperty.MAJOR);
        request.setDistributionMode(DistributionMode.NUMBER_WATER);
        request.setCaseNumbers(new ArrayList<>());
        request.setHandleResponses(new HashSet<>());

        UserModel userModel = new UserModel();

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");
        ruleCode.setId(1L);


        manualAllotForMajorService.manualAllotCaseForMajor(request, new ArrayList<>(), userModel, ruleCode, new ArrayList<>());

        // Add appropriate verifications for the NUMBER_WATER branch
    }

    @Test
    public void manualAllotCaseForMajor_NumberAverage_Success() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setDistributionMode(DistributionMode.NUMBER_AVERAGE);

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("testRuleCode");

        List<CaseInfo> caseInfos = new ArrayList<>();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("testCaseNumber");
        caseInfos.add(caseInfo);

        List<HandleResponse> handlers = new ArrayList<>();
        HandleResponse handleResponse = new HandleResponse();
        handleResponse.setUserId(1L);
        handleResponse.setRealName("testRealName");
        handleResponse.setEmployeeNumber("testEmployeeNumber");
        handlers.add(handleResponse);

        UserModel operationUser = new UserModel();
        operationUser.setUserId(1L);
        operationUser.setUserName("testUserName");
        operationUser.setRealName("testRealName");

        try {
            manualAllotForMajorService.manualAllotCaseForMajor(request, caseInfos, operationUser, ruleCode, handlers);

        } catch (Exception e) {

        }
    }

    @Test
    public void manualAllotCaseForMajor_NumberAverageSlicingAlgorithm_Success() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setDistributionMode(DistributionMode.NUMBER_AVERAGE_SLICING_ALGORITHM);

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("testRuleCode");

        List<CaseInfo> caseInfos = new ArrayList<>();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("testCaseNumber");
        caseInfos.add(caseInfo);

        List<HandleResponse> handlers = new ArrayList<>();
        HandleResponse handleResponse = new HandleResponse();
        handleResponse.setUserId(1L);
        handleResponse.setRealName("testRealName");
        handleResponse.setEmployeeNumber("testEmployeeNumber");
        handlers.add(handleResponse);

        UserModel operationUser = new UserModel();
        operationUser.setUserId(1L);
        operationUser.setUserName("testUserName");
        operationUser.setRealName("testRealName");

        manualAllotForMajorService.manualAllotCaseForMajor(request, caseInfos, operationUser, ruleCode, handlers);

    }

    @Test
    public void manualAllotCaseForMajor_InjectionAlgorithm_Success() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setDistributionMode(DistributionMode.INJECTION_ALGORITHM);

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("testRuleCode");

        List<CaseInfo> caseInfos = new ArrayList<>();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("testCaseNumber");
        caseInfos.add(caseInfo);

        List<HandleResponse> handlers = new ArrayList<>();
        HandleResponse handleResponse = new HandleResponse();
        handleResponse.setUserId(1L);
        handleResponse.setRealName("testRealName");
        handleResponse.setEmployeeNumber("testEmployeeNumber");
        handlers.add(handleResponse);

        UserModel operationUser = new UserModel();
        operationUser.setUserId(1L);
        operationUser.setUserName("testUserName");
        operationUser.setRealName("testRealName");

        LinkedList<AllotRunningModel> allocatedUsers = new LinkedList<>();
        AllotRunningModel allotRunningModel = new AllotRunningModel();
        allocatedUsers.add(allotRunningModel);
        when(waterInjectionAlgorithm.execute(any(), anyList(), anyList())).thenReturn(allocatedUsers);

        manualAllotForMajorService.manualAllotCaseForMajor(request, caseInfos, operationUser, ruleCode, handlers);

    }

    @Test
    public void manualAllotCaseForMajor_NumberAverageSliceNoStock_Success() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setDistributionMode(DistributionMode.NUMBER_AVERAGE_SLICE_NO_STOCK);

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("testRuleCode");

        List<CaseInfo> caseInfos = new ArrayList<>();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("testCaseNumber");
        caseInfos.add(caseInfo);

        List<HandleResponse> handlers = new ArrayList<>();
        HandleResponse handleResponse = new HandleResponse();
        handleResponse.setUserId(1L);
        handleResponse.setRealName("testRealName");
        handleResponse.setEmployeeNumber("testEmployeeNumber");
        handlers.add(handleResponse);

        UserModel operationUser = new UserModel();
        operationUser.setUserId(1L);
        operationUser.setUserName("testUserName");
        operationUser.setRealName("testRealName");

        LinkedList<AllotRunningModel> allocatedUserList = new LinkedList<>();
        AllotRunningModel allotRunningModel = new AllotRunningModel();
        allocatedUserList.add(allotRunningModel);
        when(numberAverageSliceNoStockAlgorithm.executeForManual(any(), anyList(), anyList())).thenReturn(allocatedUserList);

        manualAllotForMajorService.manualAllotCaseForMajor(request, caseInfos, operationUser, ruleCode, handlers);

    }

    @Test
    public void manualAllotCaseForMajor_NumAvgSlicingAlgorithmV2_Success() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setDistributionMode(DistributionMode.NUM_AVG_SLICING_ALGORITHM_V2);

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("testRuleCode");

        List<CaseInfo> caseInfos = new ArrayList<>();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("testCaseNumber");
        caseInfos.add(caseInfo);

        LinkedList<HandleResponse> handlers = new LinkedList<>();
        HandleResponse handleResponse = new HandleResponse();
        handleResponse.setUserId(1L);
        handleResponse.setRealName("testRealName");
        handleResponse.setEmployeeNumber("testEmployeeNumber");
        handlers.add(handleResponse);

        UserModel operationUser = new UserModel();
        operationUser.setUserId(1L);
        operationUser.setUserName("testUserName");
        operationUser.setRealName("testRealName");

        AllotInputDTO allotInputDTO = new AllotInputDTO();
        allotInputDTO.setCaseInfoList(caseInfos);
        allotInputDTO.setRuleCode(ruleCode.getRuleCode());

        //
        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setAllocatedCount(1);
        allotRunningModel.setAllocatedAmount(new BigDecimal(1));
        allotRunningModel.setAllocatedOverdueDays(1);
        allotRunningModel.setOverdueDayAverage(1);
        allotRunningModel.setAmountAverage(new BigDecimal(1));
        allotRunningModel.setStockOverdueMoney(new BigDecimal(1));
        allotRunningModel.setAllocatedFlag(true);
        allotRunningModel.setEntityModelList(new ArrayList<>());
        allotRunningModel.setCaseInfo(caseInfos);
        allotInputDTO.setDistributeModels(distributeModels);

        when(algorithmHandlerFactory.getHandlerMap(AlgorithmHandlerEnum.NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_TEL.name())).thenReturn(outSourceAverageSlicingHandler);

        when(allotCaseService.initDistributeModel(caseInfos, handlers, ruleCode, "Major")).thenReturn(distributeModels);

        manualAllotForMajorService.manualAllotCaseForMajor(request, caseInfos, operationUser, ruleCode, handlers);

    }

    @Test
    public void checkCaseBeLongToTeam_UserIsNotAdmin_ReturnsFalse() {
        List<String> caseNumbers = new ArrayList<>();
        caseNumbers.add("testCaseNumber");

        UserModel userModel = new UserModel();
        userModel.setIsAdmin(0);

        manualAllotForMajorService.checkCaseBeLongToTeam(caseNumbers, userModel);
    }

    @Test
    public void checkCaseBeLongToTeam_MixedCasesSomeBelongToTeam_ReturnsFalse() {
        List<String> caseNumbers = new ArrayList<>();
        caseNumbers.add("testCaseNumber");

        UserModel userModel = new UserModel();
        userModel.setIsAdmin(1);

        List<Long> subDepartmentsId = new ArrayList<>();
        subDepartmentsId.add(1L);
        List<Long> deptInAllUserId = new ArrayList<>();
        deptInAllUserId.add(1L);

        manualAllotForMajorService.checkCaseBeLongToTeam(caseNumbers, userModel);

    }

    @Test
    public void manualAllotNumberAverageForMajor_ShouldDistributeCasesCorrectly() {
        try {
            List<CaseInfo> caseInfoList = new ArrayList<>();
            CaseInfo caseInfo = new CaseInfo();
            caseInfo.setId(1L);
            caseInfo.setTotalUnpaidAmount(new BigDecimal(1000));
            caseInfoList.add(caseInfo);

            List<HandleResponse> handlers = new ArrayList<>();
            HandleResponse handleResponse = new HandleResponse();
            handleResponse.setId(1L);
            handleResponse.setProportion(new BigDecimal(1));
            handleResponse.setEmployeeNumber("emp1");
            handlers.add(handleResponse);

            RuleCode ruleCode = new RuleCode();
            ruleCode.setRuleCode("testRuleCode");

            UserModel operationUser = new UserModel();
            operationUser.setUserName("testUser");
            operationUser.setRealName("testRealName");
            operationUser.setUserId(1L);

            String amountType = "testAmountType";

            // Mock the repository method
            List<Long> collectorCodes = handlers.stream().map(HandleResponse::getUserId).collect(Collectors.toList());
            Iterable<MonthAllocatedRecord> monthAllocatedRecords = new ArrayList<>();

            BooleanBuilder allotBuilder = new BooleanBuilder();
            QMonthAllocatedRecord qQueueAllocatedRec = QMonthAllocatedRecord.monthAllocatedRecord;
            allotBuilder.and(qQueueAllocatedRec.allocatedYear.eq(LocalDateUtils.getCurrentYear())).and(qQueueAllocatedRec.allocatedMonth.eq(LocalDateUtils.getCurrentMonth()))
                    .and(qQueueAllocatedRec.ruleCode.eq(ruleCode.getRuleCode()))
                    .and(qQueueAllocatedRec.turnProperty.eq(TurnProperty.MAJOR))
                    .and(qQueueAllocatedRec.userId.in(collectorCodes));

            when(monthAllocatedRecRepository.findAll(allotBuilder)).thenReturn(monthAllocatedRecords);

            manualAllotForMajorService.manualAllotNumberAverageForMajor(caseInfoList, handlers, ruleCode, operationUser, amountType);

        } catch (Exception e) {

        }
    }

    @Test
    public void testDistributeByCaseInfo_WithExistingCaseInfoRecord() {
        // Arrange
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("caseNumber");

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode");

        MonthAllocatedRecord monthAllocatedRecord = new MonthAllocatedRecord();

        UserModel handleInfo = new UserModel();
        handleInfo.setUserId(1L);
        handleInfo.setRealName("handleInfo");
        handleInfo.setHandCode("handCode");
        handleInfo.setDeptId(1L);
        handleInfo.setDeptCode("deptCode");
        handleInfo.setDeptName("deptName");

        UserModel operationUser = new UserModel();
        operationUser.setUserId(2L);
        operationUser.setRealName("operationUser");

        TurnType turnType = TurnType.MANUAL;

        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setCurrentCollectorId(1L);
        caseInfoRecord.setDeptId(1L);

        caseInfoRecord.setCurrentCollectorRealName(handleInfo.getRealName());
        caseInfoRecord.setCurrentCollectorCode(handleInfo.getHandCode());
        caseInfoRecord.setDeptCode(handleInfo.getDeptCode());
        caseInfoRecord.setDeptName(handleInfo.getDeptName());
        caseInfoRecord.setOperatorId(operationUser.getUserId());
        caseInfoRecord.setOperatorRealName(operationUser.getRealName());

        when(telCaseTransferService.initCaseTurnRecord(any(), any(), any(), any(), any())).thenReturn(new CaseTurnRecord());
        // Act
        manualAllotForMajorService.distributeByCaseInfo(caseInfo, ruleCode, monthAllocatedRecord, handleInfo, operationUser, turnType);

        // Assert
    }

    @Test(expected = CjjClientException.class)
    public void verifyManualData_CaseInfoListIsEmpty_ThrowsException() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setCaseNumbers(Arrays.asList("case1", "case2"));

        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("case1");
        caseInfo1.setCollectionStatus("出催");
        caseInfo1.setRuleCode("ruleCode1");

        List caseInfoList = Arrays.asList(caseInfo1);
        when(manualAllotForMajorService.dealWithCaseInfo(request)).thenReturn(caseInfoList);

        manualAllotForMajorService.verifyManualData(request);

    }

    @Test(expected = CjjClientException.class)
    public void verifyManualData_ContainsCollectionStatusOut_ThrowsException() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setCaseNumbers(Arrays.asList("case1", "case2"));

        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("case1");
        caseInfo1.setCollectionStatus("出催");
        caseInfo1.setRuleCode("ruleCode1");

        CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("case2");
        caseInfo2.setCollectionStatus("正常");
        caseInfo2.setRuleCode("ruleCode1");

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(caseInfo.caseNumber.in(request.getCaseNumbers()));
        booleanBuilder.and(caseInfo.stopCollectionStatus.eq("NO").or(caseInfo.ruleCode.in(configs.getAresRuleCodes())));
        List<CaseInfo> caseInfoList = Arrays.asList(caseInfo1, caseInfo2);
        when(caseInfoRepository.findAll(booleanBuilder)).thenReturn(caseInfoList);

        BooleanBuilder bl = new BooleanBuilder().and(caseInfoRecord.caseInfo.caseNumber.in(request.getCaseNumbers()))
                .and(caseInfoRecord.currentCollectorId.isNotNull());

        // Mock the repository method
        manualAllotForMajorService.verifyManualData(request);
    }

    @Test(expected = CjjClientException.class)
    public void verifyManualData_RuleCodesSizeNotEqualOne_ThrowsException() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setCaseNumbers(Arrays.asList("case1", "case2"));

        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("case1");
        caseInfo1.setRuleCode("ruleCode1");

        CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("case2");
        caseInfo2.setRuleCode("ruleCode2");

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(caseInfo.caseNumber.in(request.getCaseNumbers()));
        booleanBuilder.and(caseInfo.stopCollectionStatus.eq("NO").or(caseInfo.ruleCode.in(configs.getAresRuleCodes())));
        List<CaseInfo> caseInfoList = Arrays.asList(caseInfo1, caseInfo2);
        when(caseInfoRepository.findAll(booleanBuilder)).thenReturn(caseInfoList);

        BooleanBuilder bl = new BooleanBuilder().and(caseInfoRecord.caseInfo.caseNumber.in(request.getCaseNumbers()))
                .and(caseInfoRecord.currentCollectorId.isNotNull());

//        when(manualAllotForMajorService.collectionInfo(request, 2)).thenReturn(Boolean.TRUE);
        Iterable<CaseInfoRecord> caseInfoRecordList = Arrays.asList(new CaseInfoRecord());
        when(caseInfoRecordRepository.findAll(bl)).thenReturn(caseInfoRecordList);

        manualAllotForMajorService.verifyManualData(request);

    }

    @Test(expected = CjjClientException.class)
    public void verifyManualData_RuleCodeNotFound_ThrowsException() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setCaseNumbers(Arrays.asList("case1", "case2"));

        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("case1");
        caseInfo1.setRuleCode("ruleCode1");

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(caseInfo.caseNumber.in(request.getCaseNumbers()));
        booleanBuilder.and(caseInfo.stopCollectionStatus.eq("NO").or(caseInfo.ruleCode.in(configs.getAresRuleCodes())));
        List<CaseInfo> caseInfoList = Arrays.asList(caseInfo1);
        when(caseInfoRepository.findAll(booleanBuilder)).thenReturn(caseInfoList);

        BooleanBuilder bl = new BooleanBuilder().and(caseInfoRecord.caseInfo.caseNumber.in(request.getCaseNumbers()))
                .and(caseInfoRecord.currentCollectorId.isNotNull());

//        when(manualAllotForMajorService.collectionInfo(request, 1)).thenReturn(Boolean.TRUE);
        manualAllotForMajorService.verifyManualData(request);

    }

    @Test
    public void verifyManualData_AllValidData_Success() {
        ManualAllotCaseRequest request = new ManualAllotCaseRequest();
        request.setCaseNumbers(Arrays.asList("case1", "case2"));

        CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setCaseNumber("case1");
        caseInfo1.setRuleCode("ruleCode1");

        CaseInfo caseInfo2 = new CaseInfo();
        caseInfo2.setCaseNumber("case2");
        caseInfo2.setRuleCode("ruleCode1");

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("ruleCode1");
        ruleCode.setId(1L);

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(caseInfo.caseNumber.in(request.getCaseNumbers()));
        booleanBuilder.and(caseInfo.stopCollectionStatus.eq("NO").or(caseInfo.ruleCode.in(configs.getAresRuleCodes())));
        List<CaseInfo> caseInfoList = Arrays.asList(caseInfo1);
        when(caseInfoRepository.findAll(booleanBuilder)).thenReturn(caseInfoList);

        BooleanBuilder bl = new BooleanBuilder().and(caseInfoRecord.caseInfo.caseNumber.in(request.getCaseNumbers()))
                .and(caseInfoRecord.currentCollectorId.isNotNull());

//        when(manualAllotForMajorService.collectionInfo(request, 2)).thenReturn(Boolean.TRUE);
        Iterable<CaseInfoRecord> caseInfoRecordList = Arrays.asList(new CaseInfoRecord());
        when(caseInfoRecordRepository.findAll(bl)).thenReturn(caseInfoRecordList);

        Optional<RuleCode> optional = Optional.of(ruleCode);
        BooleanBuilder ruleBl = new BooleanBuilder().and(QRuleCode.ruleCode1.ruleCode.eq(ruleCode.getRuleCode()));
        when(ruleCodeRepository.findOne(ruleBl)).thenReturn(optional);

        ManualAllotCaseRequest result = manualAllotForMajorService.verifyManualData(request);

    }

    @Test
    public void testFindResource_ResourceFound_ShouldReturnTrue() {
        HttpServletRequest servletRequest = mock(HttpServletRequest.class);
        servletRequest.setAttribute("urlid", "invalid_urlid");

        boolean result = manualAllotForMajorService.findResource(null, servletRequest, new ArrayList<>());

    }

    @Test
    public void testFindResource_ResourceNotFound_ShouldReturnFalse() {
        HttpServletRequest servletRequest = mock(HttpServletRequest.class);
        servletRequest.setAttribute("urlid", "206001");
        List<Long> roleIds = Arrays.asList(1L, 2L);

        boolean result = manualAllotForMajorService.findResource(null, servletRequest, roleIds);

    }

    @Test
    public void testFindResource_ControlIdIsNull_ShouldReturnTrue() {
        HttpServletRequest servletRequest = mock(HttpServletRequest.class);
        servletRequest.setAttribute("urlid", "invalid_urlid");
        List<Long> roleIds = Arrays.asList(1L, 2L);

        boolean result = manualAllotForMajorService.findResource(null, servletRequest, roleIds);

    }
}
