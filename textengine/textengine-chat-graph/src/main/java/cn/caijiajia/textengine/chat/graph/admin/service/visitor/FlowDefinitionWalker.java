package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import cn.caijiajia.textengine.chat.graph.config.dto.ValidationError;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.SequenceNode;
import org.yaml.snakeyaml.nodes.Tag;
import org.yaml.snakeyaml.error.YAMLException;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 流程定义遍历器。
 * <p>
 * 解析YAML文本并按顺序回调所有注册的Visitor。
 * 内置校验逻辑，校验和其他Visitor一起执行，校验失败时中断遍历并抛出异常。
 * <p>
 * 执行顺序：
 * <pre>
 * 1. FlowValidator.enterFlow()
 * 2. 所有Visitor.enterFlow()
 * 3. 遍历元素：
 *    - 先执行FlowValidator校验
 *    - 校验失败则中断，抛出ValidationException
 *    - 校验通过则回调所有Visitor
 * 4. FlowValidator.exitFlow()
 * 5. 所有Visitor.exitFlow()
 * </pre>
 *
 * @author wuyongle
 * @date 2026-05-12
 */
@Component
public class FlowDefinitionWalker {

    /** 内置校验器 */
    private final FlowValidator flowValidator = new FlowValidator();

    /**
     * 解析YAML文本，执行校验并回调Visitor。
     * <p>
     * 校验和其他Visitor一起执行：校验先执行，校验失败时中断，
     * 其他Visitor不再继续，抛出ValidationException。
     *
     * @param yamlText YAML配置文本
     * @param visitors 访问者数组
     * @throws YamlParseException 当YAML语法错误时抛出
     * @throws ValidationException 当校验失败时抛出
     */
    @SuppressWarnings("unchecked")
    public void walk(String yamlText, FlowDefinitionVisitor... visitors) {
        Map<String, Object> root;
        try {
            root = parseYamlAsMap(yamlText);
        } catch (YAMLException e) {
            throw new YamlParseException("YAML语法错误: " + e.getMessage(), e);
        }

        if (root == null) {
            root = new LinkedHashMap<>();
        }

        // 重置校验器
        flowValidator.reset();

        // 1. enterFlow
        flowValidator.enterFlow();
        for (FlowDefinitionVisitor visitor : visitors) {
            visitor.enterFlow();
        }

        // 2. 处理vendorParams
        List<Map<String, Object>> vendorParams = (List<Map<String, Object>>) root.get("vendorParams");
        if (vendorParams != null) {
            for (Map<String, Object> param : vendorParams) {
                String name = param.get("name") != null ? param.get("name").toString() : null;
                String desc = param.get("desc") != null ? param.get("desc").toString() : null;
                String type = param.get("type") != null ? param.get("type").toString() : null;

                // 先校验
                flowValidator.validateVendorParam(name, desc, type);
                checkValidation();

                // 校验通过，回调Visitor
                for (FlowDefinitionVisitor visitor : visitors) {
                    visitor.visitVendorParam(name, desc, type);
                }
            }
        }

        // 3. 处理nodes
        List<Map<String, Object>> nodes = (List<Map<String, Object>>) root.get("nodes");
        if (nodes != null) {
            for (Map<String, Object> node : nodes) {
                processNode(node, visitors);
            }
        }

        // 4. exitFlow（全局校验）
        flowValidator.exitFlow();
        checkValidation();

        for (FlowDefinitionVisitor visitor : visitors) {
            visitor.exitFlow();
        }
    }

    /**
     * 检查校验结果，失败则抛出异常。
     */
    private void checkValidation() {
        if (!flowValidator.isValid()) {
            throw new ValidationException(flowValidator.getErrors());
        }
    }

    /**
     * 仅执行校验，不回调Visitor。
     *
     * @param yamlText YAML配置文本
     * @return 校验错误列表，为空表示校验通过
     * @throws YamlParseException 当YAML语法错误时抛出
     */
    public List<ValidationError> validateOnly(String yamlText) {
        Map<String, Object> root;
        try {
            root = parseYamlAsMap(yamlText);
        } catch (YAMLException e) {
            throw new YamlParseException("YAML语法错误: " + e.getMessage(), e);
        }

        if (root == null) {
            root = new LinkedHashMap<>();
        }

        return validate(root);
    }

    /**
     * 仅执行校验（内部方法）。
     */
    @SuppressWarnings("unchecked")
    private List<ValidationError> validate(Map<String, Object> root) {
        flowValidator.reset();
        flowValidator.enterFlow();

        List<Map<String, Object>> vendorParams = (List<Map<String, Object>>) root.get("vendorParams");
        if (vendorParams != null) {
            for (Map<String, Object> param : vendorParams) {
                String name = param.get("name") != null ? param.get("name").toString() : null;
                String desc = param.get("desc") != null ? param.get("desc").toString() : null;
                String type = param.get("type") != null ? param.get("type").toString() : null;
                flowValidator.validateVendorParam(name, desc, type);
            }
        }

        List<Map<String, Object>> nodes = (List<Map<String, Object>>) root.get("nodes");
        if (nodes != null) {
            for (Map<String, Object> node : nodes) {
                validateNode(node);
            }
        }

        flowValidator.exitFlow();
        return flowValidator.getErrors();
    }

    /**
     * 校验单个节点。
     */
    @SuppressWarnings("unchecked")
    private void validateNode(Map<String, Object> node) {
        String nodeType = extractTag(node);
        String code = node.get("code") != null ? node.get("code").toString() : null;
        String name = node.get("name") != null ? node.get("name").toString() : null;

        Map<String, Object> props = new LinkedHashMap<>(node);
        props.remove("__tag__");
        props.remove("code");
        props.remove("name");
        props.remove("edges");

        flowValidator.enterNode(nodeType, code, name, props);

        List<Map<String, Object>> edges = (List<Map<String, Object>>) node.get("edges");
        if (edges != null) {
            for (Map<String, Object> edge : edges) {
                String edgeType = extractTag(edge);
                Map<String, Object> edgeProps = new LinkedHashMap<>(edge);
                edgeProps.remove("__tag__");
                flowValidator.visitEdge(edgeType, code, edgeProps);
            }
        }

        flowValidator.exitNode(nodeType, code);
    }

    /**
     * 处理单个节点（校验 + 回调Visitor）。
     */
    @SuppressWarnings("unchecked")
    private void processNode(Map<String, Object> node, FlowDefinitionVisitor[] visitors) {
        String nodeType = extractTag(node);
        String code = node.get("code") != null ? node.get("code").toString() : null;
        String name = node.get("name") != null ? node.get("name").toString() : null;

        Map<String, Object> props = new LinkedHashMap<>(node);
        props.remove("__tag__");
        props.remove("code");
        props.remove("name");
        props.remove("edges");

        // 1. 先校验enterNode
        flowValidator.enterNode(nodeType, code, name, props);
        checkValidation();

        // 2. 校验通过，回调Visitor
        for (FlowDefinitionVisitor visitor : visitors) {
            visitor.enterNode(nodeType, code, name, props);
        }

        // 3. 处理边
        List<Map<String, Object>> edges = (List<Map<String, Object>>) node.get("edges");
        if (edges != null) {
            for (Map<String, Object> edge : edges) {
                String edgeType = extractTag(edge);
                Map<String, Object> edgeProps = new LinkedHashMap<>(edge);
                edgeProps.remove("__tag__");

                // 先校验边
                flowValidator.visitEdge(edgeType, code, edgeProps);
                checkValidation();

                // 校验通过，回调Visitor
                for (FlowDefinitionVisitor visitor : visitors) {
                    visitor.visitEdge(edgeType, code, edgeProps);
                }
            }
        }

        // 4. 先校验exitNode
        flowValidator.exitNode(nodeType, code);
        checkValidation();

        // 5. 校验通过，回调Visitor
        for (FlowDefinitionVisitor visitor : visitors) {
            visitor.exitNode(nodeType, code);
        }
    }

    // ======================== YAML解析方法 ========================

    private Map<String, Object> parseYamlAsMap(String yamlText) {
        Yaml yaml = new Yaml();
        Node node = yaml.compose(new StringReader(yamlText));

        if (node == null) {
            return new LinkedHashMap<>();
        }

        Object result = constructNode(node);
        if (result instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) result;
            return map;
        }
        throw new YAMLException("YAML根节点必须是Map类型");
    }

    private Object constructNode(Node node) {
        Tag tag = node.getTag();

        if (node instanceof MappingNode) {
            MappingNode mappingNode = (MappingNode) node;
            Map<String, Object> map = new LinkedHashMap<>();

            if (isCustomTag(tag)) {
                map.put("__tag__", extractTagName(tag));
            }

            for (NodeTuple tuple : mappingNode.getValue()) {
                Node keyNode = tuple.getKeyNode();
                Node valueNode = tuple.getValueNode();
                String key = (String) constructNode(keyNode);
                Object value = constructNode(valueNode);
                map.put(key, value);
            }
            return map;

        } else if (node instanceof SequenceNode) {
            SequenceNode sequenceNode = (SequenceNode) node;
            List<Object> list = new ArrayList<>();
            for (Node item : sequenceNode.getValue()) {
                list.add(constructNode(item));
            }
            return list;

        } else if (node instanceof ScalarNode) {
            ScalarNode scalarNode = (ScalarNode) node;
            return convertScalarValue(scalarNode);

        } else {
            return null;
        }
    }

    private String extractTag(Map<String, Object> data) {
        Object tag = data.get("__tag__");
        if (tag != null) {
            return tag.toString();
        }
        String code = data.get("code") != null ? data.get("code").toString() : "unknown";
        throw new YamlParseException(
                "节点或边缺少类型标识(Tag)，节点code=" + code + "。请检查YAML格式，确保节点/边使用!<type>标记，如 !<start>、!<direct> 等");
    }

    private boolean isCustomTag(Tag tag) {
        if (tag == null) return false;
        return !Tag.MAP.equals(tag) && !Tag.SEQ.equals(tag) && !Tag.STR.equals(tag)
                && !Tag.INT.equals(tag) && !Tag.FLOAT.equals(tag) && !Tag.BOOL.equals(tag)
                && !Tag.NULL.equals(tag) && !Tag.SET.equals(tag) && !Tag.BINARY.equals(tag)
                && !Tag.OMAP.equals(tag) && !Tag.PAIRS.equals(tag);
    }

    private String extractTagName(Tag tag) {
        String value = tag.getValue();
        if (value.startsWith("!")) value = value.substring(1);
        if (value.startsWith("<") && value.endsWith(">")) {
            value = value.substring(1, value.length() - 1);
        }
        return value;
    }

    private Object convertScalarValue(ScalarNode scalarNode) {
        Tag tag = scalarNode.getTag();
        String value = scalarNode.getValue();

        if (Tag.NULL.equals(tag)) return null;

        if (Tag.INT.equals(tag)) {
            try {
                long longValue = Long.parseLong(value);
                if (longValue >= Integer.MIN_VALUE && longValue <= Integer.MAX_VALUE) {
                    return (int) longValue;
                }
                return longValue;
            } catch (NumberFormatException e) {
                return value;
            }
        }

        if (Tag.FLOAT.equals(tag)) {
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e) {
                return value;
            }
        }

        if (Tag.BOOL.equals(tag)) {
            String lowerValue = value.toLowerCase();
            if ("true".equals(lowerValue) || "false".equals(lowerValue)) {
                return Boolean.parseBoolean(value);
            }
            return value;
        }

        return value;
    }
}
