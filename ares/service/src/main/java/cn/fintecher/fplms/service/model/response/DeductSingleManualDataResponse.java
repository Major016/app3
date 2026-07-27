package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.DeductCardModel;
import cn.fintecher.fplms.service.model.DeductLoanModel;
import cn.fintecher.fplms.service.model.serializer.PriceSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 人工单个用户扣款-前置数据查询响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "人工单个用户扣款-前置数据查询响应")
@Data
public class DeductSingleManualDataResponse implements Serializable {
    private static final long serialVersionUID = -8733499322793537704L;
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ApiModelProperty(value = "客户姓名")
    private String customerName;
    @ApiModelProperty("外部客户号")
    private String externalCaseNumber;
    @ApiModelProperty(value = "订单扣款金额-最小可扣款范围")
    @JSONField(serializeUsing = PriceSerializer.class)
    private BigDecimal orderDeductAmountMin;
    @ApiModelProperty(value = "订单扣款金额-最大可扣款范围")
    @JSONField(serializeUsing = PriceSerializer.class)
    private BigDecimal orderDeductAmountMax;
    @ApiModelProperty(value = "账单扣款金额-最小可扣款范围")
    @JSONField(serializeUsing = PriceSerializer.class)
    private BigDecimal billDeductAmountMin;
    @ApiModelProperty(value = "账单扣款金额-最大可扣款范围")
    @JSONField(serializeUsing = PriceSerializer.class)
    private BigDecimal billDeductAmountMax;
    @ApiModelProperty(value = "订单列表")
    private List<DeductLoanModel> loans;
    @ApiModelProperty(value = "银行卡列表")
    private List<DeductCardModel> cards;
    @ApiModelProperty(value = "客户剩余扣款次数")
    private Integer deductLimitLeftCount;
}
