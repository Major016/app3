package cn.caijiajia.aresplus.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 异步请求流水号
 *
 * @author shijianpeng
 */
@ApiModel(description = "异步请求流水号响应")
@Data
public class AsyncDataResp implements Serializable {
    private static final long serialVersionUID = -3674704530190432685L;
    @ApiModelProperty(value = "流水号")
    private String requestSerial;
}