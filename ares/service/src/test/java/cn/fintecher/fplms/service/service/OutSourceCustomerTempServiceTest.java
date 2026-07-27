package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.DistributionMode;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.OutSourceCustomerTemp;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.OutSourceAllotModel;
import cn.fintecher.fplms.service.model.request.OutSourceAllotRequest;
import cn.fintecher.fplms.service.model.response.OutSourceAllotCaseInfoResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.LoanInfoRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class OutSourceCustomerTempServiceTest {

    @Mock
    private JdbcTemplate mockJdbcTemplate;
    @Mock
    private Configs mockConfigs;
    @Mock
    private LoanInfoRepository mockLoanInfoRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;

    @InjectMocks
    private OutSourceCustomerTempService outSourceCustomerTempServiceUnderTest;

    @Test
    public void testInsertCustomerTemp() {
        // Setup
        final OutSourceCustomerTemp outSourceCustomerTemp = new OutSourceCustomerTemp();
        outSourceCustomerTemp.setCustomerName("customerName");
        outSourceCustomerTemp.setCaseNumber("caseNumber");
        outSourceCustomerTemp.setUid("uid");
        outSourceCustomerTemp.setBatchNo("batchNo");
        outSourceCustomerTemp.setHandLevel("handLevel");
        outSourceCustomerTemp.setRuleCode("ruleCode");
        outSourceCustomerTemp.setRuleName("ruleName");
        outSourceCustomerTemp.setRuleCategory(RuleCategory.SELF);
        outSourceCustomerTemp.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCustomerTemp.setOrderCount(0);
        outSourceCustomerTemp.setTotalOverdueAmount(new BigDecimal("0.00"));
        outSourceCustomerTemp.setTotalUnpaidAmount(new BigDecimal("0.00"));
        outSourceCustomerTemp.setOverdueStatus("overdueStatus");
        outSourceCustomerTemp.setOverdueDays(0);
        outSourceCustomerTemp.setCompanyCode("companyCode");
        outSourceCustomerTemp.setCompanyName("companyName");
        outSourceCustomerTemp.setManualFlag("manualFlag");
        outSourceCustomerTemp.setCreatedId(0L);
        outSourceCustomerTemp.setCreatedRealName("realName");
        outSourceCustomerTemp.setDeptId(0L);
        outSourceCustomerTemp.setTenantCode("tenantCode");
        final List<OutSourceCustomerTemp> outSourceCustomerTempList = Arrays.asList(outSourceCustomerTemp);

        // Run the test
        outSourceCustomerTempServiceUnderTest.insertCustomerTemp(outSourceCustomerTempList);

    }


    @Test
    public void testInsertCustomerTempNew() {
        // Setup
        final OutSourceCustomerTemp outSourceCustomerTemp = new OutSourceCustomerTemp();
        outSourceCustomerTemp.setCustomerName("customerName");
        outSourceCustomerTemp.setCaseNumber("caseNumber");
        outSourceCustomerTemp.setUid("uid");
        outSourceCustomerTemp.setBatchNo("batchNo");
        outSourceCustomerTemp.setHandLevel("handLevel");
        outSourceCustomerTemp.setRuleCode("ruleCode");
        outSourceCustomerTemp.setRuleName("ruleName");
        outSourceCustomerTemp.setRuleCategory(RuleCategory.SELF);
        outSourceCustomerTemp.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCustomerTemp.setOrderCount(0);
        outSourceCustomerTemp.setTotalOverdueAmount(new BigDecimal("0.00"));
        outSourceCustomerTemp.setTotalUnpaidAmount(new BigDecimal("0.00"));
        outSourceCustomerTemp.setOverdueStatus("overdueStatus");
        outSourceCustomerTemp.setOverdueDays(0);
        outSourceCustomerTemp.setCompanyCode("companyCode");
        outSourceCustomerTemp.setCompanyName("companyName");
        outSourceCustomerTemp.setManualFlag("manualFlag");
        outSourceCustomerTemp.setCreatedId(0L);
        outSourceCustomerTemp.setCreatedRealName("realName");
        outSourceCustomerTemp.setDeptId(0L);
        outSourceCustomerTemp.setTenantCode("tenantCode");
        final List<OutSourceCustomerTemp> outSourceCustomerTempList = Arrays.asList(outSourceCustomerTemp);
        when(mockConfigs.getOutsourceCustomerTempSize()).thenReturn(1);

        // Run the test
        outSourceCustomerTempServiceUnderTest.insertCustomerTempNew(outSourceCustomerTempList);

    }


    @Test
    public void testInsertCustomerTempBatch() {
        // Setup
        final OutSourceAllotRequest outSourceAllotRequest = new OutSourceAllotRequest();
        outSourceAllotRequest.setCaseNumbers(Arrays.asList("value"));
        outSourceAllotRequest.setHandLevel("handLevel");
        outSourceAllotRequest.setManualFlag("manualFlag");
        outSourceAllotRequest.setEntrustEndDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceAllotRequest.setDistributionMode(DistributionMode.NEW_AVERAGE);

        final OutSourceAllotModel outSourceAllotModel = new OutSourceAllotModel();
        outSourceAllotModel.setCompanyId(0L);
        outSourceAllotModel.setCompanyName("companyName");
        outSourceAllotModel.setCompanyCode("companyCode");
        outSourceAllotModel.setPlanProportion(new BigDecimal("0.00"));
        outSourceAllotModel.setDeptId(0L);

        final OutSourceAllotCaseInfoResponse outSourceAllotCaseInfoResponse = new OutSourceAllotCaseInfoResponse();
        outSourceAllotCaseInfoResponse.setCaseNumber("caseNumber");
        outSourceAllotCaseInfoResponse.setUid("uid");
        outSourceAllotCaseInfoResponse.setRuleCode("ruleCode");
        outSourceAllotCaseInfoResponse.setRuleName("ruleName");
        outSourceAllotCaseInfoResponse.setRuleCategory(RuleCategory.SELF);
        outSourceAllotCaseInfoResponse.setCustomerName("customerName");
        outSourceAllotCaseInfoResponse.setTotalOverdueAmount(new BigDecimal("0.00"));
        outSourceAllotCaseInfoResponse.setTotalUnpaidAmount(new BigDecimal("0.00"));
        outSourceAllotCaseInfoResponse.setOverdueStatus("overdueStatus");
        outSourceAllotCaseInfoResponse.setOverdueDays(0);
        final List<OutSourceAllotCaseInfoResponse> caseInfos = Arrays.asList(outSourceAllotCaseInfoResponse);
        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .build();
        when(mockConfigs.getOutsourceCustomerTempSize()).thenReturn(1);
        when(mockLoanInfoRepository.loanCount("caseNumber")).thenReturn(1);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTenantCode("tenantCode");
        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Run the test
        outSourceCustomerTempServiceUnderTest.insertCustomerTempBatch(outSourceAllotRequest, outSourceAllotModel,
                caseInfos, "batchNo", userModel);

    }

}
