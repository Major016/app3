package cn.fintecher.fplms.common.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class CaseStopRecordResponse {
    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @ApiModelProperty("停催/解除时间")
    private Date stopReleaseTime;

    @ApiModelProperty(notes = "类型 客户、电话和短信")
    private String stopCollectionCategory;

    @ApiModelProperty(notes = "动作类型")
    private String actionType;

    @ApiModelProperty(notes = "电话号码")
    private String phone;

    @ApiModelProperty(notes = "停催原因")
    private String stopCollectionReason;

    @ApiModelProperty(notes = "停催到期日期")
    private Date stopExpireDate;

    @ApiModelProperty(notes = "停催/解除操作人")
    private String realName;

    @ApiModelProperty(notes = "备注")
    private String remark;

    @ApiModelProperty(notes = "创建时间")
    private Date createdAt;
}
