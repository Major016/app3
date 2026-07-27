package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.TemplateTypeenums;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @ Author     ：jpp.
 * @ Date       ：Created in 12:00 2021/7/30
 * @ Description：
 * @ Modified By：
 * @Version: $
 */
@Data
public class AuditRequest {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("序列号")
    private String reqSerial;

    @ApiModelProperty("客户姓名")
    private String name;

    @ApiModelProperty("逾期天数")
    private String dpd;

    @ApiModelProperty("逾期日期（年-月-日）")
    private String delqDate;

    @ApiModelProperty("客户逾期总金额")
    private String debt_sum_fee;

    @ApiModelProperty("可调整金额")
    private String amountStr;

    @ApiModelProperty("客户总欠款金额")
    private String total_loan_amount_fee;

    @ApiModelProperty("进线电话")
    private String servNum;

    @ApiModelProperty("客户号")
    private String customerCode;

    @ApiModelProperty("手机号")
    private String recMobile;

    @ApiModelProperty("模板code")
    private String trigger;

    @ApiModelProperty("日期")
    private String gracedate;

    @ApiModelProperty("工作手机号码")
    private String workPhoneNum;
}
