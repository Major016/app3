package cn.caijiajia.textengine.common.resp.api.csflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 日志详情
 *
 * @author wuyongle
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "LogDetail", description = "日志详情")
public class SseLogResp {
    // ==================== 共有参数（所有事件都携带） ====================

    @ApiModelProperty("日志序号")
    private Integer seqNo;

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

    @ApiModelProperty(value = "事件标题")
    private String title;

    @ApiModelProperty(value = "当前节点编码")
    private String nodeCode;

    @ApiModelProperty(value = "当前节点名称")
    private String nodeName;

    @ApiModelProperty(value = "当前节点类型。" +
            "SESSION_START-会话开始、SESSION_END-会话结束、START-开始、" +
            "JUDGEMENT-条件判断、REPLY-机器人回复、CALL_API-调用API、" +
            "FILL_SLOT-信息收集、TRANSFER_TO_HUMAN-转人工、ESCALATE-升级、" +
            "SUB_FLOW-调用子流程、RETURN-返回主流程")
    private String nodeType;

    @ApiModelProperty(value = "当前流程编码")
    private String flowCode;

    @ApiModelProperty(value = "当前流程名称")
    private String flowName;

    @ApiModelProperty(value = "流程版本号")
    private String flowVersion;

    @ApiModelProperty(value = "运行阶段。TEST-测试、DRY_RUN-空跑、GRAY-灰度、PROD-正式")
    private String runMode;

    // ==================== 特定参数（按事件类型可选） ====================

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