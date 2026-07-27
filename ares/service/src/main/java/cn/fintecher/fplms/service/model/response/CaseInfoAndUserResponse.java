package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author: chenyuhu
 * @Date: 2021/6/30 16:11
 * @Description:
 */
@Data
public class CaseInfoAndUserResponse {

    @ApiModelProperty("经办ID")
    private Long userId;

    @ApiModelProperty("名下存量案件总金额")
    private BigDecimal stockOverdueMoney =BigDecimal.ZERO;
}
