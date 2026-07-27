package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.PlcUserAgentRecord;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.PlcUserAgentRecordRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class CaseInfoSaveServiceTest {

    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    PlcUserAgentRecordRepository plcUserAgentRecordRepository;
    @Mock
    UserRepository userRepository;
    @InjectMocks
    CaseInfoSaveService caseInfoSaveService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetAgentInfoByCaseNumber() throws Exception {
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
        when(caseInfoRecordRepository.findAllByCaseNumber(any(List.class))).thenReturn(Arrays.<CaseInfoRecord>asList(caseInfoRecord));
        when(plcUserAgentRecordRepository.findByUserId(anyLong())).thenReturn(new PlcUserAgentRecord());
        when(userRepository.findDeptByUser(anyLong())).thenReturn(Long.valueOf(1));
        when(userRepository.findByDeptIdAndIDAdming(anyLong(), anyInt())).thenReturn(Arrays.<User>asList(new User()));
        when(userRepository.findDeptOwnerBydeptId(anyLong())).thenReturn(new User());

        Map<String, String> result = caseInfoSaveService.getAgentInfoByCaseNumber("caseNumber");
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme