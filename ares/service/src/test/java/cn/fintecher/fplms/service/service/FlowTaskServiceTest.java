package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionbase.enums.ApprovalObjType;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.ApplyAuth;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.FlowNode;
import cn.fintecher.fplms.entity.domain.FlowNodeRole;
import cn.fintecher.fplms.entity.domain.FlowTask;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.model.request.FlowNodeModel;
import cn.fintecher.fplms.service.model.request.FlowTaskAddRequest;
import cn.fintecher.fplms.service.model.request.FlowTaskQueryRequestBase;
import cn.fintecher.fplms.service.model.request.FlowTaskUpdateRequest;
import cn.fintecher.fplms.service.model.response.FlowNodeResponse;
import cn.fintecher.fplms.service.model.response.FlowTaskQueryResponse;
import cn.fintecher.fplms.service.model.response.FlowTaskResponse;
import cn.fintecher.fplms.service.repository.FlowNodeRepository;
import cn.fintecher.fplms.service.repository.FlowNodeRoleRepository;
import cn.fintecher.fplms.service.repository.FlowTaskRepository;
import com.querydsl.core.BooleanBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * FlowTaskService 单元测试
 *
 * @author shijianpeng
 */
@RunWith(MockitoJUnitRunner.class)
public class FlowTaskServiceTest {

    @InjectMocks
    private FlowTaskService flowTaskService;

    @Mock
    private FlowTaskRepository flowTaskRepository;

    @Mock
    private FlowNodeRepository flowNodeRepository;

    @Mock
    private FlowNodeRoleRepository flowNodeRoleRepository;

    @Mock
    private ModelMapper modelMapper;

    /**
     * 测试新增审批流 - 正常流程
     */
    @Test
    public void testAddFlowTask_Success() {
        // Arrange
        FlowTaskAddRequest request = createFlowTaskAddRequest();
        UserModel userModel = createUserModel();

        when(flowTaskRepository.save(any(FlowTask.class))).thenAnswer(invocation -> {
            FlowTask flowTask = invocation.getArgument(0);
            flowTask.setTaskCode("test-task-code");
            return flowTask;
        });

        // Act
        flowTaskService.addFlowTask(request, userModel);

        // Assert
        verify(flowTaskRepository, times(1)).save(any(FlowTask.class));
        verify(flowNodeRepository, times(1)).saveAll(anyList());
        verify(flowNodeRoleRepository, times(1)).saveAll(anyList());
    }

    /**
     * 测试新增审批流 - 节点为空
     */
    @Test(expected = CjjClientException.class)
    public void testAddFlowTask_EmptyNodes() {
        // Arrange
        FlowTaskAddRequest request = createFlowTaskAddRequest();
        request.setFlowNodeModels(Collections.emptyList());
        UserModel userModel = createUserModel();

        // Act
        flowTaskService.addFlowTask(request, userModel);
    }

    /**
     * 测试新增审批流 - 系统审批对象设置在非第一步
     */
    @Test(expected = CjjClientException.class)
    public void testAddFlowTask_SystemTypeNotFirstStep() {
        // Arrange
        FlowTaskAddRequest request = createFlowTaskAddRequest();
        FlowNodeModel systemNode = new FlowNodeModel();
        systemNode.setStep(2);
        systemNode.setType(ApprovalObjType.SYSTEM.getCode());
        systemNode.setApplyAuth(ApplyAuth.DEPARTMENT);
        request.setFlowNodeModels(Arrays.asList(systemNode));
        UserModel userModel = createUserModel();

        // Act
        flowTaskService.addFlowTask(request, userModel);
    }

    /**
     * 测试新增审批流 - 系统审批对象设置了角色
     */
    @Test(expected = CjjClientException.class)
    public void testAddFlowTask_SystemTypeWithRoles() {
        // Arrange
        FlowTaskAddRequest request = createFlowTaskAddRequest();
        FlowNodeModel systemNode = new FlowNodeModel();
        systemNode.setStep(Constant.FIRST);
        systemNode.setType(ApprovalObjType.SYSTEM.getCode());
        systemNode.setApplyAuth(ApplyAuth.DEPARTMENT);
        systemNode.setRoleIds(Arrays.asList(1L, 2L));
        request.setFlowNodeModels(Arrays.asList(systemNode));
        UserModel userModel = createUserModel();

        // Act
        flowTaskService.addFlowTask(request, userModel);
    }

    /**
     * 测试新增审批流 - 角色审批对象未设置角色
     */
    @Test(expected = CjjClientException.class)
    public void testAddFlowTask_RoleTypeWithoutRoles() {
        // Arrange
        FlowTaskAddRequest request = createFlowTaskAddRequest();
        FlowNodeModel roleNode = new FlowNodeModel();
        roleNode.setStep(1);
        roleNode.setType(ApprovalObjType.ROLE.getCode());
        roleNode.setApplyAuth(ApplyAuth.DEPARTMENT);
        roleNode.setRoleIds(Collections.emptyList());
        request.setFlowNodeModels(Arrays.asList(roleNode));
        UserModel userModel = createUserModel();

        // Act
        flowTaskService.addFlowTask(request, userModel);
    }

    /**
     * 测试更新审批流 - 正常流程
     */
    @Test
    public void testUpdateFlowTask_Success() {
        // Arrange
        FlowTaskUpdateRequest request = createFlowTaskUpdateRequest();
        UserModel userModel = createUserModel();
        FlowTask existingFlowTask = createExistingFlowTask();

        when(flowTaskRepository.findById(request.getId())).thenReturn(Optional.of(existingFlowTask));
        when(flowNodeRepository.queryNodeCodeByTaskCode(anyString())).thenReturn(Arrays.asList("node1", "node2"));

        // Act
        flowTaskService.updateFlowTask(request, userModel);

        // Assert
        verify(flowTaskRepository, times(1)).save(any(FlowTask.class));
        verify(flowNodeRoleRepository, times(1)).deleteByNodeCode(anyList());
        verify(flowNodeRepository, times(1)).deleteByTaskCode(anyString());
        verify(flowNodeRepository, times(1)).saveAll(anyList());
    }

    /**
     * 测试更新审批流 - 审批流不存在
     */
    @Test(expected = CjjClientException.class)
    public void testUpdateFlowTask_NotFound() {
        // Arrange
        FlowTaskUpdateRequest request = createFlowTaskUpdateRequest();
        UserModel userModel = createUserModel();

        when(flowTaskRepository.findById(request.getId())).thenReturn(Optional.empty());

        // Act
        flowTaskService.updateFlowTask(request, userModel);
    }

    /**
     * 测试查看审批流 - 正常流程
     */
    @Test
    public void testGetFlowTask_Success() {
        // Arrange
        Long id = 1L;
        FlowTask flowTask = createExistingFlowTask();
        List<FlowNode> flowNodes = createFlowNodeList();

        when(flowTaskRepository.findById(id)).thenReturn(Optional.of(flowTask));
        when(flowNodeRepository.findByTaskCode(flowTask.getTaskCode())).thenReturn(flowNodes);
        when(flowNodeRoleRepository.queryRoleIdByNodeCode(anyString())).thenReturn(Arrays.asList(1L, 2L));

        // Act
        FlowTaskResponse response = flowTaskService.getFlowTask(id);

        // Assert
        assertNotNull(response);
        assertEquals(flowTask.getId(), response.getId());
        assertEquals(flowTask.getTaskName(), response.getTaskName());
        assertNotNull(response.getFlowNodes());
        assertEquals(2, response.getFlowNodes().size());
    }

    /**
     * 测试查看审批流 - 审批流不存在
     */
    @Test(expected = CjjClientException.class)
    public void testGetFlowTask_NotFound() {
        // Arrange
        Long id = 1L;
        when(flowTaskRepository.findById(id)).thenReturn(Optional.empty());

        // Act
        flowTaskService.getFlowTask(id);
    }

    /**
     * 测试查看审批流 - 无节点信息
     */
    @Test
    public void testGetFlowTask_NoNodes() {
        // Arrange
        Long id = 1L;
        FlowTask flowTask = createExistingFlowTask();

        when(flowTaskRepository.findById(id)).thenReturn(Optional.of(flowTask));
        when(flowNodeRepository.findByTaskCode(flowTask.getTaskCode())).thenReturn(null);

        // Act
        FlowTaskResponse response = flowTaskService.getFlowTask(id);

        // Assert
        assertNotNull(response);
        assertTrue(response.getFlowNodes().isEmpty());
    }

    /**
     * 测试审批流配置列表查询
     */
    @Test
    public void testQueryFlowTaskList_Success() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        FlowTaskQueryRequestBase request = new FlowTaskQueryRequestBase();
        BooleanBuilder booleanBuilder = new BooleanBuilder();

        FlowTask flowTask = createExistingFlowTask();
        Page<FlowTask> flowTaskPage = new PageImpl<>(Arrays.asList(flowTask), pageable, 1);
        FlowTaskQueryResponse queryResponse = new FlowTaskQueryResponse();
        queryResponse.setId(flowTask.getId());

        when(flowTaskRepository.findAll(any(BooleanBuilder.class), eq(pageable))).thenReturn(flowTaskPage);
        when(modelMapper.map(anyList(), any(Type.class))).thenReturn(Arrays.asList(queryResponse));

        // Act
        Page<FlowTaskQueryResponse> result = flowTaskService.queryFlowTaskList(pageable, request);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
    }

    /**
     * 测试新增审批流节点 - 验证节点数据
     */
    @Test
    public void testAddFlowTask_VerifyNodeData() {
        // Arrange
        FlowTaskAddRequest request = createFlowTaskAddRequest();
        UserModel userModel = createUserModel();

        ArgumentCaptor<FlowTask> taskCaptor = ArgumentCaptor.forClass(FlowTask.class);
        ArgumentCaptor<List<FlowNode>> nodeCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<List<FlowNodeRole>> nodeRoleCaptor = ArgumentCaptor.forClass(List.class);

        when(flowTaskRepository.save(any(FlowTask.class))).thenAnswer(invocation -> {
            FlowTask flowTask = invocation.getArgument(0);
            flowTask.setTaskCode("test-task-code");
            return flowTask;
        });

        // Act
        flowTaskService.addFlowTask(request, userModel);

        // Assert
        verify(flowTaskRepository).save(taskCaptor.capture());
        verify(flowNodeRepository).saveAll(nodeCaptor.capture());
        verify(flowNodeRoleRepository).saveAll(nodeRoleCaptor.capture());

        FlowTask savedTask = taskCaptor.getValue();
        assertNotNull(savedTask);
        assertEquals(request.getTaskName(), savedTask.getTaskName());
        assertEquals(request.getApplyCategory(), savedTask.getApplyCategory());
        assertEquals(userModel.getUserId(), savedTask.getOperatorId());

        List<FlowNode> savedNodes = nodeCaptor.getValue();
        assertNotNull(savedNodes);
        assertEquals(2, savedNodes.size());

        List<FlowNodeRole> savedNodeRoles = nodeRoleCaptor.getValue();
        assertNotNull(savedNodeRoles);
        assertEquals(3, savedNodeRoles.size());
    }

    /**
     * 测试更新审批流 - 验证更新字段
     */
    @Test
    public void testUpdateFlowTask_VerifyUpdateFields() {
        // Arrange
        FlowTaskUpdateRequest request = createFlowTaskUpdateRequest();
        UserModel userModel = createUserModel();
        FlowTask existingFlowTask = createExistingFlowTask();

        when(flowTaskRepository.findById(request.getId())).thenReturn(Optional.of(existingFlowTask));
        when(flowNodeRepository.queryNodeCodeByTaskCode(anyString())).thenReturn(Arrays.asList("node1", "node2"));

        ArgumentCaptor<FlowTask> taskCaptor = ArgumentCaptor.forClass(FlowTask.class);

        // Act
        flowTaskService.updateFlowTask(request, userModel);

        // Assert
        verify(flowTaskRepository).save(taskCaptor.capture());

        FlowTask updatedTask = taskCaptor.getValue();
        assertEquals(request.getTaskName(), updatedTask.getTaskName());
        assertEquals(request.getApplyCategory(), updatedTask.getApplyCategory());
        assertEquals(request.getCommonState(), updatedTask.getCommonState());
        assertEquals(request.getOverdueNum(), updatedTask.getOverdueNum());
        assertEquals(request.getRemark(), updatedTask.getRemark());
        assertEquals(userModel.getUserId(), updatedTask.getOperatorId());
        assertEquals(userModel.getRealName(), updatedTask.getOperatorRealName());
        assertNotNull(updatedTask.getUpdatedAt());
    }

    /**
     * 测试新增审批流 - 系统审批对象第一步正常流程
     */
    @Test
    public void testAddFlowTask_SystemTypeFirstStepSuccess() {
        // Arrange
        FlowTaskAddRequest request = createFlowTaskAddRequest();
        FlowNodeModel systemNode = new FlowNodeModel();
        systemNode.setStep(Constant.FIRST);
        systemNode.setType(ApprovalObjType.SYSTEM.getCode());
        systemNode.setApplyAuth(ApplyAuth.DEPARTMENT);
        request.setFlowNodeModels(Arrays.asList(systemNode));
        UserModel userModel = createUserModel();

        when(flowTaskRepository.save(any(FlowTask.class))).thenAnswer(invocation -> {
            FlowTask flowTask = invocation.getArgument(0);
            flowTask.setTaskCode("test-task-code");
            return flowTask;
        });

        // Act
        flowTaskService.addFlowTask(request, userModel);

        // Assert
        verify(flowTaskRepository, times(1)).save(any(FlowTask.class));
        verify(flowNodeRepository, times(1)).saveAll(anyList());
        // 系统审批对象不应该保存节点角色
        verify(flowNodeRoleRepository, never()).saveAll(anyList());
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建审批流新增请求
     */
    private FlowTaskAddRequest createFlowTaskAddRequest() {
        FlowTaskAddRequest request = new FlowTaskAddRequest();
        request.setTaskName("测试审批流");
        request.setApplyCategory(ApplyCategory.LAW_ENTRUST);
        request.setCommonState(CommonState.ENABLED);
        request.setOverdueNum(7);
        request.setRemark("测试备注");

        FlowNodeModel node1 = new FlowNodeModel();
        node1.setStep(1);
        node1.setType(ApprovalObjType.ROLE.getCode());
        node1.setApplyAuth(ApplyAuth.DEPARTMENT);
        node1.setRoleIds(Arrays.asList(1L, 2L));

        FlowNodeModel node2 = new FlowNodeModel();
        node2.setStep(2);
        node2.setType(ApprovalObjType.ROLE.getCode());
        node2.setApplyAuth(ApplyAuth.ROLE);
        node2.setRoleIds(Arrays.asList(3L));

        request.setFlowNodeModels(Arrays.asList(node1, node2));
        return request;
    }

    /**
     * 创建审批流更新请求
     */
    private FlowTaskUpdateRequest createFlowTaskUpdateRequest() {
        FlowTaskUpdateRequest request = new FlowTaskUpdateRequest();
        request.setId(1L);
        request.setTaskName("更新测试审批流");
        request.setApplyCategory(ApplyCategory.LAW_ENTRUST);
        request.setCommonState(CommonState.ENABLED);
        request.setOverdueNum(10);
        request.setRemark("更新备注");

        FlowNodeModel node1 = new FlowNodeModel();
        node1.setStep(1);
        node1.setType(ApprovalObjType.ROLE.getCode());
        node1.setApplyAuth(ApplyAuth.DEPARTMENT);
        node1.setRoleIds(Arrays.asList(1L));

        request.setFlowNodeModels(Arrays.asList(node1));
        return request;
    }

    /**
     * 创建用户模型
     */
    private UserModel createUserModel() {
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);
        userModel.setRealName("测试用户");
        return userModel;
    }

    /**
     * 创建已存在的审批流
     */
    private FlowTask createExistingFlowTask() {
        FlowTask flowTask = new FlowTask();
        flowTask.setId(1L);
        flowTask.setTaskCode("existing-task-code");
        flowTask.setTaskName("已存在审批流");
        flowTask.setApplyCategory(ApplyCategory.LAW_ENTRUST);
        flowTask.setCommonState(CommonState.ENABLED);
        flowTask.setOverdueNum(7);
        flowTask.setRemark("备注");
        flowTask.setOperatorId(1L);
        flowTask.setOperatorRealName("操作人");
        flowTask.setCreatedAt(new Date());
        flowTask.setUpdatedAt(new Date());
        return flowTask;
    }

    /**
     * 创建审批流节点列表
     */
    private List<FlowNode> createFlowNodeList() {
        FlowNode node1 = new FlowNode();
        node1.setNodeCode("node-code-1");
        node1.setTaskCode("existing-task-code");
        node1.setStep(1);
        node1.setType(ApprovalObjType.ROLE.getCode());
        node1.setApplyAuth(ApplyAuth.DEPARTMENT);
        node1.setOperatorId(1L);
        node1.setOperatorRealName("操作人");
        node1.setCreatedAt(new Date());
        node1.setUpdatedAt(new Date());

        FlowNode node2 = new FlowNode();
        node2.setNodeCode("node-code-2");
        node2.setTaskCode("existing-task-code");
        node2.setStep(2);
        node2.setType(ApprovalObjType.ROLE.getCode());
        node2.setApplyAuth(ApplyAuth.ROLE);
        node2.setOperatorId(1L);
        node2.setOperatorRealName("操作人");
        node2.setCreatedAt(new Date());
        node2.setUpdatedAt(new Date());

        return Arrays.asList(node1, node2);
    }
}