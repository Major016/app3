package cn.caijiajia.aresplus.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel("获取语音流请求")
@Data
public class CallRecordFileReq {

    @ApiModelProperty("数据id")
    private Long id;
    @ApiModelProperty("拨打CallId")
    private String callId;
}
