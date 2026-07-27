package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.OutSourceBatchRecordTemp;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.OutSourceBatchRecordTempRepository;
import cn.fintecher.fplms.service.repository.OutSourceCustomerTempRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class OutSourceCheckServiceTest {
    @Mock
    OutSourceBatchRecordTempRepository batchRecordTempRepository;
    @Mock
    OutSourceCustomerTempRepository customerTempRepository;
    @Mock
    OutSourceApproveService outSourceApproveService;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @InjectMocks
    OutSourceCheckService outSourceCheckService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testOutSourceAllotCheck() throws Exception {
        when(batchRecordTempRepository.findAll(any(Predicate.class))).thenReturn(Collections.singletonList(new OutSourceBatchRecordTemp()));
        when(customerTempRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);

        outSourceCheckService.outSourceAllotCheck(ApplyStatus.NOTAPPLY, "applyNo", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testApprovalExpire() throws Exception {
        when(batchRecordTempRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(customerTempRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(caseInfoRepository.findAll(any(Predicate.class))).thenReturn(null);

        outSourceCheckService.approvalExpire("applyNo");
    }
}