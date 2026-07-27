package cn.fintecher.fplms.common.model;

import cn.fintecher.fplms.common.enums.MessageType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author
 * Created by ChenChang on 2017/4/5.
 */
@Data
public class WebSocketMessage<T> {

    @ApiModelProperty(value = "数据")
    T data;

    @ApiModelProperty(value = "消息类型")
    private MessageType messageType;

    @ApiModelProperty(value = "消息Id")
    public Long msgId;
    @ApiModelProperty(value = "消息发送类型")
    public String messageSendType;
}
