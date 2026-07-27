package cn.caijiajia.textengine.common.resp.api.csflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 调试日志响应
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "DebugLogResp", description = "调试日志响应")
public class DebugLogResp {

    @ApiModelProperty(value = "日志行列表")
    private List<DebugLogLineResp> lines;

    @ApiModelProperty(value = "总日志行数")
    private Integer total;

    @ApiModelProperty(value = "是否还有更多")
    private Boolean hasMore;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "DebugLogResp.DebugLogLineResp", description = "调试日志行")
    public static class DebugLogLineResp {

        @ApiModelProperty(value = "所属节点实例ID")
        private String nodeInstanceId;

        @ApiModelProperty(value = "全局顺序号")
        private Integer seqNo;

        @ApiModelProperty(value = "日志类型")
        private String logType;

        @ApiModelProperty(value = "事件时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date eventTime;

        @ApiModelProperty(value = "事件标题")
        private String title;

        @ApiModelProperty(value = "耗时（毫秒）")
        private Long durationMs;

        @ApiModelProperty(value = "日志详情，Json格式")
        private String logDetail;
    }

}
