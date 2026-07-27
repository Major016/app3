package cn.caijiajia.aresplus.dto.enums;

import cn.caijiajia.aresplus.dto.common.Constants;
import lombok.Getter;

/**
 * RedisLockKey
 *
 * @author shijianpeng
 */
@Getter
public enum RedisLockKey {
    /**
     * Redis Lock
     */
    MSG_MARK(Constants.ARESPLUS + "_MSG_MARK_LOCK", "消息标记"),
    NEGOTIATE_REPAYMENT(Constants.ARESPLUS + "_NEGOTIATE_REPAYMENT_LOCK", "协商还款发起"),
    NEGOTIATE_REPAYMENT_BPM(Constants.ARESPLUS + "_NEGOTIATE_REPAYMENT_BPM_LOCK", "协商还款发起Bpm"),
    REDUCTION_CONTRACT_SIGN(Constants.ARESPLUS + "_REDUCTION_CONTRACT_SIGN", "减免签署发起赋强"),
    CASE_INFO_EXT_SAVE(Constants.ARESPLUS + "_CASE_INFO_EXT_SAVE", "案件扩展信息保存"),
    ADD_PERSONAL_CONTACT_CASE_NUMBER(Constants.ARESPLUS + "_ADD_PERSONAL_CONTACT_CASE_NUMBER", "新增联系人:案件id"),
    ADD_PERSONAL_CONTACT_APPLY_NO(Constants.ARESPLUS + "_ADD_PERSONAL_CONTACT_APPLY_NO", "新增联系人:申请单号"),
    USER_ID_PHOTO_SAVE(Constants.ARESPLUS + "_USER_ID_PHOTO_SAVE", "用户证件照保存"),
    TENANT_GENERATE_UID(Constants.ARESPLUS + "_TENANT_GENERATE_UID_LOCK", "生成客户信息"),
    TENANT_GENERATE_OSS(Constants.ARESPLUS + "_TENANT_GENERATE_OSS_LOCK", "保存信息"),
    SCREEN_ASSIST_CREATE(Constants.ARESPLUS + "_SCREEN_ASSIST_CREATE_LOCK", "同屏辅助创建流水"),
    CALCULATE_COLLECTION_ACHIEVE(Constants.ARESPLUS + "_CALCULATE_COLLECTION_ACHIEVE_LOCK", "催收达成计算"),
    ADD_OR_UPDATE_ASSIST_RULE_CODE(Constants.ARESPLUS + "_ADD_OR_UPDATE_ASSIST_RULE_CODE", "新增或者修改协催规则码"),
    WORK_ORDER_CREATE(Constants.ARESPLUS + "_WORK_ORDER_CREATE_LOCK", "工单创建"),
    QUALITY_CREATE(Constants.ARESPLUS + "_QUALITY_CREATE_LOCK", "创建质检单"),
    USER_FACE_PHOTO_SAVE(Constants.ARESPLUS + "_USER_FACE_PHOTO_SAVE_LOCK", "用户人脸数据保存"),
    QUALITY_VIOLATION_USER(Constants.ARESPLUS + "_QUALITY_VIOLATION_USER_LOCK", "质检违规用户处理"),
    EXAM_START(Constants.ARESPLUS + "_EXAM_START_LOCK", "考试考试"),
    EXAM_SUBMIT(Constants.ARESPLUS + "_EXAM_SUBMIT_LOCK", "考试提交"),
    TENANT_ADD(Constants.ARESPLUS + "_TENANT_ADD_LOCK", "新建租户"),
    MED_CONSULT_REPAYMENT_APPLY_PASS(Constants.ARESPLUS + "_MED_CONSULT_REPAYMENT_APPLY_PASS_LOCK", "调解协商还款审批通过"),
    OFFLINE_REPAY_ORDER_APPLY(Constants.ARESPLUS + "_OFFLINE_REPAY_ORDER_APPLY_LOCK", "线下还款预约-订单类-提交"),
    OFFLINE_REPAY_ENJOY_APPLY(Constants.ARESPLUS + "_OFFLINE_REPAY_ENJOY_APPLY_LOCK", "线下还款预约-账单类-提交"),
    BLACK_CASE_ADD(Constants.ARESPLUS + "_BLACK_CASE_ADD_LOCK", "黑名单案件添加"),
    BLACK_CASE_DEL(Constants.ARESPLUS + "_BLACK_CASE_DEL_LOCK", "黑名单案件删除"),
    WORK_PHONE_CALL_RECORD_UPDATE_LOCK("ares:workPhone:callRecord:update:", "通话记录更新"),
    CALL_RECORD_EXT_LOCK("ares:call:record:ext:", "通话记录扩展信息保存"),
    PHONE_OUTBOUND_COUNT("ares:phone:outbound:count:", "电话事件保存"),
    WORK_PHONE_CALL_RECORD_SECOND_UPDATE_LOCK(Constants.ARESPLUS + "_WORK_PHONE_CALL_RECORD_SECOND_UPDATE_LOCK", "通话记录二次更新"),
    APPROVE(Constants.ARESPLUS + "_APPROVE_LOCK", "审批"),
    ;
    private final String code;
    private final String desc;

    RedisLockKey(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
