package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.AllotResultDetail;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import java.util.Arrays;
import java.util.Date;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class AllotResultDetailServiceTest {
    @Mock
    JdbcTemplate jdbcTemplate;
    @InjectMocks
    AllotResultDetailService allotResultDetailService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSaveAllotResultDetail() throws Exception {
        when(jdbcTemplate.batchUpdate(anyString(), any(BatchPreparedStatementSetter.class))).thenReturn(new int[]{0});

        allotResultDetailService.saveAllotResultDetail(Arrays.<AllotResultDetail>asList(new AllotResultDetail()));
    }

    @Test
    public void testSaveAllotResultDetails() throws Exception {
        when(jdbcTemplate.batchUpdate(anyString(), any(BatchPreparedStatementSetter.class))).thenReturn(new int[]{0});

        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setId(0L);
        caseInfoRecord.setCaseInfo(new CaseInfo());
        caseInfoRecord.setPtpCode("");
        caseInfoRecord.setPtpUpdatedAt(new Date());
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setCurrentCollectorRealName("");
        caseInfoRecord.setCurrentCollectorCode("");
        caseInfoRecord.setDeptId(0L);
        caseInfoRecord.setDeptCode("");
        caseInfoRecord.setDeptName("");
        caseInfoRecord.setCaseExpireDate(new Date());
        caseInfoRecord.setAssistCaseExpireDate(new Date());
        caseInfoRecord.setAssistCollectorId(0L);
        caseInfoRecord.setAssistCollectorRealName("");
        caseInfoRecord.setAssistDeptId(0L);
        caseInfoRecord.setAssistDeptCode("");
        caseInfoRecord.setAssistDeptName("");
        caseInfoRecord.setDistributeTime(new Date());
        caseInfoRecord.setRuleCode("");
        caseInfoRecord.setRuleCategory(RuleCategory.SELF);
        caseInfoRecord.setCreatedAt(new Date());
        caseInfoRecord.setUpdatedAt(new Date());
        caseInfoRecord.setOperatorRealName("");
        caseInfoRecord.setOperatorId(0L);
        caseInfoRecord.setBatchNo("");
        caseInfoRecord.setOrderCount(0);
        caseInfoRecord.setHandLevel("");
        caseInfoRecord.setHandworkCode("");
        caseInfoRecord.setLastInboundTime(new Date());
        caseInfoRecord.setTenantCode("");
        caseInfoRecord.setSource("");
        allotResultDetailService.saveAllotResultDetails(Arrays.<CaseInfoRecord>asList(caseInfoRecord));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme