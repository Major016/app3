package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author wangdayong
 */
@Data
public class StatementAccountAddReq {

    @ApiModelProperty("费用类型编码")
    @NotNull(message = "费用类型编码不能为空")
    private String feeCode;

    @ApiModelProperty("对账周期开始时间")
    @NotNull(message = "对账周期开始时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date cycleBeginTime;

    @ApiModelProperty("生效日")
    @NotNull(message = "对账周期开始时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date cycleEndTime;

    @ApiModelProperty("对账单批次")
    @NotBlank(message = "对账单批次不能为空")
    private String batchNo;

    @ApiModelProperty("是否校验")
    @NotNull(message = "校验不能为空")
    private Boolean check;
}
