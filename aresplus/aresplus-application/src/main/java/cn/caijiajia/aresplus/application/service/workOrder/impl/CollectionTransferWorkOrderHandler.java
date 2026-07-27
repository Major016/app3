package cn.caijiajia.aresplus.application.service.workOrder.impl;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.config.SwitchConfigs;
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
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfoRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrder;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrderHandleRecord;
import cn.caijiajia.collection.common.req.ThemisCaseJudgeReq;
import cn.caijiajia.collection.common.resp.ThemisCaseJudgeResp;
import cn.caijiajia.collection.feignclient.FeatureKeyFeignClient;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 催收转办
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class CollectionTransferWorkOrderHandler extends AbstractWorkOrderHandler {
    @Resource
    private PlcWorkOrderMapper plcWorkOrderMapper;
    @Resource
    private PlcWorkOrderHandleRecordMapper plcWorkOrderHandleRecordMapper;
    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;
    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private FeatureStoreService featureStoreService;
    @Resource
    private WorkOrderAllocationService workOrderAllocationService;
    @Resource
    private Approval approval;
    @Resource
    private FeatureKeyFeignClient featureKeyFeignClient;
    @Resource
    private SwitchConfigs switchConfigs;
    @Resource
    protected Configs configs;

    @Override
    public WorkOrderDistributeResultBo distributeWorkOrder(WorkOrderCreateReq req, PlcWorkOrder plcWorkOrder, CaseInfo caseInfo) {
        // 工单号
        String bpmNo = plcWorkOrder.getBpmNo();
        // 拒单开关
        Integer workOrderRefuseSwitch = switchConfigs.getWorkOrderRefuseSwitch();

        // Ares：uid是否存在
        String uid = plcWorkOrder.getUid();
        // 是否非Ares案件
        boolean isNotAresCase = caseInfo == null;
        // 是否非Themis案件
        boolean isNotThemisCase = false;
        if (StringUtils.isNotBlank(uid)) {
            // 查询是否是themis案件
            ThemisCaseJudgeReq themisCaseJudgeReq = new ThemisCaseJudgeReq();
            themisCaseJudgeReq.setUid(uid);
            ThemisCaseJudgeResp themisCaseJudgeResp = featureKeyFeignClient.isThemisCase(themisCaseJudgeReq);
            isNotThemisCase = themisCaseJudgeResp != null && !themisCaseJudgeResp.getResult();
        }
        boolean isCaseNotExists = StringUtils.isBlank(uid) || (isNotAresCase && isNotThemisCase);
        if (isCaseNotExists) {
            // 拒单开关是否开启
            if (CommonFlag.YES.getCodeIntValue().equals(workOrderRefuseSwitch)) {
                log.debug("workOrderRefuseSwitch is 1,reject,bpmNo:{}", bpmNo);
                throw new CjjClientException(ErrorResponseConstant.WORK_ORDER_UID_IS_NULL_ERROR_CODE, ErrorResponseConstant.WORK_ORDER_UID_IS_NULL_ERROR_MSG);
            }
            // 待分配
            log.info("unassigned caseInfo is null,bpmNo:{}", bpmNo);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return null;
        }

        // 任务摘要是否是遗留事项
        String taskType = plcWorkOrder.getTaskType();
        if (WorkOrderTaskType.REMAIN_MATTER.name().equals(taskType)) {
            // 待分配
            log.info("unassigned taskType is REMAIN_MATTER,bpmNo:{}", bpmNo);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return null;
        }

        // 输入项：案件归属
        String caseAttributionType = featureStoreService.getFeatureValueByUid(bpmNo, uid, configs.getCaseAttributionTypeFeatureKey());
        String realType = WorkOrderCaseAttributionType.fingValue(caseAttributionType);
        if (StringUtils.isBlank(realType)) {
            // 拒单开关是否开启
            if (CommonFlag.YES.getCodeIntValue().equals(workOrderRefuseSwitch)) {
                // 空
                if (StringUtils.isBlank(caseAttributionType)) {
                    throw new CjjClientException(ErrorResponseConstant.WORK_ORDER_ORDER_TYPE_IS_NULL_ERROR_CODE, ErrorResponseConstant.WORK_ORDER_ORDER_TYPE_IS_NULL_ERROR_MSG);
                }
                // 无所属
                if (WorkOrderCaseAttributionType.A.getValue().equals(caseAttributionType)) {
                    throw new CjjClientException(ErrorResponseConstant.WORK_ORDER_ORDER_TYPE_IS_NOTHING_ERROR_CODE, ErrorResponseConstant.WORK_ORDER_ORDER_TYPE_IS_NOTHING_ERROR_MSG);
                }
                // D#999
                if (WorkOrderCaseAttributionType.F.getValue().equals(caseAttributionType)) {
                    throw new CjjClientException(ErrorResponseConstant.WORK_ORDER_ORDER_TYPE_IS_D999_ERROR_CODE, ErrorResponseConstant.WORK_ORDER_ORDER_TYPE_IS_D999_ERROR_MSG);
                }
            }
            // 待分配
            log.info("unassigned caseAttributionType is blank,caseAttributionType:{}", caseAttributionType);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return null;
        }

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
            // 诉讼:按照Themis案件分配，分配工单
            log.info("themis distribute,bpmNo:{}", bpmNo);
            this.distributeWorkOrder2Themis(plcWorkOrder, uid, WorkOrderGroupType.G.getCode());
            return null;
        }

        // 按照催收方式分配
        if (caseInfo == null) {
            // 拒单开关是否开启
            if (CommonFlag.YES.getCodeIntValue().equals(workOrderRefuseSwitch)) {
                log.debug("workOrderRefuseSwitch is 1,reject,bpmNo:{}", bpmNo);
                throw new CjjClientException(ErrorResponseConstant.WORK_ORDER_UID_IS_NULL_ERROR_CODE, ErrorResponseConstant.WORK_ORDER_UID_IS_NULL_ERROR_MSG);
            }
            // 待分配
            log.info("unassigned caseInfo is null,bpmNo:{}", bpmNo);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return null;
        }
        String caseNumber = caseInfo.getCaseNumber();
        String ruleCategory = caseInfo.getRuleCategory();
        // 尝试分配给电催
        if (RuleCategory.TEL.name().equals(ruleCategory)) {
            // 查看分案结果表
            CaseInfoRecord caseInfoRecord = plcCaseInfoRecordMapper.findByCaseNumber(caseNumber);
            if (caseInfoRecord == null || caseInfoRecord.getCurrentCollectorId() == null) {
                // 待分配
                log.info("tel caseInfoRecord is null or currentCollectorId blank,bpmNo:{}", bpmNo);
                plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
                return null;
            }
            // 分配主催
            Long currentCollectorId = caseInfoRecord.getCurrentCollectorId();
            plcWorkOrder.setOperatorId(currentCollectorId);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
            plcWorkOrder.setGroupType(WorkOrderGroupType.D.name());
            log.info("tel distribute to currentCollectorId,bpmNo:{},currentCollectorId:{}", bpmNo, currentCollectorId);
            return null;
        }

        // 尝试分配给委外
        if (RuleCategory.OUTER.name().equals(ruleCategory)) {
            // 查询分案记录
            CaseInfoRecord caseInfoRecord = plcCaseInfoRecordMapper.findByCaseNumber(caseNumber);
            if (caseInfoRecord == null || StringUtils.isBlank(caseInfoRecord.getDeptCode())) {
                // 未分配案件,待分配
                log.info("outer caseInfoRecord is null or deptCode blank,bpmNo:{}", bpmNo);
                plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
                return null;
            }
            // 查询规则码对应的类型
            String ruleCategoryByRuleCode = workOrderAllocationService.getRuleCategoryByCaseInfo(caseInfo);
            // 委外内催同分案：是否电催类型规则码
            if (RuleCategory.TEL.name().equals(ruleCategoryByRuleCode)) {
                // 分给主催
                Long currentCollectorId = caseInfoRecord.getCurrentCollectorId();
                plcWorkOrder.setOperatorId(currentCollectorId);
                plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
                plcWorkOrder.setGroupType(WorkOrderGroupType.E.name());
                log.info("outer distribute to currentCollectorId,bpmNo:{},currentCollectorId:{}", bpmNo, currentCollectorId);
                return null;
            }
            // 获取部门Id
            String deptCode = caseInfoRecord.getDeptCode();
            Long deptId = plcDepartmentMapper.selectIdByDeptCode(deptCode);
            // 获取催收转办资源Id
            String orderType = plcWorkOrder.getOrderType();
            // 工单资源映射
            List<Long> userIdList = workOrderAllocationService.getUserIdByDeptIdAndOrderType(deptId, orderType);
            // 是否有符合的用户
            if (CollectionUtils.isNotEmpty(userIdList)) {
                // 分配
                log.info("outer distribute to userId,bpmNo:{},deptId:{},userIdList:{}", bpmNo, deptId, userIdList);
                workOrderAllocationService.distributeWorkOrderByUserIdList(plcWorkOrder, WorkOrderDistributeScene.OUTER.getCode() + deptId,
                        userIdList, WorkOrderGroupType.E.name());
                return null;
            }
            // 获取机构负责人
            Long deptOwnerUserIdByCompanyCode = plcUserMapper.selectDeptOwnerIdByDeptIds(Collections.singletonList(deptId));
            if (deptOwnerUserIdByCompanyCode == null) {
                // 待分配
                log.info("deptOwnerUserIdByCompanyCode is null,bpmNo:{}", bpmNo);
                plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
                return null;
            }
            // 分配给机构负责人
            plcWorkOrder.setOperatorId(deptOwnerUserIdByCompanyCode);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
            plcWorkOrder.setGroupType(WorkOrderGroupType.E.name());
            log.info("outer distribute to deptOwnerUserId,bpmNo:{},deptOwnerUserId:{}", bpmNo, deptOwnerUserIdByCompanyCode);
            return null;
        }

        // 是否要分配给主催
        boolean isShouldDistribute2CurrentCollector = StringUtils.isBlank(ruleCategory)
                || !Arrays.asList(RuleCategory.TEL.name(), RuleCategory.OUTER.name()).contains(ruleCategory);
        if (isShouldDistribute2CurrentCollector) {
            // 空催收方式 或者 非电催、委外
            log.info("not tel or outer,bpmNo:{}", bpmNo);
            // 工单尝试分配给主催
            workOrderAllocationService.tryDistribute2CurrentCollector(plcWorkOrder, caseNumber, WorkOrderGroupType.D.getCode());
            return null;
        }

        // 待分配
        log.info("unassigned,bpmNo:{}", bpmNo);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
        return null;
    }

    @Override
    public void checkBeforeHandleOrder(WorkOrderHandleReq req) {
        // 处理类型
        String handleType = req.getHandleType();
        if (WorkOrderHandleType.REPLY_APPLY.getCode().equals(handleType)) {
            // 处理中
            if (StringUtils.isBlank(req.getContactPhone())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "联系电话必填！");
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
            return;
        }
        // 处理完成
        if (WorkOrderHandleType.REPLY_APPLY.getCode().equals(handleType)) {
            // 发起审批
            ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
            approvalCreateReq.setApplyCategory(ApplyCategory.WORK_ORDER.name());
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
                updatePlcWorkOrder.setOrderStatus(WorkOrderStatus.DONE.getCode());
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
        // 待分配
        String bpmNo = plcWorkOrder.getBpmNo();
        log.info("unassigned themis,bpmNo:{},uid:{}", bpmNo, uid);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
    }

}