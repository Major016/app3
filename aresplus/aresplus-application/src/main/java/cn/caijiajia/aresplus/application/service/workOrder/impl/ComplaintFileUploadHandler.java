package cn.caijiajia.aresplus.application.service.workOrder.impl;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.workOrder.WorkOrderConverter;
import cn.caijiajia.aresplus.application.service.FileService;
import cn.caijiajia.aresplus.application.service.approval.Approval;
import cn.caijiajia.aresplus.application.service.notary.FeatureStoreService;
import cn.caijiajia.aresplus.application.service.workOrder.AbstractWorkOrderHandler;
import cn.caijiajia.aresplus.application.service.workOrder.WorkOrderAllocationService;
import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.domain.bo.workOrder.WorkOrderDistributeResultBo;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderCreateReq;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderHandleReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderDetailVO;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcWorkOrderComplaintFileUploadMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcWorkOrderMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrder;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrderComplaintFileUpload;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrderHandleRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 投诉材料上传
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ComplaintFileUploadHandler extends AbstractWorkOrderHandler {
    @Resource
    private PlcWorkOrderMapper plcWorkOrderMapper;
    @Resource
    private PlcWorkOrderComplaintFileUploadMapper plcWorkOrderComplaintFileUploadMapper;
    @Resource
    protected PlcUserMapper plcUserMapper;
    @Resource
    private FeatureStoreService featureStoreService;
    @Resource
    private FileService fileService;
    @Resource
    private Approval approval;
    @Resource
    private WorkOrderAllocationService workOrderAllocationService;
    @Resource
    private WorkOrderConverter workOrderConverter;
    @Resource
    protected Configs configs;

    @Override
    public WorkOrderDistributeResultBo distributeWorkOrder(WorkOrderCreateReq req, PlcWorkOrder plcWorkOrder, CaseInfo caseInfo) {
        // 工单号
        String bpmNo = plcWorkOrder.getBpmNo();
        // uid是否存在
        String uid = plcWorkOrder.getUid();
        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(ErrorResponseConstant.WORK_ORDER_UID_IS_NULL_ERROR_CODE, ErrorResponseConstant.WORK_ORDER_UID_IS_NULL_ERROR_MSG);
        }

        // 输入项：案件归属
        String caseAttributionType = featureStoreService.getFeatureValueByUid(bpmNo, uid, configs.getCaseAttributionTypeFeatureKey());
        // 出让
        if (WorkOrderCaseAttributionType.C.getValue().equals(caseAttributionType)) {
            // 优先分配到反委托
            boolean isAssigned = workOrderAllocationService.distributeWorkOrder2CounterDelegation(plcWorkOrder, uid, WorkOrderGroupType.F.getCode());
            if (isAssigned) {
                return null;
            }
            // 其次分配给Themis
            this.distributeWorkOrder2Themis(plcWorkOrder, uid, WorkOrderGroupType.F.getCode());
            return null;
        }

        // 法诉
        if (WorkOrderCaseAttributionType.E.getValue().equals(caseAttributionType)) {
            // 分配给Themis
            this.distributeWorkOrder2Themis(plcWorkOrder, uid, WorkOrderGroupType.G.getCode());
            return null;
        }

        // 委外
        if (WorkOrderCaseAttributionType.B.getValue().equals(caseAttributionType)) {
            // 分配给委外
            this.distributeWorkOrder2Outer(plcWorkOrder, caseInfo);
            return null;
        }

        // 待分配
        log.info("unassigned,bpmNo:{}", bpmNo);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
        return null;
    }

    @Override
    public void saveExtra(WorkOrderCreateReq req, PlcWorkOrder plcWorkOrder) {
        // 投诉材料上传
        PlcWorkOrderComplaintFileUpload plcWorkOrderComplaintFileUpload = workOrderConverter.toPlcWorkOrderComplaintFileUpload(req);
        plcWorkOrderComplaintFileUpload.setWorkOrderId(plcWorkOrder.getId());
        plcWorkOrderComplaintFileUploadMapper.saveByHints(plcWorkOrderComplaintFileUpload, new Hints<>().ignoreNullValue(true));
    }

    @Override
    public void checkBeforeHandleOrder(WorkOrderHandleReq req) {
        // 处理类型
        String handleType = req.getHandleType();
        if (WorkOrderHandleType.REPLY_APPLY.getCode().equals(handleType)) {
            // 处理中
            if (StringUtils.isBlank(req.getFileIdEn())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "材料必须上传！");
            }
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
        // 工单处理
        if (WorkOrderHandleType.HANDLE_ORDER.getCode().equals(handleType)) {
            // 工单处理
            updatePlcWorkOrder.setOrderStatus(WorkOrderStatus.PROCESSING.getCode());
            plcWorkOrderMapper.updateByHints(updatePlcWorkOrder, plcWorkOrderCondition, new Hints<>().ignoreNullValue(true));
            // 记录处理流水-工单处理
            plcWorkOrderHandleRecordMapper.insertSelective(handelRecord);
            Long handleRecordId = handelRecord.getId();
            // 附件关联
            String fileIdEn = req.getFileIdEn();
            fileService.tryLinkFile(handleRecordId, fileIdEn);
            return;
        }
        // 处理完成
        if (WorkOrderHandleType.REPLY_APPLY.getCode().equals(handleType)) {
            // 发起审批
            ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
            approvalCreateReq.setApplyCategory(ApplyCategory.WORK_ORDER_COMPLAINT_FILE.name());
            approvalCreateReq.setApplyUserId(userId);
            // extra额外历史审批字段
            approvalCreateReq.setBpmNo(bpmNo);
            ApprovalResultResp approvalResultResp = approval.createAndAutoApproval(approvalCreateReq);
            // 审批号
            String applyNo = approvalResultResp.getApplyNo();
            String applyStatus = approvalResultResp.getApplyStatus();
            // 自动审批通过
            if (ApplyStatus.PASS.name().equals(applyStatus)) {
                updatePlcWorkOrder.setOrderStatus(WorkOrderStatus.DONE.getCode());
                updatePlcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PASS.getCode());
                updatePlcWorkOrder.setAuditId(userId);
            } else {
                updatePlcWorkOrder.setOrderStatus(WorkOrderStatus.PENDING_APPROVAL.getCode());
                updatePlcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PENDING.name());
            }
            plcWorkOrderMapper.updateByHints(updatePlcWorkOrder, plcWorkOrderCondition, new Hints<>().ignoreNullValue(true));
            // 记录处理流水-工单处理
            handelRecord.setApplyNo(applyNo);
            plcWorkOrderHandleRecordMapper.insertSelective(handelRecord);
            Long handleRecordId = handelRecord.getId();
            // 附件关联
            String fileIdEn = req.getFileIdEn();
            fileService.tryLinkFile(handleRecordId, fileIdEn);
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
            // 自动审批通过
            if (ApplyStatus.PASS.name().equals(applyStatus)) {
                updatePlcWorkOrder.setOrderStatus(WorkOrderStatus.CANCEL.getCode());
                updatePlcWorkOrder.setAuditStatus(WorkOrderAuditStatus.PASS.getCode());
                updatePlcWorkOrder.setAuditId(userId);
            } else {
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

    @Override
    public void getExtra(WorkOrderDetailVO workOrderDetailVO, Long workOrderId) {
        PlcWorkOrderComplaintFileUpload plcWorkOrderComplaintFileUpload = plcWorkOrderComplaintFileUploadMapper.selectByWorkOrderId(workOrderId);
        if (plcWorkOrderComplaintFileUpload != null) {
            workOrderDetailVO.setComplaintCategory(plcWorkOrderComplaintFileUpload.getComplaintType());
            workOrderDetailVO.setComplaintTime(plcWorkOrderComplaintFileUpload.getComplaintHappenTime());
            workOrderDetailVO.setChannelCategory(plcWorkOrderComplaintFileUpload.getChannelType());
            workOrderDetailVO.setAssetCategory(plcWorkOrderComplaintFileUpload.getAssetSourceType());
        }
    }

    /**
     * 分发法诉、资处工单至themis
     *
     * @param plcWorkOrder 工单
     * @param uid          uid
     * @param groupType    分组
     */
    private void distributeWorkOrder2Themis(PlcWorkOrder plcWorkOrder, String uid, String groupType) {
        // 是否分配成功
        boolean isDistribute = workOrderAllocationService.distributeWorkOrder2Themis(plcWorkOrder, uid, groupType);
        if (isDistribute) {
            return;
        }
        // 默认分配
        workOrderAllocationService.distributeWorkOrderForComplaintDeal(plcWorkOrder);
    }

    /**
     * 分发工单至委外
     *
     * @param plcWorkOrder 工单
     * @param caseInfo     案件
     */
    private void distributeWorkOrder2Outer(PlcWorkOrder plcWorkOrder, CaseInfo caseInfo) {
        if (caseInfo == null) {
            // 默认分配
            workOrderAllocationService.distributeWorkOrderForComplaintDeal(plcWorkOrder);
            return;
        }
        String ruleCategoryByRuleCode = workOrderAllocationService.getRuleCategoryByCaseInfo(caseInfo);
        // 是否委外规则码
        if (!RuleCategory.OUTER.name().equals(ruleCategoryByRuleCode)) {
            // 默认分配
            workOrderAllocationService.distributeWorkOrderForComplaintDeal(plcWorkOrder);
            return;
        }
        Long deptId = workOrderAllocationService.getDeptIdByCaseInfo(caseInfo);
        if (deptId == null) {
            // 默认分配
            workOrderAllocationService.distributeWorkOrderForComplaintDeal(plcWorkOrder);
            return;
        }
        List<Long> userIdList = workOrderAllocationService.getUserIdByDeptIdAndOrderType(deptId, plcWorkOrder.getOrderType());
        // 工单号
        String bpmNo = plcWorkOrder.getBpmNo();
        // 是否有符合的用户
        if (CollectionUtils.isNotEmpty(userIdList)) {
            // 分配
            log.info("distribute outer start,bpmNo:{},userIdList:{}", bpmNo, userIdList);
            workOrderAllocationService.distributeWorkOrderByUserIdList(plcWorkOrder, WorkOrderDistributeScene.OUTER.getCode() + deptId,
                    userIdList, WorkOrderGroupType.E.name());
            return;
        }
        // 获取机构负责人
        Long deptOwnerUserId = plcUserMapper.selectDeptOwnerIdByDeptIds(Collections.singletonList(deptId));
        if (deptOwnerUserId == null) {
            // 待分配
            log.info("deptOwnerUserId is null,bpmNo:{}", bpmNo);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return;
        }
        // 分配给机构负责人
        plcWorkOrder.setOperatorId(deptOwnerUserId);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
        plcWorkOrder.setGroupType(WorkOrderGroupType.E.name());
        log.info("outer distribute to deptOwnerUserId,bpmNo:{},deptOwnerUserId:{}", bpmNo, deptOwnerUserId);
    }

}