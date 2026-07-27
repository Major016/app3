package cn.caijiajia.collection.common.resp.amque;

import cn.caijiajia.collection.common.serialzer.*;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AmqueHistoryCaseInfoResp {


    @ApiModelProperty("客户号")
    private String customerCode;

    @ApiModelProperty("客户uid")
    private String uid;

    @ApiModelProperty("客户姓名")
    private String custName;

    private Long gender;

    @ApiModelProperty("手机号")
    @JSONField(serializeUsing = MobileLastSerializer.class)
    private String phoneNumber;

    @ApiModelProperty("客户管制码")
    private String blockCode;

    @ApiModelProperty("客户管制码中文")
    private String blockName;

    @ApiModelProperty("状态")
    private String marryStatus;

    @ApiModelProperty("状态")
    private Long marryCode;

    @ApiModelProperty("逾期天数")
    private Integer overdueDays;

    @ApiModelProperty("逾期总金额")
    private BigDecimal debtSum;

    @ApiModelProperty("总欠款金额（欠款总额）")
    private BigDecimal totalLoanAmount;

    @ApiModelProperty("客户总额度")
    private BigDecimal custLimit;

    @ApiModelProperty("逾期起始日期")
    private Date exceedDate;

    @ApiModelProperty("最近一次还款日")
    private Date lastPayAmountDate;

    @ApiModelProperty("年龄")
    private Long age;

    @ApiModelProperty("民族")
    private String ethnic;

    @ApiModelProperty("学历")
    private String academic;

    @JSONField(serializeUsing = CertCodeSerializer.class)
    private String certCode;

    @JSONField(serializeUsing = AddressSerializer.class)
    private String idCardAddr;

    private String belongCity;

    private String companyName;

    @JSONField(serializeUsing = EmailHeadSerializer.class)
    private String emailAddress;


    @ApiModelProperty("审核通过时间")
    private Date finishAuditDate;

    private String deductBankName;

    @JSONField(serializeUsing = BankCardNewSerializer.class)
    private String deductCardNo;

    private Date lastLoginTime;

    @JSONField(serializeUsing = AddressSerializer.class)
    private String lastLbsAdr;

    private BigDecimal historyMaxExceedSum;

    private Integer historyMaxExceedDay;

    private Integer last6CollectionSum;

    private Integer last6M2CollectionSum;

}
