package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FinalStatementInfoAddReq {

    @ApiModelProperty("类型 暂存/提交")
    @NotBlank(message = "类型不能为空")
    private String type;

    @ApiModelProperty("结算单编号")
    private String settleAccountCode;

    @Valid
    private FinalStatementBasicInfo finalStatementBasicInfo;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FinalStatementBasicInfo{
        @ApiModelProperty("费用类型编码")
        @NotBlank(message = "费用类型编码不能为空")
        private String feeCode;

        @ApiModelProperty("结算周期开始时间")
        @NotNull(message = "结算周期开始时间不能为空")
        @DateTimeFormat(pattern = "yyyy-MM-dd")
        private Date settleBeginTime;

        @ApiModelProperty("结算周期结束时间")
        @NotNull(message = "结算周期结束时间不能为空")
        @DateTimeFormat(pattern = "yyyy-MM-dd")
        private Date settleEndTime;

        @ApiModelProperty("对账单编号")
        private List<String> statementAccountCodes;

        @ApiModelProperty("调整费用项")
        private List<SettleItem> settleItems;

        @ApiModelProperty("结算单金额")
        private String settleAmount;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SettleItem{
        @ApiModelProperty("调整费项")
        private String adjustItem;

        @ApiModelProperty("调整金额（元）")
        private String adjustAmount;

        @ApiModelProperty("调整原因")
        private String remark;
    }

}
