package cn.caijiajia.aresplus.dto.model;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 协商还款基础类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotaryNegotiateRepaymentModel {

    @ApiModelProperty(value = "协商还款金额")
    private BigDecimal negotiateAmount;

    @ApiModelProperty(value = "协商还款期数")
    private int negotiateStage;

    @ApiModelProperty(value = "减免金额")
    private BigDecimal deductAmount;

    @ApiModelProperty(value = "首期还款日")
    @JSONField(format = "yyyy-MM-dd")
    private Date firstRepaymentDate;


}
