package cn.caijiajia.themis.dto.bo.allot;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Vinson
 * @version 1.0
 * @description: 案件分配所需业务信息BO
 * @date 2024/11/8 18:00
 */

@Data
@ApiModel(value = "AllotCaseInfoBo",description = "案件分配所需业务信息BO")
public class AllotCaseInfoBo {

    @ApiModelProperty("案件信息id")
    private Long id;

    @ApiModelProperty("渠道")
    private String channel;

    @ApiModelProperty("渠道客户唯一标识uid")
    private String channelCustNo;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("坐席id")
    private Long medOperatorId;

    @ApiModelProperty("坐席名字")
    private String medOperatorName;

    @ApiModelProperty("部门id")
    private Long deptId;

    @ApiModelProperty("案件编号")
    private String medSerial;

    @ApiModelProperty("案件号")
    private String medNo;

    @ApiModelProperty("案件到期日")
    private Date medExpiryDate;

    @ApiModelProperty("规则码")
    private String ruleCode;

    @ApiModelProperty("分配状态")
    private String allotStatus;

    @ApiModelProperty("分配状态")
    private Date allotDate;

    @ApiModelProperty("客户姓名")
    private String respondentName;

    @ApiModelProperty("案件金额")
    private BigDecimal medMoney;

    @ApiModelProperty("预期天数")
    private Integer overdueDays;
}
