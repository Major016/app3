package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 获取异步请求的结果
 *
 * @author shijianpeng
 */
@ApiModel(description = "获取异步请求的结果")
@Data
public class AsyncDataRequest {
    @ApiModelProperty(value = "流水号", required = true)
    @NotBlank(message = "流水号不能为空")
    private String requestSerial;
}