package cn.caijiajia.aresplus.dto.resp.notary;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * 公证协议信息返回类
 * @author liuyafei
 */
@Data
public class NotaryStatusResponse{


    @ApiModelProperty(value = "事件")
    private String event;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "创建时间")
    private String time;


}
