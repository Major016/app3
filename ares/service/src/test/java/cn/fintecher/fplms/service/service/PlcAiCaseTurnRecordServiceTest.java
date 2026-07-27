package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.PlcAiCaseTurnRecord;
import cn.fintecher.fplms.service.repository.PlcAiCaseTurnRecordRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class PlcAiCaseTurnRecordServiceTest {
    @Mock
    PlcAiCaseTurnRecordRepository plcAiCaseTurnRecordRepository;
    @InjectMocks
    PlcAiCaseTurnRecordService plcAiCaseTurnRecordService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetAiShiftOutRecord() throws Exception {
        when(plcAiCaseTurnRecordRepository.findFirstByCaseNumberOrderByCreatedAtDesc(anyString())).thenReturn(new PlcAiCaseTurnRecord());

        PlcAiCaseTurnRecord result = plcAiCaseTurnRecordService.getAiShiftOutRecord(new CaseInfo(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), TurnType.MANUAL);
    }

    @Test
    public void testBuildAiCaseRecord() throws Exception {
        PlcAiCaseTurnRecord result = plcAiCaseTurnRecordService.buildAiCaseRecord("caseNumebr", "ruleCode", TurnType.MANUAL, TurnGoal.TEL_TO_TEL, Long.valueOf(1), "OperatorRealName", new GregorianCalendar(2024, Calendar.DECEMBER, 30, 16, 25).getTime());
    }
}