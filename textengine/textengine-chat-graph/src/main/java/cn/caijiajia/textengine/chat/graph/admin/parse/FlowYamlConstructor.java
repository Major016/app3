package cn.caijiajia.textengine.chat.graph.admin.parse;

import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import lombok.Getter;
import org.yaml.snakeyaml.TypeDescription;
import org.yaml.snakeyaml.constructor.Constructor;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;

import java.util.*;

/**
 * 错误收集构造器。
 * <p>
 * 特性：
 * <ul>
 *   <li>TypeDescription 自动映射节点/边类型</li>
 *   <li>PropertyUtils 拦截字段赋值，捕获类型错误</li>
 *   <li>只记录行号，简化错误定位</li>
 *   <li>收集所有错误，不中断解析</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-20
 */
public class FlowYamlConstructor extends Constructor {

    /** 支持的标签 */
    private static final Set<String> SUPPORTED_TAGS = new HashSet<>();

    /** 收集的解析错误 */
    @Getter
    private final List<ValidationError> errors = new ArrayList<>();

    /** 当前节点信息（ThreadLocal 保证线程安全） */
    private final ThreadLocal<NodeInfo> currentNodeInfo = new ThreadLocal<>();

    /**
     * 构造函数。
     *
     * @param rootType 根对象类型
     */
    public FlowYamlConstructor(Class<?> rootType) {
        super(rootType);

        // 设置自定义 PropertyUtils（拦截字段赋值，使用行号报错）
        setPropertyUtils(new FlowConfigPropertyUtils(errors, currentNodeInfo));

        // 循环注册节点类型
        for (FlowNodeType nodeType : FlowNodeType.values()) {
            Class<?> yamlNodeClass = nodeType.getYamlNodeClass();
            if (yamlNodeClass != null) {
                addTypeDescription(new TypeDescription(yamlNodeClass, nodeType.getCode()));
                SUPPORTED_TAGS.add(nodeType.getCode());
            }
        }

        // 循环注册边类型
        for (FlowEdgeType edgeType : FlowEdgeType.values()) {
            Class<?> yamlEdgeClass = edgeType.getYamlEdgeClass();
            if (yamlEdgeClass != null) {
                addTypeDescription(new TypeDescription(yamlEdgeClass, edgeType.getCode()));
                SUPPORTED_TAGS.add(edgeType.getCode());
            }
        }
    }

    /**
     * 重写对象构造方法，捕获异常并记录行号。
     *
     * @param node YAML 节点
     * @return 构造的对象，失败时返回 null
     */
    @Override
    protected Object constructObject(Node node) {
        // 获取当前行号
        int line = node.getStartMark() != null ? node.getStartMark().getLine() + 1 : -1;

        // 保存当前节点信息到 ThreadLocal
        currentNodeInfo.set(new NodeInfo(line, node));

        try {
            // 获取标签
            String tag = node.getTag() != null ? node.getTag().getValue() : null;

            // 检测不支持的标签
            if (tag != null && !isSupportedTag(tag)) {
                errors.add(ValidationError.error(
                        line,
                        "不支持该自定义标签 '" + extractTagName(tag) + "'"
                ));
                return null;
            }

            try {
                // 调用父类构造
                return super.constructObject(node);

            } catch (Exception e) {
                // 捕获构造异常
                errors.add(ValidationError.error(
                        line,
                        "解析失败: " + e.getMessage()
                ));
                return null;
            }

        } finally {
            // 清理 ThreadLocal
            currentNodeInfo.remove();
        }
    }

    /**
     * 重写 Mapping 构造，记录每个字段的行号。
     *
     * @param node Mapping 节点
     * @return 构造的 Map 对象
     */
    @Override
    protected Map<Object, Object> constructMapping(MappingNode node) {
        // 记录每个字段的行号
        Map<String, Integer> fieldLines = new HashMap<>();

        for (NodeTuple tuple : node.getValue()) {
            if (tuple.getKeyNode() instanceof ScalarNode) {
                String fieldName = ((ScalarNode) tuple.getKeyNode()).getValue();
                int lineNumber = tuple.getValueNode().getStartMark() != null
                        ? tuple.getValueNode().getStartMark().getLine() + 1
                        : -1;
                fieldLines.put(fieldName, lineNumber);
            }
        }

        // 更新当前节点信息的字段行号映射
        NodeInfo info = currentNodeInfo.get();
        if (info != null) {
            info.setFieldLines(fieldLines);
        }

        return super.constructMapping(node);
    }

    /**
     * 判断标签是否支持。
     *
     * @param tag 标签
     * @return true-支持
     */
    private boolean isSupportedTag(String tag) {
        // SnakeYAML 标签格式：
        // 1. 本地标签：!<start> 或 start
        // 2. 全局标签：tag:yaml.org,2002:cn.caijiajia.textengine.chat.graph.admin.parse.FlowDefinition
        // 全局标签是 SnakeYAML 的默认行为，用于根对象类型识别，应跳过检查

        // 全局标签格式（以 tag:yaml.org 开头），跳过检查
        if (tag.startsWith("tag:yaml.org")) {
            return true;
        }

        // 本地标签格式：!<start> 或 start
        String normalizedTag = extractTagName(tag);
        return SUPPORTED_TAGS.contains(normalizedTag);
    }

    /**
     * 提取标签名称。
     * <p>
     * 支持格式：
     * <ul>
     *   <li>!<start> → start</li>
     *   <li>start → start</li>
     *   <li>tag:yaml.org,2002:str → str</li>
     * </ul>
     *
     * @param tag 标签
     * @return 标签名称
     */
    private String extractTagName(String tag) {
        if (tag == null) {
            return null;
        }
        // !<xxx> 格式
        if (tag.startsWith("!<") && tag.endsWith(">")) {
            return tag.substring(2, tag.length() - 1);
        }
        // tag:yaml.org,2002:xxx 格式
        if (tag.startsWith("tag:yaml.org")) {
            int colonIndex = tag.lastIndexOf(':');
            if (colonIndex > 0) {
                return tag.substring(colonIndex + 1);
            }
        }
        return tag;
    }

    /**
     * 节点信息（保存当前解析位置的行号和字段行号映射）。
     */
    static class NodeInfo {
        /** 当前节点行号 */
        private final int line;
        /** 当前节点 */
        private final Node node;
        /** 字段名到行号的映射 */
        private Map<String, Integer> fieldLines;

        /**
         * 构造函数。
         *
         * @param line 行号
         * @param node 节点
         */
        NodeInfo(int line, Node node) {
            this.line = line;
            this.node = node;
        }

        /**
         * 获取行号。
         *
         * @return 行号
         */
        int getLine() {
            return line;
        }

        /**
         * 获取节点。
         *
         * @return 节点
         */
        Node getNode() {
            return node;
        }

        /**
         * 获取字段行号映射。
         *
         * @return 字段行号映射
         */
        Map<String, Integer> getFieldLines() {
            return fieldLines;
        }

        /**
         * 设置字段行号映射。
         *
         * @param fieldLines 字段行号映射
         */
        void setFieldLines(Map<String, Integer> fieldLines) {
            this.fieldLines = fieldLines;
        }

        /**
         * 获取指定字段的行号。
         *
         * @param fieldName 字段名
         * @return 行号，如果不存在则返回节点行号
         */
        int getFieldLine(String fieldName) {
            if (fieldLines != null && fieldLines.containsKey(fieldName)) {
                return fieldLines.get(fieldName);
            }
            return line;
        }
    }
}
