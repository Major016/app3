package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * CheckInfoAddOrUpdateReq
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckInfoAddOrUpdateReq {

    @ApiModelProperty("费用类型编码")
    @NotNull(message = "费用类型编码不能为空")
    private String feeCode;

    @ApiModelProperty("队列")
    private String queue;

    @ApiModelProperty("规则码")
    private String roleCode;

    @ApiModelProperty("账单金额")
    @NotNull(message = "账单金额不能为空")
    private String checkAmount;

    @ApiModelProperty("单价")
    private String price;

    @ApiModelProperty("关联业务单号")
    private String businessNo;

    @ApiModelProperty("业务发生时间")
    @NotNull(message = "业务发生时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date businessTime;

    @ApiModelProperty("额外费用")
    private String extraFee;

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("业务场景")
    private String bizScene;
}
