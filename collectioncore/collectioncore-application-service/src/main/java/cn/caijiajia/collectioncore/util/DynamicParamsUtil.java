package cn.caijiajia.collectioncore.util;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.googlecode.aviator.AviatorEvaluator;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 动态参数
 *
 * @author yaosongbing
 **/
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Slf4j
public class DynamicParamsUtil {


    private static final Pattern PARAMS_PATTERN = Pattern.compile("(\\$)?(\\{((?!\").+?)\\})");

    private static final String PATTERN_PLACEHOLDER_WITH_DOLLAR = "${%s}";

    private static final String PATTERN_PLACEHOLDER_WITHOUT_DOLLAR = "{%s}";

    private static final String SINGLETON_KEY = "singleton_content";


    /**
     * 占位符替换。
     * <p>
     * 支持计算表达式
     * <p/>
     * <p>
     * 示例: xxx{test}xxx 或者 xxx${test}xxx
     * <p/>
     *
     * @param parameters 参数
     * @param content    内容
     * @return String 替换后的内容，如果参数或内容为空则返回原始内容
     */
    public static String evaluateParams(Map<String, Object> parameters, String content) {
        if (StringUtils.isBlank(content) || MapUtils.isEmpty(parameters)) {
            return content;
        }
        return DynamicParamsUtil.evaluateParams(parameters, Collections.singletonMap(SINGLETON_KEY, content)).get(SINGLETON_KEY);
    }


    /**
     * 占位符替换。
     * <p>
     * 支持计算表达式
     * <p/>
     * <p>
     * 示例: xxx${test}xxx
     * <p/>
     *
     * @param parameters 参数
     * @param contents   内容
     * @return Map<String, String>
     */
    public static Map<String, String> evaluateParams(Map<String, Object> parameters, Map<String, String> contents) {
        if (MapUtils.isEmpty(parameters) || MapUtils.isEmpty(contents)) {
            log.warn("[DynamicParamsUtil][evaluateParams] parameters or contents is empty");
            return contents;
        }

        Set<String> paramKeys = DynamicParamsUtil.getParamKeys(contents.values().toArray(new String[]{}));
        Map<String, Object> paramValues = Maps.newHashMapWithExpectedSize(paramKeys.size());
        Map<String, Object> evalParams = new HashMap<>(parameters);
        for (String paramKey : paramKeys) {
            try {
                Object paramValue = AviatorEvaluator.execute(paramKey, evalParams, true);
                if (Objects.nonNull(paramValue)) {
                    paramValues.putIfAbsent(paramKey, paramValue);
                }
            } catch (Exception e) {
                log.warn("[DynamicParamsUtil][evaluateParams] Exception. paramKey : [{}] parameters : [{}]", paramKey, JSON.toJSONString(parameters), e);
            }
        }
        log.info("[DynamicParamsUtil][evaluateParams] paramValues : {}", JSON.toJSONString(paramValues));
        Map<String, String> newContents = Maps.newHashMapWithExpectedSize(contents.size());

        for (Map.Entry<String, String> contentsEntry : contents.entrySet()) {
            String content = contentsEntry.getValue();
            if (StringUtils.isBlank(content)) {
                newContents.put(contentsEntry.getKey(), content);
                continue;
            }

            for (Map.Entry<String, Object> entry : paramValues.entrySet()) {
                String paramValueStr = entry.getValue().toString();
                // 替换 ${key} 格式
                String placeholderWithDollar = String.format(PATTERN_PLACEHOLDER_WITH_DOLLAR, entry.getKey());
                if (content.contains(placeholderWithDollar)) {
                    content = content.replace(placeholderWithDollar, paramValueStr);
                }
                // 替换 {key} 格式（无$前缀）
                String placeholderWithoutDollar = String.format(PATTERN_PLACEHOLDER_WITHOUT_DOLLAR, entry.getKey());
                if (content.contains(placeholderWithoutDollar)) {
                    content = content.replace(placeholderWithoutDollar, paramValueStr);
                }
            }
            newContents.put(contentsEntry.getKey(), content);
        }
        return newContents;
    }

    /**
     * 获取参数
     *
     * @param contents 内容
     * @return Set<String> 占位符中的表达式集合
     */
    public static Set<String> getParamKeys(String... contents) {
        Set<String> paramKeys = new HashSet<>();
        if (ArrayUtils.isEmpty(contents)) {
            return paramKeys;
        }

        for (String content : contents) {
            if (StringUtils.isBlank(content)) {
                continue;
            }

            Matcher matcher = PARAMS_PATTERN.matcher(content);
            while (matcher.find()) {
                paramKeys.add(matcher.group(3));
            }
        }
        return paramKeys;
    }

}
