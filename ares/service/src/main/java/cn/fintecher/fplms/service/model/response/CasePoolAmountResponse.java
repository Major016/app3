package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/16 16:24
 * @Description:
 */
@Data
public class CasePoolAmountResponse {

    @ApiModelProperty("客户总数")
    private Long caseAmount =0L;

    @ApiModelProperty(notes = "案件总欠款金额")
    private BigDecimal totalUnpaidAmount = new BigDecimal(0);
}
