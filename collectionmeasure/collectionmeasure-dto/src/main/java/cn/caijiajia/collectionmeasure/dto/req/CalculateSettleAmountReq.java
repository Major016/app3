package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class CalculateSettleAmountReq {

    @ApiModelProperty("对账单金额")
    @NotNull(message = "对账单金额不能为空")
    private String statementAmount;

    @ApiModelProperty("调整金额金额")
    @NotNull(message = "调整金额不能为空")
    private List<SettleItem> adjustAmounts;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SettleItem{
        @ApiModelProperty("调整金额（元）")
        private String adjustAmount;
    }
}
