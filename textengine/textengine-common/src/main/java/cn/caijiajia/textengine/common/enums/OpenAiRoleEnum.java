package cn.caijiajia.textengine.common.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * OpenAI API 消息角色枚举
 * 遵循 OpenAI 官方规范：https://platform.openai.com/docs/api-reference/chat/create#chat/create-role
 * 定义对话中不同参与者的角色类型，确保与 API 协议完全兼容
 *
 * @author yaosongbing
 */
@AllArgsConstructor
@Getter
public enum OpenAiRoleEnum {

    /**
     * 系统角色：设置助手的行为准则，为对话提供上下文和指令（如"你是一个专业的Java编程助手"）
     * 通常出现在对话的第一条消息，用于初始化助手的行为模式
     */
    SYSTEM("system"),

    /**
     * 用户角色：代表对话的发起者，发送问题、指令或上下文信息给助手
     * 是对话中最常见的交互角色，所有用户输入都应使用此角色
     */
    USER("user"),

    /**
     * 助手角色：代表 OpenAI 模型的回复，是模型生成的响应内容
     * 所有模型返回的消息都使用此角色标识
     */
    ASSISTANT("assistant"),

    /**
     * 工具角色：用于函数调用场景，代表模型调用外部工具/函数后的返回结果
     * 仅在启用 function calling 功能时使用
     */
    TOOL("tool");


    // 角色的字符串值（与 OpenAI API 协议一致）
    private final String roleValue;


    /**
     * roleValue获取枚举
     *
     * @param roleValue roleValue
     * @return OpenAiRoleEnum
     */
    public static OpenAiRoleEnum of(String roleValue) {
        for (OpenAiRoleEnum value : OpenAiRoleEnum.values()) {
            if (StringUtils.equals(Objects.requireNonNull(roleValue), value.roleValue)) {
                return value;
            }
        }
        return null;
    }
}
