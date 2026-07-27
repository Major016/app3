package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionchannel.dto.req.deduct.*;
import cn.caijiajia.collectionchannel.dto.resp.deduct.DeductRecordListResp;
import cn.caijiajia.collectionchannel.dto.resp.deduct.DeductSingleManualFrontDataResp;
import cn.caijiajia.collectionchannel.dto.resp.deduct.DeductSingleManualResp;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductCardVO;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductLoanVO;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductRecordDetailVO;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.SystemParamKey;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.service.model.DeductCardModel;
import cn.fintecher.fplms.service.model.DeductLoanModel;
import cn.fintecher.fplms.service.model.DeductRecordDetailModel;
import cn.fintecher.fplms.service.model.DeductRecordListModel;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.producer.DeductStrategyProducer;
import cn.fintecher.fplms.service.repository.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.PageImpl;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DeductServiceTest {

    @Mock
    private DeductStrategyProducer mockDeductStrategyProducer;
    @Mock
    private DeductStrategyRecordRepository mockDeductStrategyRecordRepository;
    @Mock
    private ConstantConfigRepository mockConstantConfigRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private DepartmentRepository mockDepartmentRepository;
    @Mock
    private LoanInfoRepository mockLoanInfoRepository;
    @Mock
    private SystemParamService mockSystemParamService;
    @Mock
    private CollectionChannelFeignClient mockCollectionChannelFeignClient;
    @Mock
    private DistributedLock mockDistributedLock;
    @Mock
    private ModelMapper mockModelMapper;

    @InjectMocks
    private DeductService deductServiceUnderTest;

    @Test
    public void testGetDeductStrategyLeftCount() {
        // Setup
        final DeductLeftCountResponse expectedResult = DeductLeftCountResponse.builder()
                .leftCount(0)
                .build();
//        when(mockDeductStrategyRecordRepository.countByCaseNumberAndTime("caseNumber",
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn(0);
        when(mockConstantConfigRepository.findByParamCode("PolicyDeductionLimits")).thenReturn("1");

        // Run the test
        deductServiceUnderTest.getDeductStrategyLeftCount("caseNumber");
    }

    @Test
    public void testTryDeductByStrategy() {
        // Setup
        final DeductStrategyRequest request = DeductStrategyRequest.builder()
                .caseNumber("caseNumber")
                .deductType(0)
                .build();
        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductStrategyResponse expectedResult = DeductStrategyResponse.builder()
                .errorMsg("errorMsg")
                .build();
//        when(mockDistributedLock.tryLock("key")).thenReturn(false);

        // Run the test
        deductServiceUnderTest.tryDeductByStrategy(request, userModel);
    }

    @Test
    public void testTryDeductByStrategy_DistributedLockTryLockReturnsTrue() {
        // Setup
        final DeductStrategyRequest request = DeductStrategyRequest.builder()
                .caseNumber("caseNumber")
                .deductType(0)
                .build();
        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductStrategyResponse expectedResult = DeductStrategyResponse.builder()
                .errorMsg("errorMsg")
                .build();
//        when(mockDistributedLock.tryLock("key")).thenReturn(true);
//        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.PROCESSING_TIME_STRATEGIC_DEDUCT, null)).thenReturn("00:00-23:59");
//        when(mockDeductStrategyRecordRepository.countByCaseNumberAndTime("caseNumber",
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn(0);
//        when(mockConstantConfigRepository.findByParamCode("PolicyDeductionLimits")).thenReturn("result");

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
//        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Run the test
        deductServiceUnderTest.tryDeductByStrategy(request, userModel);
    }

    @Test
    public void testTryDeductByStrategy_CaseInfoRepositoryReturnsNull() {
        // Setup
        final DeductStrategyRequest request = DeductStrategyRequest.builder()
                .caseNumber("caseNumber")
                .deductType(0)
                .build();
        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductStrategyResponse expectedResult = DeductStrategyResponse.builder()
                .errorMsg("errorMsg")
                .build();
//        when(mockDistributedLock.tryLock("key")).thenReturn(true);
//        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.PROCESSING_TIME_STRATEGIC_DEDUCT, null)).thenReturn("00:00-23:59");
//        when(mockDeductStrategyRecordRepository.countByCaseNumberAndTime("caseNumber",
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn(0);
//        when(mockConstantConfigRepository.findByParamCode("PolicyDeductionLimits")).thenReturn("result");
//        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(null);

        // Run the test
        deductServiceUnderTest.tryDeductByStrategy(request, userModel);
    }

    @Test(expected = CjjClientException.class)
    public void testDeductByStrategy() {
        // Setup
        final DeductStrategyRequest request = DeductStrategyRequest.builder()
                .caseNumber("caseNumber")
                .deductType(0)
                .build();
        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductStrategyResponse expectedResult = DeductStrategyResponse.builder()
                .errorMsg("errorMsg")
                .build();
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.PROCESSING_TIME_STRATEGIC_DEDUCT, null)).thenReturn("o");
//        when(mockDeductStrategyRecordRepository.countByCaseNumberAndTime("caseNumber",
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn(0);
//        when(mockConstantConfigRepository.findByParamCode("PolicyDeductionLimits")).thenReturn("result");

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
//        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Run the test
        deductServiceUnderTest.deductByStrategy(request, userModel);
    }

    @Test
    public void testDeductByStrategy_CaseInfoRepositoryReturnsNull() {
        // Setup
        final DeductStrategyRequest request = DeductStrategyRequest.builder()
                .caseNumber("caseNumber")
                .deductType(0)
                .build();
        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductStrategyResponse expectedResult = DeductStrategyResponse.builder()
                .errorMsg("errorMsg")
                .build();
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.PROCESSING_TIME_STRATEGIC_DEDUCT, null)).thenReturn("00:00-23:59");
//        when(mockDeductStrategyRecordRepository.countByCaseNumberAndTime("caseNumber",
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())).thenReturn(0);
        when(mockConstantConfigRepository.findByParamCode("PolicyDeductionLimits")).thenReturn("3");
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(null);

        // Run the test
        deductServiceUnderTest.deductByStrategy(request, userModel);
    }

    @Test
    public void testGetDeductManualSingleFrontData() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductSingleManualDataResponse expectedResult = new DeductSingleManualDataResponse();
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setCustomerName("customerName");
        expectedResult.setExternalCaseNumber("externalCaseNumber");
        expectedResult.setOrderDeductAmountMin(new BigDecimal("0.00"));
        expectedResult.setOrderDeductAmountMax(new BigDecimal("0.00"));
        expectedResult.setBillDeductAmountMin(new BigDecimal("0.00"));
        expectedResult.setBillDeductAmountMax(new BigDecimal("0.00"));
        final DeductLoanModel deductLoanModel = new DeductLoanModel();
        deductLoanModel.setLoanNo("loanNo");
        deductLoanModel.setOrderDeductAmount(new BigDecimal("0.00"));
        expectedResult.setLoans(Arrays.asList(deductLoanModel));
        final DeductCardModel deductCardModel = new DeductCardModel();
        expectedResult.setCards(Arrays.asList(deductCardModel));

        // Configure CaseInfoRepository.queryByUidAndTenantCode(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
        when(mockCaseInfoRepository.queryByUidAndTenantCode("uid", "selectTenantCode")).thenReturn(caseInfo);

        when(mockLoanInfoRepository.findLoanNoByCaseNumber("caseNumber")).thenReturn(Arrays.asList("value"));
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(0L)).thenReturn("operatorUserName");
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEDUCTION_LIMITS, null)).thenReturn("1");

        // Configure CollectionChannelFeignClient.getDeductManualSingleFrontData(...).
        final DeductSingleManualFrontDataResp deductSingleManualFrontDataResp = new DeductSingleManualFrontDataResp();
        deductSingleManualFrontDataResp.setResponseCode(0);
        deductSingleManualFrontDataResp.setResponseMsg("responseMsg");
        deductSingleManualFrontDataResp.setExternalCaseNumber("externalCaseNumber");
        deductSingleManualFrontDataResp.setOrderDeductAmountMin(new BigDecimal("0.00"));
        deductSingleManualFrontDataResp.setOrderDeductAmountMax(new BigDecimal("0.00"));
        deductSingleManualFrontDataResp.setBillDeductAmountMin(new BigDecimal("0.00"));
        deductSingleManualFrontDataResp.setBillDeductAmountMax(new BigDecimal("0.00"));
        final DeductLoanVO deductLoanVO = new DeductLoanVO();
        deductSingleManualFrontDataResp.setLoans(Arrays.asList(deductLoanVO));
        final DeductCardVO deductCardVO = new DeductCardVO();
        deductSingleManualFrontDataResp.setCards(Arrays.asList(deductCardVO));
        final DeductSingleManualFrontDataReq deductSingleManualFrontDataReq = new DeductSingleManualFrontDataReq();
        deductSingleManualFrontDataReq.setTenantCode("selectTenantCode");
        deductSingleManualFrontDataReq.setOperatorId(0L);
        deductSingleManualFrontDataReq.setOperatorName("operatorUserName");
        deductSingleManualFrontDataReq.setUid("uid");
        final DeductLoanReq deductLoanReq = new DeductLoanReq();
        deductLoanReq.setLoanNo("loanNo");
        deductLoanReq.setOrderDeductAmount(new BigDecimal("0.00"));
        deductSingleManualFrontDataReq.setLoans(Arrays.asList(deductLoanReq));
        deductSingleManualFrontDataReq.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductSingleManualFrontDataReq.setOSystemUserName("operatorUserName");
        deductSingleManualFrontDataReq.setDeductNumberLimit(0);
//        when(mockCollectionChannelFeignClient.getDeductManualSingleFrontData(
//                deductSingleManualFrontDataReq)).thenReturn(deductSingleManualFrontDataResp);

        // Configure ModelMapper.map(...).
        final DeductLoanModel deductLoanModel1 = new DeductLoanModel();
        deductLoanModel1.setLoanNo("loanNo");
        deductLoanModel1.setOrderDeductAmount(new BigDecimal("0.00"));
        deductLoanModel1.setOrderDeductAmountMin(new BigDecimal("0.00"));
        deductLoanModel1.setOrderDeductAmountMax(new BigDecimal("0.00"));
        deductLoanModel1.setIsDefaultSelect("isDefaultSelect");
        final List<DeductLoanModel> deductLoanModels = Arrays.asList(deductLoanModel1);
        final DeductLoanVO deductLoanVO1 = new DeductLoanVO();
        deductLoanVO1.setLoanNo("loanNo");
        deductLoanVO1.setOrderDeductAmountMin(new BigDecimal("0.00"));
        deductLoanVO1.setOrderDeductAmountMax(new BigDecimal("0.00"));
        deductLoanVO1.setIsDefaultSelect("isDefaultSelect");
        deductLoanVO1.setDeductType("deductType");
        final List<DeductLoanVO> source = Arrays.asList(deductLoanVO1);
//        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(deductLoanModels);

        DeductSingleManualFrontDataRequest req = new DeductSingleManualFrontDataRequest();
        req.setUid("uid");
        req.setDeductType("O");

        // Run the test
        deductServiceUnderTest.getDeductManualSingleFrontData(req, userModel);
    }

    @Test(expected = CjjClientException.class)
    public void testGetDeductManualSingleFrontData_CaseInfoRepositoryReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockCaseInfoRepository.queryByUidAndTenantCode("uid", "selectTenantCode")).thenReturn(null);

        DeductSingleManualFrontDataRequest req = new DeductSingleManualFrontDataRequest();
        req.setUid("uid");
        req.setDeductType("O");

        // Run the test
        deductServiceUnderTest.getDeductManualSingleFrontData(req, userModel);
    }

    @Test
    public void testGetDeductManualSingleFrontData_LoanInfoRepositoryReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductSingleManualDataResponse expectedResult = new DeductSingleManualDataResponse();
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setCustomerName("customerName");
        expectedResult.setExternalCaseNumber("externalCaseNumber");
        expectedResult.setOrderDeductAmountMin(new BigDecimal("0.00"));
        expectedResult.setOrderDeductAmountMax(new BigDecimal("0.00"));
        expectedResult.setBillDeductAmountMin(new BigDecimal("0.00"));
        expectedResult.setBillDeductAmountMax(new BigDecimal("0.00"));
        final DeductLoanModel deductLoanModel = new DeductLoanModel();
        deductLoanModel.setLoanNo("loanNo");
        deductLoanModel.setOrderDeductAmount(new BigDecimal("0.00"));
        expectedResult.setLoans(Arrays.asList(deductLoanModel));
        final DeductCardModel deductCardModel = new DeductCardModel();
        expectedResult.setCards(Arrays.asList(deductCardModel));

        // Configure CaseInfoRepository.queryByUidAndTenantCode(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
        when(mockCaseInfoRepository.queryByUidAndTenantCode("uid", "selectTenantCode")).thenReturn(caseInfo);

        when(mockLoanInfoRepository.findLoanNoByCaseNumber("caseNumber")).thenReturn(Collections.emptyList());
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(0L)).thenReturn("operatorUserName");
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEDUCTION_LIMITS, null)).thenReturn("1");

        // Configure CollectionChannelFeignClient.getDeductManualSingleFrontData(...).
        final DeductSingleManualFrontDataResp deductSingleManualFrontDataResp = new DeductSingleManualFrontDataResp();
        deductSingleManualFrontDataResp.setResponseCode(0);
        deductSingleManualFrontDataResp.setResponseMsg("responseMsg");
        deductSingleManualFrontDataResp.setExternalCaseNumber("externalCaseNumber");
        deductSingleManualFrontDataResp.setOrderDeductAmountMin(new BigDecimal("0.00"));
        deductSingleManualFrontDataResp.setOrderDeductAmountMax(new BigDecimal("0.00"));
        deductSingleManualFrontDataResp.setBillDeductAmountMin(new BigDecimal("0.00"));
        deductSingleManualFrontDataResp.setBillDeductAmountMax(new BigDecimal("0.00"));
        final DeductLoanVO deductLoanVO = new DeductLoanVO();
        deductSingleManualFrontDataResp.setLoans(Arrays.asList(deductLoanVO));
        final DeductCardVO deductCardVO = new DeductCardVO();
        deductSingleManualFrontDataResp.setCards(Arrays.asList(deductCardVO));
        final DeductSingleManualFrontDataReq deductSingleManualFrontDataReq = new DeductSingleManualFrontDataReq();
        deductSingleManualFrontDataReq.setTenantCode("selectTenantCode");
        deductSingleManualFrontDataReq.setOperatorId(0L);
        deductSingleManualFrontDataReq.setOperatorName("operatorUserName");
        deductSingleManualFrontDataReq.setUid("uid");
        final DeductLoanReq deductLoanReq = new DeductLoanReq();
        deductLoanReq.setLoanNo("loanNo");
        deductLoanReq.setOrderDeductAmount(new BigDecimal("0.00"));
        deductSingleManualFrontDataReq.setLoans(Arrays.asList(deductLoanReq));
        deductSingleManualFrontDataReq.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductSingleManualFrontDataReq.setOSystemUserName("operatorUserName");
        deductSingleManualFrontDataReq.setDeductNumberLimit(0);
//        when(mockCollectionChannelFeignClient.getDeductManualSingleFrontData(
//                deductSingleManualFrontDataReq)).thenReturn(deductSingleManualFrontDataResp);

        // Configure ModelMapper.map(...).
        final DeductLoanModel deductLoanModel1 = new DeductLoanModel();
        deductLoanModel1.setLoanNo("loanNo");
        deductLoanModel1.setOrderDeductAmount(new BigDecimal("0.00"));
        deductLoanModel1.setOrderDeductAmountMin(new BigDecimal("0.00"));
        deductLoanModel1.setOrderDeductAmountMax(new BigDecimal("0.00"));
        deductLoanModel1.setIsDefaultSelect("isDefaultSelect");
        final List<DeductLoanModel> deductLoanModels = Arrays.asList(deductLoanModel1);
        final DeductLoanVO deductLoanVO1 = new DeductLoanVO();
        deductLoanVO1.setLoanNo("loanNo");
        deductLoanVO1.setOrderDeductAmountMin(new BigDecimal("0.00"));
        deductLoanVO1.setOrderDeductAmountMax(new BigDecimal("0.00"));
        deductLoanVO1.setIsDefaultSelect("isDefaultSelect");
        deductLoanVO1.setDeductType("deductType");
        final List<DeductLoanVO> source = Arrays.asList(deductLoanVO1);
//        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(deductLoanModels);

        DeductSingleManualFrontDataRequest req = new DeductSingleManualFrontDataRequest();
        req.setUid("uid");
        req.setDeductType("O");

        // Run the test
        deductServiceUnderTest.getDeductManualSingleFrontData(req, userModel);
    }

    @Test
    public void testGetDeductManualSingleFrontData_CollectionChannelFeignClientReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductSingleManualDataResponse expectedResult = new DeductSingleManualDataResponse();
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setCustomerName("customerName");
        expectedResult.setExternalCaseNumber("externalCaseNumber");
        expectedResult.setOrderDeductAmountMin(new BigDecimal("0.00"));
        expectedResult.setOrderDeductAmountMax(new BigDecimal("0.00"));
        expectedResult.setBillDeductAmountMin(new BigDecimal("0.00"));
        expectedResult.setBillDeductAmountMax(new BigDecimal("0.00"));
        final DeductLoanModel deductLoanModel = new DeductLoanModel();
        deductLoanModel.setLoanNo("loanNo");
        deductLoanModel.setOrderDeductAmount(new BigDecimal("0.00"));
        expectedResult.setLoans(Arrays.asList(deductLoanModel));
        final DeductCardModel deductCardModel = new DeductCardModel();
        expectedResult.setCards(Arrays.asList(deductCardModel));

        // Configure CaseInfoRepository.queryByUidAndTenantCode(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
        when(mockCaseInfoRepository.queryByUidAndTenantCode("uid", "selectTenantCode")).thenReturn(caseInfo);

        when(mockLoanInfoRepository.findLoanNoByCaseNumber("caseNumber")).thenReturn(Arrays.asList("value"));
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(0L)).thenReturn("operatorUserName");
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEDUCTION_LIMITS, null)).thenReturn("1");

        // Configure CollectionChannelFeignClient.getDeductManualSingleFrontData(...).
        final DeductSingleManualFrontDataReq deductSingleManualFrontDataReq = new DeductSingleManualFrontDataReq();
        deductSingleManualFrontDataReq.setTenantCode("selectTenantCode");
        deductSingleManualFrontDataReq.setOperatorId(0L);
        deductSingleManualFrontDataReq.setOperatorName("operatorUserName");
        deductSingleManualFrontDataReq.setUid("uid");
        final DeductLoanReq deductLoanReq = new DeductLoanReq();
        deductLoanReq.setLoanNo("loanNo");
        deductLoanReq.setOrderDeductAmount(new BigDecimal("0.00"));
        deductSingleManualFrontDataReq.setLoans(Arrays.asList(deductLoanReq));
        deductSingleManualFrontDataReq.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductSingleManualFrontDataReq.setOSystemUserName("operatorUserName");
        deductSingleManualFrontDataReq.setDeductNumberLimit(0);
//        when(mockCollectionChannelFeignClient.getDeductManualSingleFrontData(
//                deductSingleManualFrontDataReq)).thenReturn(null);

        DeductSingleManualFrontDataRequest req = new DeductSingleManualFrontDataRequest();
        req.setUid("uid");
        req.setDeductType("O");

        // Run the test
        deductServiceUnderTest.getDeductManualSingleFrontData(req, userModel);
    }

    @Test
    public void testGetDeductManualSingleFrontData_ModelMapperReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductSingleManualDataResponse expectedResult = new DeductSingleManualDataResponse();
        expectedResult.setCaseNumber("caseNumber");
        expectedResult.setCustomerName("customerName");
        expectedResult.setExternalCaseNumber("externalCaseNumber");
        expectedResult.setOrderDeductAmountMin(new BigDecimal("0.00"));
        expectedResult.setOrderDeductAmountMax(new BigDecimal("0.00"));
        expectedResult.setBillDeductAmountMin(new BigDecimal("0.00"));
        expectedResult.setBillDeductAmountMax(new BigDecimal("0.00"));
        final DeductLoanModel deductLoanModel = new DeductLoanModel();
        deductLoanModel.setLoanNo("loanNo");
        deductLoanModel.setOrderDeductAmount(new BigDecimal("0.00"));
        expectedResult.setLoans(Arrays.asList(deductLoanModel));
        final DeductCardModel deductCardModel = new DeductCardModel();
        expectedResult.setCards(Arrays.asList(deductCardModel));

        // Configure CaseInfoRepository.queryByUidAndTenantCode(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
        when(mockCaseInfoRepository.queryByUidAndTenantCode("uid", "selectTenantCode")).thenReturn(caseInfo);

        when(mockLoanInfoRepository.findLoanNoByCaseNumber("caseNumber")).thenReturn(Arrays.asList("value"));
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(0L)).thenReturn("operatorUserName");
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEDUCTION_LIMITS, null)).thenReturn("1");

        // Configure CollectionChannelFeignClient.getDeductManualSingleFrontData(...).
        final DeductSingleManualFrontDataResp deductSingleManualFrontDataResp = new DeductSingleManualFrontDataResp();
        deductSingleManualFrontDataResp.setResponseCode(0);
        deductSingleManualFrontDataResp.setResponseMsg("responseMsg");
        deductSingleManualFrontDataResp.setExternalCaseNumber("externalCaseNumber");
        deductSingleManualFrontDataResp.setOrderDeductAmountMin(new BigDecimal("0.00"));
        deductSingleManualFrontDataResp.setOrderDeductAmountMax(new BigDecimal("0.00"));
        deductSingleManualFrontDataResp.setBillDeductAmountMin(new BigDecimal("0.00"));
        deductSingleManualFrontDataResp.setBillDeductAmountMax(new BigDecimal("0.00"));
        final DeductLoanVO deductLoanVO = new DeductLoanVO();
        deductSingleManualFrontDataResp.setLoans(Arrays.asList(deductLoanVO));
        final DeductCardVO deductCardVO = new DeductCardVO();
        deductSingleManualFrontDataResp.setCards(Arrays.asList(deductCardVO));
        final DeductSingleManualFrontDataReq deductSingleManualFrontDataReq = new DeductSingleManualFrontDataReq();
        deductSingleManualFrontDataReq.setTenantCode("selectTenantCode");
        deductSingleManualFrontDataReq.setOperatorId(0L);
        deductSingleManualFrontDataReq.setOperatorName("operatorUserName");
        deductSingleManualFrontDataReq.setUid("uid");
        final DeductLoanReq deductLoanReq = new DeductLoanReq();
        deductLoanReq.setLoanNo("loanNo");
        deductLoanReq.setOrderDeductAmount(new BigDecimal("0.00"));
        deductSingleManualFrontDataReq.setLoans(Arrays.asList(deductLoanReq));
        deductSingleManualFrontDataReq.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductSingleManualFrontDataReq.setOSystemUserName("operatorUserName");
        deductSingleManualFrontDataReq.setDeductNumberLimit(0);
//        when(mockCollectionChannelFeignClient.getDeductManualSingleFrontData(
//                deductSingleManualFrontDataReq)).thenReturn(deductSingleManualFrontDataResp);

        // Configure ModelMapper.map(...).
        final DeductLoanVO deductLoanVO1 = new DeductLoanVO();
        deductLoanVO1.setLoanNo("loanNo");
        deductLoanVO1.setOrderDeductAmountMin(new BigDecimal("0.00"));
        deductLoanVO1.setOrderDeductAmountMax(new BigDecimal("0.00"));
        deductLoanVO1.setIsDefaultSelect("isDefaultSelect");
        deductLoanVO1.setDeductType("deductType");
        final List<DeductLoanVO> source = Arrays.asList(deductLoanVO1);
//        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(Collections.emptyList());

        DeductSingleManualFrontDataRequest req = new DeductSingleManualFrontDataRequest();
        req.setUid("uid");
        req.setDeductType("O");

        // Run the test
        deductServiceUnderTest.getDeductManualSingleFrontData(req, userModel);
    }

    @Test(expected = CjjClientException.class)
    public void testDeductTrialBySingleManual() {
        // Setup
        final DeductSingleManualTrialRequest request = new DeductSingleManualTrialRequest();
        request.setUid("uid");
        final DeductLoanModel deductLoanModel = new DeductLoanModel();
        deductLoanModel.setLoanNo("loanNo");
        deductLoanModel.setOrderDeductAmount(new BigDecimal("0.00"));
        deductLoanModel.setOrderDeductAmountMin(new BigDecimal("0.00"));
        request.setLoans(Arrays.asList(deductLoanModel));

        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductSingleManualTrialResponse expectedResult = new DeductSingleManualTrialResponse();
        final DeductLoanModel deductLoanModel1 = new DeductLoanModel();
        deductLoanModel1.setLoanNo("loanNo");
        deductLoanModel1.setOrderDeductAmount(new BigDecimal("0.00"));
        deductLoanModel1.setOrderDeductAmountMin(new BigDecimal("0.00"));
        deductLoanModel1.setOrderDeductAmountMax(new BigDecimal("0.00"));
        expectedResult.setLoans(Arrays.asList(deductLoanModel1));

        when(mockLoanInfoRepository.findLoanNoByUid("uid")).thenReturn(Arrays.asList("loanNo"));


        // Configure ModelMapper.map(...).
        final DeductLoanModel deductLoanModel2 = new DeductLoanModel();
        deductLoanModel2.setLoanNo("loanNo");
        deductLoanModel2.setOrderDeductAmount(new BigDecimal("0.00"));
        deductLoanModel2.setOrderDeductAmountMin(new BigDecimal("0.00"));
        deductLoanModel2.setOrderDeductAmountMax(new BigDecimal("0.00"));
        deductLoanModel2.setIsDefaultSelect("isDefaultSelect");
        final List<DeductLoanModel> deductLoanModels = Arrays.asList(deductLoanModel2);
        final DeductLoanVO deductLoanVO1 = new DeductLoanVO();
        deductLoanVO1.setLoanNo("loanNo");
        deductLoanVO1.setOrderDeductAmountMin(new BigDecimal("0.00"));
        deductLoanVO1.setOrderDeductAmountMax(new BigDecimal("0.00"));
        deductLoanVO1.setIsDefaultSelect("isDefaultSelect");
        deductLoanVO1.setDeductType("deductType");
        final List<DeductLoanVO> source = Arrays.asList(deductLoanVO1);
//        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(deductLoanModels);

        // Run the test
        deductServiceUnderTest.deductTrialBySingleManual(request,
                userModel);
    }

    @Test(expected = CjjClientException.class)
    public void testDeductTrialBySingleManual_CollectionChannelFeignClientReturnsNull() {
        // Setup
        final DeductSingleManualTrialRequest request = new DeductSingleManualTrialRequest();
        request.setUid("uid");
        final DeductLoanModel deductLoanModel = new DeductLoanModel();
        deductLoanModel.setLoanNo("loanNo");
        deductLoanModel.setOrderDeductAmount(new BigDecimal("0.00"));
        deductLoanModel.setOrderDeductAmountMin(new BigDecimal("0.00"));
        request.setLoans(Arrays.asList(deductLoanModel));

        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockLoanInfoRepository.findLoanNoByUid("uid")).thenReturn(Arrays.asList("value"));

        // Configure CollectionChannelFeignClient.deductTrialBySingleManual(...).
        final DeductSingleManualTrialReq deductSingleManualTrialReq = new DeductSingleManualTrialReq();
        deductSingleManualTrialReq.setTenantCode("selectTenantCode");
        deductSingleManualTrialReq.setOperatorId(0L);
        deductSingleManualTrialReq.setOperatorName("operatorUserName");
        deductSingleManualTrialReq.setUid("uid");
        final DeductLoanReq deductLoanReq = new DeductLoanReq();
        deductLoanReq.setLoanNo("loanNo");
        deductLoanReq.setOrderDeductAmount(new BigDecimal("0.00"));
        deductSingleManualTrialReq.setLoans(Arrays.asList(deductLoanReq));
        deductSingleManualTrialReq.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        when(mockCollectionChannelFeignClient.deductTrialBySingleManual(deductSingleManualTrialReq)).thenReturn(null);

        // Run the test
        deductServiceUnderTest.deductTrialBySingleManual(request, userModel);
    }

    @Test(expected = CjjServerException.class)
    public void testTryDeductBySingleManual() {
        // Setup
        final DeductSingleManualRequest request = new DeductSingleManualRequest();
        request.setUid("uid");
        request.setCardId("cardId");
        request.setOrderDeductAmount(new BigDecimal("0.00"));
        request.setBillDeductAmount(new BigDecimal("0.00"));
        request.setCustomerRequirement("customerRequirement");
        final DeductLoanModel deductLoanModel = new DeductLoanModel();
        deductLoanModel.setLoanNo("loanNo");
        deductLoanModel.setOrderDeductAmount(new BigDecimal("0.00"));
        request.setLoans(Arrays.asList(deductLoanModel));

        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.PROCESSING_TIME_MANUAL_DEDUCT, null)).thenReturn("00:00-23:59");

        // Configure CaseInfoRepository.queryByUidAndTenantCode(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
        when(mockCaseInfoRepository.queryByUidAndTenantCode("uid", "selectTenantCode")).thenReturn(caseInfo);

        when(mockLoanInfoRepository.findLoanNoByUid("uid")).thenReturn(Arrays.asList("loanNo"));
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(0L)).thenReturn("operatorUserName");
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEDUCTION_LIMITS, null)).thenReturn("1");
        when(mockDistributedLock.tryLock(DistributedLockConstant.DEDUCT_SINGLE_MANUAL_LOCK + "uid")).thenReturn(true);

        // Configure CollectionChannelFeignClient.deductBySingleManual(...).
        final DeductSingleManualResp deductSingleManualResp = new DeductSingleManualResp();
        deductSingleManualResp.setResponseCode(0);
        deductSingleManualResp.setResponseMsg("responseMsg");
        final DeductSingleManualReq deductSingleManualReq = new DeductSingleManualReq();
        deductSingleManualReq.setTenantCode("selectTenantCode");
        deductSingleManualReq.setOperatorId(0L);
        deductSingleManualReq.setOperatorName("operatorUserName");
        deductSingleManualReq.setUid("uid");
        final DeductLoanReq deductLoanReq = new DeductLoanReq();
        deductLoanReq.setLoanNo("loanNo");
        deductLoanReq.setOrderDeductAmount(new BigDecimal("0.00"));
        deductSingleManualReq.setLoans(Arrays.asList(deductLoanReq));
        deductSingleManualReq.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductSingleManualReq.setCaseNumber("caseNumber");
        deductSingleManualReq.setCustomerName("customerName");
        deductSingleManualReq.setCardId("cardId");
        deductSingleManualReq.setOrderDeductAmount(new BigDecimal("0.00"));
        deductSingleManualReq.setBillDeductAmount(new BigDecimal("0.00"));
        deductSingleManualReq.setCustomerRequirement("customerRequirement");
        deductSingleManualReq.setOSystemUserName("operatorUserName");
        deductSingleManualReq.setDeductNumberLimit(0);
//        when(mockCollectionChannelFeignClient.deductBySingleManual(deductSingleManualReq))
//                .thenReturn(deductSingleManualResp);

        DeductSingleManualReq req = new DeductSingleManualReq();
        when(mockModelMapper.map(request, DeductSingleManualReq.class)).thenReturn(req);

        // Run the test
        deductServiceUnderTest.tryDeductBySingleManual(request, userModel);

        // Verify the results
        verify(mockDistributedLock).unlock("key");
    }

    @Test(expected = CjjClientException.class)
    public void testTryDeductBySingleManual_CaseInfoRepositoryReturnsNull() {
        // Setup
        final DeductSingleManualRequest request = new DeductSingleManualRequest();
        request.setUid("uid");
        request.setCardId("cardId");
        request.setOrderDeductAmount(new BigDecimal("0.00"));
        request.setBillDeductAmount(new BigDecimal("0.00"));
        request.setCustomerRequirement("customerRequirement");
        final DeductLoanModel deductLoanModel = new DeductLoanModel();
        deductLoanModel.setLoanNo("loanNo");
        deductLoanModel.setOrderDeductAmount(new BigDecimal("0.00"));
        request.setLoans(Arrays.asList(deductLoanModel));

        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
//        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.PROCESSING_TIME_STRATEGIC_DEDUCT, null)).thenReturn("00:00-23:59");
//        when(mockCaseInfoRepository.queryByUidAndTenantCode("uid", "selectTenantCode")).thenReturn(null);

        // Run the test
        deductServiceUnderTest.tryDeductBySingleManual(request, userModel);
    }

    @Test(expected = CjjClientException.class)
    public void testTryDeductBySingleManual_DistributedLockTryLockReturnsFalse() {
        // Setup
        final DeductSingleManualRequest request = new DeductSingleManualRequest();
        request.setUid("uid");
        request.setCardId("cardId");
        request.setOrderDeductAmount(new BigDecimal("0.00"));
        request.setBillDeductAmount(new BigDecimal("0.00"));
        request.setCustomerRequirement("customerRequirement");
        final DeductLoanModel deductLoanModel = new DeductLoanModel();
        deductLoanModel.setLoanNo("loanNo");
        deductLoanModel.setOrderDeductAmount(new BigDecimal("0.00"));
        request.setLoans(Arrays.asList(deductLoanModel));

        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
//        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.PROCESSING_TIME_STRATEGIC_DEDUCT, null)).thenReturn("00:00-23:59");

        // Configure CaseInfoRepository.queryByUidAndTenantCode(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
//        when(mockCaseInfoRepository.queryByUidAndTenantCode("uid", "selectTenantCode")).thenReturn(caseInfo);

//        when(mockLoanInfoRepository.findLoanNoByUid("uid")).thenReturn(Arrays.asList("value"));
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(0L)).thenReturn("operatorUserName");
//        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEDUCTION_LIMITS, null)).thenReturn("1");
//        when(mockDistributedLock.tryLock("key")).thenReturn(false);

        // Run the test
        deductServiceUnderTest.tryDeductBySingleManual(request, userModel);
    }

    @Test(expected = CjjServerException.class)
    public void testTryDeductBySingleManual_CollectionChannelFeignClientReturnsNull() {
        // Setup
        final DeductSingleManualRequest request = new DeductSingleManualRequest();
        request.setUid("uid");
        request.setCardId("cardId");
        request.setOrderDeductAmount(new BigDecimal("0.00"));
        request.setBillDeductAmount(new BigDecimal("0.00"));
        request.setCustomerRequirement("customerRequirement");
        final DeductLoanModel deductLoanModel = new DeductLoanModel();
        deductLoanModel.setLoanNo("loanNo");
        deductLoanModel.setOrderDeductAmount(new BigDecimal("0.00"));
        request.setLoans(Arrays.asList(deductLoanModel));

        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.PROCESSING_TIME_MANUAL_DEDUCT, null)).thenReturn("00:00-23:59");

        // Configure CaseInfoRepository.queryByUidAndTenantCode(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setCustomerName("customerName");
        when(mockCaseInfoRepository.queryByUidAndTenantCode("uid", "selectTenantCode")).thenReturn(caseInfo);

        when(mockLoanInfoRepository.findLoanNoByUid("uid")).thenReturn(Arrays.asList("loanNo"));
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(0L)).thenReturn("operatorUserName");
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEDUCTION_LIMITS, null)).thenReturn("1");
        when(mockDistributedLock.tryLock(DistributedLockConstant.DEDUCT_SINGLE_MANUAL_LOCK + "uid")).thenReturn(true);

        // Configure CollectionChannelFeignClient.deductBySingleManual(...).
        final DeductSingleManualReq deductSingleManualReq = new DeductSingleManualReq();
        deductSingleManualReq.setTenantCode("selectTenantCode");
        deductSingleManualReq.setOperatorId(0L);
        deductSingleManualReq.setOperatorName("operatorUserName");
        deductSingleManualReq.setUid("uid");
        final DeductLoanReq deductLoanReq = new DeductLoanReq();
        deductLoanReq.setLoanNo("loanNo");
        deductLoanReq.setOrderDeductAmount(new BigDecimal("0.00"));
        deductSingleManualReq.setLoans(Arrays.asList(deductLoanReq));
        deductSingleManualReq.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductSingleManualReq.setCaseNumber("caseNumber");
        deductSingleManualReq.setCustomerName("customerName");
        deductSingleManualReq.setCardId("cardId");
        deductSingleManualReq.setOrderDeductAmount(new BigDecimal("0.00"));
        deductSingleManualReq.setBillDeductAmount(new BigDecimal("0.00"));
        deductSingleManualReq.setCustomerRequirement("customerRequirement");
        deductSingleManualReq.setOSystemUserName("operatorUserName");
        deductSingleManualReq.setDeductNumberLimit(0);
//        when(mockCollectionChannelFeignClient.deductBySingleManual(deductSingleManualReq)).thenReturn(null);

        DeductSingleManualReq req = new DeductSingleManualReq();
        when(mockModelMapper.map(request, DeductSingleManualReq.class)).thenReturn(req);

        // Run the test
        deductServiceUnderTest.tryDeductBySingleManual(request, userModel);
    }

    @Test
    public void testGetDeductRecordList() {
        // Setup
        final DeductRecordListRequest request = new DeductRecordListRequest();
        request.setCaseNumbers(Arrays.asList("value"));
        request.setCustomerName("customerName");
        request.setOperatorRealNames(Arrays.asList("value"));
        request.setDeductWay("deductWay");
        request.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setPage(0);
        request.setSize(0);

        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductRecordListResponse expectedResult = new DeductRecordListResponse();
        final DeductRecordListModel deductRecordListModel = new DeductRecordListModel();
        deductRecordListModel.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListModel.setCaseNumber("caseNumber");
        deductRecordListModel.setCustomerName("customerName");
        deductRecordListModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductWay("deductWay");
        deductRecordListModel.setOperatorRealName("operatorRealName");
        final DeductRecordDetailModel deductRecordDetailModel = new DeductRecordDetailModel();
        deductRecordDetailModel.setDeductNo("deductNo");
        deductRecordDetailModel.setLoanNo("loanNo");
        deductRecordDetailModel.setAssetBank("assetBank");
        deductRecordDetailModel.setCardNo("cardNo");
        deductRecordDetailModel.setBank("bank");
        deductRecordDetailModel.setChannel("channel");
        deductRecordDetailModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setBookedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductStatus("deductStatus");
        deductRecordListModel.setDetails(Arrays.asList(deductRecordDetailModel));
        expectedResult.setData(new PageImpl<>(Arrays.asList(deductRecordListModel)));

        Map<String, String> map = new HashMap<>();
        map.put("id", "1");
        map.put("deptId", "1");
//        when(mockUserRepository.queryByIdList(Arrays.asList(0L))).thenReturn(Arrays.asList(map));
//        when(mockUserRepository.queryByIdAndRealNameList(Arrays.asList(0L), Arrays.asList("value")))
//                .thenReturn(Arrays.asList(map));
//        when(mockDepartmentRepository.queryIdByIdAndDeptType(Arrays.asList(0L), "name")).thenReturn(Arrays.asList(0L));
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));

        // Configure CollectionChannelFeignClient.getDeductRecordList(...).
        final DeductRecordListResp deductRecordListResp = new DeductRecordListResp();
        deductRecordListResp.setResponseCode(0);
        deductRecordListResp.setResponseMsg("responseMsg");
        deductRecordListResp.setTotal(0L);
        deductRecordListResp.setData(Arrays.asList());
        final DeductRecordListReq deductRecordListReq = new DeductRecordListReq();
        deductRecordListReq.setTenantCode("selectTenantCode");
        deductRecordListReq.setOperatorId(0L);
        deductRecordListReq.setOperatorName("operatorUserName");
        deductRecordListReq.setPageNum(0);
        deductRecordListReq.setPageSize(0);
        deductRecordListReq.setCaseNumbers(Arrays.asList("value"));
        deductRecordListReq.setCustomerName("customerName");
        deductRecordListReq.setDeductWay("deductWay");
        deductRecordListReq.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setOSystemUserNames(Arrays.asList("value"));
        deductRecordListReq.setOperatorIds(Arrays.asList(0L));
        deductRecordListReq.setOperatorNames(Arrays.asList("value"));
//        when(mockCollectionChannelFeignClient.getDeductRecordList(deductRecordListReq))
//                .thenReturn(deductRecordListResp);

//        when(mockUserRepository.queryByUserNameList(Arrays.asList("value"))).thenReturn(Arrays.asList(new HashMap<>()));

        // Run the test
        deductServiceUnderTest.getDeductRecordList(request, userModel);
    }

    @Test
    public void testGetDeductRecordList_UserRepositoryQueryByIdListReturnsNoItems() {
        // Setup
        final DeductRecordListRequest request = new DeductRecordListRequest();
        request.setCaseNumbers(Arrays.asList("value"));
        request.setCustomerName("customerName");
        request.setOperatorRealNames(Arrays.asList("value"));
        request.setDeductWay("deductWay");
        request.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setPage(0);
        request.setSize(0);

        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductRecordListResponse expectedResult = new DeductRecordListResponse();
        final DeductRecordListModel deductRecordListModel = new DeductRecordListModel();
        deductRecordListModel.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListModel.setCaseNumber("caseNumber");
        deductRecordListModel.setCustomerName("customerName");
        deductRecordListModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductWay("deductWay");
        deductRecordListModel.setOperatorRealName("operatorRealName");
        final DeductRecordDetailModel deductRecordDetailModel = new DeductRecordDetailModel();
        deductRecordDetailModel.setDeductNo("deductNo");
        deductRecordDetailModel.setLoanNo("loanNo");
        deductRecordDetailModel.setAssetBank("assetBank");
        deductRecordDetailModel.setCardNo("cardNo");
        deductRecordDetailModel.setBank("bank");
        deductRecordDetailModel.setChannel("channel");
        deductRecordDetailModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setBookedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductStatus("deductStatus");
        deductRecordListModel.setDetails(Arrays.asList(deductRecordDetailModel));
        expectedResult.setData(new PageImpl<>(Arrays.asList(deductRecordListModel)));

//        when(mockUserRepository.queryByIdList(Arrays.asList(0L))).thenReturn(Collections.emptyList());
//        when(mockDepartmentRepository.queryIdByIdAndDeptType(Arrays.asList(0L), "name")).thenReturn(Arrays.asList(0L));
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));

        // Configure CollectionChannelFeignClient.getDeductRecordList(...).
        final DeductRecordListResp deductRecordListResp = new DeductRecordListResp();
        deductRecordListResp.setResponseCode(0);
        deductRecordListResp.setResponseMsg("responseMsg");
        deductRecordListResp.setTotal(0L);
        deductRecordListResp.setData(Arrays.asList());
        final DeductRecordListReq deductRecordListReq = new DeductRecordListReq();
        deductRecordListReq.setTenantCode("selectTenantCode");
        deductRecordListReq.setOperatorId(0L);
        deductRecordListReq.setOperatorName("operatorUserName");
        deductRecordListReq.setPageNum(0);
        deductRecordListReq.setPageSize(0);
        deductRecordListReq.setCaseNumbers(Arrays.asList("value"));
        deductRecordListReq.setCustomerName("customerName");
        deductRecordListReq.setDeductWay("deductWay");
        deductRecordListReq.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setOSystemUserNames(Arrays.asList("value"));
        deductRecordListReq.setOperatorIds(Arrays.asList(0L));
        deductRecordListReq.setOperatorNames(Arrays.asList("value"));
//        when(mockCollectionChannelFeignClient.getDeductRecordList(deductRecordListReq))
//                .thenReturn(deductRecordListResp);

//        when(mockUserRepository.queryByUserNameList(Arrays.asList("value"))).thenReturn(Arrays.asList(new HashMap<>()));

        // Run the test
        deductServiceUnderTest.getDeductRecordList(request, userModel);
    }

    @Test
    public void testGetDeductRecordList_UserRepositoryQueryByIdAndRealNameListReturnsNoItems() {
        // Setup
        final DeductRecordListRequest request = new DeductRecordListRequest();
        request.setCaseNumbers(Arrays.asList("value"));
        request.setCustomerName("customerName");
        request.setOperatorRealNames(Arrays.asList("value"));
        request.setDeductWay("deductWay");
        request.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setPage(0);
        request.setSize(0);

        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductRecordListResponse expectedResult = new DeductRecordListResponse();
        final DeductRecordListModel deductRecordListModel = new DeductRecordListModel();
        deductRecordListModel.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListModel.setCaseNumber("caseNumber");
        deductRecordListModel.setCustomerName("customerName");
        deductRecordListModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductWay("deductWay");
        deductRecordListModel.setOperatorRealName("operatorRealName");
        final DeductRecordDetailModel deductRecordDetailModel = new DeductRecordDetailModel();
        deductRecordDetailModel.setDeductNo("deductNo");
        deductRecordDetailModel.setLoanNo("loanNo");
        deductRecordDetailModel.setAssetBank("assetBank");
        deductRecordDetailModel.setCardNo("cardNo");
        deductRecordDetailModel.setBank("bank");
        deductRecordDetailModel.setChannel("channel");
        deductRecordDetailModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setBookedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductStatus("deductStatus");
        deductRecordListModel.setDetails(Arrays.asList(deductRecordDetailModel));
        expectedResult.setData(new PageImpl<>(Arrays.asList(deductRecordListModel)));

//        when(mockUserRepository.queryByIdAndRealNameList(Arrays.asList(0L), Arrays.asList("value")))
//                .thenReturn(Collections.emptyList());
//        when(mockDepartmentRepository.queryIdByIdAndDeptType(Arrays.asList(0L), "name")).thenReturn(Arrays.asList(0L));
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));

        // Configure CollectionChannelFeignClient.getDeductRecordList(...).
        final DeductRecordListResp deductRecordListResp = new DeductRecordListResp();
        deductRecordListResp.setResponseCode(0);
        deductRecordListResp.setResponseMsg("responseMsg");
        deductRecordListResp.setTotal(0L);
        deductRecordListResp.setData(Arrays.asList());
        final DeductRecordListReq deductRecordListReq = new DeductRecordListReq();
        deductRecordListReq.setTenantCode("selectTenantCode");
        deductRecordListReq.setOperatorId(0L);
        deductRecordListReq.setOperatorName("operatorUserName");
        deductRecordListReq.setPageNum(0);
        deductRecordListReq.setPageSize(0);
        deductRecordListReq.setCaseNumbers(Arrays.asList("value"));
        deductRecordListReq.setCustomerName("customerName");
        deductRecordListReq.setDeductWay("deductWay");
        deductRecordListReq.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setOSystemUserNames(Arrays.asList("value"));
        deductRecordListReq.setOperatorIds(Arrays.asList(0L));
        deductRecordListReq.setOperatorNames(Arrays.asList("value"));
//        when(mockCollectionChannelFeignClient.getDeductRecordList(deductRecordListReq))
//                .thenReturn(deductRecordListResp);

//        when(mockUserRepository.queryByUserNameList(Arrays.asList("value"))).thenReturn(Arrays.asList(new HashMap<>()));

        // Run the test
        deductServiceUnderTest.getDeductRecordList(request, userModel);
    }

    @Test
    public void testGetDeductRecordList_DepartmentRepositoryQueryIdByIdAndDeptTypeReturnsNoItems() {
        // Setup
        final DeductRecordListRequest request = new DeductRecordListRequest();
        request.setCaseNumbers(Arrays.asList("value"));
        request.setCustomerName("customerName");
        request.setOperatorRealNames(Arrays.asList("value"));
        request.setDeductWay("deductWay");
        request.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setPage(0);
        request.setSize(0);

        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductRecordListResponse expectedResult = new DeductRecordListResponse();
        final DeductRecordListModel deductRecordListModel = new DeductRecordListModel();
        deductRecordListModel.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListModel.setCaseNumber("caseNumber");
        deductRecordListModel.setCustomerName("customerName");
        deductRecordListModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductWay("deductWay");
        deductRecordListModel.setOperatorRealName("operatorRealName");
        final DeductRecordDetailModel deductRecordDetailModel = new DeductRecordDetailModel();
        deductRecordDetailModel.setDeductNo("deductNo");
        deductRecordDetailModel.setLoanNo("loanNo");
        deductRecordDetailModel.setAssetBank("assetBank");
        deductRecordDetailModel.setCardNo("cardNo");
        deductRecordDetailModel.setBank("bank");
        deductRecordDetailModel.setChannel("channel");
        deductRecordDetailModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setBookedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductStatus("deductStatus");
        deductRecordListModel.setDetails(Arrays.asList(deductRecordDetailModel));
        expectedResult.setData(new PageImpl<>(Arrays.asList(deductRecordListModel)));

//        when(mockUserRepository.queryByIdList(Arrays.asList(0L))).thenReturn(Arrays.asList(new HashMap<>()));
//        when(mockDepartmentRepository.queryIdByIdAndDeptType(Arrays.asList(0L), "name"))
//                .thenReturn(Collections.emptyList());
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));

        // Configure CollectionChannelFeignClient.getDeductRecordList(...).
        final DeductRecordListResp deductRecordListResp = new DeductRecordListResp();
        deductRecordListResp.setResponseCode(0);
        deductRecordListResp.setResponseMsg("responseMsg");
        deductRecordListResp.setTotal(0L);
        deductRecordListResp.setData(Arrays.asList());
        final DeductRecordListReq deductRecordListReq = new DeductRecordListReq();
        deductRecordListReq.setTenantCode("selectTenantCode");
        deductRecordListReq.setOperatorId(0L);
        deductRecordListReq.setOperatorName("operatorUserName");
        deductRecordListReq.setPageNum(0);
        deductRecordListReq.setPageSize(0);
        deductRecordListReq.setCaseNumbers(Arrays.asList("value"));
        deductRecordListReq.setCustomerName("customerName");
        deductRecordListReq.setDeductWay("deductWay");
        deductRecordListReq.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setOSystemUserNames(Arrays.asList("value"));
        deductRecordListReq.setOperatorIds(Arrays.asList(0L));
        deductRecordListReq.setOperatorNames(Arrays.asList("value"));
//        when(mockCollectionChannelFeignClient.getDeductRecordList(deductRecordListReq))
//                .thenReturn(deductRecordListResp);

//        when(mockUserRepository.queryByUserNameList(Arrays.asList("value"))).thenReturn(Arrays.asList(new HashMap<>()));

        // Run the test
        deductServiceUnderTest.getDeductRecordList(request, userModel);
    }

    @Test
    public void testGetDeductRecordList_DepartmentRepositoryQueryDeptOwnerUserNameByIdReturnsNoItems() {
        // Setup
        final DeductRecordListRequest request = new DeductRecordListRequest();
        request.setCaseNumbers(Arrays.asList("value"));
        request.setCustomerName("customerName");
        request.setOperatorRealNames(Arrays.asList("value"));
        request.setDeductWay("deductWay");
        request.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setPage(0);
        request.setSize(0);

        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductRecordListResponse expectedResult = new DeductRecordListResponse();
        final DeductRecordListModel deductRecordListModel = new DeductRecordListModel();
        deductRecordListModel.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListModel.setCaseNumber("caseNumber");
        deductRecordListModel.setCustomerName("customerName");
        deductRecordListModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductWay("deductWay");
        deductRecordListModel.setOperatorRealName("operatorRealName");
        final DeductRecordDetailModel deductRecordDetailModel = new DeductRecordDetailModel();
        deductRecordDetailModel.setDeductNo("deductNo");
        deductRecordDetailModel.setLoanNo("loanNo");
        deductRecordDetailModel.setAssetBank("assetBank");
        deductRecordDetailModel.setCardNo("cardNo");
        deductRecordDetailModel.setBank("bank");
        deductRecordDetailModel.setChannel("channel");
        deductRecordDetailModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setBookedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductStatus("deductStatus");
        deductRecordListModel.setDetails(Arrays.asList(deductRecordDetailModel));
        expectedResult.setData(new PageImpl<>(Arrays.asList(deductRecordListModel)));

//        when(mockUserRepository.queryByIdList(Arrays.asList(0L))).thenReturn(Arrays.asList(new HashMap<>()));
//        when(mockDepartmentRepository.queryIdByIdAndDeptType(Arrays.asList(0L), "name")).thenReturn(Arrays.asList(0L));
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(Arrays.asList(0L)))
//                .thenReturn(Collections.emptyList());

        // Configure CollectionChannelFeignClient.getDeductRecordList(...).
        final DeductRecordListResp deductRecordListResp = new DeductRecordListResp();
        deductRecordListResp.setResponseCode(0);
        deductRecordListResp.setResponseMsg("responseMsg");
        deductRecordListResp.setTotal(0L);
        deductRecordListResp.setData(Arrays.asList());
        final DeductRecordListReq deductRecordListReq = new DeductRecordListReq();
        deductRecordListReq.setTenantCode("selectTenantCode");
        deductRecordListReq.setOperatorId(0L);
        deductRecordListReq.setOperatorName("operatorUserName");
        deductRecordListReq.setPageNum(0);
        deductRecordListReq.setPageSize(0);
        deductRecordListReq.setCaseNumbers(Arrays.asList("value"));
        deductRecordListReq.setCustomerName("customerName");
        deductRecordListReq.setDeductWay("deductWay");
        deductRecordListReq.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setOSystemUserNames(Arrays.asList("value"));
        deductRecordListReq.setOperatorIds(Arrays.asList(0L));
        deductRecordListReq.setOperatorNames(Arrays.asList("value"));
//        when(mockCollectionChannelFeignClient.getDeductRecordList(deductRecordListReq))
//                .thenReturn(deductRecordListResp);

//        when(mockUserRepository.queryByUserNameList(Arrays.asList("value"))).thenReturn(Arrays.asList(new HashMap<>()));

        // Run the test
        deductServiceUnderTest.getDeductRecordList(request, userModel);
    }

    @Test
    public void testGetDeductRecordList_CollectionChannelFeignClientReturnsNull() {
        // Setup
        final DeductRecordListRequest request = new DeductRecordListRequest();
        request.setCaseNumbers(Arrays.asList("value"));
        request.setCustomerName("customerName");
        request.setOperatorRealNames(Arrays.asList("value"));
        request.setDeductWay("deductWay");
        request.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setPage(0);
        request.setSize(0);

        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductRecordListResponse expectedResult = new DeductRecordListResponse();
        final DeductRecordListModel deductRecordListModel = new DeductRecordListModel();
        deductRecordListModel.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListModel.setCaseNumber("caseNumber");
        deductRecordListModel.setCustomerName("customerName");
        deductRecordListModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductWay("deductWay");
        deductRecordListModel.setOperatorRealName("operatorRealName");
        final DeductRecordDetailModel deductRecordDetailModel = new DeductRecordDetailModel();
        deductRecordDetailModel.setDeductNo("deductNo");
        deductRecordDetailModel.setLoanNo("loanNo");
        deductRecordDetailModel.setAssetBank("assetBank");
        deductRecordDetailModel.setCardNo("cardNo");
        deductRecordDetailModel.setBank("bank");
        deductRecordDetailModel.setChannel("channel");
        deductRecordDetailModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setBookedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductStatus("deductStatus");
        deductRecordListModel.setDetails(Arrays.asList(deductRecordDetailModel));
        expectedResult.setData(new PageImpl<>(Arrays.asList(deductRecordListModel)));

//        when(mockUserRepository.queryByIdList(Arrays.asList(0L))).thenReturn(Arrays.asList(new HashMap<>()));
//        when(mockDepartmentRepository.queryIdByIdAndDeptType(Arrays.asList(0L), "name")).thenReturn(Arrays.asList(0L));
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));

        // Configure CollectionChannelFeignClient.getDeductRecordList(...).
        final DeductRecordListReq deductRecordListReq = new DeductRecordListReq();
        deductRecordListReq.setTenantCode("selectTenantCode");
        deductRecordListReq.setOperatorId(0L);
        deductRecordListReq.setOperatorName("operatorUserName");
        deductRecordListReq.setPageNum(0);
        deductRecordListReq.setPageSize(0);
        deductRecordListReq.setCaseNumbers(Arrays.asList("value"));
        deductRecordListReq.setCustomerName("customerName");
        deductRecordListReq.setDeductWay("deductWay");
        deductRecordListReq.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setOSystemUserNames(Arrays.asList("value"));
        deductRecordListReq.setOperatorIds(Arrays.asList(0L));
        deductRecordListReq.setOperatorNames(Arrays.asList("value"));
//        when(mockCollectionChannelFeignClient.getDeductRecordList(deductRecordListReq)).thenReturn(null);

        // Run the test
        deductServiceUnderTest.getDeductRecordList(request, userModel);
    }

    @Test
    public void testGetDeductRecordList_UserRepositoryQueryByUserNameListReturnsNoItems() {
        // Setup
        final DeductRecordListRequest request = new DeductRecordListRequest();
        request.setCaseNumbers(Arrays.asList("value"));
        request.setCustomerName("customerName");
        request.setOperatorRealNames(Arrays.asList("value"));
        request.setDeductWay("deductWay");
        request.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setPage(0);
        request.setSize(0);

        final UserModel userModel = UserModel.builder()
                .userName("operatorUserName")
                .realName("realName")
                .userId(0L)
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .deptAllUserId(Arrays.asList(0L))
                .selectTenantCode("selectTenantCode")
                .build();
        final DeductRecordListResponse expectedResult = new DeductRecordListResponse();
        final DeductRecordListModel deductRecordListModel = new DeductRecordListModel();
        deductRecordListModel.setDeductDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListModel.setCaseNumber("caseNumber");
        deductRecordListModel.setCustomerName("customerName");
        deductRecordListModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordListModel.setDeductWay("deductWay");
        deductRecordListModel.setOperatorRealName("operatorRealName");
        final DeductRecordDetailModel deductRecordDetailModel = new DeductRecordDetailModel();
        deductRecordDetailModel.setDeductNo("deductNo");
        deductRecordDetailModel.setLoanNo("loanNo");
        deductRecordDetailModel.setAssetBank("assetBank");
        deductRecordDetailModel.setCardNo("cardNo");
        deductRecordDetailModel.setBank("bank");
        deductRecordDetailModel.setChannel("channel");
        deductRecordDetailModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setBookedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductStatus("deductStatus");
        deductRecordListModel.setDetails(Arrays.asList(deductRecordDetailModel));
        expectedResult.setData(new PageImpl<>(Arrays.asList(deductRecordListModel)));

//        when(mockUserRepository.queryByIdList(Arrays.asList(0L))).thenReturn(Arrays.asList(new HashMap<>()));
//        when(mockDepartmentRepository.queryIdByIdAndDeptType(Arrays.asList(0L), "name")).thenReturn(Arrays.asList(0L));
//        when(mockDepartmentRepository.queryDeptOwnerUserNameById(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));

        // Configure CollectionChannelFeignClient.getDeductRecordList(...).
        final DeductRecordListResp deductRecordListResp = new DeductRecordListResp();
        deductRecordListResp.setResponseCode(0);
        deductRecordListResp.setResponseMsg("responseMsg");
        deductRecordListResp.setTotal(0L);
        deductRecordListResp.setData(Arrays.asList());
        final DeductRecordListReq deductRecordListReq = new DeductRecordListReq();
        deductRecordListReq.setTenantCode("selectTenantCode");
        deductRecordListReq.setOperatorId(0L);
        deductRecordListReq.setOperatorName("operatorUserName");
        deductRecordListReq.setPageNum(0);
        deductRecordListReq.setPageSize(0);
        deductRecordListReq.setCaseNumbers(Arrays.asList("value"));
        deductRecordListReq.setCustomerName("customerName");
        deductRecordListReq.setDeductWay("deductWay");
        deductRecordListReq.setDeductDateStart(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setDeductDateEnd(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordListReq.setOSystemUserNames(Arrays.asList("value"));
        deductRecordListReq.setOperatorIds(Arrays.asList(0L));
        deductRecordListReq.setOperatorNames(Arrays.asList("value"));
//        when(mockCollectionChannelFeignClient.getDeductRecordList(deductRecordListReq))
//                .thenReturn(deductRecordListResp);

//        when(mockUserRepository.queryByUserNameList(Arrays.asList("value"))).thenReturn(Collections.emptyList());

        // Run the test
        deductServiceUnderTest.getDeductRecordList(request, userModel);
    }

    @Test
    public void testAssembleDeductRecordDetailList() {
        // Setup
        final DeductRecordDetailVO deductRecordDetailVO = new DeductRecordDetailVO();
        deductRecordDetailVO.setDeductNo("deductNo");
        deductRecordDetailVO.setLoanNo("loanNo");
        deductRecordDetailVO.setAssetBank("assetBank");
        deductRecordDetailVO.setCardNo("cardNo");
        deductRecordDetailVO.setBank("bank");
        deductRecordDetailVO.setChannel("channel");
        deductRecordDetailVO.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordDetailVO.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordDetailVO.setBookedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailVO.setDeductTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailVO.setDeductStatus("deductStatus");
        final List<DeductRecordDetailVO> deductRecordDetailVOList = Arrays.asList(deductRecordDetailVO);
        final DeductRecordDetailModel deductRecordDetailModel = new DeductRecordDetailModel();
        deductRecordDetailModel.setDeductNo("deductNo");
        deductRecordDetailModel.setLoanNo("loanNo");
        deductRecordDetailModel.setAssetBank("assetBank");
        deductRecordDetailModel.setCardNo("cardNo");
        deductRecordDetailModel.setBank("bank");
        deductRecordDetailModel.setChannel("channel");
        deductRecordDetailModel.setDeductExpectedAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setDeductSuccessAmount(new BigDecimal("0.00"));
        deductRecordDetailModel.setBookedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        deductRecordDetailModel.setDeductStatus("deductStatus");
        final List<DeductRecordDetailModel> expectedResult = Arrays.asList(deductRecordDetailModel);

        // Run the test
        final List<DeductRecordDetailModel> result = deductServiceUnderTest.assembleDeductRecordDetailList(
                deductRecordDetailVOList);

        // Verify the results
        assertEquals(expectedResult, result);
    }
}
