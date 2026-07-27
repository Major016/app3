package cn.caijiajia.textengine.core.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * 消息工具类
 *
 * <p>提供 messageId 生成能力，生成规则：{yyyyMMddHHmmssSSS}{8位随机字母数字}</p>
 * <p>示例：202604101530221238aKf7qR2</p>
 *
 * @author zengfan
 * @since 2026-04-10
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MessageUtils {

    /** 时间戳格式：精确到毫秒，共17位 */
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    /** 字符池：大小写字母 + 数字，共62个字符 */
    private static final String CHARACTER_POOL = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    /** 随机后缀长度 */
    private static final int RANDOM_SUFFIX_LENGTH = 8;

    private static final Random RANDOM = new Random();

    /**
     * 生成 messageId
     *
     * <p>格式：{yyyyMMddHHmmssSSS}{8位随机字母数字}</p>
     * <p>示例：202604101530221238aKf7qR2</p>
     *
     * @return messageId 字符串，共25位
     */
    public static String generateMessageId() {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
        StringBuilder suffix = new StringBuilder(RANDOM_SUFFIX_LENGTH);
        for (int i = 0; i < RANDOM_SUFFIX_LENGTH; i++) {
            suffix.append(CHARACTER_POOL.charAt(RANDOM.nextInt(CHARACTER_POOL.length())));
        }
        return timestamp + suffix;
    }

}
