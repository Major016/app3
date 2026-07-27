package cn.caijiajia.themis.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 获取异步请求的结果
 *
 * @author shijianpeng
 */
@ApiModel(description = "获取异步请求的结果")
@Data
public class AsyncDataReq implements Serializable {
    private static final long serialVersionUID = -2145976809146293362L;
    @ApiModelProperty(value = "流水号", required = true)
    @NotBlank(message = "流水号不能为空")
    private String requestSerial;
}