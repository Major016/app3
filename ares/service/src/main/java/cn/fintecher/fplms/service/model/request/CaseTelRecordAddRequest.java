package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 增加催收总结/电话录音
 * @Date 2018/9/29
 */
@Data
public class CaseTelRecordAddRequest {

    @ApiModelProperty(value = "案件ID")
    @NotNull(message = "{caseTelRecord.caseId.is.required}")
    private Long caseId;

    @ApiModelProperty("催收对象 关系")
//    @NotNull(message = "{caseTelRecord.relationship.is.required}")
    private Relationship relationship;

    @ApiModelProperty(value = "姓名")
    @NotBlank(message = "{caseTelRecord.targetName.is.required}")
    private String targetName;

    @ApiModelProperty(value = "联系电话")
    @NotBlank(message = "{caseTelRecord.targetPhone.is.required}")
    private String targetPhone;

    @ApiModelProperty(value = "电话状态/电话码")
    private PhoneStatus phoneStatus;

    @ApiModelProperty(value = "承诺还款金额")
    private BigDecimal promiseAmt;

    @ApiModelProperty(value = "行动备注")
    private String followContent;

    @ApiModelProperty(value = "电话录音外部ID")
    private String recordOutId;

    @ApiModelProperty(value = "呼叫类型")
    @Enumerated(EnumType.STRING)
    private CallType callType;

    @ApiModelProperty(value = "联系人id")
    private Long id;

    @ApiModelProperty("客户类型")
    private CustType custType;

    @ApiModelProperty("行动代码")
    private FollowupBack followupBack;

    @ApiModelProperty("行动金额")
    private BigDecimal followAmount;

    @ApiModelProperty("承诺还款时间")
    private Date checkTime;

    @ApiModelProperty(value = "协催id")
    private Long assistId;
}
