package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class CaseApplyStopRecordResponse {

    @ApiModelProperty("申请号")
    private String applyNo;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("停催到期时间")
    private Date stopExpireDate;

    @ApiModelProperty("申请原因")
    private String applyReason;

    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty(value = "停催号码")
    private String pausePhone;
    @ApiModelProperty(value = "社会关系")
    private String socialRelation;

    @ApiModelProperty(value = "加密id")
    private String idEn;
}
