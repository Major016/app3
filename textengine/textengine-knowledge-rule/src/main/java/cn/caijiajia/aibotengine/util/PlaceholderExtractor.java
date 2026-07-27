package cn.caijiajia.aibotengine.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 字符串工具类
 *
 * @author liuxiang2640
 * @date 2025/5/20
 * description: 字符串工具类
 */
public class PlaceholderExtractor {

    /**
     * 提取占位符
     *
     * @param input 输入
     * @return {@link List }<{@link String }>
     */
    public static List<String> extractPlaceholders(String input) {
        List<String> placeholders = new ArrayList<>();
        // 正则表达式匹配 ${...} 格式的占位符
        Pattern pattern = Pattern.compile("\\$\\{(.*?)}");
        Matcher matcher = pattern.matcher(input);

        while (matcher.find()) {
            // 提取占位符内容
            String placeholder = matcher.group(1);
            placeholders.add(placeholder);
        }

        return placeholders;
    }

}
