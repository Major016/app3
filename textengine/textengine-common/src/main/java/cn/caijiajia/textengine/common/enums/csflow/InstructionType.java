package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 流程节点指令类型枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum InstructionType {

    START("START", "开始节点"),
    JUDGEMENT("JUDGEMENT", "判断节点"),
    REPLY("REPLY", "机器人回复节点"),
    CALL_API("CALL_API", "调用API节点"),
    FILL_SLOT("FILL_SLOT", "信息收集节点"),
    TRANSFER_TO_HUMAN("TRANSFER_TO_HUMAN", "转人工节点"),
    ESCALATE("ESCALATE", "升级处理节点"),
    SUB_FLOW("SUB_FLOW", "子流程节点"),
    RETURN("RETURN", "返回节点"),
    ;

    private final String code;
    private final String desc;
}
