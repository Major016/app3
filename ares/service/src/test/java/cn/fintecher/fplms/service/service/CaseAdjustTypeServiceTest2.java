package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.service.model.request.AddAdjustTypeRequest;
import cn.fintecher.fplms.service.model.request.FindAllTypeRequest;
import cn.fintecher.fplms.service.model.request.ModifyAdjustTypeRequest;
import cn.fintecher.fplms.service.model.response.CaseAdjustTypeResponse;
import cn.fintecher.fplms.service.repository.CaseAdjustTypeRepository;
import cn.fintecher.fplms.service.repository.UserTagRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.*;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class CaseAdjustTypeServiceTest2 {
    @Mock
    CaseAdjustTypeRepository caseAdjustTypeRepository;
    @Mock
    UserTagRepository userTagRepository;
    @Mock
    ModelMapper modelMapper;
    @InjectMocks
    CaseAdjustTypeService caseAdjustTypeService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test(expected = Exception.class)
    public void testAddAdjustType() throws Exception {
        when(caseAdjustTypeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(userTagRepository.findOne(any(Predicate.class))).thenReturn(null);

        caseAdjustTypeService.addAdjustType(new AddAdjustTypeRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = NullPointerException.class)
    public void testModifyAdjustType() throws Exception {
        when(caseAdjustTypeRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(userTagRepository.findOne(any(Predicate.class))).thenReturn(null);

        ModifyAdjustTypeRequest modifyAdjustTypeRequest = new ModifyAdjustTypeRequest();
        modifyAdjustTypeRequest.setId(0L);
        modifyAdjustTypeRequest.setStatus(CommonState.ENABLED);
        modifyAdjustTypeRequest.setName("");
        modifyAdjustTypeRequest.setTagIds(new ArrayList<>());
        modifyAdjustTypeRequest.setDelTagIds(new ArrayList<>());
        modifyAdjustTypeRequest.setNote("");

        caseAdjustTypeService.modifyAdjustType(modifyAdjustTypeRequest, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = NullPointerException.class)
    public void testFindAllTypes() throws Exception {
        when(caseAdjustTypeRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);
        when(userTagRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(null);

        FindAllTypeRequest findAllTypeRequest = new FindAllTypeRequest();
        findAllTypeRequest.setName("");
        findAllTypeRequest.setAgentName("");
        findAllTypeRequest.setReviewerName("");
        findAllTypeRequest.setStatus(CommonState.ENABLED);
        findAllTypeRequest.setStartTime(new Date());
        findAllTypeRequest.setEndTime(new Date());
        findAllTypeRequest.setTenantCode("");

        Page<CaseAdjustTypeResponse> result = caseAdjustTypeService.findAllTypes(findAllTypeRequest, null);
        Assert.assertEquals(null, result);
    }

    @Test
    public void testGetEffectTypes() throws Exception {
        when(caseAdjustTypeRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(userTagRepository.findAll(any(Predicate.class))).thenReturn(null);

        List<CaseAdjustTypeResponse> result = caseAdjustTypeService.getEffectTypes(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme