package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.domain.PlcAgentResourcePool;
import cn.fintecher.fplms.entity.domain.PlcUserAgentRecord;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.service.model.request.AllPlcUserAgentRequest;
import cn.fintecher.fplms.service.model.request.AllUserAgentQueryRequest;
import cn.fintecher.fplms.service.model.response.PlcUserAgentReSponse;
import cn.fintecher.fplms.service.model.response.PlcUserAgentReWithNotMatchSponse;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.fintecher.fplms.service.repository.PlcAgentResourcePoolRepository;
import cn.fintecher.fplms.service.repository.PlcUserAgentRecordRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.lang.reflect.Type;
import java.util.*;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class PlcUserAgentRecordServiceTest {
    @Mock
    PlcUserAgentInfoService plcUserAgentInfoService;
    @Mock
    PlcUserAgentRecordRepository plcUserAgentRecordRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    PlcAgentResourcePoolRepository plcAgentResourcePoolRepository;
    @Mock
    ModelMapper modelMapper;
    @Mock
    DepartmentRepository departmentRepository;
    @InjectMocks
    PlcUserAgentRecordService plcUserAgentRecordService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testBatchAllocate() throws Exception {
        when(userRepository.querySimpleByEmployeeNumber(any(List.class))).thenReturn(Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("querySimpleByEmployeeNumberResponse", "querySimpleByEmployeeNumberResponse");
        }}));
        when(plcAgentResourcePoolRepository.findByIsUse(anyInt())).thenReturn(Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("findByIsUseResponse", "findByIsUseResponse");
        }}));

        AllPlcUserAgentRequest allPlcUserAgentRequest = new AllPlcUserAgentRequest();
        allPlcUserAgentRequest.setEmployeeNums("123");
        List result = plcUserAgentRecordService.batchAllocate(allPlcUserAgentRequest, new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }

    @Test(expected = Exception.class)
    public void testBatchRemove() throws Exception {
        when(plcUserAgentRecordRepository.updateDeleteStatusById(any(List.class), anyString(), anyLong(), anyString())).thenReturn(0);
        when(plcUserAgentRecordRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(userRepository.querySimpleByEmployeeNumber(any(List.class))).thenReturn(Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("querySimpleByEmployeeNumberResponse", "querySimpleByEmployeeNumberResponse");
        }}));
        when(userRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(plcAgentResourcePoolRepository.updateUseByAgentIdAndAgentExt(anyString(), anyString(), anyInt())).thenReturn(0);
        when(plcAgentResourcePoolRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(departmentRepository.findAll(any(Predicate.class))).thenReturn(null);

        List result = plcUserAgentRecordService.batchRemove(new AllPlcUserAgentRequest(), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(Arrays.asList("replaceMeWithExpectedResult"), result);
    }

    @Test
    public void testListagent() throws Exception {
        Page<Map<String, Object>> pageInfos = new PageImpl<>(Arrays.<Map<String, Object>>asList(new HashMap<String, Object>()));
        when(plcUserAgentRecordRepository.findcallrecord(anyString(), anyString(), anyString(), any(Pageable.class))).thenReturn(pageInfos);
        when(plcUserAgentRecordRepository.findAgentBatch(any(List.class), any(List.class), anyString(), any(Pageable.class))).thenReturn(null);
        when(plcUserAgentRecordRepository.findAgentBatchWithNoPage(any(List.class), any(List.class), anyString())).thenReturn(Arrays.<Map<String, Object>>asList(new HashMap<String, Object>() {{
            put("findAgentBatchWithNoPageResponse", "findAgentBatchWithNoPageResponse");
        }}));
        when(plcUserAgentRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(userRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(plcAgentResourcePoolRepository.findOne(any(Predicate.class))).thenReturn(null);

        PlcUserAgentReSponse plcUserAgentReSponse = new PlcUserAgentReSponse();
        plcUserAgentReSponse.setDeptId(0L);
        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(Collections.singletonList(plcUserAgentReSponse));
        when(departmentRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(new Department()));

        Pageable pageable = PageRequest.of(1,2);
        AllUserAgentQueryRequest request = new AllUserAgentQueryRequest();
        request.setRealName("");
        request.setEmployeeNumbers(new ArrayList<>());
        request.setEmployeeNumber("");
        request.setAgentIds(new ArrayList<>());
        request.setAgentId("");
        request.setPage(0);
        request.setSize(0);
        PlcUserAgentReWithNotMatchSponse result = plcUserAgentRecordService.listagent(request, pageable);
    }

    @Test
    public void testRecoveryAgentResourcePoolById() throws Exception {
        when(plcUserAgentRecordRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(userRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(plcAgentResourcePoolRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(new PlcAgentResourcePool()));
        when(departmentRepository.findOne(any(Predicate.class))).thenReturn(null);

        PlcAgentResourcePool plcAgentResourcePool = new PlcAgentResourcePool();
        plcAgentResourcePool.setId(0L);
        plcAgentResourcePool.setAgentId("");
        plcAgentResourcePool.setAgentExt("");
        plcAgentResourcePool.setTelService("");
        plcAgentResourcePool.setIsUse(0);
        plcUserAgentRecordService.recoveryAgentResourcePoolById(plcAgentResourcePool);
    }

    @Test(expected = Exception.class)
    public void testDelUserAgentRecordByUserId() throws Exception {
        when(plcUserAgentRecordRepository.findOne(any(Predicate.class))).thenReturn(Optional.of(new PlcUserAgentRecord()));
        when(userRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(plcAgentResourcePoolRepository.findOne(any(Predicate.class))).thenReturn(null);
        when(departmentRepository.findOne(any(Predicate.class))).thenReturn(null);

        plcUserAgentRecordService.delUserAgentRecordByUserId(Long.valueOf(1), new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Arrays.asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme