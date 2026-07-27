package cn.caijiajia.textengine.chat.graph.admin.parse;

import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import org.yaml.snakeyaml.introspector.Property;
import org.yaml.snakeyaml.introspector.PropertyUtils;

import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Map;

/**
 * 错误收集属性工具。
 * <p>
 * 拦截字段赋值，捕获类型错误，使用行号报错。
 * <p>
 * 工作原理：
 * SnakeYAML 在构造对象时会调用 Property.set() 赋值字段。
 * 如果类型不匹配（如 Integer 字段收到 String 值），set() 会抛异常。
 * 此类拦截 set() 调用，捕获异常并记录为 ValidationError（包含行号），不中断解析。
 *
 * @author wuyongle
 * @date 2026-05-20
 */
public class FlowConfigPropertyUtils extends PropertyUtils {

    /** 收集的错误列表 */
    private final List<ValidationError> errors;

    /** 当前节点信息（ThreadLocal 保证线程安全） */
    private final ThreadLocal<FlowYamlConstructor.NodeInfo> currentNodeInfo;

    /**
     * 构造函数。
     *
     * @param errors         错误收集列表
     * @param currentNodeInfo 当前节点信息（ThreadLocal）
     */
    public FlowConfigPropertyUtils(
            List<ValidationError> errors,
            ThreadLocal<FlowYamlConstructor.NodeInfo> currentNodeInfo) {
        this.errors = errors;
        this.currentNodeInfo = currentNodeInfo;
        // 忽略 Java 类中不存在的属性，不报错
        setSkipMissingProperties(true);
    }

    /**
     * 获取属性，包装原始属性的 set 方法以捕获异常。
     *
     * @param type 对象类型
     * @param name 属性名
     * @return 包装后的属性
     */
    @Override
    public Property getProperty(Class<?> type, String name) {

        Property originalProperty = super.getProperty(type, name);

        return new Property(name, originalProperty.getType()) {

            @Override
            public void set(Object object, Object value) throws Exception {
                try {
                    originalProperty.set(object, value);
                } catch (Exception e) {
                    // 获取字段行号
                    int line = getFieldLine(name);

                    // 记录错误（使用行号）
                    errors.add(ValidationError.error(
                            line,
                            String.format("字段 '%s' 类型错误：期望 %s，实际 %s",
                                    name,
                                    originalProperty.getType().getSimpleName(),
                                    value != null ? value.getClass().getSimpleName() : "null")
                    ));

                    // 不抛异常，让构造继续（字段值可能不正确，但对象不会被完全丢弃）
                }
            }

            @Override
            public Object get(Object object) {
                try {
                    return originalProperty.get(object);
                } catch (Exception e) {
                    return null;
                }
            }

            @Override
            public <A extends Annotation> A getAnnotation(Class<A> annotationClass) {
                return originalProperty.getAnnotation(annotationClass);
            }

            @Override
            public List<Annotation> getAnnotations() {
                return originalProperty.getAnnotations();
            }

            @Override
            public Class<?>[] getActualTypeArguments() {
                return originalProperty.getActualTypeArguments();
            }
        };
    }

    /**
     * 获取指定字段的行号。
     *
     * @param fieldName 字段名
     * @return 行号，如果无法获取则返回 -1
     */
    private int getFieldLine(String fieldName) {
        FlowYamlConstructor.NodeInfo info = currentNodeInfo.get();
        if (info != null) {
            return info.getFieldLine(fieldName);
        }
        return -1;
    }

}
