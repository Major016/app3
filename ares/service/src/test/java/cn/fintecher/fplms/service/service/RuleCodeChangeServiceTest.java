package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CaseResultInfo;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.job.ClearCaseHandle;
import cn.fintecher.fplms.service.repository.CaseResultInfoRepository;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class RuleCodeChangeServiceTest {
    @Mock
    ClearCaseHandle clearCaseHandle;
    @Mock
    OutSourceCustomerService outSourceCustomerService;
    @Mock
    Configs configs;
    @Mock
    CaseResultInfoRepository caseResultInfoRepository;
    @Mock
    SwitchConfigs switchConfigs;
    @InjectMocks
    RuleCodeChangeService ruleCodeChangeService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testRuleCodeChangeTurnRecord() throws Exception {
        when(configs.getNeedExcludeRuleCodes()).thenReturn(Arrays.asList("getNeedExcludeRuleCodesResponse"));
        when(configs.getAresCaseResultImportJobSplitNum()).thenReturn(Integer.valueOf(0));
        when(caseResultInfoRepository.findListByBatchShardingWithTenantCode(anyString(), anyInt(), anyInt(), anyString())).thenReturn(Arrays.<CaseResultInfo>asList(new CaseResultInfo()));
        when(caseResultInfoRepository.findListByBatchShardingWithTenentCodeAndNotIn(anyString(), anyInt(), anyInt(), any(List.class), anyString())).thenReturn(Arrays.<CaseResultInfo>asList(new CaseResultInfo()));
        when(switchConfigs.getAresCaseImportSplitJobSwitch()).thenReturn(Integer.valueOf(0));

        ruleCodeChangeService.ruleCodeChangeTurnRecord("batchNo", 0, 0);
    }

    @Test
    public void testRuleCodeIsNotNullBySharding() throws Exception {
        when(caseResultInfoRepository.findListByBatchShardingWithTenantCode(anyString(), anyInt(), anyInt(), anyString())).thenReturn(Arrays.<CaseResultInfo>asList(new CaseResultInfo()));

        List<CaseResultInfo> result = ruleCodeChangeService.ruleCodeIsNotNullBySharding("batchNo", 0, 0);
        Assert.assertEquals(Arrays.<CaseResultInfo>asList(new CaseResultInfo()), result);
    }

    @Test
    public void testExcludeRuleCodesBySharding() throws Exception {
        when(configs.getNeedExcludeRuleCodes()).thenReturn(Arrays.asList("getNeedExcludeRuleCodesResponse"));
        when(caseResultInfoRepository.findListByBatchShardingWithTenentCodeAndNotIn(anyString(), anyInt(), anyInt(), any(List.class), anyString())).thenReturn(Arrays.<CaseResultInfo>asList(new CaseResultInfo()));

        List<CaseResultInfo> result = ruleCodeChangeService.excludeRuleCodesBySharding("batchNo", 0, 0);
        Assert.assertEquals(Arrays.<CaseResultInfo>asList(new CaseResultInfo()), result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme