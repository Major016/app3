package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 流程结束原因枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum FinishReason {

    COMPLETED("COMPLETED", "正常完成"),
    TRANSFER_TO_HUMAN("TRANSFER_TO_HUMAN", "转人工"),
    ESCALATE("ESCALATE", "升级机器人"),
    STAY_COUNT_EXCEEDED("STAY_COUNT_EXCEEDED", "收集超限"),
    SESSION_TIMEOUT("SESSION_TIMEOUT", "会话超时"),
    ERROR("ERROR", "引擎异常"),
    ERROR_TRANSFER_TO_HUMAN("ERROR_TRANSFER_TO_HUMAN", "异常转人工"),
    ERROR_EXIT_FLOW("ERROR_EXIT_FLOW", "异常退出流程"),
    USER_CLOSED("USER_CLOSED", "用户主动关闭"),
    ;

    private final String code;
    private final String desc;
}
