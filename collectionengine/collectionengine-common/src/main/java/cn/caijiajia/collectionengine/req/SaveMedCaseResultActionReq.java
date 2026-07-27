package cn.caijiajia.collectionengine.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 调解分案结果落数动作
 *
 * @author shijianpeng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaveMedCaseResultActionReq implements Serializable {
    private static final long serialVersionUID = 3187649508354025523L;
    @ApiModelProperty("业务流流水号")
    private String bizSerial;
    @ApiModelProperty("客户Uid")
    private String uid;
    @ApiModelProperty("客户号")
    private String caseNumber;
    @ApiModelProperty("新老案标签")
    private String newFlag;
    @ApiModelProperty("规则码")
    private String ruleCode;
    @ApiModelProperty("客群码")
    private String strategyCode;
    @ApiModelProperty("逾期金额")
    private BigDecimal totalOverdueAmount;
    @ApiModelProperty("未还金额")
    private BigDecimal totalUnpaidAmount;
    @ApiModelProperty("逾期天数")
    private Integer overdueDays;
    @ApiModelProperty("催收主任")
    private String collectionDepartmentOwnerChineseName;
    @ApiModelProperty("实验标签")
    private String testFlag;
    @ApiModelProperty("代表分给新乡的调解案件")
    private String rulCod;
}
