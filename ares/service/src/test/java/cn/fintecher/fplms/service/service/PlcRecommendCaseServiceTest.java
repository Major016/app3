package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

/**
 * @author
 */
public class PlcRecommendCaseServiceTest {

    @Mock
    JPAQueryFactory jpaQueryFactory;
    @InjectMocks
    PlcRecommendCaseService plcRecommendCaseService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test(expected = Exception.class)
    public void testCaseInfosByRuleCode() throws Exception {
        List<CaseInfo> result = plcRecommendCaseService.caseInfosByRuleCode("ruleCode", "batchNo");
        Assert.assertEquals(Arrays.<CaseInfo>asList(new CaseInfo()), result);
    }

    @Test(expected = Exception.class)
    public void testCaseNumbers() throws Exception {
        String result = plcRecommendCaseService.caseNumbers(new CaseInfoRecord());
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme