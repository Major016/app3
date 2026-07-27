package cn.fintecher.fplms.common.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class CaseStopRemoveFeignRequest {

    private String uid;

    private String caseNumber;

    /**
     * 联系人id
     */
    private Long contId;

    /**
     * 联系人值
     */
    private String contValue;

    @NotBlank(message = "停催类型不能为空")
    private String stopType;

    //private Long stopCollectionId;

    private String reason;

    private String remark;

    @NotBlank(message = "申请人姓名不能为空")
    private String applyRealName;

    @NotBlank(message = "申请人用户名不能为空")
    private String applyUserName;

    private String approveRealName;

    private String approveUserName;

    private String applyNo;

    private String bizNo;

    @NotBlank(message = "申请来源系统名不能为空")
    private String fromSystem;


}
