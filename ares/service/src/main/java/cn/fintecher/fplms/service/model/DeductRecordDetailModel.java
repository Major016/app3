package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.service.model.serializer.PriceSerializer;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 扣款记录明细
 *
 * @author shijianpeng
 */
@ApiModel(description = "扣款记录明细")
@Data
public class DeductRecordDetailModel implements Serializable {
    private static final long serialVersionUID = 8358123093660944573L;
    @ApiModelProperty("流水号")
    private String deductNo;
    @ApiModelProperty(value = "订单号")
    private String loanNo;
    @ApiModelProperty(value = "资金方")
    private String assetBank;
    @ApiModelProperty(value = "扣款卡号")
    private String cardNo;
    @ApiModelProperty(value = "所属银行")
    private String bank;
    @ApiModelProperty(value = "通道")
    private String channel;
    @ApiModelProperty(value = "扣款发起金额")
    @JSONField(serializeUsing = PriceSerializer.class)
    private BigDecimal deductExpectedAmount;
    @ApiModelProperty(value = "扣款成功金额")
    @JSONField(serializeUsing = PriceSerializer.class)
    private BigDecimal deductSuccessAmount;
    @ApiModelProperty(value = "入账时间")
    @JSONField(format = DateUtils.YMDHMS2)
    private Date bookedTime;
    @ApiModelProperty(value = "扣款时间")
    @JSONField(format = DateUtils.YMDHMS2)
    private Date deductTime;
    @ApiModelProperty(value = "扣款状态")
    private String deductStatus;
}
