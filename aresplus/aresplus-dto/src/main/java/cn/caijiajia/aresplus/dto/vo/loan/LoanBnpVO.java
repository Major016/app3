package cn.caijiajia.aresplus.dto.vo.loan;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author shijianpeng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanBnpVO implements Serializable {
    private static final long serialVersionUID = 1916465223410924943L;
    @ApiModelProperty("应还")
    private BigDecimal schdTotAmt;
    @ApiModelProperty("未还")
    private BigDecimal unpaidAmt;
    @ApiModelProperty("逾期")
    private BigDecimal overdueAmt;
}
