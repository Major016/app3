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
 * 执行轨迹响应
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "TraceResp", description = "执行轨迹响应")
public class TraceResp {

    @ApiModelProperty(value = "节点实例列表")
    private List<TraceNodeInstance> nodeInstances;

    @ApiModelProperty(value = "总节点实例数")
    private Integer total;

    @ApiModelProperty(value = "偏移量，从第N条节点实例开始取", example = "0")
    private Integer since;

    @ApiModelProperty(value = "是否还有更多")
    private Boolean hasMore;

    @ApiModelProperty(value = "流程实例ID")
    private String instanceId;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "TraceResp.TraceNodeInstance", description = "执行轨迹节点实例")
    public static class TraceNodeInstance {


        @ApiModelProperty(value = "节点实例ID")
        private String nodeInstanceId;

        @ApiModelProperty(value = "实例内节点顺序号")
        private Integer seqNo;

        /*@ApiModelProperty(value = "父节点实例ID，子流程节点实例指向主流程SUB_FLOW节点实例")
        private String parentNodeInstanceId;*/

        @ApiModelProperty(value = "节点编码")
        private String nodeCode;

        @ApiModelProperty(value = "节点名称")
        private String nodeName;

        @ApiModelProperty(value = "节点类型")
        private String nodeType;

        @ApiModelProperty(value = "节点执行状态：PENDING/RUNNING/COMPLETED/ERROR/SKIPPED")
        private String nodeStatus;


        private List<TraceNodeInstance> subFlowNodeInstances;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @ApiModelProperty(value = "进入时间")
        private Date enterTime;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @ApiModelProperty(value = "退出时间")
        private Date exitTime;

        @ApiModelProperty(value = "耗时（毫秒）")
        private Long timeCostMs;

        @ApiModelProperty(value = "节点实例下的事件列表")
        private List<TraceEvent> events;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @ApiModel(value = "TraceResp.TraceNodeInstance.TraceEvent", description = "执行轨迹事件")
        public static class TraceEvent {

            @ApiModelProperty(value = "节点实例内事件顺序号")
            private Integer seqNo;

            @ApiModelProperty(value = "日志类型：VENDOR_PARAM/LLM_CALL/CONDITION_RESULT/VARIABLE_CHANGE/NODE_ENTER/NODE_EXIT/API_CALL/USER_INPUT/SUB_FLOW/ERROR")
            private String logType;

            @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
            @ApiModelProperty(value = "事件时间")
            private Date eventTime;

            @ApiModelProperty(value = "事件标题")
            private String title;

            @ApiModelProperty(value = "耗时（毫秒）")
            private Long durationMs;

            @ApiModelProperty(value = "日志详情，Json格式")
            private String logDetail;
        }


    }

}
