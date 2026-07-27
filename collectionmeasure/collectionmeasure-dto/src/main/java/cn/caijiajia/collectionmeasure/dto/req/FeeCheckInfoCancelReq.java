package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 账单作废
 */
@Data
public class FeeCheckInfoCancelReq {

    @ApiModelProperty("主键")
    @NotNull(message = "主键不能为空")
    private Long id;
}
