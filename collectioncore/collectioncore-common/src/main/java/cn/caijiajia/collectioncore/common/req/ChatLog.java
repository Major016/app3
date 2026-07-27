package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/26 9:55
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChatLog {

    @NotNull
    @ApiModelProperty("外呼流水，全局唯一")
    private String bizSerial;

    @NotNull
    @ApiModelProperty("对话id")
    private String conversationId;

    @NotNull
    @ApiModelProperty("角色，C：用户  R：机器")
    private String role;

    @NotNull
    @ApiModelProperty("本句对话开始时间")
    private String beginTime;

    @NotNull
    @ApiModelProperty("本句对话结束时间")
    private String endTime;

    @NotNull
    @ApiModelProperty("本句话内容")
    private String content;

    @ApiModelProperty("本句话节点")
    private String node;

    @ApiModelProperty("意图")
    private String intention;

    @ApiModelProperty("外呼轮次流水")
    private String callSerial;
}
