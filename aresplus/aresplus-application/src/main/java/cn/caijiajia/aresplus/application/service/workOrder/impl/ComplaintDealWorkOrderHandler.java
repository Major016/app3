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
import cn.caijiajia.aresplus.domain.bo.workOrder.WorkOrderHandleResultMsg;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.dto.model.WorkOrderComplaintExt;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderCreateReq;
import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderHandleReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.dto.vo.workOrder.WorkOrderDetailVO;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * 投诉处理
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ComplaintDealWorkOrderHandler extends AbstractWorkOrderHandler {
    @Resource
    private PlcWorkOrderMapper plcWorkOrderMapper;
    @Resource
    private PlcWorkOrderComplaintDealMapper plcWorkOrderComplaintDealMapper;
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
    @Resource
    private PlcInnerssoUserMapper plcInnerssoUserMapper;
    @Resource
    private PersonalContactMapper personalContactMapper;

    @Override
    public WorkOrderDistributeResultBo distributeWorkOrder(WorkOrderCreateReq req, PlcWorkOrder plcWorkOrder, CaseInfo caseInfo) {
        // 必传校验
        Date complaintHappenTime = req.getComplaintHappenTime();
        if (complaintHappenTime == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "投诉发生时间必传");
        }
        String channelType = req.getChannelType();
        if (StringUtils.isBlank(channelType)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "渠道分类必传");
        }
        String assetSourceType = req.getAssetSourceType();
        if (StringUtils.isBlank(assetSourceType)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "资方来源分类必传");
        }
        // 工单号
        String bpmNo = plcWorkOrder.getBpmNo();
        // 投诉分类是否支持
        String complaintType = req.getComplaintType();
        boolean isSupport = this.isSupportComplaintType(complaintType);
        if (!isSupport) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该投诉分类不支持，请检查配置后，重新发起！");
        }
        // 获取案件信息
        if (caseInfo != null) {
            plcWorkOrder.setCustNo(caseInfo.getCaseNumber());
            plcWorkOrder.setName(caseInfo.getCustomerName());
            String mobile = plcWorkOrder.getMobile();
            if (StringUtils.isBlank(mobile)) {
                plcWorkOrder.setMobile(personalContactMapper.selectSelfMobile(caseInfo.getCaseNumber()));
            }
        }
        // uid是否存在
        String uid = plcWorkOrder.getUid();
        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(ErrorResponseConstant.WORK_ORDER_UID_IS_NULL_ERROR_CODE, ErrorResponseConstant.WORK_ORDER_UID_IS_NULL_ERROR_MSG);
        }

        // 输入项：案件归属
        String caseAttributionType = featureStoreService.getFeatureValueByUid(bpmNo, uid, configs.getCaseAttributionTypeFeatureKey());
        req.setCaseAttributionType(caseAttributionType);
        // 无所属/内催/D#999/空
        if (WorkOrderCaseAttributionType.A.getValue().equals(caseAttributionType)
                || WorkOrderCaseAttributionType.D.getValue().equals(caseAttributionType)
                || WorkOrderCaseAttributionType.F.getValue().equals(caseAttributionType)
                || StringUtils.isBlank(caseAttributionType)) {
            // 默认分配
            workOrderAllocationService.distributeWorkOrderForComplaintDeal(plcWorkOrder);
            return null;
        }

        // 出让
        if (WorkOrderCaseAttributionType.C.getValue().equals(caseAttributionType)) {
            // 标记创建【投诉材料上传】工单
            WorkOrderDistributeResultBo workOrderDistributeResultBo = new WorkOrderDistributeResultBo();
            workOrderDistributeResultBo.setNeedCreateComplaintFileUpload(true);
            // 判断渠道分类是否特殊支持
            Set<String> workOrderSpecialChannels = configs.getWorkOrderSpecialChannels();
            if (workOrderSpecialChannels.contains(channelType)) {
                // 默认分配
                workOrderAllocationService.distributeWorkOrderForComplaintDeal(plcWorkOrder);
                return workOrderDistributeResultBo;
            }
            // 优先分配到反委托
            boolean isAssigned = workOrderAllocationService.distributeWorkOrder2CounterDelegation(plcWorkOrder, uid, WorkOrderGroupType.F.getCode());
            if (isAssigned) {
                return workOrderDistributeResultBo;
            }
            // 其次分配给Themis
            this.distributeWorkOrder2Themis(plcWorkOrder, uid, WorkOrderGroupType.F.getCode());
            return workOrderDistributeResultBo;
        }

        // 法诉
        if (WorkOrderCaseAttributionType.E.getValue().equals(caseAttributionType)) {
            // 标记创建【投诉材料上传】工单
            WorkOrderDistributeResultBo workOrderDistributeResultBo = new WorkOrderDistributeResultBo();
            workOrderDistributeResultBo.setNeedCreateComplaintFileUpload(true);
            // 判断渠道分类是否特殊支持
            Set<String> workOrderSpecialChannels = configs.getWorkOrderSpecialChannels();
            if (workOrderSpecialChannels.contains(channelType)) {
                // 默认分配
                workOrderAllocationService.distributeWorkOrderForComplaintDeal(plcWorkOrder);
                return workOrderDistributeResultBo;
            }
            // 分配给Themis
            this.distributeWorkOrder2Themis(plcWorkOrder, uid, WorkOrderGroupType.G.getCode());
            return workOrderDistributeResultBo;
        }

        // 委外
        if (WorkOrderCaseAttributionType.B.getValue().equals(caseAttributionType)) {
            // 分配给委外
            return this.distributeWorkOrder2Outer(req, plcWorkOrder, caseInfo);
        }

        // 待分配
        log.info("unassigned,bpmNo:{}", bpmNo);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
        return null;
    }

    @Override
    public void saveExtra(WorkOrderCreateReq req, PlcWorkOrder plcWorkOrder) {
        // 投诉处理
        PlcWorkOrderComplaintDeal plcWorkOrderComplaintDeal = workOrderConverter.toPlcWorkOrderComplaintDeal(req);
        plcWorkOrderComplaintDeal.setWorkOrderId(plcWorkOrder.getId());
        Long operatorId = plcWorkOrder.getOperatorId();
        if (operatorId != null) {
            // 默认责任人
            plcWorkOrderComplaintDeal.setLiableStaffId(this.getOperatorDeptInnerUserName(operatorId));
        }
        plcWorkOrderComplaintDealMapper.saveByHints(plcWorkOrderComplaintDeal, new Hints<>().ignoreNullValue(true));
    }

    @Override
    public void checkBeforeHandleOrder(WorkOrderHandleReq req) {
        // 处理类型
        String handleType = req.getHandleType();
        if (WorkOrderHandleType.REPLY_APPLY.getCode().equals(handleType)) {
            // 处理中
            if (StringUtils.isBlank(req.getDarkIndustryMark())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "疑似黑产标记必填！");
            }
            if (StringUtils.isBlank(req.getDealType())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "处理方式必填！");
            }
            if (StringUtils.isBlank(req.getClosureType())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "结案类型必填！");
            }
            if (StringUtils.isBlank(req.getLiableStaffId())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "责任人必填！");
            }
            if (StringUtils.isBlank(req.getCollectionStage())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "催收阶段必填！");
            }
            if (StringUtils.isBlank(req.getHandleResult())) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "处理意见必填！");
            }
            if (req.getInvolvesDocument9()==null) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "是否9号文必填！");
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
            // 扩展表更新
            PlcWorkOrderComplaintDeal plcWorkOrderComplaintDeal = workOrderConverter.toPlcWorkOrderComplaintDeal(req);
            Long plcWorkOrderComplaintDealId = plcWorkOrderComplaintDealMapper.selectIdByWorkOrderId(workOrderId);
            plcWorkOrderComplaintDeal.setId(plcWorkOrderComplaintDealId);
            plcWorkOrderComplaintDeal.setWorkOrderId(workOrderId);
            if(req.getInvolvesDocument9()!=null){
                WorkOrderComplaintExt ext = new WorkOrderComplaintExt();
                ext.setInvolvesDocument9(req.getInvolvesDocument9());
                plcWorkOrderComplaintDeal.setExtInfo(JSON.toJSONString( ext));
            }

            plcWorkOrderComplaintDealMapper.updateByPrimaryKeyHints(plcWorkOrderComplaintDeal, new Hints<>().ignoreNullValue(true));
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
            updatePlcWorkOrder.setOrderStatus(WorkOrderStatus.DONE.getCode());
            plcWorkOrderMapper.updateByHints(updatePlcWorkOrder, plcWorkOrderCondition, new Hints<>().ignoreNullValue(true));
            // 扩展表更新
            PlcWorkOrderComplaintDeal plcWorkOrderComplaintDeal = workOrderConverter.toPlcWorkOrderComplaintDeal(req);
            Long plcWorkOrderComplaintDealId = plcWorkOrderComplaintDealMapper.selectIdByWorkOrderId(workOrderId);
            plcWorkOrderComplaintDeal.setId(plcWorkOrderComplaintDealId);
            plcWorkOrderComplaintDeal.setWorkOrderId(workOrderId);
            if(req.getInvolvesDocument9()!=null){
                WorkOrderComplaintExt ext = new WorkOrderComplaintExt();
                ext.setInvolvesDocument9(req.getInvolvesDocument9());
                plcWorkOrderComplaintDeal.setExtInfo(JSON.toJSONString( ext));
            }
            plcWorkOrderComplaintDealMapper.updateByPrimaryKeyHints(plcWorkOrderComplaintDeal, new Hints<>().ignoreNullValue(true));
            // 记录处理流水-工单处理
            plcWorkOrderHandleRecordMapper.insertSelective(handelRecord);
            Long handleRecordId = handelRecord.getId();
            // 附件关联
            String fileIdEn = req.getFileIdEn();
            fileService.tryLinkFile(handleRecordId, fileIdEn);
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
        PlcWorkOrderComplaintDeal plcWorkOrderComplaintDeal = plcWorkOrderComplaintDealMapper.selectByWorkOrderId(workOrderId);
        if (plcWorkOrderComplaintDeal != null) {
            workOrderDetailVO.setComplaintDeal(workOrderConverter.toComplaintDealVO(plcWorkOrderComplaintDeal));
            workOrderDetailVO.setComplaintCategory(plcWorkOrderComplaintDeal.getComplaintType());
            workOrderDetailVO.setComplaintTime(plcWorkOrderComplaintDeal.getComplaintHappenTime());
            workOrderDetailVO.setChannelCategory(plcWorkOrderComplaintDeal.getChannelType());
            workOrderDetailVO.setAssetCategory(plcWorkOrderComplaintDeal.getAssetSourceType());
            if(StringUtils.isNotBlank(plcWorkOrderComplaintDeal.getExtInfo())){
                WorkOrderComplaintExt ext = JSONObject.parseObject(plcWorkOrderComplaintDeal.getExtInfo(), WorkOrderComplaintExt.class);
                workOrderDetailVO.setInvolvesDocument9(ext.getInvolvesDocument9());
            }
        }
    }

    /**
     * 构建工单结果扩展字段
     *
     * @param msg          消息
     * @param plcWorkOrder 工单
     */
    @Override
    protected void assembleWorkOrderResultExtra(WorkOrderHandleResultMsg msg, PlcWorkOrder plcWorkOrder) {
        PlcWorkOrderComplaintDeal plcWorkOrderComplaintDeal = plcWorkOrderComplaintDealMapper.selectByWorkOrderId(plcWorkOrder.getId());
        if (plcWorkOrderComplaintDeal != null) {
            // 疑似黑产标记
            msg.setDarkIndustryLabel(plcWorkOrderComplaintDeal.getDarkIndustryMark());
            // 处理方式
            msg.setDealType(plcWorkOrderComplaintDeal.getDealType());
            // 结案类型
            msg.setClosureType(plcWorkOrderComplaintDeal.getClosureType());
            if(StringUtils.isNotBlank(plcWorkOrderComplaintDeal.getExtInfo())){
                WorkOrderComplaintExt ext = JSONObject.parseObject(plcWorkOrderComplaintDeal.getExtInfo(), WorkOrderComplaintExt.class);
                msg.setInvolvesDocument9(ext.getInvolvesDocument9());
            }
            //查首联时间
            PlcWorkOrderHandleRecord firstOrder = plcWorkOrderHandleRecordMapper.selectFirstHandleByParam(plcWorkOrder.getBpmNo());
            if(firstOrder!=null){
                msg.setFirstContactTime(firstOrder.getCreatedAt());
            }
        }
        // 有责原因
        msg.setResponsibleCause("无");
        // 报备结案原因
        msg.setCloseReason("不涉及");
        // 资方非投诉件分类
        msg.setAssetNotComplaintType("不涉及");
    }

    /**
     * 获取处理人的机构负责人北森用户名
     *
     * @param operatorId 操作人
     * @return String
     */
    private String getOperatorDeptInnerUserName(Long operatorId) {
        PlcUser leader = plcUserMapper.getLeaderByUserId(operatorId);
        if (leader == null) {
            return null;
        }
        String userUid = leader.getUserUid();
        if (StringUtils.isBlank(userUid)) {
            return null;
        }
        PlcInnerssoUser plcInnerssoUser = plcInnerssoUserMapper.selectByUseruidAndIsDeleted(userUid, CommonFlag.NO.getCodeIntValue().byteValue());
        if (plcInnerssoUser == null) {
            return null;
        }
        return plcInnerssoUser.getUserName();
    }

    /**
     * 是否支持该投诉分类
     *
     * @param complaintType 投诉分类
     * @return boolean true 是 false 否
     */
    private boolean isSupportComplaintType(String complaintType) {
        if (StringUtils.isBlank(complaintType)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "投诉分类必传");
        }
        // 贷后投诉处理工单支持的投诉分类
        Set<String> supportComplaintTypes = configs.getComplaintDealSupportComplaintTypes().keySet();
        for (String complaintDealSupportType : supportComplaintTypes) {
            if (complaintType.startsWith(complaintDealSupportType)) {
                return true;
            }
        }
        return false;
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
     * @param req          req
     * @param plcWorkOrder 工单
     * @param caseInfo     案件
     * @return WorkOrderDistributeResultBo
     */
    private WorkOrderDistributeResultBo distributeWorkOrder2Outer(WorkOrderCreateReq req, PlcWorkOrder plcWorkOrder, CaseInfo caseInfo) {
        if (caseInfo == null) {
            // 默认分配
            workOrderAllocationService.distributeWorkOrderForComplaintDeal(plcWorkOrder);
            return null;
        }
        String ruleCategoryByRuleCode = workOrderAllocationService.getRuleCategoryByCaseInfo(caseInfo);
        // 是否委外规则码
        if (!RuleCategory.OUTER.name().equals(ruleCategoryByRuleCode)) {
            // 默认分配
            workOrderAllocationService.distributeWorkOrderForComplaintDeal(plcWorkOrder);
            return null;
        }
        // 标记创建【投诉材料上传】工单
        WorkOrderDistributeResultBo workOrderDistributeResultBo = new WorkOrderDistributeResultBo();
        workOrderDistributeResultBo.setNeedCreateComplaintFileUpload(true);
        // 判断渠道分类是否特殊支持
        String channelType = req.getChannelType();
        Set<String> workOrderSpecialChannels = configs.getWorkOrderSpecialChannels();
        if (workOrderSpecialChannels.contains(channelType)) {
            // 默认分配
            workOrderAllocationService.distributeWorkOrderForComplaintDeal(plcWorkOrder);
            return workOrderDistributeResultBo;
        }
        Long deptId = workOrderAllocationService.getDeptIdByCaseInfo(caseInfo);
        if (deptId == null) {
            // 默认分配
            workOrderAllocationService.distributeWorkOrderForComplaintDeal(plcWorkOrder);
            return workOrderDistributeResultBo;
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
            return workOrderDistributeResultBo;
        }
        // 获取机构负责人
        Long deptOwnerUserId = plcUserMapper.selectDeptOwnerIdByDeptIds(Collections.singletonList(deptId));
        if (deptOwnerUserId == null) {
            // 待分配
            log.info("deptOwnerUserId is null,bpmNo:{}", bpmNo);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return workOrderDistributeResultBo;
        }
        // 分配给机构负责人
        plcWorkOrder.setOperatorId(deptOwnerUserId);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
        plcWorkOrder.setGroupType(WorkOrderGroupType.E.name());
        log.info("outer distribute to deptOwnerUserId,bpmNo:{},deptOwnerUserId:{}", bpmNo, deptOwnerUserId);
        return workOrderDistributeResultBo;
    }

}