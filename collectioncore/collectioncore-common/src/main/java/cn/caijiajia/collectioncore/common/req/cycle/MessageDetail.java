package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "MessageDetail", description = "转译文本")
public class MessageDetail {

    @NotNull
    @ApiModelProperty("message编号")
    private String id;

    @NotNull
    @ApiModelProperty("消息内容")
    private String message;

    @ApiModelProperty("消息类型")
    private String message_type;

    @NotNull
    @ApiModelProperty("发送人类型，s或c")
    private String speaker_type;

    @NotNull
    @ApiModelProperty("发送时间")
    private long timestamp;

}
