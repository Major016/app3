package cn.caijiajia.textengine.common.req.api.csflow;

import cn.caijiajia.textengine.common.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 历史会话列表请求
 *
 * @author shijianpeng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "LogListReq", description = "查询日志列表请求")
public class LogListReq extends PageReq {
    @ApiModelProperty(value = "流程编码")
    private String flowCode;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    @ApiModelProperty(value = "实例ID")
    private String instanceId;

    @ApiModelProperty(value = "会话ID")
    private String sessionId;

    @ApiModelProperty(value = "客户uid")
    private String uid;

    @ApiModelProperty(value = "流程版本号")
    private Integer version;

    @ApiModelProperty(value = "实例类型:PROD-生产,TEST-测试,DRY_RUN-空跑,GRAY-灰度")
    private List<String>  instanceType;

    @ApiModelProperty(value = "节点编码")
    private String nodeCode;

    @ApiModelProperty(value = "结束原因:COMPLETED-正常完成,TRANSFER_TO_HUMAN-转人工,ESCALATE-升级机器人,STAY_COUNT_EXCEEDED-收集超限,SESSION_TIMEOUT-会话超时,ERROR-引擎异常,ERROR_TRANSFER_TO_HUMAN-异常转人工,ERROR_EXIT_FLOW-异常退出流程,USER_CLOSED-用户主动关闭")
    private List<String>  endReason;

    @ApiModelProperty(value = "结束原因:COMPLETED-正常完成,TRANSFER_TO_HUMAN-转人工,ESCALATE-升级机器人,STAY_COUNT_EXCEEDED-收集超限,SESSION_TIMEOUT-会话超时,ERROR-引擎异常,ERROR_TRANSFER_TO_HUMAN-异常转人工,ERROR_EXIT_FLOW-异常退出流程,USER_CLOSED-用户主动关闭")
    private List<String> errorType;

}
