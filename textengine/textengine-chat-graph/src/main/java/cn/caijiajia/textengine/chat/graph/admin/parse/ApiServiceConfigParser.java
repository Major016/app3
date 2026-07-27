package cn.caijiajia.textengine.chat.graph.admin.parse;

import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceConfigDTO;
import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceFieldDTO;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import org.apache.commons.lang3.StringUtils;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.error.YAMLException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * API 服务 YAML 配置解析工具。
 *
 * @author AI
 * @since 2026-05-09
 */
public final class ApiServiceConfigParser {

    /** camelCase 字段名正则。 */
    private static final Pattern CAMEL_CASE_PATTERN = Pattern.compile("^[a-z][A-Za-z0-9]*$");

    /**
     * 私有构造方法，防止实例化工具类。
     */
    private ApiServiceConfigParser() {
    }

    /**
     * 将 API 服务 YAML 配置解析为结构化 DTO。
     *
     * @param yamlContent YAML 配置内容
     * @return API 服务配置 DTO
     * @throws IllegalArgumentException 配置为空或 YAML 格式不合法时抛出
     */
    public static ApiServiceConfigDTO parse(String yamlContent) {
        if (StringUtils.isBlank(yamlContent)) {
            throw new IllegalArgumentException("YAML 配置不能为空");
        }

        Map<String, Object> root = loadYamlMap(yamlContent);
        return ApiServiceConfigDTO.builder()
                .code(getString(root, "code"))
                .desc(getString(root, "desc"))
                .appName(getString(root, "appName"))
                .method(getString(root, "method"))
                .url(getString(root, "url"))
                .timeout(getInteger(root, "timeout"))
                .input(parseFields(root.get("input")))
                .output(parseFields(root.get("output")))
                .outputSchema(parseOutputSchema(root.get("output")))
                .build();
    }

    /**
     * 校验 API 服务 YAML 配置的基础必填项与 HTTP 方法合法性。
     *
     * @param yamlContent YAML 配置内容
     * @return 校验错误列表，列表为空表示校验通过
     */
    public static List<String> validate(String yamlContent) {
        List<String> errors = new ArrayList<>();
        ApiServiceConfigDTO config;
        try {
            config = parse(yamlContent);
        } catch (IllegalArgumentException ex) {
            errors.add(ex.getMessage());
            return errors;
        }

        if (StringUtils.isBlank(config.getCode())) {
            errors.add("code 不能为空");
        }
        if (StringUtils.isBlank(config.getMethod()) || !Constants.VALID_HTTP_METHODS.contains(config.getMethod())) {
            errors.add("method 必须是 GET 或 POST");
        }
        if (StringUtils.isBlank(config.getUrl())) {
            errors.add("url 不能为空");
        }
        validateFields(errors, "input", config.getInput());
        validateFields(errors, "output", config.getOutput());
        validateOutputSchema(errors, config.getOutputSchema());
        return errors;
    }

    /**
     * 校验字段列表中的字段名与嵌套结构。
     *
     * @param errors 错误列表
     * @param path   当前字段路径
     * @param fields 字段列表
     */
    private static void validateFields(List<String> errors, String path, List<ApiServiceFieldDTO> fields) {
        if (fields == null) {
            return;
        }
        for (int index = 0; index < fields.size(); index++) {
            ApiServiceFieldDTO field = fields.get(index);
            String fieldPath = path + "[" + index + "]";
            validateNamedField(errors, fieldPath, field);
        }
    }

    /**
     * 校验顶层响应体 schema。
     *
     * @param errors       错误列表
     * @param outputSchema 顶层响应体 schema
     */
    private static void validateOutputSchema(List<String> errors, ApiServiceFieldDTO outputSchema) {
        if (outputSchema == null) {
            return;
        }
        if (StringUtils.isNotBlank(outputSchema.getName())) {
            errors.add("output 顶层响应体 schema 不允许填写 name");
        }
        validateNestedFields(errors, "outputSchema", outputSchema);
    }

    /**
     * 校验命名字段本身及其嵌套结构。
     *
     * @param errors 错误列表
     * @param path   当前字段路径
     * @param field  字段定义
     */
    private static void validateNamedField(List<String> errors, String path, ApiServiceFieldDTO field) {
        if (field == null) {
            return;
        }
        if (StringUtils.isBlank(field.getName())) {
            errors.add(path + ".name 不能为空");
        } else if (!CAMEL_CASE_PATTERN.matcher(field.getName()).matches()) {
            errors.add(path + ".name 必须是 camelCase");
        }
        validateNestedFields(errors, path, field);
    }

    /**
     * 校验字段的 properties 与 items.properties 嵌套字段。
     *
     * @param errors 错误列表
     * @param path   当前字段路径
     * @param field  字段定义
     */
    private static void validateNestedFields(List<String> errors, String path, ApiServiceFieldDTO field) {
        if (field == null) {
            return;
        }
        validateFields(errors, path + ".properties", field.getProperties());
        if (field.getItems() != null) {
            validateFields(errors, path + ".items.properties", field.getItems().getProperties());
        }
    }

    /**
     * 将 YAML 文本加载为 Map 结构。
     *
     * @param yamlContent YAML 配置内容
     * @return YAML 根节点 Map
     * @throws IllegalArgumentException YAML 格式不合法时抛出
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> loadYamlMap(String yamlContent) {
        try {
            Object loaded = new Yaml().load(yamlContent);
            if (!(loaded instanceof Map)) {
                throw new IllegalArgumentException("YAML 格式不合法");
            }
            return (Map<String, Object>) loaded;
        } catch (YAMLException ex) {
            throw new IllegalArgumentException("YAML 格式不合法", ex);
        }
    }

    /**
     * 从 Map 中读取字符串值。
     *
     * @param map 数据来源 Map
     * @param key 字段键名
     * @return 字符串值，字段不存在时返回 null
     */
    private static String getString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value == null ? null : String.valueOf(value);
    }

    /**
     * 从 Map 中读取整数值。
     *
     * @param map 数据来源 Map
     * @param key 字段键名
     * @return 整数值，字段不存在或无法转换时返回 null
     */
    private static Integer getInteger(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value == null || StringUtils.isBlank(String.valueOf(value))) {
            return null;
        }
        try {
            return Integer.valueOf(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * 解析字段列表节点。
     *
     * @param value YAML 字段列表节点
     * @return 字段 DTO 列表，节点缺失或类型不匹配时返回 null
     */
    private static List<ApiServiceFieldDTO> parseFields(Object value) {
        if (!(value instanceof List)) {
            return null;
        }
        List<ApiServiceFieldDTO> fields = new ArrayList<>();
        for (Object item : (List<?>) value) {
            ApiServiceFieldDTO field = parseField(item);
            if (field != null) {
                fields.add(field);
            }
        }
        return fields;
    }

    /**
     * 解析顶层响应体 schema 节点。
     *
     * @param value YAML output 节点
     * @return 顶层响应体 schema，字段列表或缺失时返回 null
     */
    private static ApiServiceFieldDTO parseOutputSchema(Object value) {
        if (value instanceof List) {
            return null;
        }
        return parseField(value);
    }

    /**
     * 解析单个字段节点。
     *
     * @param value YAML 单个字段节点
     * @return 字段 DTO，节点类型不匹配时返回 null
     */
    @SuppressWarnings("unchecked")
    private static ApiServiceFieldDTO parseField(Object value) {
        if (!(value instanceof Map)) {
            return null;
        }
        Map<String, Object> map = (Map<String, Object>) value;
        return ApiServiceFieldDTO.builder()
                .name(getString(map, "name"))
                .type(getString(map, "type"))
                .required(getBoolean(map, "required"))
                .desc(getString(map, "desc"))
                .items(parseItems(map.get("items")))
                .properties(parseFields(map.get("properties")))
                .build();
    }

    /**
     * 解析数组元素结构节点。
     *
     * @param value YAML items 节点
     * @return 数组元素结构 DTO，节点类型不匹配时返回 null
     */
    @SuppressWarnings("unchecked")
    private static ApiServiceFieldDTO.ApiServiceFieldItemsDTO parseItems(Object value) {
        if (!(value instanceof Map)) {
            return null;
        }
        Map<String, Object> map = (Map<String, Object>) value;
        return ApiServiceFieldDTO.ApiServiceFieldItemsDTO.builder()
                .type(getString(map, "type"))
                .properties(parseFields(map.get("properties")))
                .build();
    }

    /**
     * 从 Map 中读取布尔值。
     *
     * @param map 数据来源 Map
     * @param key 字段键名
     * @return 布尔值，字段不存在时返回 null
     */
    private static Boolean getBoolean(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return value == null ? null : Boolean.valueOf(String.valueOf(value));
    }
}
