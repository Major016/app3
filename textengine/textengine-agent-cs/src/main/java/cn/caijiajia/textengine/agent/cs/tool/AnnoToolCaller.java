package cn.caijiajia.textengine.agent.cs.tool;

import com.alibaba.fastjson.JSON;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Map;

/**
 * 注解工具调用器
 *
 * <p>负责执行通过 @Tool 注解声明的工具方法</p>
 *
 * <p>执行流程：</p>
 * <ol>
 *   <li>解析 LLM 返回的 JSON 参数</li>
 *   <li>根据方法签名进行类型转换</li>
 *   <li>通过反射调用工具方法</li>
 *   <li>返回执行结果</li>
 * </ol>
 *
 * @author zhangshixi + claude
 * @since 2026-03-09
 */
@Slf4j
@Component
public class AnnoToolCaller {

    /**
     * 执行注解工具
     *
     * @param toolName     工具名称
     * @param toolProvider 工具提供者对象
     * @param method       工具方法
     * @param request      工具执行请求
     * @return 执行结果
     */
    public String execute(String toolName, Object toolProvider, Method method, ToolExecutionRequest request) {
        try {
            log.debug("执行注解工具: name={}, arguments={}", toolName, request.arguments());

            // 1. 解析参数
            Object[] args = parseArguments(request.arguments(), method);

            // 2. 反射调用方法
            Object result = method.invoke(toolProvider, args);

            // 3. 转换结果为 String
            String resultStr = result != null ? result.toString() : "";
            log.debug("注解工具执行成功: name={}, result={}", toolName, resultStr);

            return resultStr;

        } catch (Exception e) {
            log.error("注解工具执行失败: name={}, error={}", toolName, e.getMessage(), e);
            throw new RuntimeException("工具执行失败: " + toolName, e);
        }
    }

    /**
     * 解析参数
     *
     * <p>将 JSON 格式的参数字符串解析为方法参数数组</p>
     *
     * @param argumentsJson JSON 格式的参数字符串
     * @param method        要调用的方法
     * @return 参数数组
     */
    private Object[] parseArguments(String argumentsJson, Method method) {
        try {
            Map<String, Object> argsMap = JSON.parseObject(argumentsJson, Map.class);
            Parameter[] parameters = method.getParameters();
            Object[] args = new Object[parameters.length];

            for (int i = 0; i < parameters.length; i++) {
                Parameter param = parameters[i];
                String paramName = param.getName();
                Object value = argsMap.get(paramName);

                // 类型转换
                if (value != null) {
                    Class<?> paramType = param.getType();
                    args[i] = convertValue(value, paramType);
                }
            }

            return args;

        } catch (Exception e) {
            log.error("参数解析失败: argumentsJson={}", argumentsJson, e);
            return new Object[0];
        }
    }

    /**
     * 类型转换
     *
     * <p>将 JSON 解析出的值转换为目标类型</p>
     *
     * @param value      原始值
     * @param targetType 目标类型
     * @return 转换后的值
     */
    private Object convertValue(Object value, Class<?> targetType) {
        if (value == null) {
            return null;
        }

        if (targetType.isAssignableFrom(value.getClass())) {
            return value;
        }

        // String 类型
        if (targetType == String.class) {
            return value.toString();
        }

        // int/Integer 类型
        if (targetType == int.class || targetType == Integer.class) {
            if (value instanceof Number) {
                return ((Number) value).intValue();
            }
            return Integer.parseInt(value.toString());
        }

        // long/Long 类型
        if (targetType == long.class || targetType == Long.class) {
            if (value instanceof Number) {
                return ((Number) value).longValue();
            }
            return Long.parseLong(value.toString());
        }

        // boolean/Boolean 类型
        if (targetType == boolean.class || targetType == Boolean.class) {
            if (value instanceof Boolean) {
                return value;
            }
            return Boolean.parseBoolean(value.toString());
        }

        // 默认返回原值
        return value;
    }
}
