package cn.caijiajia.aresplus.dto.req.repay;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * OfflineRepayChargeListReq
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OfflineRepayChargeListReq extends PageRequest {
    private static final long serialVersionUID = 3412139373174536484L;
    @ApiModelProperty(value = "转账开始日期: 格式yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date transDateStart;
    @ApiModelProperty(value = "转账结束日期：格式yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date transDateEnd;
    @ApiModelProperty(value = "挂账开始日期：格式yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date chargeUpDateStart;
    @ApiModelProperty(value = "挂账结束日期：格式yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date chargeUpDateEnd;
    @ApiModelProperty(value = "销账开始日期：格式yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date chargeOffDateStart;
    @ApiModelProperty(value = "销账结束日期：格式yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date chargeOffDateEnd;
    @ApiModelProperty(value = "流水号")
    private String bankSerial;
    @ApiModelProperty(value = "付方名称")
    private String paymentName;
    @ApiModelProperty(value = "付方账号")
    private String paymentAccount;
    @ApiModelProperty(value = "摘要")
    private String abstr;
    @ApiModelProperty(value = "客户Uid")
    private String uid;
    @ApiModelProperty(value = "流水备注")
    private String matchRemark;
    @ApiModelProperty(value = "转账金额最小金额：单位元")
    private BigDecimal transAmountMin;
    @ApiModelProperty(value = "转账金额最大金额：单位元")
    private BigDecimal transAmountMax;

    @ApiModelProperty(value = "当前登录用户信息", hidden = true)
    @NotNull(message = "当前登录用户信息不能为空")
    private BaseUserModel baseUserModel;
}