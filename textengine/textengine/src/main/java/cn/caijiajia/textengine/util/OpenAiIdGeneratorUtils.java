package cn.caijiajia.textengine.util;

import java.util.Random;

/**
 * 生成符合 OpenAI 规范的 chat completion id
 *
 * @author yaosongbing
 **/
public class OpenAiIdGeneratorUtils {

    // 固定前缀
    private static final String CHAT_COMPLETION_PREFIX = "chatcmpl-";

    private static final String FUNCTION_CALL_PREFIX = "call_";
    // 字符池：仅字母+数字，无特殊字符
    private static final String CHARACTER_POOL = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final Random RANDOM = new Random();
    // 主体长度（20位）
    private static final int ID_BODY_LENGTH = 20;

    /**
     * 生成符合 OpenAI 规范的 id（本轮对话级别）
     * @return String
     */
    public static String generateChatCompletionId() {
        //拼接前缀，返回最终 id
        return generateOpenAiId(CHAT_COMPLETION_PREFIX);
    }


    /**
     * 生成符合 OpenAI 规范的 id（本轮对话级别）
     *
     * @return String
     */
    public static String generateFunctionCallId() {
        //拼接前缀，返回最终 id
        return generateOpenAiId(FUNCTION_CALL_PREFIX);
    }


    /**
     * generateOpenAiId
     *
     * @param prefix prefix
     * @return String
     */
    public static String generateOpenAiId(String prefix) {
        // 1. 生成20位随机字母数字字符串（主体）
        StringBuilder body = new StringBuilder(ID_BODY_LENGTH);
        for (int i = 0; i < ID_BODY_LENGTH; i++) {
            body.append(CHARACTER_POOL.charAt(RANDOM.nextInt(CHARACTER_POOL.length())));
        }
        //拼接前缀，返回最终 id
        return prefix + body;
    }

}
