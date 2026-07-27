package cn.caijiajia.textengine.common.resp.api.csflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 同步执行结果。
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ChatResp", description = "同步执行结果")
public class ChatResp {

    @ApiModelProperty(value = "消息内容")
    private String content;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "会话状态：WAITING_INPUT-等待用户输入, COMPLETED-已完成, ERROR-异常")
    private String status;

    @ApiModelProperty(value = "结束原因（仅当 status=COMPLETED 或 ERROR 时返回），参见 FinishReason 枚举")
    private String endReason;

}
