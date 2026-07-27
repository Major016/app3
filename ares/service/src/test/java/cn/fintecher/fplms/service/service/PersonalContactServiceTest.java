package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.RoleConstantRelation;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.response.PhoneTypeRoleResponse;
import cn.fintecher.fplms.service.repository.RoleRepository;
import org.junit.Assert;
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
public class PersonalContactServiceTest {
    @Mock
    Configs configs;
    @Mock
    ConstantConfigService constantConfigService;
    @Mock
    RoleRepository roleRepository;
    @InjectMocks
    PersonalContactService personalContactService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testConvertContactRelation() throws Exception {
        when(configs.getPhoneTypeConvertMap()).thenReturn(new HashMap<String, String>() {{
            put("getPhoneTypeConvertMapResponse", "getPhoneTypeConvertMapResponse");
        }});

        String result = personalContactService.convertContactRelation("originContactRelation");
    }

    @Test(expected = Exception.class)
    public void testQueryPhoneTypeByRole() throws Exception {
        when(constantConfigService.findByParentCode(anyString())).thenReturn(Arrays.<ConstantConfig>asList(new ConstantConfig()));
        when(constantConfigService.constantRelationByRoleId(anyLong())).thenReturn(Arrays.<RoleConstantRelation>asList(new RoleConstantRelation()));

        List<PhoneTypeRoleResponse> result = personalContactService.queryPhoneTypeByRole(Long.valueOf(1));
        Assert.assertEquals(Arrays.<PhoneTypeRoleResponse>asList(new PhoneTypeRoleResponse()), result);
    }

    @Test(expected = Exception.class)
    public void testQueryPhoneTypeByRoleList() throws Exception {
        when(constantConfigService.findByParentCode(anyString())).thenReturn(Arrays.<ConstantConfig>asList(new ConstantConfig()));
        when(constantConfigService.constantRelationByRoleIdList(any(List.class))).thenReturn(Arrays.<RoleConstantRelation>asList(new RoleConstantRelation()));

        List<PhoneTypeRoleResponse> result = personalContactService.queryPhoneTypeByRoleList(Arrays.asList(Long.valueOf(1)));
        Assert.assertEquals(Arrays.<PhoneTypeRoleResponse>asList(new PhoneTypeRoleResponse()), result);
    }

    @Test
    public void testUpdatePhoneTypeByRole() throws Exception {
        when(constantConfigService.findByParentCode(anyString())).thenReturn(Arrays.<ConstantConfig>asList(new ConstantConfig()));
        when(constantConfigService.constantRelationByRoleIdAndParamCode(anyLong(), any(List.class))).thenReturn(Arrays.<RoleConstantRelation>asList(new RoleConstantRelation()));

        personalContactService.updatePhoneTypeByRole(Long.valueOf(1), Arrays.asList("paramCodeList"), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme