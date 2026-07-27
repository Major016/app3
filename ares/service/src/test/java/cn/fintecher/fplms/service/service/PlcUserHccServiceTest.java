package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.service.model.request.AllPlcUserHccRequest;
import cn.fintecher.fplms.service.model.request.AllUserHccQueryRequest;
import cn.fintecher.fplms.service.model.response.PlcUserHccResponse;
import cn.fintecher.fplms.service.model.response.PlcUserHccWithNotMatchResponse;
import cn.fintecher.fplms.service.repository.*;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * PlcUserHccService 单元测试
 */
@RunWith(MockitoJUnitRunner.class)
public class PlcUserHccServiceTest {

    @Mock
    private PlcUserAgentInfoService plcUserAgentInfoService;

    @Mock
    private PlcUserAgentRecordRepository plcUserAgentRecordRepository;

    @Mock
    private PlcHeccAccountService plcHeccAccountService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PlcHeccAccountRepository plcHeccAccountRepository;

    @Mock
    private PlcHeccAccountLogRepository plcHeccAccountLogRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private PlcUserHccService plcUserHccService;

    private UserModel userModel;

    @Before
    public void setUp() {
        userModel = new UserModel();
        userModel.setUserId(1L);
        userModel.setUserName("testUser");
    }

    /**
     * 测试 batchAllocate - 成功分配
     */
    @Test
    public void testBatchAllocate_Success() {
        AllPlcUserHccRequest request = new AllPlcUserHccRequest();
        request.setEmployeeNums("001|002");

        // Mock 用户数据
        List<Map<String, String>> userList = new ArrayList<>();
        Map<String, String> user1 = new HashMap<>();
        user1.put("id", "1");
        user1.put("employeeNumber", "001");
        user1.put("realName", "用户1");
        userList.add(user1);

        Map<String, String> user2 = new HashMap<>();
        user2.put("id", "2");
        user2.put("employeeNumber", "002");
        user2.put("realName", "用户2");
        userList.add(user2);

        // Mock 话务账号资源池
        List<Map<String, String>> agentPoolList = new ArrayList<>();
        Map<String, String> agent1 = new HashMap<>();
        agent1.put("agentId", "AGENT001");
        agent1.put("agentExt", "EXT001");
        agentPoolList.add(agent1);

        Map<String, String> agent2 = new HashMap<>();
        agent2.put("agentId", "AGENT002");
        agent2.put("agentExt", "EXT002");
        agentPoolList.add(agent2);

        when(userRepository.querySimpleByEmployeeNumber(anyList())).thenReturn(userList);
        when(plcHeccAccountRepository.findByIsUse(CommonFlag.NO.getCode())).thenReturn(agentPoolList);
        when(plcHeccAccountService.allocateHecc(any(), anyList(), any(UserModel.class))).thenReturn(null);

        List<String> result = plcUserHccService.batchAllocate(request, userModel);

        Assert.assertNotNull("结果不应该为null", result);
        Assert.assertTrue("应该没有错误信息", result.isEmpty());
        verify(plcHeccAccountService, times(2)).allocateHecc(any(), anyList(), any(UserModel.class));
    }

    /**
     * 测试 batchAllocate - 工号为空
     */
    @Test(expected = CjjClientException.class)
    public void testBatchAllocate_EmptyEmployeeNums() {
        AllPlcUserHccRequest request = new AllPlcUserHccRequest();
        request.setEmployeeNums("");

        plcUserHccService.batchAllocate(request, userModel);
    }

    /**
     * 测试 batchAllocate - 超过200条限制
     */
    @Test(expected = CjjClientException.class)
    public void testBatchAllocate_ExceedLimit() {
        AllPlcUserHccRequest request = new AllPlcUserHccRequest();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 201; i++) {
            if (i > 0) sb.append("|");
            sb.append("00").append(i);
        }
        request.setEmployeeNums(sb.toString());

        plcUserHccService.batchAllocate(request, userModel);
    }

    /**
     * 测试 batchAllocate - 未找到用户
     */
    @Test
    public void testBatchAllocate_UserNotFound() {
        AllPlcUserHccRequest request = new AllPlcUserHccRequest();
        request.setEmployeeNums("001|002");

        when(userRepository.querySimpleByEmployeeNumber(anyList())).thenReturn(Collections.emptyList());

        List<String> result = plcUserHccService.batchAllocate(request, userModel);

        Assert.assertNotNull("结果不应该为null", result);
        Assert.assertEquals("应该有2条错误信息", 2, result.size());
        Assert.assertTrue("错误信息应包含'未找到工号'", result.get(0).contains("未找到工号"));
    }

    /**
     * 测试 batchAllocate - 话务账号不足
     */
    @Test(expected = CjjClientException.class)
    public void testBatchAllocate_InsufficientAgents() {
        AllPlcUserHccRequest request = new AllPlcUserHccRequest();
        request.setEmployeeNums("001|002");

        List<Map<String, String>> userList = new ArrayList<>();
        Map<String, String> user1 = new HashMap<>();
        user1.put("id", "1");
        user1.put("employeeNumber", "001");
        userList.add(user1);

        Map<String, String> user2 = new HashMap<>();
        user2.put("id", "2");
        user2.put("employeeNumber", "002");
        userList.add(user2);

        // 只有1个话务账号,但需要分配2个
        List<Map<String, String>> agentPoolList = new ArrayList<>();
        Map<String, String> agent1 = new HashMap<>();
        agent1.put("agentId", "AGENT001");
        agentPoolList.add(agent1);

        when(userRepository.querySimpleByEmployeeNumber(anyList())).thenReturn(userList);
        when(plcHeccAccountRepository.findByIsUse(CommonFlag.NO.getCode())).thenReturn(agentPoolList);

        plcUserHccService.batchAllocate(request, userModel);
    }

    /**
     * 测试 batchAllocate - 话务账号为空
     */
    @Test(expected = CjjClientException.class)
    public void testBatchAllocate_NoAgentsAvailable() {
        AllPlcUserHccRequest request = new AllPlcUserHccRequest();
        request.setEmployeeNums("001");

        List<Map<String, String>> userList = new ArrayList<>();
        Map<String, String> user1 = new HashMap<>();
        user1.put("id", "1");
        user1.put("employeeNumber", "001");
        userList.add(user1);

        when(userRepository.querySimpleByEmployeeNumber(anyList())).thenReturn(userList);
        when(plcHeccAccountRepository.findByIsUse(CommonFlag.NO.getCode())).thenReturn(Collections.emptyList());

        plcUserHccService.batchAllocate(request, userModel);
    }

    /**
     * 测试 batchAllocate - 部分分配失败
     */
    @Test
    public void testBatchAllocate_PartialFailure() {
        AllPlcUserHccRequest request = new AllPlcUserHccRequest();
        request.setEmployeeNums("001|002");

        List<Map<String, String>> userList = new ArrayList<>();
        Map<String, String> user1 = new HashMap<>();
        user1.put("id", "1");
        user1.put("employeeNumber", "001");
        userList.add(user1);

        Map<String, String> user2 = new HashMap<>();
        user2.put("id", "2");
        user2.put("employeeNumber", "002");
        userList.add(user2);

        List<Map<String, String>> agentPoolList = new ArrayList<>();
        Map<String, String> agent1 = new HashMap<>();
        agent1.put("agentId", "AGENT001");
        agentPoolList.add(agent1);

        Map<String, String> agent2 = new HashMap<>();
        agent2.put("agentId", "AGENT002");
        agentPoolList.add(agent2);

        when(userRepository.querySimpleByEmployeeNumber(anyList())).thenReturn(userList);
        when(plcHeccAccountRepository.findByIsUse(CommonFlag.NO.getCode())).thenReturn(agentPoolList);
        // 第一个成功,第二个失败
        when(plcHeccAccountService.allocateHecc(any(), anyList(), any(UserModel.class)))
                .thenReturn(null)
                .thenReturn("分配失败");

        List<String> result = plcUserHccService.batchAllocate(request, userModel);

        Assert.assertNotNull("结果不应该为null", result);
        Assert.assertEquals("应该有1条错误信息", 1, result.size());
        Assert.assertEquals("错误信息应为'分配失败'", "分配失败", result.get(0));
    }

    /**
     * 测试 batchRemove - 成功移除
     */
    @Test
    public void testBatchRemove_Success() {
        AllPlcUserHccRequest request = new AllPlcUserHccRequest();
        request.setEmployeeNums("001|002");

        // Mock 用户数据
        List<Map<String, String>> userList = new ArrayList<>();
        Map<String, String> user1 = new HashMap<>();
        user1.put("id", "1");
        user1.put("employeeNumber", "001");
        userList.add(user1);

        Map<String, String> user2 = new HashMap<>();
        user2.put("id", "2");
        user2.put("employeeNumber", "002");
        userList.add(user2);

        // Mock 话务账号日志
        List<PlcHeccAccountLog> logList = new ArrayList<>();
        PlcHeccAccountLog log1 = new PlcHeccAccountLog();
        log1.setId(1L);
        log1.setUserId(1L);
        log1.setEmployeeNumber("001");
        log1.setAgentId("AGENT001");
        log1.setAgentExt("EXT001");
        logList.add(log1);

        PlcHeccAccountLog log2 = new PlcHeccAccountLog();
        log2.setId(2L);
        log2.setUserId(2L);
        log2.setEmployeeNumber("002");
        log2.setAgentId("AGENT002");
        log2.setAgentExt("EXT002");
        logList.add(log2);

        when(userRepository.querySimpleByEmployeeNumber(anyList())).thenReturn(userList);
        when(plcHeccAccountLogRepository.findAll(any(com.querydsl.core.types.Predicate.class)))
                .thenReturn(logList);
        when(plcHeccAccountRepository.updateUseByAgentIdAndAgentExt(anyString(), anyString(), anyInt()))
                .thenReturn(1);
        when(plcHeccAccountLogRepository.updateDeleteStatusById(anyList(), anyString(), anyLong(), anyString()))
                .thenReturn(2);

        List<String> result = plcUserHccService.batchRemove(request, userModel);

        Assert.assertNotNull("结果不应该为null", result);
        Assert.assertTrue("应该没有错误信息", result.isEmpty());
        verify(plcHeccAccountRepository, times(2)).updateUseByAgentIdAndAgentExt(anyString(), anyString(), anyInt());
        verify(plcHeccAccountLogRepository, times(1)).updateDeleteStatusById(anyList(), anyString(), anyLong(), anyString());
    }

    /**
     * 测试 batchRemove - 未找到用户
     */
    @Test
    public void testBatchRemove_UserNotFound() {
        AllPlcUserHccRequest request = new AllPlcUserHccRequest();
        request.setEmployeeNums("001|002");

        when(userRepository.querySimpleByEmployeeNumber(anyList())).thenReturn(Collections.emptyList());

        List<String> result = plcUserHccService.batchRemove(request, userModel);

        Assert.assertNotNull("结果不应该为null", result);
        Assert.assertEquals("应该有2条错误信息", 2, result.size());
        Assert.assertTrue("错误信息应包含'未找到工号'", result.get(0).contains("未找到工号"));
    }

    /**
     * 测试 batchRemove - 未分配坐席
     */
    @Test
    public void testBatchRemove_NoAgentAllocated() {
        AllPlcUserHccRequest request = new AllPlcUserHccRequest();
        request.setEmployeeNums("001");

        List<Map<String, String>> userList = new ArrayList<>();
        Map<String, String> user1 = new HashMap<>();
        user1.put("id", "1");
        user1.put("employeeNumber", "001");
        userList.add(user1);

        when(userRepository.querySimpleByEmployeeNumber(anyList())).thenReturn(userList);
        when(plcHeccAccountLogRepository.findAll(any(com.querydsl.core.types.Predicate.class)))
                .thenReturn(Collections.emptyList());

        List<String> result = plcUserHccService.batchRemove(request, userModel);

        Assert.assertNotNull("结果不应该为null", result);
        Assert.assertEquals("应该有1条错误信息", 1, result.size());
        Assert.assertTrue("错误信息应包含'未分配坐席'", result.get(0).contains("未分配坐席"));
    }

    /**
     * 测试 batchRemove - 部分释放失败
     */
    @Test
    public void testBatchRemove_PartialReleaseFailure() {
        AllPlcUserHccRequest request = new AllPlcUserHccRequest();
        request.setEmployeeNums("001|002");

        List<Map<String, String>> userList = new ArrayList<>();
        Map<String, String> user1 = new HashMap<>();
        user1.put("id", "1");
        user1.put("employeeNumber", "001");
        userList.add(user1);

        Map<String, String> user2 = new HashMap<>();
        user2.put("id", "2");
        user2.put("employeeNumber", "002");
        userList.add(user2);

        List<PlcHeccAccountLog> logList = new ArrayList<>();
        PlcHeccAccountLog log1 = new PlcHeccAccountLog();
        log1.setId(1L);
        log1.setUserId(1L);
        log1.setEmployeeNumber("001");
        log1.setAgentId("AGENT001");
        log1.setAgentExt("EXT001");
        logList.add(log1);

        PlcHeccAccountLog log2 = new PlcHeccAccountLog();
        log2.setId(2L);
        log2.setUserId(2L);
        log2.setEmployeeNumber("002");
        log2.setAgentId("AGENT002");
        log2.setAgentExt("EXT002");
        logList.add(log2);

        when(userRepository.querySimpleByEmployeeNumber(anyList())).thenReturn(userList);
        when(plcHeccAccountLogRepository.findAll(any(com.querydsl.core.types.Predicate.class)))
                .thenReturn(logList);
        // 第一个成功,第二个失败
        when(plcHeccAccountRepository.updateUseByAgentIdAndAgentExt(anyString(), anyString(), anyInt()))
                .thenReturn(1)
                .thenReturn(0);
        when(plcHeccAccountLogRepository.updateDeleteStatusById(anyList(), anyString(), anyLong(), anyString()))
                .thenReturn(1);

        List<String> result = plcUserHccService.batchRemove(request, userModel);

        Assert.assertNotNull("结果不应该为null", result);
        Assert.assertEquals("应该有1条错误信息", 1, result.size());
        Assert.assertTrue("错误信息应包含'未分配坐席'", result.get(0).contains("未分配坐席"));
    }

    /**
     * 测试 listagent - 成功查询
     */
    @Test
    public void testListagent_Success() {
        AllUserHccQueryRequest request = new AllUserHccQueryRequest();
        request.setEmployeeNumber("001");
        request.setAgentId("AGENT001");
        request.setRealName("测试用户");

        Pageable pageable = PageRequest.of(0, 10);

        // Mock 查询结果
        List<Map<String, Object>> dataList = new ArrayList<>();
        Map<String, Object> data1 = new HashMap<>();
        data1.put("employeeNumber", "001");
        data1.put("agentId", "AGENT001");
        data1.put("realName", "测试用户");
        data1.put("deptId", 1L);
        dataList.add(data1);

        Page<Map<String, Object>> page = new PageImpl<>(dataList, pageable, 1);

        // Mock Department
        Department department = new Department();
        department.setId(1L);
        department.setDeptName("测试部门");

        List<PlcUserHccResponse> responseList = new ArrayList<>();
        PlcUserHccResponse response = new PlcUserHccResponse();
        response.setEmployeeNumber("001");
        response.setAgentId("AGENT001");
        response.setRealName("测试用户");
        response.setDeptId(1L);
        responseList.add(response);

        when(plcHeccAccountLogRepository.findcallrecord(anyString(), anyString(), anyString(), any(Pageable.class)))
                .thenReturn(page);
        when(modelMapper.map(any(), any(java.lang.reflect.Type.class))).thenReturn(responseList);
        when(departmentRepository.findOne(any(com.querydsl.core.types.Predicate.class)))
                .thenReturn(Optional.of(department));

        PlcUserHccWithNotMatchResponse result = plcUserHccService.listagent(request, pageable);

        Assert.assertNotNull("结果不应该为null", result);
        Assert.assertNotNull("数据不应该为null", result.getData());
        Assert.assertEquals("应该返回1条记录", 1, result.getData().getTotalElements());
        verify(plcHeccAccountLogRepository, times(1)).findcallrecord(anyString(), anyString(), anyString(), any(Pageable.class));
    }

    /**
     * 测试 listagent - 批量查询
     */
    @Test
    public void testListagent_BatchQuery() {
        AllUserHccQueryRequest request = new AllUserHccQueryRequest();
        // 设置批量查询列表
        List<String> employeeNumbers = new ArrayList<>();
        employeeNumbers.add("001");
        employeeNumbers.add("002");
        employeeNumbers.add("003");
        request.setEmployeeNumbers(employeeNumbers);

        List<String> agentIds = new ArrayList<>();
        agentIds.add("AGENT001");
        agentIds.add("AGENT002");
        request.setAgentIds(agentIds);

        Pageable pageable = PageRequest.of(0, 10);

        List<Map<String, Object>> dataList = new ArrayList<>();
        Map<String, Object> data1 = new HashMap<>();
        data1.put("employeeNumber", "001");
        data1.put("agentId", "AGENT001");
        data1.put("deptId", 1L);
        dataList.add(data1);

        Page<Map<String, Object>> page = new PageImpl<>(dataList, pageable, 1);

        List<Map<String, Object>> dataListNoPage = new ArrayList<>();
        dataListNoPage.add(data1);

        Department department = new Department();
        department.setId(1L);
        department.setDeptName("测试部门");

        List<PlcUserHccResponse> responseList = new ArrayList<>();
        PlcUserHccResponse response = new PlcUserHccResponse();
        response.setEmployeeNumber("001");
        response.setAgentId("AGENT001");
        response.setDeptId(1L);
        responseList.add(response);

        when(plcHeccAccountLogRepository.findAgentBatch(anyList(), anyList(), any(), any(Pageable.class)))
                .thenReturn(page);
        when(plcHeccAccountLogRepository.findAgentBatchWithNoPage(anyList(), anyList(), any()))
                .thenReturn(dataListNoPage);
        when(modelMapper.map(any(), any(java.lang.reflect.Type.class))).thenReturn(responseList);
        when(departmentRepository.findOne(any(com.querydsl.core.types.Predicate.class)))
                .thenReturn(Optional.of(department));

        PlcUserHccWithNotMatchResponse result = plcUserHccService.listagent(request, pageable);

        Assert.assertNotNull("结果不应该为null", result);
        Assert.assertNotNull("未找到的工号列表不应该为null", result.getEmployeeNumbersNotFind());
        Assert.assertNotNull("未找到的坐席ID列表不应该为null", result.getAgentIdsNotFind());
        verify(plcHeccAccountLogRepository, times(1)).findAgentBatch(anyList(), anyList(), any(), any(Pageable.class));
        verify(plcHeccAccountLogRepository, times(1)).findAgentBatchWithNoPage(anyList(), anyList(), any());
    }

    /**
     * 测试 recoveryAgentResourcePoolById - 成功回收
     */
    @Test
    public void testRecoveryAgentResourcePoolById_Success() {
        PlcAgentResourcePool resourcePool = new PlcAgentResourcePool();
        resourcePool.setAgentId("AGENT001");
        resourcePool.setAgentExt("EXT001");

        PlcHeccAccount heccAccount = new PlcHeccAccount();
        heccAccount.setId(1L);
        heccAccount.setAgentId("AGENT001");
        heccAccount.setAgentExt("EXT001");
        heccAccount.setIsUse(1);

        when(plcHeccAccountRepository.findOne(any(com.querydsl.core.types.Predicate.class)))
                .thenReturn(Optional.of(heccAccount));
        when(plcHeccAccountRepository.save(any(PlcHeccAccount.class))).thenReturn(heccAccount);

        plcUserHccService.recoveryAgentResourcePoolById(resourcePool);

        verify(plcHeccAccountRepository, times(1)).save(any(PlcHeccAccount.class));
        Assert.assertEquals("isUse应该被设置为2", (Object) 2, (Object) heccAccount.getIsUse());
    }

    /**
     * 测试 recoveryAgentResourcePoolById - 账号不存在
     */
    @Test
    public void testRecoveryAgentResourcePoolById_NotFound() {
        PlcAgentResourcePool resourcePool = new PlcAgentResourcePool();
        resourcePool.setAgentId("AGENT001");
        resourcePool.setAgentExt("EXT001");

        when(plcHeccAccountRepository.findOne(any(com.querydsl.core.types.Predicate.class)))
                .thenReturn(Optional.empty());

        plcUserHccService.recoveryAgentResourcePoolById(resourcePool);

        verify(plcHeccAccountRepository, never()).save(any(PlcHeccAccount.class));
    }

    /**
     * 测试 delUserAgentRecordByUserId - 成功删除
     */
    @Test
    public void testDelUserAgentRecordByUserId_Success() {
        Long userId = 1L;

        PlcHeccAccountLog accountLog = new PlcHeccAccountLog();
        accountLog.setId(1L);
        accountLog.setUserId(userId);
        accountLog.setAgentId("AGENT001");
        accountLog.setAgentExt("EXT001");
        accountLog.setDeleteStatus("0");

        PlcHeccAccount heccAccount = new PlcHeccAccount();
        heccAccount.setId(1L);
        heccAccount.setAgentId("AGENT001");
        heccAccount.setAgentExt("EXT001");
        heccAccount.setIsUse(1);

        when(plcHeccAccountLogRepository.findOne(any(com.querydsl.core.types.Predicate.class)))
                .thenReturn(Optional.of(accountLog));
        when(plcHeccAccountLogRepository.save(any(PlcHeccAccountLog.class))).thenReturn(accountLog);
        when(plcHeccAccountRepository.findOne(any(com.querydsl.core.types.Predicate.class)))
                .thenReturn(Optional.of(heccAccount));
        when(plcHeccAccountRepository.save(any(PlcHeccAccount.class))).thenReturn(heccAccount);

        plcUserHccService.delUserAgentRecordByUserId(userId, userModel);

        verify(plcHeccAccountLogRepository, times(1)).save(any(PlcHeccAccountLog.class));
        verify(plcHeccAccountRepository, times(1)).save(any(PlcHeccAccount.class));
        Assert.assertEquals("deleteStatus应该被设置为1", "1", accountLog.getDeleteStatus());
        Assert.assertEquals("updatedId应该被设置", userModel.getUserId(), accountLog.getUpdatedId());
        Assert.assertEquals("updatedRealName应该被设置", userModel.getUserName(), accountLog.getUpdatedRealName());
    }

    /**
     * 测试 delUserAgentRecordByUserId - 记录不存在
     */
    @Test
    public void testDelUserAgentRecordByUserId_NotFound() {
        Long userId = 1L;

        when(plcHeccAccountLogRepository.findOne(any(com.querydsl.core.types.Predicate.class)))
                .thenReturn(Optional.empty());

        plcUserHccService.delUserAgentRecordByUserId(userId, userModel);

        verify(plcHeccAccountLogRepository, never()).save(any(PlcHeccAccountLog.class));
        verify(plcHeccAccountRepository, never()).save(any(PlcHeccAccount.class));
    }
}
