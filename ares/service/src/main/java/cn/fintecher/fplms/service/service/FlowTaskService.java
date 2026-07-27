package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionbase.enums.ApprovalObjType;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.OverdueUnit;
import cn.fintecher.fplms.common.enums.SendMsgFlag;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.UuidUtil;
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
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 审批流配置
 *
 * @author shijianpeng
 */
@Service
public class FlowTaskService {
    @Resource
    private FlowTaskRepository flowTaskRepository;
    @Resource
    private FlowNodeRepository flowNodeRepository;
    @Resource
    private FlowNodeRoleRepository flowNodeRoleRepository;
    @Resource
    private ModelMapper modelMapper;

    /**
     * 添加审批配置
     *
     * @param flowTaskAddRequest 入参
     * @param userModel          当前登录用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void addFlowTask(FlowTaskAddRequest flowTaskAddRequest, UserModel userModel) {
        // 校验参数
        this.checkBefore(flowTaskAddRequest.getFlowNodeModels());
        // 新增
        FlowTask flowTask = this.insertFlowTask(flowTaskAddRequest, userModel);
        this.insertFlowNode(flowTask.getTaskCode(), flowTaskAddRequest.getFlowNodeModels(), userModel);
    }

    /**
     * 更新审批流
     *
     * @param flowTaskUpdateRequest 入参
     * @param userModel             当前登录用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateFlowTask(FlowTaskUpdateRequest flowTaskUpdateRequest, UserModel userModel) {
        // 校验参数
        this.checkBefore(flowTaskUpdateRequest.getFlowNodeModels());
        // 更新
        FlowTask flowTask = flowTaskRepository.findById(flowTaskUpdateRequest.getId())
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批流不存在"));
        String taskNode = flowTask.getTaskCode();
        this.updateFlowTask(flowTaskUpdateRequest, flowTask, userModel);
        this.deleteFlowNode(taskNode);
        this.insertFlowNode(taskNode, flowTaskUpdateRequest.getFlowNodeModels(), userModel);
    }

    /**
     * 查看审批流
     *
     * @param id id
     * @return FlowTaskResponse
     */
    public FlowTaskResponse getFlowTask(Long id) {
        Optional<FlowTask> flowTaskOptional = flowTaskRepository.findById(id);
        FlowTask flowTask = flowTaskOptional.orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批流不存在"));
        FlowTaskResponse flowTaskResponse = new FlowTaskResponse();
        BeanUtils.copyProperties(flowTask, flowTaskResponse);
        List<FlowNodeResponse> nodeResponseList = Optional.ofNullable(flowNodeRepository.findByTaskCode(flowTask.getTaskCode()))
                .map(this::assembleFlowNodeResponseList)
                .orElse(Collections.emptyList());
        flowTaskResponse.setFlowNodes(nodeResponseList);
        return flowTaskResponse;
    }

    /**
     * 审批流配置列表
     *
     * @param pageable             pageable
     * @param flowTaskQueryRequest flowTaskQueryRequest
     * @return Page<FlowTaskQueryResponse>
     */
    public Page<FlowTaskQueryResponse> queryFlowTaskList(Pageable pageable, FlowTaskQueryRequestBase flowTaskQueryRequest) {
        BooleanBuilder booleanBuilder = flowTaskQueryRequest.generateQueryBuilder();
        Page<FlowTask> flowTaskPage = flowTaskRepository.findAll(booleanBuilder, pageable);
        Type listType = new TypeToken<List<FlowTaskQueryResponse>>() {
        }.getType();
        List<FlowTaskQueryResponse> flowTaskQueryResponseList = modelMapper.map(flowTaskPage.getContent(), listType);
        return new PageImpl<>(flowTaskQueryResponseList, flowTaskPage.getPageable(), flowTaskPage.getTotalElements());
    }

    /**
     * 增加审批流
     *
     * @param flowTaskAddRequest 入参
     * @param userModel          当前用户
     * @return FlowTask
     */
    private FlowTask insertFlowTask(FlowTaskAddRequest flowTaskAddRequest, UserModel userModel) {
        FlowTask flowTask = this.assembleFlowTask(flowTaskAddRequest, userModel);
        flowTaskRepository.save(flowTask);
        return flowTask;
    }

    /**
     * 更新审批流
     *
     * @param flowTaskUpdateRequest 入参
     * @param flowTask              审批流
     * @param userModel             当前用户
     */
    private void updateFlowTask(FlowTaskUpdateRequest flowTaskUpdateRequest, FlowTask flowTask, UserModel userModel) {
        flowTask.setApplyCategory(flowTaskUpdateRequest.getApplyCategory());
        flowTask.setCommonState(flowTaskUpdateRequest.getCommonState());
        flowTask.setTaskName(flowTaskUpdateRequest.getTaskName());
        flowTask.setOverdueNum(flowTaskUpdateRequest.getOverdueNum());
        flowTask.setRemark(flowTaskUpdateRequest.getRemark());
        flowTask.setOperatorId(userModel.getUserId());
        flowTask.setOperatorRealName(userModel.getRealName());
        flowTask.setUpdatedAt(new Date());
        flowTaskRepository.save(flowTask);
    }

    /**
     * 增加审批流节点
     *
     * @param taskCode       审批流Code
     * @param flowNodeModels 审批流程节点
     * @param userModel      当前用户
     */
    private void insertFlowNode(String taskCode, List<FlowNodeModel> flowNodeModels, UserModel userModel) {
        Date now = new Date();
        List<FlowNode> flowNodeList = new ArrayList<>();
        List<FlowNodeRole> flowNodeRoleList = new ArrayList<>();
        for (FlowNodeModel flowNodeModel : flowNodeModels) {
            // nodeCode
            String nodeCode = UuidUtil.get32UUID();
            // 审批对象
            String type = flowNodeModel.getType();
            // 节点角色
            List<Long> roleIdList = flowNodeModel.getRoleIds();
            if (CollectionUtils.isNotEmpty(roleIdList)) {
                roleIdList.forEach(roleId -> {
                    FlowNodeRole flowNodeRole = new FlowNodeRole();
                    flowNodeRole.setRoleId(roleId);
                    flowNodeRole.setNodeCode(nodeCode);
                    flowNodeRole.setOperatorId(userModel.getUserId());
                    flowNodeRole.setOperatorRealName(userModel.getRealName());
                    flowNodeRole.setCreatedAt(now);
                    flowNodeRole.setUpdatedAt(now);
                    flowNodeRoleList.add(flowNodeRole);
                });
                // 默认审批对象
                if (StringUtils.isBlank(type)) {
                    type = ApprovalObjType.ROLE.getCode();
                }
            }
            // 节点
            FlowNode flowNode = new FlowNode();
            flowNode.setNodeCode(nodeCode);
            flowNode.setTaskCode(taskCode);
            flowNode.setStep(flowNodeModel.getStep());
            flowNode.setApplyAuth(flowNodeModel.getApplyAuth());
            flowNode.setType(type);
            flowNode.setOperatorId(userModel.getUserId());
            flowNode.setOperatorRealName(userModel.getRealName());
            flowNode.setCreatedAt(now);
            flowNode.setUpdatedAt(now);
            flowNodeList.add(flowNode);
        }
        // 节点角色
        if (CollectionUtils.isNotEmpty(flowNodeRoleList)) {
            flowNodeRoleRepository.saveAll(flowNodeRoleList);
        }
        // 节点
        flowNodeRepository.saveAll(flowNodeList);
    }

    /**
     * 删除审批流节点
     *
     * @param taskNode 审批流Code
     */
    private void deleteFlowNode(String taskNode) {
        List<String> oldNodeCodeList = flowNodeRepository.queryNodeCodeByTaskCode(taskNode);
        if (CollectionUtils.isNotEmpty(oldNodeCodeList)) {
            flowNodeRoleRepository.deleteByNodeCode(oldNodeCodeList);
            flowNodeRepository.deleteByTaskCode(taskNode);
        }
    }

    /**
     * 校验审批流节点
     *
     * @param flowNodeModels 审批流节点列表
     */
    private void checkBefore(List<FlowNodeModel> flowNodeModels) {
        if (CollectionUtils.isEmpty(flowNodeModels)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批节点不能为空");
        }
        for (FlowNodeModel flowNodeModel : flowNodeModels) {
            Integer step = flowNodeModel.getStep();
            String type = flowNodeModel.getType();
            // 审批对象：SYSTEM
            if (ApprovalObjType.SYSTEM.getCode().equals(type)) {
                // 只允许第一步设置
                if (!Constant.FIRST.equals(flowNodeModel.getStep())) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "第" + step + "步骤错误：只有第一步可以设置【系统system】");
                }
                // 不允许设置角色
                if (CollectionUtils.isNotEmpty(flowNodeModel.getRoleIds())) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "第" + step + "步骤错误：当选择【系统system】 时，角色不可选");
                }
            }
            // 审批对象：ROLE
            if (ApprovalObjType.ROLE.getCode().equals(type)) {
                if (CollectionUtils.isEmpty(flowNodeModel.getRoleIds())) {
                    // 必须选择至少1个角色
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "第" + step + "步骤错误：节点角色至少1个");
                }
            }
        }
    }

    /**
     * 组装审批流
     *
     * @param flowTaskAddRequest 入参
     * @param userModel          当前用户
     * @return FlowTask
     */
    private FlowTask assembleFlowTask(FlowTaskAddRequest flowTaskAddRequest, UserModel userModel) {
        Date now = new Date();
        FlowTask flowTask = new FlowTask();
        flowTask.setTaskName(flowTaskAddRequest.getTaskName());
        flowTask.setTaskCode(UuidUtil.get32UUID());
        flowTask.setApplyCategory(flowTaskAddRequest.getApplyCategory());
        flowTask.setCommonState(flowTaskAddRequest.getCommonState());
        flowTask.setSendMsgFlag(SendMsgFlag.Y);
        flowTask.setOverdueNum(flowTaskAddRequest.getOverdueNum());
        flowTask.setOverdueUnit(OverdueUnit.DAY);
        flowTask.setRemark(flowTaskAddRequest.getRemark());
        flowTask.setOperatorId(userModel.getUserId());
        flowTask.setOperatorRealName(userModel.getRealName());
        flowTask.setCreatedAt(now);
        flowTask.setUpdatedAt(now);
        return flowTask;
    }

    /**
     * 组装审批流节点
     *
     * @param flowNodeList flowNodeList
     * @return List<FlowNodeResponse>
     */
    private List<FlowNodeResponse> assembleFlowNodeResponseList(List<FlowNode> flowNodeList) {
        return flowNodeList.stream().map(this::assembleFlowNodeResponse)
                .sorted(Comparator.comparingInt(FlowNodeResponse::getStep))
                .collect(Collectors.toList());
    }

    /**
     * 组装审批流节点
     *
     * @param flowNode flowNode
     * @return private  assembleFlowNodeResponse(FlowNode flowNode) {
     */
    private FlowNodeResponse assembleFlowNodeResponse(FlowNode flowNode) {
        FlowNodeResponse flowNodeResponse = new FlowNodeResponse();
        BeanUtils.copyProperties(flowNode, flowNodeResponse);
        List<Long> roleIdList = flowNodeRoleRepository.queryRoleIdByNodeCode(flowNode.getNodeCode());
        flowNodeResponse.setRoleIds(roleIdList);
        return flowNodeResponse;
    }

}
