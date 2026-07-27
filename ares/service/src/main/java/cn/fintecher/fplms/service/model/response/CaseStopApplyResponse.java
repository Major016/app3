package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.persistence.*;
import java.util.Date;
@Data
public class CaseStopApplyResponse{

    private Long id;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("用户ID")
    private String uid;

    /*@ApiModelProperty("申请号")
    private String applyNo;*/

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("停催时间")
    private Date stopOverDate;

    @ApiModelProperty("停催到期时间")
    private Date stopExpireDate;

    @ApiModelProperty("申请原因")
    private String applyReason;

    @ApiModelProperty("申请人姓名")
    private String applyRealName;

    @ApiModelProperty("解除申请人姓名")
    private String removeRealName;

    @ApiModelProperty("申请状态")
    @Enumerated(EnumType.STRING)
    private ApplyStatus applyStatus;

    @ApiModelProperty("备注")
    private String applyRemark;

    @ApiModelProperty("到期天数")
    private Long dueDays;

    @ApiModelProperty("停催状态")
    private String stopStatus;

    @ApiModelProperty("解除时间")
    private Date removeTime;

}

