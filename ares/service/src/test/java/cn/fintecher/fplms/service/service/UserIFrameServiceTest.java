package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.dto.GuanYuanConfigDTO;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.mockito.Mockito.when;

/**
 * @author
 */
public class UserIFrameServiceTest {
    @Mock
    Configs configs;
    @InjectMocks
    UserIFrameService userIFrameService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        GuanYuanConfigDTO guanYuanConfigDTO = new GuanYuanConfigDTO();
        guanYuanConfigDTO.setUrl("123");
        guanYuanConfigDTO.setPrivateKey("123");
        guanYuanConfigDTO.setPageIds("28:123;29:123");
        guanYuanConfigDTO.setUser("123");
        guanYuanConfigDTO.setPassword("123");
        guanYuanConfigDTO.setRealName("28:123:321;");
        when(configs.getGuanYuanConfigDTO()).thenReturn(guanYuanConfigDTO);
    }

    @Test
    public void testGetGuan() throws Exception {
        HashMap<Long, List<String>> result = userIFrameService.getGuan(new HashSet<Long>(Arrays.asList(Long.valueOf(28))));
    }

    @Test
    public void testGetGuanSet() throws Exception {
        Set<String> result = userIFrameService.getGuanSet(new HashSet<Long>(Arrays.asList(Long.valueOf(1))));
    }

    @Test(expected = Exception.class)
    public void testGetGuan2() throws Exception {
        String result = userIFrameService.getGuan("pageId", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), "baseUrl");
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

    @Test(expected = Exception.class)
    public void testGetGuandataPageUrl() {
        String result = userIFrameService.getGuandataPageUrl("pageId", "");
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }
}