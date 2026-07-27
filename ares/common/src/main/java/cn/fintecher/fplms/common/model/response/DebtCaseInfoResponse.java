package cn.fintecher.fplms.common.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author wxd
 * @Description 共债案件信息
 * @Date 2018/10/10 15:53
 */
@Data
public class DebtCaseInfoResponse {

    @ApiModelProperty(value = "案件ID")
    private Long id;

    @ApiModelProperty("申请号")
    private String caseNumber;

    @ApiModelProperty("产品类型")
    private String productProductCategory;

    @ApiModelProperty("产品名称")
    private String productProductName;

    @ApiModelProperty("欠款金额")
    private BigDecimal overdueAmount;

    @ApiModelProperty("逾期本金")
    private BigDecimal overdueCapital;

    @ApiModelProperty("逾期利息")
    private BigDecimal overdueInterest;

    @ApiModelProperty("逾期管理费")
    private BigDecimal overdueManageFee;

    @ApiModelProperty("逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty("委托方")
    private String principalName;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty("放款日期")
    private Date loanDate;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(notes = "业务团队名称")
    private String partnerName;

    @ApiModelProperty(notes = "贷款银行名称")
    private String bankName;

    @ApiModelProperty(notes = "逾期阶段")
    private String overdueStage;

    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDays;

    @ApiModelProperty(value = "催收总金额=逾期金额+待收代偿+待收费用")
    private BigDecimal sumMoney = BigDecimal.ZERO;

    @ApiModelProperty(value = "业务承接地")
    private String businessAddress;

    @ApiModelProperty(value = "上牌地")
    private String boardAddress;

    @ApiModelProperty(value = "车牌号")
    private String carNo;
}
