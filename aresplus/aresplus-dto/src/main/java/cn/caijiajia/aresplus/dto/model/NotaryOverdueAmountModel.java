package cn.caijiajia.aresplus.dto.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 诉讼逾期金额基础类
 * @author liuyafei
 */
@Data
public class NotaryOverdueAmountModel {

    @ApiModelProperty(value = "本金")
    private BigDecimal amount;

    @ApiModelProperty(value = "逾期日期")
    private String dueDate;



}
