package cn.caijiajia.collectionchannel.dto.vo.deduct;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 扣款明细
 *
 * @author shijianpeng
 */
@Data
public class DeductRecordDetailVO implements Serializable {
    private static final long serialVersionUID = -6629760847585996549L;
    @ApiModelProperty(value = "流水号")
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
    private BigDecimal deductExpectedAmount;
    @ApiModelProperty(value = "扣款成功金额")
    private BigDecimal deductSuccessAmount;
    @ApiModelProperty(value = "入账时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date bookedTime;
    @ApiModelProperty(value = "扣款时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date deductTime;
    @ApiModelProperty(value = "扣款状态")
    private String deductStatus;
    @ApiModelProperty(value = "扣款结果描述")
    private String deductResult;
}
