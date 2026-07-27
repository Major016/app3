package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CallWorkStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 呼叫中心终端状态操作
 *
 * @ClassName HccAgentStatusOperateReq
 * @Author liuyafei
 * @Date 2025/6/30 15:30
 * @Version 1.0
 */
@Data
public class HccAgentStatusOperateReq {

    /**
     * sessionId
     */
    @ApiModelProperty(value = "当前会话Id")
    @NotBlank(message = "当前会话Id不能为空")
    private String  sessionId;

    /**
     * operateStatus
     */
    @ApiModelProperty(value = "操作的坐席状态:ONLINE-签入,READY-就绪,NOTREADY-未就绪（置忙）,OFFLINE-签出,ACW-坐席置忙")
    @NotNull(message = "操作的坐席状态不能为空")
    private CallWorkStatusEnum operateStatus;

    /**
     * reason
     */
    @ApiModelProperty(value = "原因")
    private String reason;
}
