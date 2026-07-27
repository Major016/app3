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
import java.util.Map;

/**
 * 执行轨迹响应
 * <p>
 * 根据"需求_会话日志体系.md"第 6.2 节会话详情页的要求，
 * 执行轨迹为 debug 层日志的事件时间线，按节点聚合展示。
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "FlowTraceResp", description = "流程执行轨迹响应")
public class FlowTraceResp {

    @ApiModelProperty(value = "流水号（instanceId）")
    private String instanceId;

    @ApiModelProperty(value = "会话ID（调用方传入的外部会话标识）")
    private String sessionId;

    @ApiModelProperty(value = "用户ID（来自 vendorParams.uid）")
    private String uid;

    @ApiModelProperty(value = "流程编码")
    private String flowCode;

    @ApiModelProperty(value = "流程名称")
    private String flowName;

    @ApiModelProperty(value = "流程版本号")
    private String flowVersion;

    @ApiModelProperty(value = "运行阶段。TEST-测试、DRY_RUN-空跑、GRAY-灰度、PROD-正式")
    private String runMode;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "会话开始时间")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "会话结束时间，未结束时为空")
    private Date endTime;

    @ApiModelProperty(value = "会话总耗时（毫秒），未结束时为空")
    private Long totalDurationMs;

    @ApiModelProperty(value = "结束原因。" +
            "COMPLETED-正常完成、TRANSFER_TO_HUMAN-转人工、ESCALATE-升级、" +
            "STAY_COUNT_EXCEEDED-收集超限、SESSION_TIMEOUT-会话超时、" +
            "ERROR-引擎异常、ERROR_TRANSFER_TO_HUMAN-异常转人工、" +
            "ERROR_EXIT_FLOW-异常退出流程、USER_CLOSED-用户主动关闭")
    private String closeReasonType;

    private String closeReasonLabel;


    /*@ApiModelProperty(value = "异常类型列表（flowErrorType 中文标签），无异常时为空列表。" +
            "可能值：LLM调用失败、服务调用失败、模板解析失败、条件分支无匹配、API条件无匹配、信息收集条件无匹配、" +
            "流程执行错误、子流程不存在、升级目标不存在、条件求值异常、系统异常")
    private List<String> errorTypes;*/

    @ApiModelProperty(value = "节点实例列表，按执行顺序排列，每个节点实例包含其下的事件列表")
    private List<NodeTrace> nodeTraces;

/*
    @ApiModelProperty(value = "当前页起始节点实例序号")
    private Integer offset;

    @ApiModelProperty(value = "当前页节点实例数量")
    private Integer size;

    @ApiModelProperty(value = "节点实例总数")
    private Integer total;

    @ApiModelProperty(value = "是否有下一页")
    private Boolean hasNext;

    @ApiModelProperty(value = "下一页起始节点实例序号")
    private Integer nextOffset;*/

    /**
     * 节点执行实例
     * <p>
     * 执行轨迹按节点聚合，每个节点实例包含该节点执行过程中产生的所有事件。
     *
     * @author shijianpeng
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "NodeTrace", description = "节点执行实例")
    public static class NodeTrace {

        @ApiModelProperty(value = "节点实例ID")
        private String nodeInstanceId;

        @ApiModelProperty(value = "节点编码")
        private String nodeCode;

        @ApiModelProperty(value = "节点名称")
        private String nodeName;

        //todo 小写
        @ApiModelProperty(value = "节点类型。" +
                "SESSION_START-会话开始（虚拟节点）、SESSION_END-会话结束（虚拟节点）、" +
                "START-开始、JUDGEMENT-条件判断、REPLY-机器人回复、CALL_API-调用API、" +
                "FILL_SLOT-信息收集、TRANSFER_TO_HUMAN-转人工、ESCALATE-升级、" +
                "SUB_FLOW-调用子流程、RETURN-返回主流程")
        private String nodeType;

        @ApiModelProperty(value = "节点执行状态。" +
                "RUNNING-执行中、COMPLETED-已完成、ERROR-异常、SKIPPED-跳过")
        private String nodeStatus;

        @ApiModelProperty(value = "ERROR时错误原因")
        private String errorMessage;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @ApiModelProperty(value = "进入时间")
        private Date enterTime;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @ApiModelProperty(value = "退出时间")
        private Date exitTime;

        @ApiModelProperty(value = "耗时（毫秒）")
        private Long timeCostMs;

        @ApiModelProperty(value = "该节点下的事件列表")
        private List<NodeLog> logs;

        @ApiModelProperty(value = "子流程执行轨迹（仅 SUB_FLOW 节点有值）")
        private SubFlowTrace subFlowTrace;

    }

    /**
     * 子流程执行轨迹
     * <p>
     * 子流程实例，包含子流程的流程信息和节点实例列表。
     *
     * @author shijianpeng
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "SubFlowTrace", description = "子流程执行轨迹")
    public static class SubFlowTrace {

        @ApiModelProperty(value = "子流程编码")
        private String flowCode;

        @ApiModelProperty(value = "子流程名称")
        private String flowName;

        @ApiModelProperty(value = "子流程版本号")
        private String flowVersion;

        @ApiModelProperty(value = "节点实例列表，按执行顺序排列")
        private List<NodeTrace> nodeTraces;
    }

    /**
     * 调试事件
     * <p>
     * debug 层日志事件，记录引擎执行过程中的每一步细节。
     * 包含共有参数（所有事件都携带）和特定参数（按事件类型可选）。
     *
     * @author shijianpeng
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "NodeLog", description = "节点执行日志")
    public static class NodeLog {

        // ==================== 共有参数（所有事件都携带） ====================

        @ApiModelProperty(value = "事件时间戳（毫秒）")
        private Long ts;

        @ApiModelProperty(value = "事件类型。" +
                "SESSION_CLOSE-会话关闭、USER_INPUT-用户输入、BOT_REPLY-机器人回复、" +
                "VENDOR_PARAM-随路参数赋值、START_INPUT-流程入口入参、" +
                "EDGE_JUMP-边跳转、CONDITION_EVAL-条件评估、INTENT_MATCH-意图匹配、" +
                "LLM_CALL-LLM调用、SERVICE_CALL-服务调用、VAR_CHANGE-变量变更、" +
                "SUB_FLOW_ENTER-进入子流程、SUB_FLOW_RETURN-子流程返回、" +
                "TRANSFER_TO_HUMAN-转人工、ESCALATE-升级、ERROR-异常")
        private String type;

        /**
         * 标题生成参考：docs/cs-flow/prd/需求_会话日志体系.md:716
         */
        @ApiModelProperty(value = "事件标题")
        private String title;


        // ==================== 特定参数（按事件类型可选） ====================

        // ---------- EDGE_JUMP 事件 ----------

        @ApiModelProperty(value = "边类型。仅 EDGE_JUMP 事件。" +
                "USER_SAY-用户意图、CONDITION-条件分支、DEFAULT-默认分支、DIRECT-直连")
        private String edgeType;

        @ApiModelProperty(value = "跳转目标节点编码。仅 EDGE_JUMP 事件。")
        private String targetNodeCode;

        @ApiModelProperty(value = "跳转目标节点名称。仅 EDGE_JUMP 事件。")
        private String targetNodeName;

        // ---------- CONDITION_EVAL、INTENT_MATCH 事件 ----------

        @ApiModelProperty(value = "匹配级别。仅 CONDITION_EVAL、INTENT_MATCH 事件。" +
                "EXACT-精确匹配、CONTAINS-模糊匹配、NONE-未匹配。" +
                "CONDITION_EVAL 仅用 EXACT（通过）/ NONE（不通过）")
        private String matchLevel;

        // ---------- LLM_CALL 事件 ----------

        @ApiModelProperty(value = "调用用途。仅 LLM_CALL 事件。" +
                "INTENT-意图识别、PARAM_EXTRACT-参数提取、REPLY-回复生成")
        private String purpose;

        // ---------- LLM_CALL、SERVICE_CALL 事件 ----------

        @ApiModelProperty(value = "请求内容。仅 LLM_CALL、SERVICE_CALL 事件。")
        private String request;

        @ApiModelProperty(value = "响应内容。仅 LLM_CALL、SERVICE_CALL 事件。")
        private String response;

        @ApiModelProperty(value = "单次调用耗时（毫秒）。仅 LLM_CALL、SERVICE_CALL 事件。")
        private Long durationMs;

        @ApiModelProperty(value = "单次调用是否成功。仅 LLM_CALL、SERVICE_CALL 事件。")
        private Boolean success;

        @ApiModelProperty(value = "当前调用尝试序号。仅 LLM_CALL、SERVICE_CALL 事件。")
        private Integer attempt;

        @ApiModelProperty(value = "最大尝试次数。仅 LLM_CALL、SERVICE_CALL 事件。")
        private Integer maxAttempts;

        @ApiModelProperty(value = "单次调用失败类型。仅 LLM_CALL、SERVICE_CALL 事件。" +
                "LLM_TIMEOUT-LLM超时、LLM_HTTP_ERROR-LLM HTTP错误、LLM_BAD_RESPONSE-LLM响应异常、" +
                "LLM_RATE_LIMITED-LLM限流、LLM_REQUEST_ERROR-LLM请求异常、" +
                "SERVICE_TIMEOUT-服务超时、SERVICE_HTTP_ERROR-服务HTTP错误、" +
                "SERVICE_BAD_RESPONSE-服务响应异常、SERVICE_REQUEST_ERROR-服务请求异常")
        private String callErrorType;

        // ---------- VAR_CHANGE 事件 ----------

        @ApiModelProperty(value = "变量旧值。仅 VAR_CHANGE 事件。")
        private String oldValue;

        @ApiModelProperty(value = "变量新值。仅 VAR_CHANGE 事件。")
        private String newValue;

        @ApiModelProperty(value = "变量作用域。仅 VAR_CHANGE 事件。" +
                "vendorParam-随路参数、slot-槽位变量、svc-服务变量")
        private String scope;

        // ---------- SUB_FLOW_ENTER 事件 ----------

        @ApiModelProperty(value = "子流程编码。仅 SUB_FLOW_ENTER 事件。")
        private String subFlowCode;

        @ApiModelProperty(value = "子流程名称。仅 SUB_FLOW_ENTER 事件。")
        private String subFlowName;

        @ApiModelProperty(value = "子流程版本号。仅 SUB_FLOW_ENTER 事件。")
        private String subFlowVersion;

        // ---------- SESSION_CLOSE 事件 ----------

        @ApiModelProperty(value = "结束原因。仅 SESSION_CLOSE 事件。" +
                "COMPLETED-正常完成、TRANSFER_TO_HUMAN-转人工、ESCALATE-升级、" +
                "STAY_COUNT_EXCEEDED-收集超限、SESSION_TIMEOUT-会话超时、" +
                "ERROR-引擎异常、ERROR_TRANSFER_TO_HUMAN-异常转人工、" +
                "ERROR_EXIT_FLOW-异常退出流程、USER_CLOSED-用户主动关闭")
        private String sessionCloseReason;

        // ---------- ESCALATE 事件 ----------

        @ApiModelProperty(value = "目标流程编码。仅 ESCALATE 事件。")
        private String escalateTarget;

        // ---------- TRANSFER_TO_HUMAN、ESCALATE 事件 ----------

        @ApiModelProperty(value = "转移原因。仅 TRANSFER_TO_HUMAN、ESCALATE 事件。")
        private String transferReason;

        @ApiModelProperty(value = "业务参数。仅 TRANSFER_TO_HUMAN、ESCALATE 事件。")
        private Map<String, Object> params;

        // ---------- ERROR 事件 ----------

        @ApiModelProperty(value = "流程异常类型。仅 ERROR 事件。" +
                "LLM_FAILED-LLM调用失败、SERVICE_FAILED-服务调用失败、TEMPLATE_RENDER_FAILED-模板解析失败、" +
                "JUDGEMENT_NO_MATCH-条件分支无匹配、CALL_API_NO_MATCH-API条件无匹配、" +
                "FILL_SLOT_NO_MATCH-信息收集条件无匹配、FLOW_ERROR-流程执行错误、" +
                "SUB_FLOW_NOT_FOUND-子流程不存在、ESCALATE_TARGET_NOT_FOUND-升级目标不存在、" +
                "CONDITION_EVAL_ERROR-条件求值异常、SYSTEM_ERROR-系统异常")
        private String flowErrorType;

        @ApiModelProperty(value = "错误描述。仅 LLM_CALL、SERVICE_CALL、ERROR 事件。")
        private String errorMessage;
    }
}
