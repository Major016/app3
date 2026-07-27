package cn.caijiajia.collection.common.req.outsource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.Objects;
import java.util.stream.Stream;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "委外自动化--客户信息请求体")
public class OutsourceCustomerReq {

    @ApiModelProperty("自动编号")
    private Long id;

    @ApiModelProperty("客户姓名")
    private String name;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("身份证号")
    private String identificationNo;

    @ApiModelProperty("逾期笔数")
    private String exceedQuantity;

    @ApiModelProperty("首次借款时间")
    private String firstLoanAt;

    @ApiModelProperty("最大逾期天数")
    private String exceedDay;

    @ApiModelProperty("信用额度")
    private String creditLimit;

    @ApiModelProperty("贷款总金额")
    private String amount;

    /**
     * 放款本金=所有订单的放款本金
     */
    @ApiModelProperty("放款本金")
    private String principal;

    @ApiModelProperty("逾期及未来金额")
    private String allExceedAmount;

    @ApiModelProperty("逾期最大期数")
    private String maxExceedStage;

    @ApiModelProperty("当前逾期状态")
    private String exceedStatus;

    @ApiModelProperty("逾期金额")
    private String exceedAmount;

    @ApiModelProperty("紧急联系人姓名")
    private String closeName;

    @ApiModelProperty("紧急联系人手机号")
    private String closeMobile;

    @ApiModelProperty("一般联系人姓名")
    private String commonName;

    @ApiModelProperty("一般联系人手机号")
    private String commonMobile;

    @ApiModelProperty("公司名称")
    private String companyName;

    @ApiModelProperty("身份证地址")
    private String identAddress;

    @ApiModelProperty("信用卡卡号")
    private String creditCardNo;

    @ApiModelProperty("专项客户")
    private String special;

    public boolean isAllStringFieldsNull() {
        return Stream.of(
                name,
                mobile,
                identificationNo,
                exceedQuantity,
                firstLoanAt,
                exceedDay,
                creditLimit,
                amount,
                principal,
                allExceedAmount,
                maxExceedStage,
                exceedStatus,
                exceedAmount,
                closeName,
                closeMobile,
                commonName,
                commonMobile,
                companyName,
                identAddress,
                creditCardNo,
                special
        ).allMatch(Objects::isNull);
    }
}
