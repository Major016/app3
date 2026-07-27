package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.util.List;


/**
 * The type Consult repayment detail update req.
 *
 * @author andone1024
 */
@Data
@ApiModel(value = "ConsultRepaymentDetailUpdateReq",description = "协商还款分期状态更新")
public class ConsultRepaymentDetailUpdateReq {

    @ApiModelProperty("协商还款记录主键id")
    @NotNull(message = "id不能为空")
    private Long id;

    @ApiModelProperty("分期明细")
    @NotEmpty(message = "分期明细列表不能为空")
    @Valid
    private List<StageInfo> stageInfos;

    /**
     * The type Stage info.
     */
    @Data
    public static class StageInfo {

        @ApiModelProperty("分期明细记录主键")
        @NotNull(message = "分期明细记录主键不能为空")
        private Long detailId;

        @ApiModelProperty("期数(第几期)")
        @NotNull(message = "期数不能为空")
        @Min(value = 1)
        @Max(value = 60)
        private Integer consultPeriods;

        @ApiModelProperty("状态;REPAYMENT_IN_PROGRESS:还款中;REPAID:已还款")
        @NotBlank(message = "状态字段不能为空")
        private String repayStatus;

        @ApiModelProperty("还款流水号")
        //@NotBlank(message = "还款流水号不能为空")
        private String repayNo;

    }
}
