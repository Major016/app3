package cn.caijiajia.aresplus.dto.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 诉讼停催基础类
 * @author liuyafei
 */
@Data
public class NotaryStopCallModel{

    @ApiModelProperty(value = "停催天数")
    private Integer stopCallDay;
    @ApiModelProperty(value = "停催原因")
    private String stopCallReason;
}
