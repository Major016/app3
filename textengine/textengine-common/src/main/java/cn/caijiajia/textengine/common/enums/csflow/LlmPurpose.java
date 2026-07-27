package cn.caijiajia.textengine.common.enums.csflow;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * LLM调用用途枚举
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@Getter
public enum LlmPurpose {

    INTENT("INTENT", "意图识别"),
    PARAM_EXTRACT("PARAM_EXTRACT", "参数提取"),
    REPLY("REPLY", "回复生成"),
    ;

    private final String code;
    private final String desc;
}
