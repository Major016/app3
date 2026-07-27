package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeePriceUpdateReq {

    @ApiModelProperty("id")
    @NotNull(message = "id不能为空")
    private Long id;

    @ApiModelProperty("费用类型编码")
    @NotBlank(message = "费用类型编码不能为空")
    private String feeCode;

    @ApiModelProperty("队列编码")
    private String queue;

    @ApiModelProperty("分值")
    private String point;

    @ApiModelProperty("单价")
    @NotBlank(message = "单价不能为空")
    private String price;

    @ApiModelProperty("生效日")
    @NotNull(message = "生效日不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date effectiveTime;

    @ApiModelProperty("失效日")
    @NotNull(message = "失效日不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date invainTime;
}
