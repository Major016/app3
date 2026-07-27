package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author shijianpeng
 */
@Data
public class MeasurePlanReq {
    @ApiModelProperty("方案Code")
    @NotBlank(message = "方案Code不能为空")
    private String planCode;
}
