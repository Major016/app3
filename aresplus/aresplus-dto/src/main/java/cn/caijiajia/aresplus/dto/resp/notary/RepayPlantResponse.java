package cn.caijiajia.aresplus.dto.resp.notary;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 协议生成还款计划返回类
 * @author liuyafei
 */
@Data
public class RepayPlantResponse{

    @ApiModelProperty(value = "还款金额")
    private BigDecimal repayAmount;

    @ApiModelProperty(value = "还款时间")
    private String repayDate;

    @ApiModelProperty(value = "序号")
    private Integer serialNo;
}
