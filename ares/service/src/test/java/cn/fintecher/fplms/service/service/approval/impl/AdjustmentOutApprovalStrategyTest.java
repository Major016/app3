package cn.fintecher.fplms.service.service.approval.impl;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.FlowNode;
import cn.fintecher.fplms.entity.domain.FlowNodeRole;
import cn.fintecher.fplms.entity.domain.FlowTask;
import cn.fintecher.fplms.entity.domain.QFlowTask;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.DepartmentService;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.service.OutSourceCheckService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.context.MessageSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AdjustmentOutApprovalStrategyTest {

    @Mock
    private OutSourceCheckService outSourceCheckService;
    @Mock
    private DepartmentService departmentService;
    @Mock
    private MsgNoticeService msgNoticeService;
    @Mock
    private FlowTaskRepository flowTaskRepository;
    @Mock
    private FlowNodeRepository flowNodeRepository;
    @Mock
    private FlowNodeRoleRepository flowNodeRoleRepository;
    @Mock
    private CaseApplyRecordRepository caseApplyRecordRepository;
    @Mock
    private CaseApplyRecordDistributeRepository caseApplyRecordDistributeRepository;
    @Mock
    private CaseApplyRecordHistoryRepository caseApplyRecordHistoryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private AdjustmentOutApprovalStrategy adjustmentOutApprovalStrategy;

    @Test
    public void testDoBusinessAfterApproveOverWhenCalledThenOutSourceAllotCheckIsCalledWithCorrectParameters() {
        // Arrange
        ApprovalResultDTO approvalResultDTO = ApprovalResultDTO.builder().build();
        approvalResultDTO.setApplyNo("123");
        approvalResultDTO.setApplyStatus(ApplyStatus.NOTAPPLY);
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);

        // Act
        adjustmentOutApprovalStrategy.doBusinessAfterApproveOver(approvalResultDTO, userModel);

        // Assert
        Mockito.verify(outSourceCheckService, Mockito.times(1)).outSourceAllotCheck(any(), any(), any());
    }

    @Test
    public void testCreateApproval() {
        // Arrange
        CaseApplyRecordCommonRequest req = new CaseApplyRecordCommonRequest();
        req.setApplyNo("");
        req.setApplyCategory(ApplyCategory.CASE_STOP);
        req.setApplyCategoryType("");
        req.setCaseIds(new ArrayList<>());
        req.setCaseId(0L);
        req.setApplyDescription("");
        req.setCaseNumber("");
        req.setPersonalName("");
        req.setConfirm(0);
        req.setLeaveDate(new Date());
        req.setLeaveDueDate(new Date());
        req.setPauseDueDate(new Date());
        req.setCasePersonalContractId(0L);
        req.setRemark("");
        req.setDerateAmount(new BigDecimal("0"));
        req.setRelationId("");
        req.setBpmNo("");
        req.setData("");
        UserModel userModel = new UserModel();
        // when
        FlowTask flowTask = new FlowTask();
        flowTask.setCommonState(CommonState.ENABLED);
        flowTask.setTaskCode("test");
        when(flowTaskRepository.findOne(QFlowTask.flowTask.applyCategory.eq(ApplyCategory.CASE_STOP)))
                .thenReturn(Optional.of(flowTask));
        List<FlowNode> flowNodeList = new ArrayList<>();
        FlowNode first = new FlowNode();
        first.setNodeCode("test");
        first.setTaskCode("test");
        first.setStep(1);
        flowNodeList.add(first);
        when(flowNodeRepository.findByTaskCode("test"))
                .thenReturn(flowNodeList);
        List<String> nodeCodeList = flowNodeList.stream().map(FlowNode::getNodeCode).collect(Collectors.toList());
        List<FlowNodeRole> flowNodeRoleList = new ArrayList<>();
        FlowNodeRole flowNodeRole = new FlowNodeRole();
        flowNodeRole.setNodeCode("test");
        flowNodeRole.setRoleId(0L);
        flowNodeRoleList.add(flowNodeRole);
        when(flowNodeRoleRepository.queryByNodeCode(nodeCodeList))
                .thenReturn(flowNodeRoleList);
        // Act
        adjustmentOutApprovalStrategy.createApproval(req, userModel);
    }
}