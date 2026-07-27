package cn.caijiajia.textengine.chat.graph.admin.parse;

import cn.caijiajia.textengine.chat.graph.admin.dto.ScenarioDTO;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ParseResult;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.error.Mark;
import org.yaml.snakeyaml.error.MarkedYAMLException;
import org.yaml.snakeyaml.error.YAMLException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 测试场景 YAML 配置解析工具。
 * <p>
 * 提供场景 YAML 的解析、转换和组装功能：
 * <ul>
 *   <li>{@link #parse(String)} - 解析 YAML 为场景列表，返回包含结果和错误的 ParseResult</li>
 *   <li>{@link #toYaml(ScenarioDTO)} - 单个场景转 YAML</li>
 *   <li>{@link #assembleYaml(List)} - 场景列表组装为完整 YAML</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-14
 */
public final class ScenarioParser {

    /**
     * 私有构造方法，防止实例化工具类。
     */
    private ScenarioParser() {
    }

    /**
     * 解析场景 YAML 内容为场景列表。
     * <p>
     * YAML 格式为场景列表，每个场景包含 name、desc、default、messages、vendorParams、startInputs、mocks 等字段。
     * <p>
     * 校验失败时不抛异常，错误信息包含在返回的 ParseResult 中，由调用方决定如何处理。
     *
     * @param yamlContent YAML 文本内容
     * @return 解析结果，包含场景列表和校验错误
     */
    @SuppressWarnings("unchecked")
    public static ParseResult<List<ScenarioDTO>> parse(String yamlContent) {
        if (StringUtils.isBlank(yamlContent)) {
            return ParseResult.success(Collections.emptyList());
        }

        try {
            Yaml yaml = new Yaml();
            Object data = yaml.load(yamlContent);
            if (data == null) {
                return ParseResult.success(Collections.emptyList());
            }
            if (!(data instanceof List)) {
                return ParseResult.failure(List.of(
                        ValidationError.error("root",
                                "YAML根节点必须为列表，当前为: " + data.getClass().getSimpleName())
                ));
            }

            List<Map<String, Object>> scenarioList = (List<Map<String, Object>>) data;

            // 收集所有校验错误
            List<ValidationError> errors = new ArrayList<>();
            List<ScenarioDTO> scenarios = new ArrayList<>();

            for (int i = 0; i < scenarioList.size(); i++) {
                Map<String, Object> scenarioMap = scenarioList.get(i);
                String path = "scenarios[" + i + "]";

                // 校验场景字段
                validateScenario(path, scenarioMap, errors);

                // 即使有错误也继续构建 DTO（为了收集更多错误）
                scenarios.add(parseScenario(scenarioMap));
            }

            return ParseResult.of(scenarios, errors);
        } catch (YAMLException e) {
            return ParseResult.failure(List.of(
                    ValidationError.error(extractLocation(e), e.getMessage())
            ));
        }
    }


    /**
     * 校验单个场景的字段。
     *
     * @param basePath  场景路径，如 "scenarios[0]"
     * @param scenarioMap 场景数据
     * @param errors    错误收集列表
     */
    private static void validateScenario(String basePath, Map<String, Object> scenarioMap, List<ValidationError> errors) {
        // name 必填
        String name = getString(scenarioMap, "name");
        if (name == null || name.trim().isEmpty()) {
            errors.add(ValidationError.error(basePath + ".name", "场景名称不能为空"));
        }

        // messages 格式校验
        validateMessages(basePath, scenarioMap.get("messages"), errors);

        // mocks 格式校验
        validateMocks(basePath, scenarioMap.get("mocks"), errors);
    }

    /**
     * 校验消息列表格式。
     *
     * @param basePath 场景路径
     * @param value    messages 节点
     * @param errors   错误收集列表
     */
    @SuppressWarnings("unchecked")
    private static void validateMessages(String basePath, Object value, List<ValidationError> errors) {
        if (value == null) {
            return;
        }
        if (!(value instanceof List)) {
            errors.add(ValidationError.error(basePath + ".messages",
                    "messages必须为列表，当前为: " + value.getClass().getSimpleName()));
            return;
        }

        List<?> messages = (List<?>) value;
        for (int i = 0; i < messages.size(); i++) {
            Object item = messages.get(i);
            if (!(item instanceof Map)) {
                errors.add(ValidationError.error(basePath + ".messages[" + i + "]",
                        "消息项必须为对象，当前为: " + (item == null ? "null" : item.getClass().getSimpleName())));
                continue;
            }

            Map<String, Object> msgMap = (Map<String, Object>) item;

            // role 校验
            String role = getString(msgMap, "role");
            if (role == null || role.trim().isEmpty()) {
                errors.add(ValidationError.error(basePath + ".messages[" + i + "].role",
                        "消息role不能为空"));
            } else if (!"user".equals(role) && !"assistant".equals(role)) {
                errors.add(ValidationError.error(basePath + ".messages[" + i + "].role",
                        "消息role必须为'user'或'assistant'，当前为: '" + role + "'"));
            }

            // content 校验
            String content = getString(msgMap, "content");
            if (content == null || content.trim().isEmpty()) {
                errors.add(ValidationError.error(basePath + ".messages[" + i + "].content",
                        "消息content不能为空"));
            }
        }
    }

    /**
     * 校验 Mock 配置格式。
     * <p>
     * mocks 格式为 Map&lt;String, Object&gt;，key = 服务名，value = 模拟返回值。
     *
     * @param basePath 场景路径
     * @param value    mocks 节点
     * @param errors   错误收集列表
     */
    @SuppressWarnings("unchecked")
    private static void validateMocks(String basePath, Object value, List<ValidationError> errors) {
        if (value == null) {
            return;
        }
        if (!(value instanceof Map)) {
            errors.add(ValidationError.error(basePath + ".mocks",
                    "mocks必须为Map格式（key=服务名，value=模拟返回值），当前为: " + value.getClass().getSimpleName()));
        }
        // Map 格式正确，无需进一步校验每个 key-value
    }

    /**
     * 提取 YAML 异常的位置信息。
     *
     * @param e YAML 异常
     * @return 位置字符串，如 "line:5"
     */
    private static String extractLocation(YAMLException e) {
        if (e instanceof MarkedYAMLException) {
            Mark mark = ((MarkedYAMLException) e).getProblemMark();
            if (mark != null) {
                return "line:" + (mark.getLine() + 1);
            }
        }
        return "yaml";
    }

    /**
     * 将单个场景转换为 YAML 文本。
     *
     * @param scenario 场景对象
     * @return YAML 文本
     */
    public static String toYaml(ScenarioDTO scenario) {
        if (scenario == null) {
            return "";
        }
        DumperOptions options = createDumperOptions();
        Yaml yaml = new Yaml(options);
        List<Map<String, Object>> list = Collections.singletonList(toMap(scenario));
        return yaml.dump(list);
    }

    /**
     * 将场景列表组装为完整 YAML 文本。
     *
     * @param scenarios 场景列表
     * @return 完整 YAML 文本，列表为空时返回空字符串
     */
    public static String assembleYaml(List<ScenarioDTO> scenarios) {
        if (CollectionUtils.isEmpty(scenarios)) {
            return "";
        }
        return scenarios.stream()
                .map(ScenarioParser::toYaml)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining("\n\n"));
    }

    // ==================== 私有方法 ====================

    /**
     * 解析单个场景 Map 为 ScenarioDTO。
     *
     * @param map 场景 Map
     * @return ScenarioDTO
     */
    private static ScenarioDTO parseScenario(Map<String, Object> map) {
        return ScenarioDTO.builder()
                .name(getString(map, "name"))
                .desc(getString(map, "desc"))
                .isDefault(getBoolean(map, "default"))
                .messages(parseMessages(map.get("messages")))
                .vendorParams(getMap(map, "vendorParams"))
                .startInputs(getMap(map, "startInputs"))
                .mocks(parseMocks(map.get("mocks")))
                .build();
    }

    /**
     * 解析消息列表。
     *
     * @param value messages 节点
     * @return 消息 DTO 列表
     */
    @SuppressWarnings("unchecked")
    private static List<ScenarioDTO.ScenarioMessageDTO> parseMessages(Object value) {
        if (!(value instanceof List)) {
            return null;
        }
        List<ScenarioDTO.ScenarioMessageDTO> messages = new ArrayList<>();
        for (Object item : (List<?>) value) {
            if (item instanceof Map) {
                Map<String, Object> map = (Map<String, Object>) item;
                messages.add(ScenarioDTO.ScenarioMessageDTO.builder()
                        .role(getString(map, "role"))
                        .content(getString(map, "content"))
                        .build());
            }
        }
        return messages;
    }

    /**
     * 解析 Mock 配置。
     * <p>
     * mocks 格式为 Map&lt;String, Object&gt;，key = 服务名，value = 模拟返回值。
     *
     * @param value mocks 节点
     * @return Mock 配置 Map，格式不正确时返回 null
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> parseMocks(Object value) {
        if (value instanceof Map) {
            return (Map<String, Object>) value;
        }
        return null;
    }

    /**
     * 将 ScenarioDTO 转换为 Map（用于 YAML 序列化）。
     *
     * @param scenario 场景 DTO
     * @return Map 表示
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> toMap(ScenarioDTO scenario) {
        java.util.LinkedHashMap<String, Object> map = new java.util.LinkedHashMap<>();
        map.put("name", scenario.getName());
        if (scenario.getDesc() != null) {
            map.put("desc", scenario.getDesc());
        }
        if (scenario.getIsDefault() != null && scenario.getIsDefault()) {
            map.put("default", true);
        }
        if (scenario.getMessages() != null) {
            map.put("messages", scenario.getMessages().stream()
                    .map(m -> {
                        java.util.LinkedHashMap<String, Object> msgMap = new java.util.LinkedHashMap<>();
                        msgMap.put("role", m.getRole());
                        msgMap.put("content", m.getContent());
                        return msgMap;
                    })
                    .collect(Collectors.toList()));
        }
        if (scenario.getVendorParams() != null) {
            map.put("vendorParams", scenario.getVendorParams());
        }
        if (scenario.getStartInputs() != null) {
            map.put("startInputs", scenario.getStartInputs());
        }
        if (scenario.getMocks() != null) {
            map.put("mocks", scenario.getMocks());
        }
        return map;
    }

    /**
     * 创建 YAML 输出配置。
     *
     * @return DumperOptions
     */
    private static DumperOptions createDumperOptions() {
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setPrettyFlow(true);
        return options;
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
     * 从 Map 中读取布尔值。
     *
     * @param map 数据来源 Map
     * @param key 字段键名
     * @return 布尔值，字段不存在时返回 null
     */
    private static Boolean getBoolean(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return Boolean.parseBoolean(String.valueOf(value));
    }

    /**
     * 从 Map 中读取嵌套 Map。
     *
     * @param map 数据来源 Map
     * @param key 字段键名
     * @return 嵌套 Map，字段不存在或类型不匹配时返回 null
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> getMap(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Map) {
            return (Map<String, Object>) value;
        }
        return null;
    }
}
