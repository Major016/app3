package cn.caijiajia.collection.common.resp.outsource;

import cn.caijiajia.collection.common.serialzer.*;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OutsourceCustomerDetailResp {

    @ApiModelProperty("自动编号")
    private Long id;

    @ApiModelProperty("批次号")
    private String batchCode;

    @ApiModelProperty("手别")
    private Integer handCount;

    @ApiModelProperty("状态")
    private String status;


    @ApiModelProperty("失败原因")
    private String failureReason;

    @ApiModelProperty("客户id")
    private String uid;

    @ApiModelProperty("客户号")
    private String customerNo;

    @ApiModelProperty("客户姓名")
    @JSONField(serializeUsing = NameSerializer.class)
    private String name;

    @ApiModelProperty("手机号")
    @JSONField(serializeUsing = MobileSerializer.class)
    private String mobile;

    @ApiModelProperty("身份证号")
    @JSONField(serializeUsing = IdCardSerializer.class)
    private String identificationNo;

    @ApiModelProperty("逾期笔数")
    private Integer exceedQuantity;

    @ApiModelProperty("首次借款时间")
    private String firstLoanAt; // 返回字符串，方便页面编辑

    @ApiModelProperty("最大逾期天数")
    private Integer exceedDay;

    @ApiModelProperty("信用额度")
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private String creditLimit;

    @ApiModelProperty("贷款总金额")
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private String amount;

    @ApiModelProperty("放款本金")
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private String principal;

    @ApiModelProperty("逾期及未来金额")
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private String allExceedAmount;

    @ApiModelProperty("逾期最大期数")
    private Integer maxExceedStage;

    @ApiModelProperty("当前逾期状态")
    private String exceedStatus;

    @ApiModelProperty("逾期金额")
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private String exceedAmount;

    @ApiModelProperty("紧急联系人姓名")
    @JSONField(serializeUsing = NameSerializer.class)
    private String closeName;

    @ApiModelProperty("紧急联系人手机号")
    @JSONField(serializeUsing = MobileSerializer.class)
    private String closeMobile;

    @ApiModelProperty("一般联系人姓名")
    @JSONField(serializeUsing = NameSerializer.class)
    private String commonName;

    @ApiModelProperty("一般联系人手机号")
    @JSONField(serializeUsing = MobileSerializer.class)
    private String commonMobile;

    @ApiModelProperty("公司名称")
    @JSONField(serializeUsing = AddressSerializer.class)
    private String companyName;

    @ApiModelProperty("身份证地址")
    @JSONField(serializeUsing = AddressSerializer.class)
    private String identAddress;

    @ApiModelProperty("信用卡卡号")
    @JSONField(serializeUsing = BankCardSerializer.class)
    private String creditCardNo;

    @ApiModelProperty("专项客户")
    private String special;

    @ApiModelProperty("投诉点")
    private String complainPoint;

    @ApiModelProperty("委外时间")
    private Long sendTime;
}
