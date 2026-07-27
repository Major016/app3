package cn.fintecher.fplms.service.service.approval;

import cn.caijiajia.aresplus.dto.req.approval.ApprovalFileReq;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalSensitiveDetailReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalFileResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalSensitiveDetailResp;
import cn.caijiajia.collectionbase.enums.ApprovalObjType;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.UuidUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.QUser;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.bo.approval.ApprovalFlowBO;
import cn.fintecher.fplms.service.dto.approval.ApprovalDTO;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.model.ApplyFlowModel;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.DepartmentService;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.context.MessageSource;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 审批
 *
 * @author shijianpeng
 */
public abstract class AbstractApprovalStrategy<T> implements Approval {
    protected static final Logger logger = LoggerFactory.getLogger(AbstractApprovalStrategy.class);
    @Resource
    private DepartmentService departmentService;
    @Resource
    private MsgNoticeService msgNoticeService;
    @Resource
    private FlowTaskRepository flowTaskRepository;
    @Resource
    private FlowNodeRepository flowNodeRepository;
    @Resource
    private FlowNodeRoleRepository flowNodeRoleRepository;
    @Resource
    private CaseApplyRecordRepository caseApplyRecordRepository;
    @Resource
    private CaseApplyRecordDistributeRepository caseApplyRecordDistributeRepository;
    @Resource
    private CaseApplyRecordHistoryRepository caseApplyRecordHistoryRepository;
    @Resource
    private UserRepository userRepository;
    @Resource
    private RoleRepository roleRepository;
    @Resource
    private MessageSource messageSource;

    /**
     * 创建审批
     *
     * @param caseApplyRecordCommonRequest 入参
     * @param userModel                    用户
     * @return ApplyResponse 审批
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApplyResponse createApproval(CaseApplyRecordCommonRequest caseApplyRecordCommonRequest, UserModel userModel) {
        // 获取审批流程
        ApprovalFlowBO approvalFlowBO = this.checkAndPrepareApprovalFlowWhenFirst(caseApplyRecordCommonRequest.getApplyCategory());
        // 组装审批
        CaseApplyRecord caseApplyRecord = this.assembleCaseApplyRecord(caseApplyRecordCommonRequest, approvalFlowBO,
                userModel);
        // 组装审批流程
        List<CaseApplyRecordDistribute> caseApplyRecordDistributeList = this.assembleCaseApplyRecordDistributeList(caseApplyRecord, approvalFlowBO, userModel);
        // 保存审批
        caseApplyRecordRepository.save(caseApplyRecord);
        caseApplyRecordDistributeRepository.saveAll(caseApplyRecordDistributeList);
        // 返回
        String applyNo = caseApplyRecord.getApplyNo();
        return ApplyResponse.returnApplyResponse(applyNo);
    }

    /**
     * 获取审批
     */
    @Override
    public ApplyDetailResponse<T> getApproval(String applyNo, UserModel userModel) {
        // 获取审批
        CaseApplyRecord caseApplyRecord = caseApplyRecordRepository.queryByApplyNo(applyNo);
        if (caseApplyRecord == null) {
            return null;
        }
        // 获取审批详情
        ApplyDetailResponse<T> applyDetailResponse = this.getSimpleApproval(caseApplyRecord);
        if (applyDetailResponse == null) {
            return null;
        }
        // 获取审批流程
        applyDetailResponse.setApplyFlows(this.getApplyFlowList(caseApplyRecord));
        return applyDetailResponse;
    }

    /**
     * 获取审批敏感数据
     *
     * @param req       req
     * @param userModel 用户
     * @return ApprovalSensitiveDetailResp
     */
    @Override
    public ApprovalSensitiveDetailResp getApprovalSensitiveData(ApprovalSensitiveDetailReq req, UserModel userModel) {
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
    }

    /**
     * 获取审批文件
     *
     * @param req       入参
     * @param userModel 用户
     * @return ApprovalFileResp
     */
    @Override
    public ApprovalFileResp getApprovalFile(ApprovalFileReq req, UserModel userModel) {
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
    }

    /**
     * 审批
     *
     * @param approvalDTO 审批
     * @param userModel   用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(ApprovalDTO approvalDTO, UserModel userModel) {
        // 前置
        this.doBeforeApprove(approvalDTO, userModel);
        // 审批
        ApprovalResultDTO approvalResultDTO = this.doApprove(approvalDTO, userModel);
        // 后置
        this.doAfterApprove(approvalResultDTO, userModel);
    }

    /**
     * 尝试自动审批
     *
     * @param applyNo   审批号
     * @param userModel 用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void tryAutoApprove(String applyNo, UserModel userModel) {
        // 自动审批
        ApprovalResultDTO approvalResultDTO = this.autoApproval(applyNo, userModel);
        // 后置
        this.doAfterApprove(approvalResultDTO, userModel);
    }

    /**
     * 审批过期
     *
     * @param applyNo 审批号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void overdue(String applyNo) {
        // 过期
        this.doOverdue(applyNo);
        // 后置
        this.doAfterOverdue(applyNo);
    }

    @Override
    public boolean isCanApprove(CaseApplyRecord caseApplyRecord, UserModel userModel) {
        // 判断工单状态
        if (!ApplyStatus.PENDING.equals(caseApplyRecord.getApplyStatus())) {
            logger.info("applyStatus error,applyNo:{},userId:{}", caseApplyRecord.getApplyNo(), userModel.getUserId());
            return false;
        }
        // 判断当前用户是否可审批
        String applyNo = caseApplyRecord.getApplyNo();
        List<CaseApplyRecordDistribute> caseApplyRecordDistributeList = caseApplyRecordDistributeRepository.queryByApplyNoAndIsCurrent(applyNo, CommonFlag.YES.toString());
        if (CollectionUtils.isEmpty(caseApplyRecordDistributeList)) {
            logger.info("CaseApplyRecordDistribute is empty,applyNo:{},userId:{}", caseApplyRecord.getApplyNo(), userModel.getUserId());
            return false;
        }
        // 审批对象：仅支持角色
        String type = caseApplyRecordDistributeList.get(0).getType();
        if (!ApprovalObjType.ROLE.getCode().equals(type)) {
            logger.debug("only support ROLE,applyNo:{},userId:{}", caseApplyRecord.getApplyNo(), userModel.getUserId());
            return false;
        }
        // 判断当前用户是否可审批
        List<Long> canApproveRoleIdList = caseApplyRecordDistributeList.stream().map(CaseApplyRecordDistribute::getRoleId).filter(Objects::nonNull).collect(Collectors.toList());
        // 当前角色
        Set<Long> currentUserRoleIdList = Optional.ofNullable(userModel.getRoleIds()).orElse(Collections.emptySet());
        // 当前审批步骤权限是否角色&当前机构和子机构
        ApplyAuth applyAuth = caseApplyRecordDistributeList.get(0).getApplyAuth();
        if (ApplyAuth.DEPARTMENT.equals(applyAuth)) {
            // 是否角色包含
            boolean isContainsRole = currentUserRoleIdList.stream().anyMatch(canApproveRoleIdList::contains);
            if (!isContainsRole) {
                logger.info("not ContainsRole,applyNo:{},userId:{},currentUserRoleIdList:{}", caseApplyRecord.getApplyNo(), userModel.getUserId(), currentUserRoleIdList);
                return false;
            }
            return this.isCanApproveDepartment(caseApplyRecord, userModel);
        }
        // 当前审批步骤权限是否仅角色
        if (ApplyAuth.ROLE.equals(applyAuth)) {
            boolean isContainsRole = currentUserRoleIdList.stream().anyMatch(canApproveRoleIdList::contains);
            if (!isContainsRole) {
                logger.info("not ContainsRole,applyNo:{},userId:{},currentUserRoleIdList:{}", caseApplyRecord.getApplyNo(), userModel.getUserId(), currentUserRoleIdList);
                return false;
            }
        }
        return true;
    }

    /**
     * 当前审批步骤权限是否角色&当前机构和子机构下，是否可审批
     *
     * @param caseApplyRecord 申请
     * @param userModel 用户
     * @return boolean true 是，false 否
     */
    public boolean isCanApproveDepartment(CaseApplyRecord caseApplyRecord, UserModel userModel) {
        // 根据申请人，查询申请人机构
        Long applyUserDeptId = userRepository.findDeptByUser(caseApplyRecord.getApplyUserId());
        // 数据权限：当前所属机构下-机构及子机构
        List<Long> subDeptIdList = Optional.ofNullable(userModel.getDeptIds()).orElse(Collections.emptyList());
        if (!subDeptIdList.contains(applyUserDeptId)) {
            logger.info("not ContainsDept,applyNo:{},userId:{},subDeptIdList:{}", caseApplyRecord.getApplyNo(), userModel.getUserId(), subDeptIdList);
            return false;
        }
        return true;
    }

    /**
     * 获取审批
     *
     * @param applyNo   审批号
     * @return ApplyDetailResponse<T>
     */
    protected ApplyDetailResponse<T> getSimpleApproval(String applyNo) {
        CaseApplyRecord caseApplyRecord = caseApplyRecordRepository.queryByApplyNo(applyNo);
        if (caseApplyRecord == null) {
            return null;
        }
        return this.getSimpleApproval(caseApplyRecord);
    }

    /**
     * 获取审批
     *
     * @param caseApplyRecord caseApplyRecord
     * @return ApplyDetailResponse<T>
     */
    protected ApplyDetailResponse<T> getSimpleApproval(CaseApplyRecord caseApplyRecord) {
        ApplyDetailResponse<T> applyDetailResponse = new ApplyDetailResponse<T>();
        applyDetailResponse.setApplyNo(caseApplyRecord.getApplyNo());
        ApplyCategory applyCategory = caseApplyRecord.getApplyCategory();
        if (applyCategory != null) {
            applyDetailResponse.setApplyCategory(applyCategory.name());
        }
        applyDetailResponse.setApplyRealName(caseApplyRecord.getApplyRealName());
        applyDetailResponse.setApplyTime(caseApplyRecord.getApplyTime());
        applyDetailResponse.setApplyUserDynamicDeptName(caseApplyRecord.getApplyUserDynamicDeptName());
        return applyDetailResponse;
    }

    /**
     * 在审批结束之后
     *
     * @param approvalResultDTO 审批结果数据
     * @param userModel         当前用户
     */
    protected abstract void doBusinessAfterApproveOver(ApprovalResultDTO approvalResultDTO, UserModel userModel);

    /**
     * 在审批过期之后
     *
     * @param applyNo 审批号
     */
    protected abstract void doBusinessAfterOverdue(String applyNo);

    /**
     * 组装审批中消息
     *
     * @param caseApplyRecord 审批记录
     * @return MsgNotice 消息
     */
    protected MsgNotice buildPendingMsg(CaseApplyRecord caseApplyRecord) {
        return null;
    }

    /**
     * 组装审批通过消息
     *
     * @param caseApplyRecord 审批记录
     * @return MsgNotice 消息
     */
    protected MsgNotice buildPassMsg(CaseApplyRecord caseApplyRecord) {
        return null;
    }

    /**
     * 组装审批拒绝消息
     *
     * @param caseApplyRecord 审批记录
     * @return MsgNotice 消息
     */
    protected MsgNotice buildRejectMsg(CaseApplyRecord caseApplyRecord) {
        return null;
    }

    /**
     * 组装过期消息
     *
     * @param caseApplyRecord 审批记录
     * @return MsgNotice 消息
     */
    protected MsgNotice buildOverdueMsg(CaseApplyRecord caseApplyRecord) {
        return null;
    }

    /**
     * 组装审批中消息
     *
     * @param caseApplyRecord 审批记录
     * @param noticeMsgName   noticeMsgName
     * @return MsgNotice
     */
    protected MsgNotice assemblePendingMsg(CaseApplyRecord caseApplyRecord, NoticeMsgName noticeMsgName) {
        User user = userRepository.findById(caseApplyRecord.getApplyUserId())
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户不存在"));
        Date now = new Date();
        MsgNotice msgNotice = new MsgNotice();
        msgNotice.setNoticeType(MsgNoticeType.TASK);
        msgNotice.setMsgType(NoticeMsgType.APPROVE);
        msgNotice.setMsgName(noticeMsgName);
        String message = messageSource.getMessage(noticeMsgName.getMessageKey(noticeMsgName), null, Locale.CHINA);
        msgNotice.setMsgContent(user.getRealName() + "发起" + message + "，申请号：" + caseApplyRecord.getApplyNo() + "，请尽快审批！");
        msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD);
        msgNotice.setNoticeTime(now);
        msgNotice.setCreatedAt(now);
        msgNotice.setUpdatedAt(now);
        msgNotice.setIsDelete(0);
        return msgNotice;
    }

    /**
     * 在审批之前
     *
     * @param approvalDTO 审批数据
     * @param userModel   当前用户
     */
    private void doBeforeApprove(ApprovalDTO approvalDTO, UserModel userModel) {
        String applyNo = approvalDTO.getApplyNo();
        ApplyStatus applyStatus = approvalDTO.getApplyStatus();
        if (!ApplyStatus.PASS.equals(applyStatus) && !ApplyStatus.REJECT.equals(applyStatus)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批结果不符合规则");
        }
        CaseApplyRecord caseApplyRecord = caseApplyRecordRepository.queryByApplyNo(applyNo);
        if (ApplyStatus.OVERDUE.equals(caseApplyRecord.getApplyStatus())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该审批数据已过期，无法进行审批！");
        }
        Integer approvalStep = approvalDTO.getStep();
        Integer currentStep = caseApplyRecord.getStep();
        if (approvalStep != null && currentStep != null && !approvalStep.equals(currentStep)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该申请号已完成审批，点击审批历史查看审批详情。");
        }
        if (!ApplyStatus.PENDING.equals(caseApplyRecord.getApplyStatus())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该申请号已完成审批，点击审批历史查看审批详情。");
        }
        boolean isCanApprove = this.isCanApprove(caseApplyRecord, userModel);
        if (!isCanApprove) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您无权限审批此申请");
        }
    }

    /**
     * 审批
     *
     * @param approvalDTO 审批数据
     * @param userModel   当前用户
     * @return ApprovalResultDTO
     */
    private ApprovalResultDTO doApprove(ApprovalDTO approvalDTO, UserModel userModel) {
        String applyNo = approvalDTO.getApplyNo();
        ApplyStatus targetApplyStatus = approvalDTO.getApplyStatus();
        CaseApplyRecord caseApplyRecord = caseApplyRecordRepository.queryByApplyNoAndApplyStatus(applyNo, ApplyStatus.PENDING.name());
        CaseApplyRecordHistory caseApplyRecordHistory = this.assembleApprovalCaseApplyHistory(userModel, approvalDTO, caseApplyRecord);
        caseApplyRecordHistoryRepository.save(caseApplyRecordHistory);
        ApplyStatus resultApplyStatus = null;
        if (ApplyStatus.PASS.equals(targetApplyStatus)) {
            List<CaseApplyRecordDistribute> nextCaseApplyRecordDistributeList =
                    caseApplyRecordDistributeRepository.queryByApplyNoAndStep(applyNo, caseApplyRecord.getStep() + 1);
            if (CollectionUtils.isEmpty(nextCaseApplyRecordDistributeList)) {
                resultApplyStatus = this.doApproveWhenAllPass(caseApplyRecord, userModel);
            } else {
                this.doApproveWhenHasNextNode(caseApplyRecord, nextCaseApplyRecordDistributeList, userModel);
                resultApplyStatus = this.autoApproval(caseApplyRecord, userModel);
            }
        }
        if (ApplyStatus.REJECT.equals(targetApplyStatus)) {
            resultApplyStatus = this.doApproveWhenReject(caseApplyRecord, userModel);
        }
        return ApprovalResultDTO.builder()
                .applyNo(applyNo)
                .applyStatus(resultApplyStatus)
                .build();
    }

    /**
     * 在审批之后
     *
     * @param approvalResultDTO 审批结果数据
     * @param userModel         当前用户
     */
    private void doAfterApprove(ApprovalResultDTO approvalResultDTO, UserModel userModel) {
        String applyNo = approvalResultDTO.getApplyNo();
        ApplyStatus applyStatus = approvalResultDTO.getApplyStatus();
        if (ApplyStatus.PASS.equals(applyStatus) || ApplyStatus.REJECT.equals(applyStatus)) {
            this.doBusinessAfterApproveOver(approvalResultDTO, userModel);
        }
        this.trySendMsg(applyNo);
    }

    /**
     * 过期审批
     *
     * @param applyNo 审批号
     */
    private void doOverdue(String applyNo) {
        CaseApplyRecord caseApplyRecord = caseApplyRecordRepository.queryByApplyNo(applyNo);
        caseApplyRecord.setApplyStatus(ApplyStatus.OVERDUE);
        caseApplyRecord.setOperatorId(0L);
        caseApplyRecord.setOperatorRealName(Constants.SYSTEM_STR);
        caseApplyRecord.setUpdatedAt(new Date());
        caseApplyRecordRepository.save(caseApplyRecord);
        this.disableCurrentApprovalDistribute(applyNo);
        CaseApplyRecordHistory caseApplyRecordHistory = this.assembleOverdueCaseApplyHistory(caseApplyRecord);
        caseApplyRecordHistoryRepository.save(caseApplyRecordHistory);
    }

    /**
     * 在审批过期之后
     *
     * @param applyNo 审批号
     */
    private void doAfterOverdue(String applyNo) {
        this.doBusinessAfterOverdue(applyNo);
        this.trySendMsg(applyNo);
    }

    /**
     * 审批流转下一个节点
     *
     * @param caseApplyRecord                   审批
     * @param nextCaseApplyRecordDistributeList 审批节点
     * @param userModel                         当前用户
     * @return ApplyStatus 审批状态
     */
    private ApplyStatus doApproveWhenHasNextNode(CaseApplyRecord caseApplyRecord,
                                                 List<CaseApplyRecordDistribute> nextCaseApplyRecordDistributeList,
                                                 UserModel userModel) {
        ApplyStatus applyStatus = ApplyStatus.PENDING;
        String applyNo = caseApplyRecord.getApplyNo();
        caseApplyRecord.setApplyStatus(applyStatus);
        caseApplyRecord.setStep(caseApplyRecord.getStep() + 1);
        caseApplyRecord.setCheckTime(new Date());
        caseApplyRecord.setOperatorId(userModel.getUserId());
        caseApplyRecord.setOperatorRealName(userModel.getRealName());
        caseApplyRecordRepository.save(caseApplyRecord);
        this.disableCurrentApprovalDistribute(applyNo);
        this.enableNextApprovalDistribute(nextCaseApplyRecordDistributeList);
        return ApplyStatus.PENDING;
    }

    /**
     * 审批通过
     *
     * @param caseApplyRecord 审批
     * @param userModel       当前用户
     * @return ApplyStatus 审批状态
     */
    private ApplyStatus doApproveWhenAllPass(CaseApplyRecord caseApplyRecord, UserModel userModel) {
        ApplyStatus applyStatus = ApplyStatus.PASS;
        caseApplyRecord.setApplyStatus(applyStatus);
        caseApplyRecord.setCheckTime(new Date());
        caseApplyRecord.setOperatorId(userModel.getUserId());
        caseApplyRecord.setOperatorRealName(userModel.getRealName());
        caseApplyRecordRepository.save(caseApplyRecord);
        String applyNo = caseApplyRecord.getApplyNo();
        this.disableCurrentApprovalDistribute(applyNo);
        return ApplyStatus.PASS;
    }

    /**
     * 审批拒绝
     *
     * @param caseApplyRecord 审批
     * @param userModel       当前用户
     * @return ApplyStatus 审批状态
     */
    private ApplyStatus doApproveWhenReject(CaseApplyRecord caseApplyRecord, UserModel userModel) {
        ApplyStatus applyStatus = ApplyStatus.REJECT;
        caseApplyRecord.setApplyStatus(applyStatus);
        caseApplyRecord.setCheckTime(new Date());
        caseApplyRecord.setOperatorId(userModel.getUserId());
        caseApplyRecord.setOperatorRealName(userModel.getRealName());
        caseApplyRecordRepository.save(caseApplyRecord);
        String applyNo = caseApplyRecord.getApplyNo();
        this.disableCurrentApprovalDistribute(applyNo);
        return ApplyStatus.REJECT;
    }

    /**
     * 自动审批
     *
     * @param applyNo   审批号
     * @param userModel 当前用户
     * @return ApprovalResultDTO 审批结果
     */
    private ApprovalResultDTO autoApproval(String applyNo, UserModel userModel) {
        CaseApplyRecord caseApplyRecord = caseApplyRecordRepository.queryByApplyNo(applyNo);
        ApplyStatus applyStatus = this.autoApproval(caseApplyRecord, userModel);
        return ApprovalResultDTO.builder()
                .applyNo(applyNo)
                .applyStatus(applyStatus)
                .build();
    }

    /**
     * 自动审批
     *
     * @param caseApplyRecord 审批申请
     * @param userModel       userModel
     * @return ApplyStatus 审批状态
     */
    private ApplyStatus autoApproval(CaseApplyRecord caseApplyRecord, UserModel userModel) {
        String applyNo = caseApplyRecord.getApplyNo();
        // 查询分发下角色：仅支持审批对象：角色-ROLE（仅该对象有角色），其余审批对象，迁移审批至Aresplus
        List<Integer> autoApprovalStepList = caseApplyRecordDistributeRepository.queryByApplyNoAndRoleId(applyNo, userModel.getRoleIds());
        if (CollectionUtils.isEmpty(autoApprovalStepList)) {
            return caseApplyRecord.getApplyStatus();
        }
        Integer currentStep = caseApplyRecord.getStep();
        int maxApprovalStep = caseApplyRecordDistributeRepository.queryMaxStepByApplyNo(applyNo);
        int maxAutoApprovalStep = this.getMaxAutoApprovalStep(currentStep, maxApprovalStep, autoApprovalStepList);
        if (maxAutoApprovalStep < currentStep) {
            return caseApplyRecord.getApplyStatus();
        }
        logger.info("currentStep:{},maxAutoApprovalStep:{}", currentStep, maxAutoApprovalStep);
        ApplyStatus applyStatus = maxApprovalStep == maxAutoApprovalStep ? ApplyStatus.PASS : ApplyStatus.PENDING;
        caseApplyRecord.setApplyStatus(applyStatus);
        caseApplyRecord.setStep(maxAutoApprovalStep + 1);
        caseApplyRecord.setCheckTime(new Date());
        caseApplyRecord.setOperatorId(userModel.getUserId());
        caseApplyRecord.setOperatorRealName(userModel.getRealName());
        caseApplyRecordRepository.save(caseApplyRecord);
        List<CaseApplyRecordHistory> caseApplyRecordHistoryList = new ArrayList<>();
        for (int step = currentStep; step <= maxAutoApprovalStep; step++) {
            caseApplyRecordHistoryList.add(this.assembleApprovalCaseApplyHistoryWhenAutoApproval(userModel, caseApplyRecord, step));
        }
        caseApplyRecordHistoryRepository.saveAll(caseApplyRecordHistoryList);
        this.disableCurrentApprovalDistribute(applyNo);
        if (ApplyStatus.PENDING.equals(applyStatus)) {
            List<CaseApplyRecordDistribute> nextCaseApplyRecordDistributeList = caseApplyRecordDistributeRepository.queryByApplyNoAndStep(applyNo, maxAutoApprovalStep + 1);
            this.enableNextApprovalDistribute(nextCaseApplyRecordDistributeList);
        }
        return applyStatus;
    }

    /**
     * 获取自动审批最大Step
     *
     * @param currentStep          当前Step
     * @param maxApprovalStep      最大审批Step
     * @param autoApprovalStepList 可自动审批的StepList
     * @return Integer
     */
    private Integer getMaxAutoApprovalStep(Integer currentStep, Integer maxApprovalStep, List<Integer> autoApprovalStepList) {
        int maxAutoApprovalStep = 0;
        for (int i = currentStep; i <= maxApprovalStep; i++) {
            if (!autoApprovalStepList.contains(i)) {
                break;
            }
            maxAutoApprovalStep = i;
        }
        return maxAutoApprovalStep;
    }

    /**
     * 关闭当前审批申请分发
     *
     * @param applyNo 审批申请号
     */
    private void disableCurrentApprovalDistribute(String applyNo) {
        List<CaseApplyRecordDistribute> caseApplyRecordDistributeList =
                caseApplyRecordDistributeRepository.queryByApplyNoAndIsCurrent(applyNo, CommonFlag.YES.toString());
        if (CollectionUtils.isNotEmpty(caseApplyRecordDistributeList)) {
            caseApplyRecordDistributeList.forEach(caseApplyRecordDistribute -> caseApplyRecordDistribute.setIsCurrent(CommonFlag.NO));
            caseApplyRecordDistributeRepository.saveAll(caseApplyRecordDistributeList);
        }
    }

    /**
     * 启用下一个审批申请分发
     *
     * @param nextCaseApplyRecordDistributeList 下一个审批申请分发
     */
    private void enableNextApprovalDistribute(List<CaseApplyRecordDistribute> nextCaseApplyRecordDistributeList) {
        nextCaseApplyRecordDistributeList.forEach(caseApplyRecordDistribute -> caseApplyRecordDistribute.setIsCurrent(CommonFlag.YES));
        caseApplyRecordDistributeRepository.saveAll(nextCaseApplyRecordDistributeList);
    }

    /**
     * 创建审批时，检查并准备审批流数据
     *
     * @param applyCategory 审批类型
     * @return ApprovalFlowBO 审批流数据
     */
    private ApprovalFlowBO checkAndPrepareApprovalFlowWhenFirst(ApplyCategory applyCategory) {
        // 查询审批流配置
        Optional<FlowTask> flowTaskOptional =
                flowTaskRepository.findOne(QFlowTask.flowTask.applyCategory.eq(applyCategory));
        if (!flowTaskOptional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批流程未配置");
        }
        FlowTask flowTask = flowTaskOptional.get();
        if (!CommonState.ENABLED.equals(flowTask.getCommonState())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批流程未启用");
        }
        String taskCode = flowTask.getTaskCode();
        // 查询步骤
        List<FlowNode> flowNodeList = flowNodeRepository.findByTaskCode(taskCode);
        if (CollectionUtils.isEmpty(flowNodeList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批流程未配置");
        }
        // 审批对象：仅支持角色
        Set<String> allStepTypeSet = flowNodeList.stream()
                .map(FlowNode::getType)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());
        boolean onlyContainRole = allStepTypeSet.size() == 1 && allStepTypeSet.contains(ApprovalObjType.ROLE.getCode());
        if (!onlyContainRole) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该审批发起需要迁移，请联系系统管理员");
        }
        // 查询节点
        List<String> nodeCodeList = flowNodeList.stream().map(FlowNode::getNodeCode).collect(Collectors.toList());
        // 查询节点下角色：仅支持审批对象：角色-ROLE（仅该对象有FlowNodeRole），其余审批对象，迁移发起审批至Aresplus
        List<FlowNodeRole> flowNodeRoleList = flowNodeRoleRepository.queryByNodeCode(nodeCodeList);
        if (CollectionUtils.isEmpty(flowNodeRoleList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批流程未配置");
        }
        return ApprovalFlowBO.builder()
                .taskCode(flowTask.getTaskCode())
                .sendMsgFlag(flowTask.getSendMsgFlag())
                .overdueNum(flowTask.getOverdueNum())
                .overdueUnit(flowTask.getOverdueUnit())
                .currentStep(1)
                .flowNodeList(flowNodeList)
                .flowNodeRoleList(flowNodeRoleList)
                .build();
    }

    /**
     * 计算过期时间
     *
     * @param overdueNum  过期值
     * @param overdueUnit 过期单位
     * @return Date
     */
    private Date calculateOverdueTime(Integer overdueNum, OverdueUnit overdueUnit) {
        if (OverdueUnit.DAY.equals(overdueUnit)) {
            LocalDateTime overdueTime = LocalDateTime.now().plusDays(overdueNum);
            return Date.from(overdueTime.atZone(ZoneId.systemDefault()).toInstant());
        }
        return null;
    }

    /**
     * 获取用户动态部门名称
     *
     * @param userModel 当前用户
     * @return String
     */
    private String getApplyUserDynamicDeptName(UserModel userModel) {
        Long deptId = this.getApplyUserDynamicDeptId(userModel.getDeptId());
        if (deptId == null) {
            return null;
        }
        return departmentService.getDepartmentNameByDeptId(deptId);
    }

    /**
     * 获取用户动态部门Id
     *
     * @param deptId 机构Id
     * @return Long
     */
    private Long getApplyUserDynamicDeptId(Long deptId) {
        List<Long> deptIdList = new ArrayList<>();
        departmentService.getParentDepartments(deptId, deptIdList, 0);
        if (CollectionUtils.isEmpty(deptIdList)) {
            return null;
        }
        // 需求期望记录第三层机构
        final int thirdDeep = 3;
        int index = deptIdList.size() - thirdDeep;
        if (index < 0) {
            return deptIdList.get(0);
        }
        return deptIdList.get(index);
    }

    /**
     * 获取审批流
     *
     * @param caseApplyRecord 审批申请
     * @return List<ApplyFlowModel>
     */
    private List<ApplyFlowModel> getApplyFlowList(CaseApplyRecord caseApplyRecord) {
        String applyNo = caseApplyRecord.getApplyNo();
        List<CaseApplyRecordDistribute> allCaseApplyRecordDistributeList = caseApplyRecordDistributeRepository.queryByApplyNo(applyNo);
        List<CaseApplyRecordHistory> allCaseApplyRecordHistoryList = caseApplyRecordHistoryRepository.findByApplyNo(applyNo);
        Map<Integer, List<CaseApplyRecordHistory>> caseApplyRecordHistoryListByStepMap = allCaseApplyRecordHistoryList.stream()
                .collect(Collectors.groupingBy(caseApplyRecordHistory -> Optional.ofNullable(caseApplyRecordHistory.getStep()).orElse(1)));
        List<ApplyFlowModel> applyFlowModelList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(allCaseApplyRecordDistributeList)) {
            Map<Integer, List<CaseApplyRecordDistribute>> caseApplyRecordDistributeByStepMap = allCaseApplyRecordDistributeList.stream()
                    .collect(Collectors.groupingBy(CaseApplyRecordDistribute::getStep));
            caseApplyRecordDistributeByStepMap.forEach((step, caseApplyRecordDistributeList) -> {
                ApplyFlowModel applyFlowModel = new ApplyFlowModel();
                applyFlowModel.setStep(step);
                // 审批对象
                applyFlowModel.setType(caseApplyRecordDistributeList.get(0).getType());
                applyFlowModel.setRoleNames(this.getRoleNameList(caseApplyRecordDistributeList));
                Optional.ofNullable(caseApplyRecordHistoryListByStepMap.get(step))
                        .ifPresent(caseApplyRecordHistoryList -> {
                            caseApplyRecordHistoryListByStepMap.remove(step);
                            CaseApplyRecordHistory caseApplyRecordHistory = caseApplyRecordHistoryList.get(0);
                            applyFlowModel.setOperatorRealName(caseApplyRecordHistory.getOperatorRealName());
                            applyFlowModel.setUpdatedAt(caseApplyRecordHistory.getUpdatedAt());
                            ApplyStatus applyStatus = caseApplyRecordHistory.getApplyStatus();
                            if (applyStatus != null) {
                                applyFlowModel.setApplyStatus(applyStatus.name());
                            }
                            applyFlowModel.setApprovalOpinion(caseApplyRecordHistory.getApprovalOpinion());
                        });
                applyFlowModelList.add(applyFlowModel);
            });
        }
        // 兼容老数据
        if (caseApplyRecordHistoryListByStepMap.size() > 0) {
            caseApplyRecordHistoryListByStepMap.forEach((step, caseApplyRecordHistoryList) -> {
                caseApplyRecordHistoryList.forEach(caseApplyRecordHistory -> {
                    ApplyFlowModel applyFlowModel = new ApplyFlowModel();
                    applyFlowModel.setStep(step);
                    applyFlowModel.setRoleNames(Collections.emptyList());
                    applyFlowModel.setOperatorRealName(caseApplyRecordHistory.getOperatorRealName());
                    applyFlowModel.setUpdatedAt(caseApplyRecordHistory.getUpdatedAt());
                    ApplyStatus applyStatus = caseApplyRecordHistory.getApplyStatus();
                    if (applyStatus != null) {
                        applyFlowModel.setApplyStatus(applyStatus.name());
                    }
                    applyFlowModel.setApprovalOpinion(caseApplyRecordHistory.getApprovalOpinion());
                    applyFlowModelList.add(applyFlowModel);
                });
            });
        }
        applyFlowModelList.sort(Comparator.comparing(ApplyFlowModel::getStep, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(ApplyFlowModel::getUpdatedAt));
        return applyFlowModelList;
    }

    /**
     * 查询角色名称
     *
     * @param caseApplyRecordDistributeList 分发记录
     * @return List<String> 角色名称
     */
    private List<String> getRoleNameList(List<CaseApplyRecordDistribute> caseApplyRecordDistributeList) {
        List<Long> roleIdList = caseApplyRecordDistributeList.stream()
                .map(CaseApplyRecordDistribute::getRoleId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(roleIdList)) {
            return Collections.emptyList();
        }
        return roleRepository.queryRoleNameByRoleIds(roleIdList);
    }

    /**
     * 尝试发送消息
     *
     * @param applyNo 审批号
     */
    private void trySendMsg(String applyNo) {
        CaseApplyRecord caseApplyRecord = caseApplyRecordRepository.queryByApplyNo(applyNo);
        String taskCode = caseApplyRecord.getTaskCode();
        if (StringUtils.isBlank(taskCode)) {
            logger.info("taskCode is blank,applyNo:{}", applyNo);
            return;
        }
        FlowTask flowTask = flowTaskRepository.findByTaskCode(caseApplyRecord.getTaskCode());
        if (flowTask == null) {
            logger.info("flowTask is null,applyNo:{}", applyNo);
            return;
        }
        SendMsgFlag sendMsgFlag = flowTask.getSendMsgFlag();
        if (SendMsgFlag.Y.equals(sendMsgFlag)) {
            ApplyStatus applyStatus = caseApplyRecord.getApplyStatus();
            if (ApplyStatus.PENDING.equals(applyStatus)) {
                this.sendPendingMsg(caseApplyRecord);
            }
            if (ApplyStatus.PASS.equals(applyStatus)) {
                this.sendPassMsg(caseApplyRecord);
            }
            if (ApplyStatus.REJECT.equals(applyStatus)) {
                this.sendRejectMsg(caseApplyRecord);
            }
            if (ApplyStatus.OVERDUE.equals(applyStatus)) {
                this.sendOverdueMsg(caseApplyRecord);
            }
        }
    }

    /**
     * 发送审批中消息
     *
     * @param caseApplyRecord 审批
     */
    private void sendPendingMsg(CaseApplyRecord caseApplyRecord) {
        MsgNotice publicMsgNotice = this.buildPendingMsg(caseApplyRecord);
        if (publicMsgNotice == null) {
            return;
        }
        List<Long> userIdList = this.getNeedSendPendingMsgUser(caseApplyRecord);
        if (CollectionUtils.isEmpty(userIdList)) {
            logger.info("applyNo:{}", caseApplyRecord.getApplyNo());
            return;
        }
        userIdList.forEach(userId -> {
            MsgNotice msgNotice = new MsgNotice();
            BeanUtils.copyProperties(publicMsgNotice, msgNotice);
            msgNotice.setUserId(userId);
            msgNoticeService.saveMsgNotice(msgNotice);
        });
    }

    /**
     * 发送审批通过消息
     *
     * @param caseApplyRecord 审批
     */
    private void sendPassMsg(CaseApplyRecord caseApplyRecord) {
        MsgNotice msgNotice = this.buildPassMsg(caseApplyRecord);
        if (msgNotice == null) {
            return;
        }
        msgNotice.setUserId(caseApplyRecord.getApplyUserId());
        msgNoticeService.saveMsgNotice(msgNotice);
    }

    /**
     * 发送审批拒绝消息
     *
     * @param caseApplyRecord 审批
     */
    private void sendRejectMsg(CaseApplyRecord caseApplyRecord) {
        MsgNotice msgNotice = this.buildRejectMsg(caseApplyRecord);
        if (msgNotice == null) {
            return;
        }
        msgNotice.setUserId(caseApplyRecord.getApplyUserId());
        msgNoticeService.saveMsgNotice(msgNotice);
    }

    /**
     * 发送审批过期消息
     *
     * @param caseApplyRecord 审批
     */
    private void sendOverdueMsg(CaseApplyRecord caseApplyRecord) {
        MsgNotice msgNotice = this.buildOverdueMsg(caseApplyRecord);
        if (msgNotice == null) {
            return;
        }
        msgNotice.setUserId(caseApplyRecord.getApplyUserId());
        msgNoticeService.saveMsgNotice(msgNotice);
    }

    /**
     * 获取需要发送审批中的用户
     *
     * @param caseApplyRecord 审批
     * @return List<Long>
     */
    private List<Long> getNeedSendPendingMsgUser(CaseApplyRecord caseApplyRecord) {
        String applyNo = caseApplyRecord.getApplyNo();
        Iterable<User> userIterable = null;
        List<CaseApplyRecordDistribute> currentCaseApplyRecordDistributeList =
                caseApplyRecordDistributeRepository.queryByApplyNoAndIsCurrent(applyNo, CommonFlag.YES.toString());
        if (CollectionUtils.isEmpty(currentCaseApplyRecordDistributeList)) {
            logger.info("current distribute is empty,applyNo:{}", applyNo);
            return Collections.emptyList();
        }
        // 审批对象：仅支持角色
        String type = currentCaseApplyRecordDistributeList.get(0).getType();
        if (!ApprovalObjType.ROLE.getCode().equals(type)) {
            logger.debug("current distribute is not ROLE,applyNo:{}", applyNo);
            return Collections.emptyList();
        }
        // 获取角色id
        List<Long> roleIdList = currentCaseApplyRecordDistributeList.stream()
                .map(CaseApplyRecordDistribute::getRoleId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(roleIdList)) {
            logger.info("current distribute role is empty,applyNo:{}", applyNo);
            return Collections.emptyList();
        }
        ApplyAuth applyAuth = currentCaseApplyRecordDistributeList.get(0).getApplyAuth();
        if (ApplyAuth.ROLE.equals(applyAuth)) {
            userIterable = userRepository.findAll(QUser.user.roles.any().id.in(roleIdList));
        }
        if (ApplyAuth.DEPARTMENT.equals(applyAuth)) {
            User user = userRepository.findById(caseApplyRecord.getApplyUserId())
                    .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户不存在"));
            List<Long> parentAndCurrentDeptIdList = new ArrayList<>();
            departmentService.getParentDepartments(user.getDepartment().getId(), parentAndCurrentDeptIdList, 0);
            logger.info("applyNo:{},parentAndCurrentDeptIdList:{}", applyNo, parentAndCurrentDeptIdList);
            userIterable =
                    userRepository.findAll(QUser.user.department.id.in(parentAndCurrentDeptIdList).and(QUser.user.roles.any().id.in(roleIdList)));
        }
        if (userIterable == null) {
            return Collections.emptyList();
        }
        List<Long> userIdList = new ArrayList<>();
        userIterable.iterator().forEachRemaining(user -> userIdList.add(user.getId()));
        return userIdList;
    }

    /**
     * 组装审批分发
     *
     * @param userModel       当前用户
     * @param approvalFlowBO  审批流
     * @param caseApplyRecord 审批
     * @return List<CaseApplyRecordDistribute>
     */
    private List<CaseApplyRecordDistribute> assembleCaseApplyRecordDistributeList(CaseApplyRecord caseApplyRecord,
                                                                                  ApprovalFlowBO approvalFlowBO,
                                                                                  UserModel userModel) {
        Date now = new Date();
        List<CaseApplyRecordDistribute> caseApplyRecordDistributeList = new ArrayList<>();
        Integer currentStep = approvalFlowBO.getCurrentStep();
        List<FlowNode> flowNodeList = approvalFlowBO.getFlowNodeList();
        List<FlowNodeRole> allFlowNodeRoleList = approvalFlowBO.getFlowNodeRoleList();
        Map<String, List<FlowNodeRole>> flowNodeRoleListByNodeCodeMap = allFlowNodeRoleList.stream()
                .collect(Collectors.groupingBy(FlowNodeRole::getNodeCode));
        flowNodeList.forEach(flowNode -> {
            List<FlowNodeRole> flowNodeRoleList = flowNodeRoleListByNodeCodeMap.get(flowNode.getNodeCode());
            List<Long> roleIdList = flowNodeRoleList.stream().map(FlowNodeRole::getRoleId).collect(Collectors.toList());
            roleIdList.forEach(roleId -> {
                Integer step = flowNode.getStep();
                CaseApplyRecordDistribute caseApplyRecordDistribute = new CaseApplyRecordDistribute();
                caseApplyRecordDistribute.setApplyNo(caseApplyRecord.getApplyNo());
                caseApplyRecordDistribute.setStep(flowNode.getStep());
                caseApplyRecordDistribute.setNodeCode(flowNode.getNodeCode());
                caseApplyRecordDistribute.setApplyAuth(flowNode.getApplyAuth());
                caseApplyRecordDistribute.setRoleId(roleId);
                if (step != null && step.equals(currentStep)) {
                    caseApplyRecordDistribute.setIsCurrent(CommonFlag.YES);
                } else {
                    caseApplyRecordDistribute.setIsCurrent(CommonFlag.NO);
                }
                caseApplyRecordDistribute.setType(flowNode.getType());
                caseApplyRecordDistribute.setOperatorId(userModel.getUserId());
                caseApplyRecordDistribute.setOperatorRealName(userModel.getRealName());
                caseApplyRecordDistribute.setCreatedAt(now);
                caseApplyRecordDistribute.setUpdatedAt(now);
                caseApplyRecordDistributeList.add(caseApplyRecordDistribute);
            });
        });
        return caseApplyRecordDistributeList;
    }

    /**
     * 组装审批
     *
     * @param caseApplyRecordCommonRequest 入参
     * @param approvalFlowBO               审批流
     * @param userModel                    当前用户
     * @return CaseApplyRecord
     */
    private CaseApplyRecord assembleCaseApplyRecord(CaseApplyRecordCommonRequest caseApplyRecordCommonRequest,
                                                    ApprovalFlowBO approvalFlowBO, UserModel userModel) {
        Date now = new Date();
        CaseApplyRecord caseApplyRecord = new CaseApplyRecord();
        BeanUtils.copyProperties(caseApplyRecordCommonRequest, caseApplyRecord);
        caseApplyRecord.setApplyNo(StringUtils.isNotBlank(caseApplyRecord.getApplyNo()) ? caseApplyRecord.getApplyNo() : UuidUtil.get32UUID());
        caseApplyRecord.setApplyUserId(userModel.getUserId());
        caseApplyRecord.setApplyRealName(userModel.getRealName());
        caseApplyRecord.setApplyUserDeptId(userModel.getDeptId());
        caseApplyRecord.setApplyUserDeptName(userModel.getDeptName());
        caseApplyRecord.setApplyTime(now);
        caseApplyRecord.setApplyStatus(ApplyStatus.PENDING);
        caseApplyRecord.setStep(approvalFlowBO.getCurrentStep());
        caseApplyRecord.setTaskCode(approvalFlowBO.getTaskCode());
        caseApplyRecord.setOverdueTime(this.calculateOverdueTime(approvalFlowBO.getOverdueNum(), approvalFlowBO.getOverdueUnit()));
        caseApplyRecord.setApplyUserDynamicDeptName(this.getApplyUserDynamicDeptName(userModel));
        caseApplyRecord.setOperatorId(userModel.getUserId());
        caseApplyRecord.setOperatorRealName(userModel.getRealName());
        caseApplyRecord.setCreatedAt(now);
        caseApplyRecord.setUpdatedAt(now);
        return caseApplyRecord;
    }

    /**
     * 组装审批历史记录
     *
     * @param userModel       当前用户
     * @param approvalDTO     审批流
     * @param caseApplyRecord 审批
     * @return CaseApplyRecordHistory
     */
    private CaseApplyRecordHistory assembleApprovalCaseApplyHistory(UserModel userModel,
                                                                    ApprovalDTO approvalDTO,
                                                                    CaseApplyRecord caseApplyRecord) {
        Date now = new Date();
        ApplyStatus applyStatus = approvalDTO.getApplyStatus();
        String approvalOpinion = approvalDTO.getApprovalOpinion();
        CaseApplyRecordHistory caseApplyRecordHistory = new CaseApplyRecordHistory();
        caseApplyRecordHistory.setApplyNo(caseApplyRecord.getApplyNo());
        caseApplyRecordHistory.setApplyCategory(caseApplyRecord.getApplyCategory());
        caseApplyRecordHistory.setApplyUserId(caseApplyRecord.getApplyUserId());
        caseApplyRecordHistory.setApplyRealName(caseApplyRecord.getApplyRealName());
        caseApplyRecordHistory.setApplyTime(caseApplyRecord.getApplyTime());
        caseApplyRecordHistory.setApprovalTime(now);
        caseApplyRecordHistory.setApplyStatus(applyStatus);
        caseApplyRecordHistory.setApprovalOpinion(approvalOpinion);
        caseApplyRecordHistory.setApprovalUserId(userModel.getUserId());
        caseApplyRecordHistory.setApprovalRealName(userModel.getRealName());
        caseApplyRecordHistory.setOperatorId(userModel.getUserId());
        caseApplyRecordHistory.setOperatorRealName(userModel.getRealName());
        caseApplyRecordHistory.setCreatedAt(now);
        caseApplyRecordHistory.setUpdatedAt(now);
        caseApplyRecordHistory.setTaskCode(caseApplyRecord.getTaskCode());
        caseApplyRecordHistory.setStep(caseApplyRecord.getStep());
        return caseApplyRecordHistory;
    }

    /**
     * 组装自动审批历史记录
     *
     * @param userModel       userModel
     * @param caseApplyRecord caseApplyRecord
     * @param step            step
     * @return CaseApplyRecordHistory
     */
    private CaseApplyRecordHistory assembleApprovalCaseApplyHistoryWhenAutoApproval(UserModel userModel,
                                                                                    CaseApplyRecord caseApplyRecord,
                                                                                    Integer step) {
        Date now = new Date();
        CaseApplyRecordHistory caseApplyRecordHistory = new CaseApplyRecordHistory();
        caseApplyRecordHistory.setApplyNo(caseApplyRecord.getApplyNo());
        caseApplyRecordHistory.setApplyCategory(caseApplyRecord.getApplyCategory());
        caseApplyRecordHistory.setApplyUserId(caseApplyRecord.getApplyUserId());
        caseApplyRecordHistory.setApplyRealName(caseApplyRecord.getApplyRealName());
        caseApplyRecordHistory.setApplyTime(caseApplyRecord.getApplyTime());
        caseApplyRecordHistory.setApprovalTime(now);
        caseApplyRecordHistory.setApplyStatus(ApplyStatus.PASS);
        caseApplyRecordHistory.setApprovalOpinion("系统自动审批通过，发起人的角色同审批角色或审批节点角色相同归并审批。");
        caseApplyRecordHistory.setApprovalUserId(userModel.getUserId());
        caseApplyRecordHistory.setApprovalRealName(userModel.getRealName());
        caseApplyRecordHistory.setOperatorId(userModel.getUserId());
        caseApplyRecordHistory.setOperatorRealName(userModel.getRealName());
        caseApplyRecordHistory.setCreatedAt(now);
        caseApplyRecordHistory.setUpdatedAt(now);
        caseApplyRecordHistory.setTaskCode(caseApplyRecord.getTaskCode());
        caseApplyRecordHistory.setStep(step);
        return caseApplyRecordHistory;
    }

    /**
     * 组装审批历史记录
     *
     * @param caseApplyRecord 审批
     * @return CaseApplyRecordHistory
     */
    private CaseApplyRecordHistory assembleOverdueCaseApplyHistory(CaseApplyRecord caseApplyRecord) {
        Date now = new Date();
        CaseApplyRecordHistory caseApplyRecordHistory = new CaseApplyRecordHistory();
        caseApplyRecordHistory.setApplyNo(caseApplyRecord.getApplyNo());
        caseApplyRecordHistory.setApplyCategory(caseApplyRecord.getApplyCategory());
        caseApplyRecordHistory.setApplyUserId(caseApplyRecord.getApplyUserId());
        caseApplyRecordHistory.setApplyRealName(caseApplyRecord.getApplyRealName());
        caseApplyRecordHistory.setApplyTime(caseApplyRecord.getApplyTime());
        caseApplyRecordHistory.setApprovalTime(now);
        caseApplyRecordHistory.setApplyStatus(caseApplyRecord.getApplyStatus());
        caseApplyRecordHistory.setApprovalOpinion("审批过期");
        caseApplyRecordHistory.setApprovalUserId(0L);
        caseApplyRecordHistory.setApprovalRealName(Constants.SYSTEM_STR);
        caseApplyRecordHistory.setOperatorId(0L);
        caseApplyRecordHistory.setOperatorRealName(Constants.SYSTEM_STR);
        caseApplyRecordHistory.setCreatedAt(now);
        caseApplyRecordHistory.setUpdatedAt(now);
        caseApplyRecordHistory.setTaskCode(caseApplyRecord.getTaskCode());
        caseApplyRecordHistory.setStep(caseApplyRecord.getStep());
        return caseApplyRecordHistory;
    }

}
