package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 会话级事件日志类型枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum SessionLogType {

    SESSION_START("SESSION_START", "会话开始"),
    SESSION_END("SESSION_END", "会话结束"),
    TURN("TURN", "对话轮次"),
    LLM_CALL("LLM_CALL", "LLM调用"),
    SERVICE_CALL("SERVICE_CALL", "服务调用"),
    VAR_SNAPSHOT("VAR_SNAPSHOT", "变量快照"),
    ERROR("ERROR", "异常"),
    ;

    private final String code;
    private final String desc;
}
