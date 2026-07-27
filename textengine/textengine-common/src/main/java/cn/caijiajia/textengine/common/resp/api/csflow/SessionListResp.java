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
 * 会话列表项。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "SessionListResp", description = "会话列表项")
public class SessionListResp {

    @ApiModelProperty(value = "实例ID")
    private String instanceId;

    @ApiModelProperty(value = "会话ID")
    private String sessionId;

    @ApiModelProperty(value = "会话状态：WAITING_INPUT-等待用户输入, COMPLETED-已完成, ERROR-异常")
    private String status;

    @ApiModelProperty(value = "结束原因（仅当 status=COMPLETED 或 ERROR 时返回），参见 FinishReason 枚举")
    private String endReason;

    @ApiModelProperty(value = "耗时（毫秒）")
    private Long duration;

    @ApiModelProperty(value = "对话轮次")
    private Integer turnCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "结束时间")
    private Date endTime;
}
