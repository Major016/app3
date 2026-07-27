package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.PlcAgentService;
import cn.fintecher.fplms.entity.domain.PlcUserAgentInfo;
import cn.fintecher.fplms.service.repository.PlcAgentResourcePoolRepository;
import cn.fintecher.fplms.service.repository.PlcAgentServiceRepository;
import cn.fintecher.fplms.service.repository.PlcUserAgentInfoRepository;
import cn.fintecher.fplms.service.repository.PlcUserAgentRecordRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class PlcUserAgentInfoServiceTest {
    @Mock
    PlcUserAgentInfoRepository plcUserAgentInfoRepository;
    @Mock
    PlcAgentServiceRepository plcAgentServiceRepository;
    @Mock
    PlcUserAgentRecordRepository plcUserAgentRecordRepository;
    @Mock
    PlcAgentResourcePoolRepository plcAgentResourcePoolRepository;
    @InjectMocks
    PlcUserAgentInfoService plcUserAgentInfoService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testRemove() throws Exception {
        when(plcUserAgentInfoRepository.findByDeleteStatusAndUserId(anyInt(), anyLong())).thenReturn(new PlcUserAgentInfo());
        when(plcAgentServiceRepository.findByAccountId(null)).thenReturn(new PlcAgentService());
        plcUserAgentInfoService.remove(Long.valueOf(1), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test
    public void testAllocate() throws Exception {
        Map<String, String> userSimple = new HashMap<>();
        userSimple.put("employeeNumber", "123");
        userSimple.put("id", "1");
        userSimple.put("deptId", "1");
        List<Map<String, String>> plcAgentResourcePoolSimpleList = new ArrayList<>();
        plcAgentResourcePoolSimpleList.add(userSimple);
        UserModel userModel = new UserModel();

        String result = plcUserAgentInfoService.allocate(userSimple, plcAgentResourcePoolSimpleList, userModel);
    }
}