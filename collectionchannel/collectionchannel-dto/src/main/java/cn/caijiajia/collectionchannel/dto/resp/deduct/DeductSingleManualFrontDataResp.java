package cn.caijiajia.collectionchannel.dto.resp.deduct;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductCardVO;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductLoanVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * 人工单个用户扣款-前置数据查询响应
 *
 * @author shijianpeng
 */
@ApiModel("人工单个用户扣款-前置数据查询响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeductSingleManualFrontDataResp extends BaseResp {
    private static final long serialVersionUID = 5154701293741996649L;
    @ApiModelProperty(value = "外部客户号")
    private String externalCaseNumber;
    @ApiModelProperty(value = "订单扣款金额-最小可扣款范围")
    private BigDecimal orderDeductAmountMin;
    @ApiModelProperty(value = "订单扣款金额-最大可扣款范围")
    private BigDecimal orderDeductAmountMax;
    @ApiModelProperty(value = "账单扣款金额-最小可扣款范围")
    private BigDecimal billDeductAmountMin;
    @ApiModelProperty(value = "账单扣款金额-最大可扣款范围")
    private BigDecimal billDeductAmountMax;
    @ApiModelProperty(value = "订单列表")
    private List<DeductLoanVO> loans;
    @ApiModelProperty(value = "银行卡列表")
    private List<DeductCardVO> cards;
    @ApiModelProperty(value = "客户剩余扣款次数")
    private Integer deductLimitLeftCount;
}
