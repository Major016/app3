package cn.caijiajia.collection.bo.colcrm;

import cn.caijiajia.collection.common.serialzer.MobileLastSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.Date;


@ApiModel("签约记录")
public class SignLogBo {
    @ApiModelProperty("用户姓名")
    private String userName;
    @ApiModelProperty(
            value = "证件类型",
            example = "ID_CARD"
    )
    private String certificateType;
    @ApiModelProperty("证件号码")
    private String certificateNo;
    @ApiModelProperty("手机号")
    @JSONField(serializeUsing = MobileLastSerializer.class)
    private String mobile;
    @ApiModelProperty("银行卡号")
    private String cardNo;
    @ApiModelProperty("发卡行code")
    private String bankCode;
    @ApiModelProperty("银行名称")
    private String bankName;
    @ApiModelProperty(
            value = "卡类型",
            example = "DEBIT"
    )
    private String cardType;
    @ApiModelProperty(
            value = "卡片验证结果",
            example = "SUCCESS"
    )
    private String status;
    @ApiModelProperty("数禾标准code")
    private Integer hbCode;
    @ApiModelProperty("验卡详细信息")
    private String thirdPartyResult;
    @ApiModelProperty("验卡渠道")
    private String thirdPartyChannel;
    @ApiModelProperty("请求外部渠道的流水号")
    private String thirdPartyMerchSerial;
    @ApiModelProperty("是否通过撞库方式获取协议号")
    private Boolean silentSignFlag;
    @ApiModelProperty("绑卡类型")
    private String bindType;
    @ApiModelProperty("协议号")
    private String contractNo;
    @ApiModelProperty("签约商户号")
    private String merchId;
    @ApiModelProperty("验卡时间")
    private Date updatedAt;
}

