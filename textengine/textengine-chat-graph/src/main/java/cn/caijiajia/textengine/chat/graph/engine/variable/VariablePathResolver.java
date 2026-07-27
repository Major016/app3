package cn.caijiajia.textengine.chat.graph.engine.variable;

import cn.caijiajia.textengine.chat.graph.engine.context.VariableContext;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 变量路径解析器。
 * <p>
 * 支持 vendorParam / slot / svc 三类变量的读写操作。
 * 引用格式：source.path，如 slot.userName、svc.creditService.output.score、vendorParam.userInfo.level。
 * 数组下标使用方括号表示，如 svc.rVasOrderList.output.orderList[0].productName。
 *
 * @author AI
 * @date 2026-05-09
 */
@Component
public class VariablePathResolver {

    /** 数组下标正则，匹配 [数字]。 */
    private static final Pattern ARRAY_INDEX_PATTERN = Pattern.compile("^(.+)\\[(\\d+)]$");

    /**
     * 解析变量引用路径。
     *
     * @param ref            变量引用，格式 source.path，如 vendorParam.uid / slot.orderNo / svc.rVasOrderList.output.orderList[0].productName
     * @param variableContext 变量上下文
     * @return 解析到的值，不存在返回 null
     */
    public Object resolve(String ref, VariableContext variableContext) {
        if (ref == null || ref.isEmpty()) {
            return null;
        }

        int dotIndex = ref.indexOf('.');
        if (dotIndex < 0) {
            return null;
        }

        String source = ref.substring(0, dotIndex);
        String path = ref.substring(dotIndex + 1);

        Object root = getRoot(source, variableContext);
        if (root == null) {
            return null;
        }

        return resolveNestedPath(root, path);
    }

    /**
     * 设置变量值。
     * <p>
     * 仅支持 slot 变量的写入；vendorParam 只读，svc 由服务调用结果管理。
     *
     * @param ref            变量引用路径，格式 source.path，如 slot.userName
     * @param value          要设置的值
     * @param variableContext 变量上下文
     */
    public void set(String ref, Object value, VariableContext variableContext) {
        if (ref == null || ref.isEmpty()) {
            return;
        }

        int dotIndex = ref.indexOf('.');
        if (dotIndex < 0) {
            return;
        }

        String source = ref.substring(0, dotIndex);
        String path = ref.substring(dotIndex + 1);
        if ("slot".equals(source)) {
            setNestedPath(variableContext.getSlotVariables(), path, value);
        } else if ("svc".equals(source)) {
            setNestedPath(variableContext.getSvcVariables(), path, value);
        }
    }

    /**
     * 按嵌套路径写入变量值。
     * <p>
     * 子流程返回变量需要写入 slot.subFlowCode.outputName 这类多层结构，不能把完整路径当成单个 key。
     *
     * @param root  根变量 Map
     * @param path  嵌套路径
     * @param value 要写入的值
     */
    @SuppressWarnings("unchecked")
    private void setNestedPath(Map<String, Object> root, String path, Object value) {
        if (root == null || path == null || path.isEmpty()) {
            return;
        }
        String[] segments = path.split("\\.");
        Map<String, Object> current = root;
        for (int i = 0; i < segments.length - 1; i++) {
            Object next = current.get(segments[i]);
            if (!(next instanceof Map)) {
                next = new HashMap<String, Object>();
                current.put(segments[i], next);
            }
            current = (Map<String, Object>) next;
        }
        current.put(segments[segments.length - 1], value);
    }

    /**
     * 获取根变量。
     *
     * @param source         变量来源
     * @param variableContext 变量上下文
     * @return 根变量值
     */
    private Object getRoot(String source, VariableContext variableContext) {
        switch (source) {
            case "vendorParam":
                return variableContext.getVendorParams();
            case "slot":
                return variableContext.getSlotVariables();
            case "svc":
                return variableContext.getSvcVariables();
            default:
                return null;
        }
    }

    /**
     * 按路径逐层解析嵌套结构。
     *
     * @param current 当前节点值
     * @param path    剩余路径
     * @return 解析到的值
     */
    @SuppressWarnings("unchecked")
    private Object resolveNestedPath(Object current, String path) {
        if (current == null || path == null || path.isEmpty()) {
            return current;
        }

        String[] segments = path.split("\\.");
        Object value = current;

        for (String segment : segments) {
            if (value == null) {
                return null;
            }
            value = resolveSegment(value, segment);
        }
        return value;
    }

    /**
     * 解析单一路径段，支持数组下标。
     *
     * @param current 当前节点值
     * @param segment 路径段，可能含数组下标如 orderList[0]
     * @return 解析后的值
     */
    @SuppressWarnings("unchecked")
    private Object resolveSegment(Object current, String segment) {
        Matcher matcher = ARRAY_INDEX_PATTERN.matcher(segment);
        if (matcher.matches()) {
            String key = matcher.group(1);
            int index = Integer.parseInt(matcher.group(2));
            Object container = resolveMapKey(current, key);
            if (container instanceof List) {
                List<Object> list = (List<Object>) container;
                if (index >= 0 && index < list.size()) {
                    return list.get(index);
                }
            }
            return null;
        }
        return resolveMapKey(current, segment);
    }

    /**
     * 从 Map 中按 key 取值。
     *
     * @param current 当前 Map 对象
     * @param key     key 名
     * @return key 对应的值
     */
    @SuppressWarnings("unchecked")
    private Object resolveMapKey(Object current, String key) {
        if (current instanceof Map) {
            return ((Map<String, Object>) current).get(key);
        }
        return null;
    }
}
