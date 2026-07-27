package cn.caijiajia.aresplus.domain.bo.approval;

import lombok.Data;

import java.util.Map;

/**
 * 待系统审批事件
 *
 * @author shijianpeng
 */
@Data
public class WaitSystemApprovalMsg {
    /**
     * 申请单号（对应表字段：plc_case_apply_record.apply_no）
     */
    private String applyNo;
    /**
     * 审批类型（对应表字段：plc_case_apply_record.apply_category，固定值：STOP_COLLECTION）
     */
    private String applyCategory;
    /**
     * 申请原因（对应表字段：plc_case_apply_record.apply_description）
     */
    private String applyDescription;
    /**
     * 申请人用户ID（对应表字段：plc_case_apply_record.apply_user_id）
     */
    private Long applyUserId;
    /**
     * 申请人用户名（对应表字段：plc_user.user_name）
     */
    private String applyUserName;
    /**
     * 用户ID（对应表字段：plc_case_info.uid）
     */
    private String uid;
    /**
     * 案件编号（对应表字段：plc_case_apply_record.case_number）
     */
    private String caseNumber;
    /**
     * 案件归属租户（对应表字段：plc_case_info.tenant_code）
     */
    private String caseTenantCode;
    /**
     * 申请内容详情
     */
    private Map<?, ?> applyData;
}
