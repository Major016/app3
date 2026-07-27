package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.entity.domain.SmsRecord;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmsTemplateModel {

    @ApiModelProperty("短信模板Id")
    private Long caseId;

    @ApiModelProperty("短信模板Id")
    private String smsTemplateId;

    @ApiModelProperty("短信模板code")
    private String smsTemplateCode;

    @ApiModelProperty("产品名称")
    private String productName;

    @ApiModelProperty("经办账号")
    private String handCode;

    @ApiModelProperty("客户姓名")
    private String personalName;

    @ApiModelProperty("客户手机号")
    private String mobileNo;

    @ApiModelProperty("客户身份证号")
    private String idCard;

    @ApiModelProperty("客户编号")
    private String personalNo;

    @ApiModelProperty("逾期金额")
    private BigDecimal overdueAmount;

    @ApiModelProperty("代还卡号")
    private String replaceCardNumber;

    @ApiModelProperty("扣款卡号后四位")
    private String deductionCardNumber;

    @ApiModelProperty("账户总金额")
    private BigDecimal caseMoney;

    @ApiModelProperty("逾期天数")
    private Integer overdueDays;

    @ApiModelProperty("上一个应还款日")
    private String prePayDate;


    @ApiModelProperty("逾期统计日")
    private String insertTime;

    @ApiModelProperty("经办电话")
    private String handPhone;

    @ApiModelProperty("先生/女士")
    private String gender;

    @ApiModelProperty("称谓")
    private String appellation;

    @ApiModelProperty("模板内容数组")
    private String[] smsTemplateContent;

    @ApiModelProperty("模板内容")
    private String smsTemplateContent2;

    @ApiModelProperty("联系人")
    private String relationName;

    @ApiModelProperty("联系电话")
    private String relationPhone;

    private SmsRecord smsRecord;
}
