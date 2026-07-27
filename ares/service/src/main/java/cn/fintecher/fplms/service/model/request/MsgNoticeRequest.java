package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class MsgNoticeRequest {
    private List<Long> ids;
    @ApiModelProperty("消息状态")
    private String msgStatus;
    @ApiModelProperty("消息类型")
    private String messageType;
}
