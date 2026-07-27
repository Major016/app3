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
 * 历史会话列表响应
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "LogListResp", description = "查询日志列表响应")
public class LogListResp {

    @ApiModelProperty(value = "实例ID")
    private String instanceId;

    @ApiModelProperty(value = "会话ID")
    private String sessionId;

    @ApiModelProperty(value = "uid")
    private String uid;

    @ApiModelProperty(value = "流程版本号")
    private Integer version;

    @ApiModelProperty(value = "实例类型:PROD-生产,TEST-测试,DRY_RUN-空跑,GRAY-灰度")
    private String instanceType;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    @ApiModelProperty(value = "结束原因")
    private String endReason;

    @ApiModelProperty(value = "轮次")
    private Integer turnCount;

    @ApiModelProperty(value = "总耗时（毫秒）")
    private Long totalDurationMs;

}
