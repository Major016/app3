package cn.fintecher.fplms.service.service.approval;

import cn.caijiajia.aresplus.dto.req.approval.ApprovalFileReq;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalSensitiveDetailReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalFileResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalSensitiveDetailResp;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.service.dto.approval.ApprovalDTO;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.service.approval.impl.*;
import cn.fintecher.fplms.service.utils.SpringContextUtils;

/**
 * 审批
 *
 * @author shijianpeng
 */
public interface Approval {

    /**
     * 创建审批
     *
     * @param caseApplyRecordCommonRequest 入参
     * @param userModel                    用户
     * @return ApplyResponse
     */
    ApplyResponse createApproval(CaseApplyRecordCommonRequest caseApplyRecordCommonRequest, UserModel userModel);

    /**
     * 获取审批申请
     *
     * @param applyNo   申请号
     * @param userModel 用户
     * @return ApplyDetailResponse
     */
    ApplyDetailResponse<?> getApproval(String applyNo, UserModel userModel);

    /**
     * 获取审批敏感数据
     *
     * @param req       req
     * @param userModel 用户
     * @return ApprovalSensitiveDetailResp
     */
    ApprovalSensitiveDetailResp getApprovalSensitiveData(ApprovalSensitiveDetailReq req, UserModel userModel);

    /**
     * 获取审批文件
     *
     * @param req       入参
     * @param userModel 用户
     * @return ApprovalFileResp
     */
    ApprovalFileResp getApprovalFile(ApprovalFileReq req, UserModel userModel);

    /**
     * 审批
     *
     * @param approvalDTO 审批
     * @param userModel   用户
     */
    void approve(ApprovalDTO approvalDTO, UserModel userModel);

    /**
     * 尝试自动审批
     *
     * @param applyNo   审批号
     * @param userModel 用户
     */
    void tryAutoApprove(String applyNo, UserModel userModel);

    /**
     * 过期
     *
     * @param applyNo 审批号
     */
    void overdue(String applyNo);

    /**
     * 判断审批申请是否可以审批
     *
     * @param caseApplyRecord 审批申请记录
     * @param userModel       用户
     * @return boolean true 是 false 否
     */
    boolean isCanApprove(CaseApplyRecord caseApplyRecord, UserModel userModel);

    /**
     * 审批策略实现映射
     */
    enum ApplyCategory2Strategy {
        /**
         * 客户停催解除审批
         */
        CASE_STOP_REMOVE(ApplyCategory.CASE_STOP_REMOVE, CaseStopRemoveApprovalStrategy.class),
        /**
         * 客户停催修改审批
         */
        CASE_STOP_MODIFY(ApplyCategory.CASE_STOP_MODIFY, CaseStopModifyApprovalStrategy.class),
        /**
         * 短信停催修改审批
         */
        SMS_CASE_STOP_MODIFY(ApplyCategory.SMS_CASE_STOP_MODIFY, SmsCaseStopModifyApprovalStrategy.class),
        /**
         * 短信停催解除审批
         */
        SMS_CASE_STOP_REMOVE(ApplyCategory.SMS_CASE_STOP_REMOVE, SmsCaseStopRemoveApprovalStrategy.class),
        /**
         * 电话停催修改审批
         */
        PHONE_CASE_STOP_MODIFY(ApplyCategory.PHONE_CASE_STOP_MODIFY, PhoneCaseStopModifyApprovalStrategy.class),
        /**
         * 电话停催解除审批
         */
        PHONE_CASE_STOP_REMOVE(ApplyCategory.PHONE_CASE_STOP_REMOVE, PhoneCaseStopRemoveApprovalStrategy.class),

        /**
         * 客户停催解除审批
         */
        CASE_MEDIATE_REMOVE(ApplyCategory.CASE_MEDIATE_REMOVE, CaseStopRemoveApprovalStrategy.class),
        /**
         * 客户停催修改审批
         */
        CASE_MEDIATE_MODIFY(ApplyCategory.CASE_MEDIATE_MODIFY, CaseStopModifyApprovalStrategy.class),
        /**
         * 短信停催修改审批
         */
        SMS_CASE_MEDIATE_MODIFY(ApplyCategory.SMS_CASE_MEDIATE_MODIFY, SmsCaseStopModifyApprovalStrategy.class),
        /**
         * 短信停催解除审批
         */
        SMS_CASE_MEDIATE_REMOVE(ApplyCategory.SMS_CASE_MEDIATE_REMOVE, SmsCaseStopRemoveApprovalStrategy.class),
        /**
         * 电话停催修改审批
         */
        PHONE_CASE_MEDIATE_MODIFY(ApplyCategory.PHONE_CASE_MEDIATE_MODIFY, PhoneCaseStopModifyApprovalStrategy.class),
        /**
         * 电话停催解除审批
         */
        PHONE_CASE_MEDIATE_REMOVE(ApplyCategory.PHONE_CASE_MEDIATE_REMOVE, PhoneCaseStopRemoveApprovalStrategy.class),

        /**
         * 委外审批
         */
        ADJUSTMENT_OUT(ApplyCategory.ADJUSTMENT_OUT, AdjustmentOutApprovalStrategy.class),
        /**
         * 客户标签调整
         */
        TAG_USER(ApplyCategory.TAG_USER, TagUserApprovalStrategy.class),
        /**
         * 案件类型调整
         */
        CASE_ADJUSTMENT(ApplyCategory.CASE_ADJUSTMENT, CaseAdjustmentApprovalStrategy.class),
        /**
         * 工单审批
         */
        WORK_ORDER(ApplyCategory.WORK_ORDER, WorkOrderApprovalStrategy.class),
        /**
         * 私有短信模板审批
         */
        PRIVATE_SMS_TEMPLATE(ApplyCategory.PRIVATE_SMS_TEMPLATE, PrivateSmsTemplateApprovalStrategy.class),
        /**
         * 工作手机关机、重启审批
         */
        WORK_PHONE_SHUTDOWN_OR_RESTART(ApplyCategory.WORK_PHONE_SHUTDOWN_OR_RESTART, WorkPhoneShutdownOrRestartApprovalStrategy.class),
        /**
         * 云手机关机、重启审批
         */
        CLOUD_MOBILE_SHUTDOWN_OR_RESTART(ApplyCategory.CLOUD_MOBILE_SHUTDOWN_OR_RESTART, CloudMobileShutdownOrRestartApprovalStrategy.class),
        /**
         * 委外减免审批
         */
        OUTER_REDUCTION(ApplyCategory.OUTER_REDUCTION, ReductionAdjustmentApprovalStrategy.class),
        /**
         * 工单审批-投诉材料上传
         */
        WORK_ORDER_COMPLAINT_FILE(ApplyCategory.WORK_ORDER_COMPLAINT_FILE, WorkOrderApprovalStrategy.class),
        /**
         * 工单作废审批
         */
        WORK_ORDER_CANCEL(ApplyCategory.WORK_ORDER_CANCEL, WorkOrderApprovalStrategy.class),
        ;

        private final ApplyCategory applyCategory;
        private final Class<? extends AbstractApprovalStrategy> clazz;

        ApplyCategory2Strategy(ApplyCategory applyCategory, Class<? extends AbstractApprovalStrategy> clazz) {
            this.applyCategory = applyCategory;
            this.clazz = clazz;
        }

        public static AbstractApprovalStrategy get(ApplyCategory applyCategory) {
            for (ApplyCategory2Strategy applyCategory2Strategy : ApplyCategory2Strategy.values()) {
                if (applyCategory2Strategy.getApplyCategory().equals(applyCategory)) {
                    return SpringContextUtils.getBean(applyCategory2Strategy.getClazz());
                }
            }
            // 后续新的审批类型迁移至Aresplus
            return (ApprovalPlusStrategy) SpringContextUtils.getBean("approvalPlusStrategy");
        }

        public ApplyCategory getApplyCategory() {
            return applyCategory;
        }

        public Class<? extends AbstractApprovalStrategy> getClazz() {
            return clazz;
        }
    }
}
