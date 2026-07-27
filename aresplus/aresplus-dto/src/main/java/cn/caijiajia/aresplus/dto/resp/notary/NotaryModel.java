package cn.caijiajia.aresplus.dto.resp.notary;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author admin
 */
@Data
public class NotaryModel{

    @ApiModelProperty(value = "状态码code")
    private String code;

    @ApiModelProperty(value = "消息")
    private String msg;

    @ApiModelProperty(value = "请求ID")
    private String requestId;

    @ApiModelProperty(value = "时间戳")
    private String timestamp;
}
