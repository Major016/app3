package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CaseStopRemoveFeignRequest {

    private String bizSerial;

    private String uid;

    private String caseNumber;

    @NotBlank(message = "停催类型不能为空")
    private String stopType;

    private Long stopCollectionId;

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

    @ApiModelProperty(value = "经营计划流水号",required = true)
    @NotBlank(message = "申请来源系统名不能为空")
    private String fromSystem;


}
