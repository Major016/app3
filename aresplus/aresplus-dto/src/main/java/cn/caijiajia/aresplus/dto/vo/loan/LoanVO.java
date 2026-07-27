package cn.caijiajia.aresplus.dto.vo.loan;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author shijianpeng
 */
@Data
public class LoanVO implements Serializable {
    private static final long serialVersionUID = -3547373936563460030L;
    @ApiModelProperty("唯一Id")
    private Long id;
    @ApiModelProperty("订单编号")
    private String loanNo;
    @ApiModelProperty("订单编号右侧:是否回购提示")
    private String fundBackMsg;
    @ApiModelProperty("订单状态")
    private String orderStatus;
    @ApiModelProperty("订单状态")
    private String orderStatusDesc;
    @ApiModelProperty("产品类型")
    private String orderType;
    @ApiModelProperty("订单渠道")
    private String orderChannel;
    @ApiModelProperty("放款日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date crtTime;
    @ApiModelProperty("放款金额:支持排序")
    private BigDecimal orderAmount;
    @ApiModelProperty("放款卡银行")
    private String loanCardBank;
    @ApiModelProperty("放款卡号")
    private String loanCardNo;
    @ApiModelProperty("逾期起始日期")
    private String dueDate;
    @ApiModelProperty("逾期天数")
    private Integer overdueDays;
    @ApiModelProperty("逾期状态")
    private String overdueStatus;
    @ApiModelProperty("入逾期数")
    private Integer minOverdueStage;
    @ApiModelProperty("订单总期数")
    private Integer totalStage;
    // 金额成分
    @ApiModelProperty("本金")
    private LoanBnpVO principal;
    @ApiModelProperty("利息")
    private LoanBnpVO interest;
    @ApiModelProperty("担保费")
    private LoanBnpVO warrantyFee;
    @ApiModelProperty("违约金")
    private LoanBnpVO lateFee;
    @ApiModelProperty("资产管理咨询费")
    private LoanBnpVO amcFee;
    @ApiModelProperty("罚息")
    private LoanBnpVO fee;
    @ApiModelProperty("欠款总额")
    private LoanBnpVO leftAmount;
    @ApiModelProperty("最近缴款日")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date lastRepaymentTime;
    @ApiModelProperty("资金渠道")
    private String fundChannel;
    @ApiModelProperty("是否特殊资方")
    private String isSpecialFund;
    @ApiModelProperty("进件ID")
    private String applyId;
    @ApiModelProperty("对公账户")
    private String corporateAccountInfo;
    @ApiModelProperty("API业务号")
    private String apiUid;
    @ApiModelProperty("资产处置标签")
    private List<TagVO> assertTag;
    @ApiModelProperty("数据标签：asset_trans-资产转让，lawsuit-法诉，negotiate-协商还款，med_filing-调解立案，med_append-调解追加")
    private String dataTag;
}
