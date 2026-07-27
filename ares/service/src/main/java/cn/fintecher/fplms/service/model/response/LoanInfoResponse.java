package cn.fintecher.fplms.service.model.response;

import cn.caijiajia.listhub.common.vo.DataTagBo;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Data
public class LoanInfoResponse {

    private Long id;

    @ApiModelProperty("账户下借据号集合")
    private Set<String> loanNos;

    /**基本信息**/
    @ApiModelProperty("借据号")
    private String loanNo;

    @ApiModelProperty("放款时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date crtTime;

    @ApiModelProperty("订单金额")
    private BigDecimal orderAmount;

    @ApiModelProperty("订单总期数")
    private Integer totalStage;

    @ApiModelProperty("逾期起始日期")
    private String dueDate;

    @ApiModelProperty("逾期天数")
    private Integer overdueDays;

    @ApiModelProperty("逾期阶段")
    private String overdueStage;

    @ApiModelProperty("入逾期数")
    private Integer minOverdueStage;

    @ApiModelProperty("资金渠道")
    private String fundChannel;

    @ApiModelProperty("是否特殊资方")
    private String isSpecialFund;

    @ApiModelProperty("复利（特殊方式）")
    private String compoundInterest;

    @ApiModelProperty("放款卡银行")
    private String loanCardBank;

    @ApiModelProperty("放款卡号")
    private String loanCardNo;

    @ApiModelProperty("最近一次缴费日")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date lastRepaymentTime;

    @ApiModelProperty("订单类型")
    private String orderType;

    @ApiModelProperty("逾期阶段")
    private String overdueStatus;



    @ApiModelProperty("欠款金额")
    private BigDecimal arrears;
    @ApiModelProperty("本金")
    private BigDecimal principal;
    @ApiModelProperty("罚息")
    private BigDecimal fee;
    @ApiModelProperty("利息")
    private BigDecimal interest;
    @ApiModelProperty("违约金")
    private BigDecimal lateFee;
    @ApiModelProperty("担保费")
    private BigDecimal warrentyFee;
    @ApiModelProperty("贷款余额")
    private BigDecimal leftAmount;




//    @ApiModelProperty("入催原因码：自定义CUSTOM｜延滞DELAY｜关联RELATION｜提醒REMIND｜出催OVER")
//    private ReasonCode reasonCode;
//
//    @ApiModelProperty("授信合同号")
//    private String contractNumber;
//
//    @ApiModelProperty("用户编号")
//    private String userNo;
//
//    @ApiModelProperty("客户编号")
//    private String personalNo;
//
//    @ApiModelProperty("产品编号")
//    private String productNo;
//
//    @ApiModelProperty("产品版本号")
//    private String productVersion;
//
//    @ApiModelProperty("贷款日期")
//    private Date loanDate;
//
//    @ApiModelProperty("贷款本金")
//    private BigDecimal loanCapital;
//
//    @ApiModelProperty("贷款总期数")
//    private Integer totalPeriods;
//
//    @ApiModelProperty("贷款期限")
//    private String loanTerm;
//
//    @ApiModelProperty("未还本金")
//    private BigDecimal noRepayCapital;
//
//    @ApiModelProperty("已还本金")
//    private BigDecimal repaidCapital;
//
//    /**逾期信息**/
//    @ApiModelProperty("逾期金额")
//    private BigDecimal overdueAmount;
//
//    @ApiModelProperty("逾期期数")
//    private Integer overduePeriod;
//
//    @ApiModelProperty("逾期天数")
//    private Integer overdueDays;
//
//    @ApiModelProperty("账户总金额")
//    private BigDecimal caseMoney;
//
//    @ApiModelProperty("账户最低总金额")
//    private BigDecimal minShouldRepayAmount;
//
//    @ApiModelProperty("账户逾期最低总金额")
//    private BigDecimal minOverdueAmount;
//
//    @ApiModelProperty("逾期本金")
//    @Column(columnDefinition = "decimal(20,5) comment '逾期本金'")
//    private BigDecimal overdueCapital;
//
//    @ApiModelProperty("逾期利息")
//    @Column(columnDefinition = "decimal(20,5) comment '逾期利息'")
//    private BigDecimal overdueInterest;
//
//    @ApiModelProperty("逾期罚息")
//    @Column(columnDefinition = "decimal(20,5) comment '逾期罚息'")
//    private BigDecimal overdueFine;
//
//    @ApiModelProperty("逾期复利")
//    @Column(columnDefinition = "decimal(20,5) comment '逾期复利'")
//    private BigDecimal overdueCompound;
//
//    @ApiModelProperty("逾期其他费用")
//    @Column(columnDefinition = "decimal(20,5) comment '逾期其他费用'")
//    private BigDecimal overdueOtherFee;
//
//    @ApiModelProperty("M0账户总金额")
//    @Column(columnDefinition = "decimal(20,5) comment 'M0账户总金额'")
//    private BigDecimal m0Amount;
//
//    @ApiModelProperty("逾期1-30天金额")
//    @Column(columnDefinition = "decimal(20,5) comment '逾期1-30天金额'")
//    private BigDecimal m1Amount;
//
//    @ApiModelProperty("逾期31-60天金额")
//    @Column(columnDefinition = "decimal(20,5) comment '逾期31-60天金额'")
//    private BigDecimal m2Amount;
//
//    @ApiModelProperty("逾期61-90天金额")
//    @Column(columnDefinition = "decimal(20,5) comment '逾期61-90天金额'")
//    private BigDecimal m3Amount;
//
//    @ApiModelProperty("逾期91-120天金额")
//    @Column(columnDefinition = "decimal(20,5) comment '逾期91-120天金额'")
//    private BigDecimal m4Amount;
//
//    @ApiModelProperty("逾期120-150天金额")
//    @Column(columnDefinition = "decimal(20,5) comment '逾期120-150天金额'")
//    private BigDecimal m5Amount;
//
//    @ApiModelProperty("逾期150-180天金额")
//    @Column(columnDefinition = "decimal(20,5) comment '逾期150-180天金额'")
//    private BigDecimal m6Amount;
//
//    @ApiModelProperty("逾期180天以上金额")
//    @Column(columnDefinition = "decimal(20,5) comment '逾期180天以上金额'")
//    private BigDecimal afterM6Amount;

    @ApiModelProperty("订单渠道，例HB")
    private String orderChannel;

    @ApiModelProperty("API渠道业务号，例_1aAOjnlcHKoRUHi-mOuexdDuBIOAw")
    private String apiUid;

    @ApiModelProperty("是否高亮显示：true 高亮显示 false 正常，默认false")
    private Boolean isHighLight = false;

    @ApiModelProperty("高亮订单排序")
    private Integer higSort;

    @ApiModelProperty("资产处置标签")
    private List<DataTagBo> assertTag;

    @ApiModelProperty("是否回购提示")
    private String fundBackMsg;

    @ApiModelProperty("进件ID")
    private String applyId;
    @ApiModelProperty("对公账户")
    private String corporateAccountInfo;

}
