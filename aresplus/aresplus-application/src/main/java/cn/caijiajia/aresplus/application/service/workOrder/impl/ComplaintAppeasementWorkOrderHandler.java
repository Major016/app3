package cn.caijiajia.aresplus.application.service.workOrder.impl;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.service.approval.Approval;
import cn.caijiajia.aresplus.application.service.workOrder.AbstractWorkOrderHandler;
import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.domain.bo.workOrder.WorkOrderDistributeResultBo;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderCreateReq;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderHandleReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcWorkOrderHandleRecordMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcWorkOrderMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrder;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrderHandleRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 投诉安抚
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ComplaintAppeasementWorkOrderHandler extends AbstractWorkOrderHandler {
    @Resource
    private PlcWorkOrderMapper plcWorkOrderMapper;
    @Resource
    private PlcWorkOrderHandleRecordMapper plcWorkOrderHandleRecordMapper;
    @Resource
    private Approval approval;
    @Resource
    protected Configs configs;

    @Override
    public WorkOrderDistributeResultBo distributeWorkOrder(WorkOrderCreateReq req, PlcWorkOrder plcWorkOrder, CaseInfo caseInfo) {
        // 待迁移 cn.caijiajia.aresplus.consumer.WorkOrderConsumer
        throw new CjjServerException(ErrorResponseConstant.COMMON_CODE, "逻辑待迁移！");
    }

    @Override
    public void checkBeforeHandleOrder(WorkOrderHandleReq req) {
        // 处理类型
        String handleType = req.getHandleType();
        if (WorkOrderHandleType.REPLY_APPLY.getCode().equals(handleType)) {
            // 处理中
            if (StringUtils.isBlank(req.getHandleResult())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "处理意见必填！");
            }
        }
        if (WorkOrderHandleType.REPLY_APPLY.getCode().equals(handleType)) {
            // 作废
            if (StringUtils.isBlank(req.getHandleResult())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "处理意见必填！");
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handleOrder(WorkOrderHandleReq req, PlcWorkOrder plcWorkOrder) {
        Long workOrderId = plcWorkOrder.getId();
        String bpmNo = req.getBpmNo();
        CurrentUserReq currentUserReq = req.getCurrentUserReq();
        Long userId = currentUserReq.getUserId();
        // 处理类型
        String handleType = req.getHandleType();
        WorkOrderHandleType workOrderHandleType = INameConvertEnumUtils.convertToEnum(WorkOrderHandleType.class, handleType);
        if (workOrderHandleType == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "工单处理类型错误，请联系管理员！");
        }
        // 记录处理流水-工单处理
        PlcWorkOrderHandleRecord handelRecord = super.assembleHandleRecord(req, workOrderHandleType, userId);
        // 更新工单条件
        Condition<PlcWorkOrder> plcWorkOrderCondition = new Condition<>(PlcWorkOrder.class);
        plcWorkOrderCondition.and().andEqual(PlcWorkOrder::getId, workOrderId);
        // 更新内容
        PlcWorkOrder updatePlcWorkOrder = new PlcWorkOrder();
        updatePlcWorkOrder.setUpdatedBy(userId.toString());
        updatePlcWorkOrder.setTaskType(req.getTaskType());
        updatePlcWorkOrder.setSessionType(req.getSessionType());
        // 工单处理
        if (WorkOrderHandleType.HANDLE_ORDER.getCode().equals(handleType)) {
            // 工单处理
            updatePlcWorkOrder.setOrderStatus(WorkOrderStatus.PROCESSING.getCode());
            plcWorkOrderMapper.updateByHints(updatePlcWorkOrder, plcWorkOrderCondition, new Hints<>().ignoreNullValue(true));
            // 记录处理流水-工单处理
            plcWorkOrderHandleRecordMapper.insertSelective(handelRecord);
            return;
        }
        // 处理完成
        if (WorkOrderHandleType.REPLY_APPLY.getCode().equals(handleType)) {
            updatePlcWorkOrder.setOrderStatus(WorkOrderStatus.DONE.getCode());
            plcWorkOrderMapper.updateByHints(updatePlcWorkOrder, plcWorkOrderCondition, new Hints<>().ignoreNullValue(true));
            // 记录处理流水-工单处理
            plcWorkOrderHandleRecordMapper.insertSelective(handelRecord);
            return;
        }
        // 作废
        if (WorkOrderHandleType.CANCEL_WORKER_ORDER.getCode().equals(handleType)) {
            // 发起审批
            ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
            approvalCreateReq.setApplyCategory(ApplyCategory.WORK_ORDER_CANCEL.name());
            approvalCreateReq.setApplyUserId(userId);
            // extra额外历史审批字段
            approvalCreateReq.setBpmNo(bpmNo);
            ApprovalResultResp approvalResultResp = approval.createAndAutoApproval(approvalCreateReq);
            // 审批号
            String applyNo = approvalResultResp.getApplyNo();
            String applyStatus = approvalResultResp.getApplyStatus();
            // 判断审批结果
            if (ApplyStatus.PASS.name().equals(applyStatus)) {
                // 审批通过
                updatePlcWorkOrder.setOrderStatus(WorkOrderStatus.CANCEL.getCode());
                updatePlcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PASS.getCode());
                updatePlcWorkOrder.setAuditId(userId);
            } else {
                // 待审批
                updatePlcWorkOrder.setOrderStatus(WorkOrderStatus.PENDING_APPROVAL.getCode());
                updatePlcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PENDING.name());
            }
            plcWorkOrderMapper.updateByHints(updatePlcWorkOrder, plcWorkOrderCondition, new Hints<>().ignoreNullValue(true));
            // 记录处理流水-工单处理
            handelRecord.setApplyNo(applyNo);
            plcWorkOrderHandleRecordMapper.insertSelective(handelRecord);
            // 记录工单流水-工单发起审批
            PlcWorkOrderHandleRecord applyCreateHandelRecord = super.assembleApplyCreateHandleRecord(bpmNo, userId, applyNo);
            plcWorkOrderHandleRecordMapper.insertSelective(applyCreateHandelRecord);
            // 是否审批通过
            if (ApplyStatus.PASS.name().equals(applyStatus)) {
                // 记录工单流水-审批通过
                PlcWorkOrderHandleRecord applyPassHandelRecord = super.assembleApplyPassHandleRecord(bpmNo, userId, applyNo);
                plcWorkOrderHandleRecordMapper.insertSelective(applyPassHandelRecord);
            }
            return;
        }
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "不支持的操作！");
    }


}