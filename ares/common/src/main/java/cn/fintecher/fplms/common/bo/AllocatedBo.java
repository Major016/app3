package cn.fintecher.fplms.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * AllocatedBo
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AllocatedBo {


    @ApiModelProperty("案件数量")
    Integer allocatedNumber;

    @ApiModelProperty("分配金额")
    BigDecimal allocatedAmount;




}
