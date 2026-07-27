package cn.caijiajia.textengine.common.enums.csflow;

import cn.caijiajia.textengine.common.log.detail.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 调试日志事件类型枚举。
 * <p>
 * 引擎执行过程中产生的调试日志分类，共 16 种事件类型。
 * 每种事件类型通过 detailClass 关联对应的日志详情子类。
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum DebugLogType {

    SESSION_CLOSE("SESSION_CLOSE", "会话关闭", SessionCloseDetail.class),
    USER_INPUT("USER_INPUT", "用户输入", UserInputDetail.class),
    BOT_REPLY("BOT_REPLY", "机器人回复", BotReplyDetail.class),
    VENDOR_PARAM("VENDOR_PARAM", "随路参数赋值", VendorParamDetail.class),
    START_INPUT("START_INPUT", "流程入口入参", StartInputDetail.class),
    EDGE_JUMP("EDGE_JUMP", "边跳转", EdgeJumpDetail.class),
    CONDITION_EVAL("CONDITION_EVAL", "条件评估", ConditionEvalDetail.class),
    INTENT_MATCH("INTENT_MATCH", "意图匹配", IntentMatchDetail.class),
    LLM_CALL("LLM_CALL", "LLM调用", LlmCallDetail.class),
    SERVICE_CALL("SERVICE_CALL", "服务调用", ServiceCallDetail.class),
    VAR_CHANGE("VAR_CHANGE", "变量变更", VarChangeDetail.class),
    SUB_FLOW_ENTER("SUB_FLOW_ENTER", "进入子流程", SubFlowEnterDetail.class),
    SUB_FLOW_RETURN("SUB_FLOW_RETURN", "子流程返回", SubFlowReturnDetail.class),
    TRANSFER_TO_HUMAN("TRANSFER_TO_HUMAN", "转人工", TransferToHumanDetail.class),
    ESCALATE("ESCALATE", "升级", EscalateDetail.class),
    ERROR("ERROR", "异常", ErrorDetail.class),
    ;

    /** 事件类型编码 */
    private final String code;

    /** 中文描述 */
    private final String desc;

    /** 关联的日志详情子类 */
    private final Class<? extends FlowLogDetail> detailClass;
}
