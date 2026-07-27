package cn.caijiajia.aresplus.application.service;

import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionBatchReqV2;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionBatchResp;
import cn.caijiajia.accountingoperation.feignclient.ManualDeductFeignClient;
import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.repository.caseinfo.CaseInfoRecordRepository;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.repository.deduct.ManualDeductRepository;
import cn.caijiajia.aresplus.application.repository.loaninfo.LoanInfoRepository;
import cn.caijiajia.aresplus.application.repository.system.SystemParamRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.deduct.DeductService;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.domain.bo.ManualDeductConfigBo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.deduct.DeductBatchManualFrontDataReq;
import cn.caijiajia.aresplus.dto.req.deduct.DeductBatchManualReq;
import cn.caijiajia.aresplus.dto.resp.deduct.DeductBatchManualFrontDataResp;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcManualDeductMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcManualDeduct;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DeductServiceTest {

    @Mock
    private ManualDeductFeignClient mockManualDeductFeignClient;
    @Mock
    private ManualDeductRepository mockManualDeductRepository;
    @Mock
    private ConstantConfigRepository mockConstantConfigRepository;
    @Mock
    private LoanInfoRepository mockLoanInfoRepository;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private SystemParamRepository mockSystemParamRepository;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private PlcManualDeductMapper mockPlcManualDeductMapper;
    @Mock
    private ThreadPoolTaskExecutor mockThreadPoolTaskExecutor;
    @Mock
    private Configs mockConfigs;
    @Mock
    private RedisTemplate<String, Object> mockJsonRedisTemplate;

    @InjectMocks
    private DeductService deductServiceUnderTest;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(deductServiceUnderTest, "deductionUri", "deductionUri");
    }

    @Test(expected = Exception.class)
    public void testGetDeductManualBatchFrontData() {
        // Setup
        Long caseCount = 10L;
        final DeductBatchManualFrontDataReq req = new DeductBatchManualFrontDataReq();
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .handCode("handCode")
                .selectTenantCode("selectTenantCode")
                .build();

        // Configure mockSystemParamRepository.getCodeAndValueMap(...).
        List<String> paramCodeList = Arrays.asList(Constants.PROCESSING_TIME_BATCH_DEDUCT, Constants.FULL_DEDUCTION_LIMITS,
                Constants.FULL_DEDUCTION_MIN_AMOUNT, Constants.FULL_DEDUCTION_MAX_AMOUNT);
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put(Constants.PROCESSING_TIME_BATCH_DEDUCT, "08:00-19:00");
        paramMap.put(Constants.FULL_DEDUCTION_LIMITS, "5");
        paramMap.put(Constants.FULL_DEDUCTION_MIN_AMOUNT, "10.00");
        paramMap.put(Constants.FULL_DEDUCTION_MAX_AMOUNT, "10000.00");
        when(mockSystemParamRepository.getCodeAndValueMap(paramCodeList)).thenReturn(paramMap);

        // Configure ManualDeductRepository.findByHandCodeAndManualDate(...).
        final PlcManualDeduct plcManualDeduct = new PlcManualDeduct();
        plcManualDeduct.setId(0L);
        plcManualDeduct.setHandCode("handCode");
        plcManualDeduct.setManualCount(0);
        plcManualDeduct.setManualDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcManualDeduct.setErrorMessage("errorMessage");
        plcManualDeduct.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        Date nowDate = DateUtils.getNowDate();
        when(mockManualDeductRepository.findByHandCodeAndManualDate(userModel.getHandCode(), nowDate)).thenReturn(plcManualDeduct);

        when(mockConstantConfigRepository.queryParamValueByCode("intervalMinutes")).thenReturn("1");

        when(mockCaseInfoRecordRepository.countCaseNumberByUserId(userModel.getUserId(), userModel.getSelectTenantCode())).thenReturn(caseCount);

        // Run the test
        final DeductBatchManualFrontDataResp result = deductServiceUnderTest.getDeductManualBatchFrontData(req,
                userModel);

        // Verify the results
        final DeductBatchManualFrontDataResp expectedResult = new DeductBatchManualFrontDataResp();
        expectedResult.setCaseCount(caseCount);
        expectedResult.setDeductionMinAmount(paramMap.get(Constants.FULL_DEDUCTION_MIN_AMOUNT));
        expectedResult.setDeductionMaxAmount(paramMap.get(Constants.FULL_DEDUCTION_MAX_AMOUNT));
        expectedResult.setDeductLimitLeftCount(Integer.parseInt(paramMap.get(Constants.FULL_DEDUCTION_LIMITS)) - plcManualDeduct.getManualCount());
        assertThat(result).isEqualTo(expectedResult);
    }

    @org.junit.Test(expected = Exception.class)
    public void testDeductBatchManualCheckAndSubmit() {
        // Setup
        Long caseCount = 1L;
        final DeductBatchManualReq req = new DeductBatchManualReq();
        req.setDeductAmount(new BigDecimal("10.00"));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .handCode("handCode")
                .selectTenantCode("selectTenantCode")
                .build();
        // Configure mockSystemParamRepository.getCodeAndValueMap(...).
        List<String> paramCodeList = Arrays.asList(Constants.PROCESSING_TIME_BATCH_DEDUCT, Constants.FULL_DEDUCTION_LIMITS,
                Constants.FULL_DEDUCTION_MIN_AMOUNT, Constants.FULL_DEDUCTION_MAX_AMOUNT);
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put(Constants.PROCESSING_TIME_BATCH_DEDUCT, "08:00-19:00");
        paramMap.put(Constants.FULL_DEDUCTION_LIMITS, "5");
        paramMap.put(Constants.FULL_DEDUCTION_MIN_AMOUNT, "10");
        paramMap.put(Constants.FULL_DEDUCTION_MAX_AMOUNT, "10000");
        when(mockSystemParamRepository.getCodeAndValueMap(paramCodeList)).thenReturn(paramMap);

        // Configure ManualDeductRepository.findByHandCodeAndManualDate(...).
        final PlcManualDeduct plcManualDeduct = new PlcManualDeduct();
        plcManualDeduct.setId(0L);
        plcManualDeduct.setHandCode("handCode");
        plcManualDeduct.setManualCount(0);
        plcManualDeduct.setManualDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcManualDeduct.setErrorMessage("errorMessage");
        plcManualDeduct.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        Date nowDate = DateUtils.getNowDate();
        when(mockManualDeductRepository.findByHandCodeAndManualDate(userModel.getHandCode(), nowDate)).thenReturn(plcManualDeduct);

        when(mockConstantConfigRepository.queryParamValueByCode("intervalMinutes")).thenReturn("1");

        when(mockCaseInfoRecordRepository.selectUidByUserId(userModel.getUserId(), userModel.getSelectTenantCode())).thenReturn(Collections.singletonList("1"));

        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockThreadPoolTaskExecutor).execute(any(Runnable.class));
        when(mockUserRepository.getInternalUserName(UserModel.builder()
                .userName(userModel.getUserName())
                .userId(userModel.getUserId())
                .handCode(userModel.getHandCode())
                .selectTenantCode(userModel.getSelectTenantCode())
                .build())).thenReturn("internalUserName");

        // Configure Configs.getManualDeductConfigBo(...).
        final ManualDeductConfigBo manualDeductConfigBo = ManualDeductConfigBo.builder()
                .customerBatchSize(500)
                .orderBatchSize(500)
                .build();
        when(mockConfigs.getManualDeductConfigBo()).thenReturn(manualDeductConfigBo);

        // Configure ManualDeductFeignClient.batchManualDeductV2(...).
        final ManualDeductionBatchResp manualDeductionBatchResp = new ManualDeductionBatchResp("bizSerial", "code",
                "respMsg");
        when(mockManualDeductFeignClient.batchManualDeductV2(any(ManualDeductionBatchReqV2.class)))
                .thenReturn(manualDeductionBatchResp);

        // Run the test
        deductServiceUnderTest.deductBatchManualCheckAndSubmit(req, userModel);

        // Verify the results
        verify(mockThreadPoolTaskExecutor).execute(any(Runnable.class));
        verify(mockPlcManualDeductMapper).updateByPrimaryKeySelective(any(PlcManualDeduct.class));
    }
}
