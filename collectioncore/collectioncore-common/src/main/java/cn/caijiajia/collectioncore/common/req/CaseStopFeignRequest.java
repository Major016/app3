package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CaseStopFeignRequest {

    private String bizSerial;

    /**
     * 客户uid
     */
    private String uid;

    /**
     * 案件号,同客户号customerNo
     */
    private String caseNumber;

    /**
     * 停催类型
     */
    @NotBlank(message = "停催类型不能为空")
    private String stopType;

    /**
     * 联系人id
     */
    private Long contId;

    /**
     * 联系人值
     */
    private String contValue;

    /**
     * 停催到期日
     */
    @NotBlank(message = "停催到期日不能为空")
    private String stopEndDate;

    /**
     * 停催原因
     */
    @NotBlank(message = "停催原因不能为空")
    private String applyReason;

    /**
     * 备注
     */
    private String remark;

    /**
     * 申请人真实姓名
     */
    @NotBlank(message = "申请人姓名不能为空")
    private String applyRealName;

    /**
     * 申请人账户名
     */
    @NotBlank(message = "申请人用户名不能为空")
    private String applyUserName;

    /**
     * 审批人真实姓名
     */
    private String approveRealName;

    /**
     * 审批人账户名
     */
    private String approveUserName;

    /**
     * 申请号
     */
    private String applyNo;

    /**
     * 业务流水号
     */
    private String bizNo;

    /**
     * 来源系统名
     */
    @NotBlank(message = "申请来源系统不能为空")
    private String fromSystem;

}
