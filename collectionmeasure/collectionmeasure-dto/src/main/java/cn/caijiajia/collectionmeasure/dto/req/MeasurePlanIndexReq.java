package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * 方案指标请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MeasurePlanIndexReq extends PageRequest{
    private static final long serialVersionUID = 2895005357874467318L;
    @ApiModelProperty("方案Code")
    @NotBlank(message = "方案Code不能为空")
    private String planCode;
}
