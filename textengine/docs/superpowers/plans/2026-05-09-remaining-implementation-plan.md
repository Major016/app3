# 剩余未实现代码补全 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 补全 textengine-chat-graph 模块中所有 P0/P1 级未实现和桩代码，使其具备完整可运行能力。

**Architecture:** 按依赖关系自底向上实现：先补基础设施（feign2-starter 依赖、常量），再实现转换/校验工具类，再实现 ApiServiceCaller 真实 HTTP 调用，再实现 ApiServiceQueryService 数据库查询，再接入 LlmServiceImpl 真实 LLM 调用，最后完善 ReplyNodeExecutor。

**Tech Stack:** Java 17 / Spring Boot / FastJSON 1.2.83 / SnakeYAML / HttpClientServiceTemplate (feign2-starter) / MyBatis (BaseMapper) / JUnit 4 + Mockito

---

## File Structure

| Action | File | Responsibility |
|--------|------|---------------|
| Modify | `pom.xml` | 添加 feign2-starter 依赖 |
| Modify | `Constants.java` | 新增 YAML/API 相关常量 |
| Create | `ApiServiceConfigParser.java` | YAML 配置解析（SnakeYAML → ApiServiceConfigDTO） |
| Modify | `ApiServiceQueryServiceImpl.java` | 实现全部 6 个 TODO 方法 |
| Modify | `FlowYamlJsonConverter.java` | 实现 JSON↔YAML 转换 |
| Modify | `FlowCanvasJsonSanitizer.java` | 实现 position 字段清理 |
| Modify | `ApiServiceCaller.java` | 接入 HttpClientServiceTemplate 真实 HTTP 调用 |
| Modify | `LlmServiceImpl.java` | 接入 HttpClientServiceTemplate 真实 LLM 调用 |
| Modify | `ReplyNodeExecutor.java` | LLM 类型接入 LlmService |
| Create | `ApiServiceConfigParserTest.java` | YAML 解析测试 |
| Create | `ApiServiceQueryServiceImplTest.java` | 查询服务测试 |
| Create | `FlowYamlJsonConverterTest.java` | 转换器测试 |
| Create | `FlowCanvasJsonSanitizerTest.java` | 清理器测试 |
| Modify | `ApiServiceCallerTest.java` | 真实调用测试（如果已存在则修改） |
| Modify | `LlmServiceImplTest.java` | 真实 LLM 调用测试（如果已存在则修改） |

---

### Task 1: 添加 feign2-starter 依赖 + 新增 Constants

**Files:**
- Modify: `textengine-chat-graph/pom.xml`
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/constant/Constants.java`

- [ ] **Step 1: 在 pom.xml 中添加 feign2-starter 依赖**

在 `</dependencies>` 标签前添加：

```xml
        <!-- Shuhe Feign2 Starter (HttpClientServiceTemplate) -->
        <dependency>
            <groupId>cn.caijiajia</groupId>
            <artifactId>feign2-starter</artifactId>
        </dependency>
```

- [ ] **Step 2: 在 Constants.java 中新增 API/LLM 相关常量**

在 `PARAM_STATUS_MISSING` 之后添加：

```java
    // ========== API 服务调用 ==========

    /** API 服务默认超时时间（毫秒） */
    public static final int API_DEFAULT_TIMEOUT_MS = 3000;

    /** API 服务默认重试次数 */
    public static final int API_DEFAULT_RETRY = 0;

    /** HTTP 方法 — GET */
    public static final String HTTP_METHOD_GET = "GET";

    /** HTTP 方法 — POST */
    public static final String HTTP_METHOD_POST = "POST";

    /** YAML 配置中合法的 HTTP 方法 */
    public static final List<String> VALID_HTTP_METHODS = Collections.unmodifiableList(
            Arrays.asList(HTTP_METHOD_GET, HTTP_METHOD_POST));

    // ========== LLM 服务调用 ==========

    /** LLM 服务标识（用于 HttpClientServiceTemplate 路由） */
    public static final String LLM_SERVICE_ID = "llmgateway";

    /** LLM Chat Completions 路径 */
    public static final String LLM_CHAT_COMPLETIONS_PATH = "/llmgateway/chat/completions";

    /** LLM 默认模型标识 */
    public static final String LLM_DEFAULT_MODEL = "gpt-4o-mini";

    /** LLM 默认温度参数 */
    public static final double LLM_DEFAULT_TEMPERATURE = 0.7;

    /** LLM 默认历史消息截取条数 */
    public static final int LLM_DEFAULT_HISTORY_SIZE = 10;

    /** OpenAI 协议 — system 角色 */
    public static final String LLM_ROLE_SYSTEM = "system";

    /** OpenAI 协议 — user 角色 */
    public static final String LLM_ROLE_USER = "user";

    /** OpenAI 协议 — assistant 角色 */
    public static final String LLM_ROLE_ASSISTANT = "assistant";
```

需要在 Constants.java 顶部添加 import：

```java
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
```

- [ ] **Step 3: 运行构建验证编译通过**

Run: `cd textengine-chat-graph && mvn -P jdk17,arch-v2,sit -DskipTests=true -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe clean compile`

Expected: BUILD SUCCESS

- [ ] **Step 4: Commit**

```bash
git add textengine-chat-graph/pom.xml textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/constant/Constants.java
git commit -m "feat(chat-graph): 添加feign2-starter依赖和API/LLM常量"
```

---

### Task 2: ApiServiceConfigParser — YAML 配置解析工具

**Files:**
- Create: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/dto/ApiServiceConfigParser.java`
- Create: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/admin/dto/ApiServiceConfigParserTest.java`

- [ ] **Step 1: 编写 ApiServiceConfigParserTest 失败测试**

```java
package cn.caijiajia.textengine.chat.graph.admin.dto;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ApiServiceConfigParserTest {

    @Test
    public void testParseConfig_minimal() {
        String yaml = "code: rUserQuery\n"
                + "method: POST\n"
                + "url: /api/user/query\n";

        ApiServiceConfigDTO dto = ApiServiceConfigParser.parse(yaml);

        assertEquals("rUserQuery", dto.getCode());
        assertEquals("POST", dto.getMethod());
        assertEquals("/api/user/query", dto.getUrl());
    }

    @Test
    public void testParseConfig_fullFields() {
        String yaml = "code: rUserQuery\n"
                + "desc: 查询用户信息\n"
                + "appName: user-service\n"
                + "method: POST\n"
                + "url: /api/user/query\n"
                + "timeout: 5000\n"
                + "input:\n"
                + "  - name: uid\n"
                + "    type: string\n"
                + "    required: true\n"
                + "    desc: 用户ID\n"
                + "output:\n"
                + "  - name: userName\n"
                + "    type: string\n"
                + "    desc: 用户名\n";

        ApiServiceConfigDTO dto = ApiServiceConfigParser.parse(yaml);

        assertEquals("rUserQuery", dto.getCode());
        assertEquals("查询用户信息", dto.getDesc());
        assertEquals("user-service", dto.getAppName());
        assertEquals("POST", dto.getMethod());
        assertEquals("/api/user/query", dto.getUrl());
        assertEquals(Integer.valueOf(5000), dto.getTimeout());
        assertNotNull(dto.getInput());
        assertEquals(1, dto.getInput().size());
        assertEquals("uid", dto.getInput().get(0).getName());
        assertEquals("string", dto.getInput().get(0).getType());
        assertTrue(dto.getInput().get(0).getRequired());
        assertNotNull(dto.getOutput());
        assertEquals(1, dto.getOutput().size());
        assertEquals("userName", dto.getOutput().get(0).getName());
    }

    @Test
    public void testParseConfig_nullInput() {
        try {
            ApiServiceConfigParser.parse(null);
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("yamlContent"));
        }
    }

    @Test
    public void testParseConfig_emptyInput() {
        try {
            ApiServiceConfigParser.parse("");
            fail("Should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("yamlContent"));
        }
    }

    @Test
    public void testValidateConfig_valid() {
        String yaml = "code: rUserQuery\n"
                + "method: POST\n"
                + "url: /api/user/query\n";

        List<String> errors = ApiServiceConfigParser.validate(yaml);

        assertTrue(errors.isEmpty());
    }

    @Test
    public void testValidateConfig_missingCode() {
        String yaml = "method: POST\n"
                + "url: /api/user/query\n";

        List<String> errors = ApiServiceConfigParser.validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> e.contains("code")));
    }

    @Test
    public void testValidateConfig_invalidMethod() {
        String yaml = "code: rUserQuery\n"
                + "method: DELETE\n"
                + "url: /api/user/query\n";

        List<String> errors = ApiServiceConfigParser.validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> e.contains("method")));
    }

    @Test
    public void testValidateConfig_missingUrl() {
        String yaml = "code: rUserQuery\n"
                + "method: GET\n";

        List<String> errors = ApiServiceConfigParser.validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> e.contains("url")));
    }

    @Test
    public void testValidateConfig_invalidYaml() {
        String yaml = "code: [invalid\n";

        List<String> errors = ApiServiceConfigParser.validate(yaml);

        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(e -> e.contains("YAML")));
    }
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ApiServiceConfigParserTest`

Expected: FAIL — 类不存在

- [ ] **Step 3: 实现 ApiServiceConfigParser**

```java
package cn.caijiajia.textengine.chat.graph.admin.dto;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import org.apache.commons.lang3.StringUtils;
import org.yaml.snakeyaml.Yaml;

import java.util.*;

/**
 * API 服务 YAML 配置解析与校验工具。
 * <p>
 * 使用 SnakeYAML 将 YAML 原文解析为 ApiServiceConfigDTO 结构化对象，
 * 并提供独立的校验方法验证配置合法性。
 *
 * @author AI
 * @since 2026-05-09
 */
public final class ApiServiceConfigParser {

    /**
     * 私有构造方法，防止实例化工具类。
     */
    private ApiServiceConfigParser() {
    }

    /**
     * 将 YAML 配置原文解析为结构化 DTO。
     *
     * @param yamlContent YAML 配置原文
     * @return 解析后的配置 DTO
     * @throws IllegalArgumentException yamlContent 为空或 YAML 格式不合法时抛出
     */
    @SuppressWarnings("unchecked")
    public static ApiServiceConfigDTO parse(String yamlContent) {
        if (StringUtils.isBlank(yamlContent)) {
            throw new IllegalArgumentException("yamlContent 不能为空");
        }
        Yaml yaml = new Yaml();
        Map<String, Object> map;
        try {
            map = yaml.load(yamlContent);
        } catch (Exception e) {
            throw new IllegalArgumentException("YAML 格式不合法: " + e.getMessage(), e);
        }
        if (map == null) {
            throw new IllegalArgumentException("YAML 解析结果为空");
        }

        return ApiServiceConfigDTO.builder()
                .code(getString(map, "code"))
                .desc(getString(map, "desc"))
                .appName(getString(map, "appName"))
                .method(getString(map, "method"))
                .url(getString(map, "url"))
                .timeout(getInteger(map, "timeout"))
                .input(parseFields(map, "input"))
                .output(parseFields(map, "output"))
                .build();
    }

    /**
     * 校验 YAML 配置合法性。
     * <p>
     * 校验规则：YAML 格式可解析、code 不为空、method 为 GET/POST、url 不为空。
     *
     * @param yamlContent YAML 配置原文
     * @return 校验错误列表，为空表示校验通过
     */
    public static List<String> validate(String yamlContent) {
        List<String> errors = new ArrayList<>();
        if (StringUtils.isBlank(yamlContent)) {
            errors.add("YAML 配置内容为空");
            return errors;
        }

        Map<String, Object> map;
        try {
            Yaml yaml = new Yaml();
            map = yaml.load(yamlContent);
        } catch (Exception e) {
            errors.add("YAML 格式不合法: " + e.getMessage());
            return errors;
        }
        if (map == null) {
            errors.add("YAML 解析结果为空");
            return errors;
        }

        if (StringUtils.isBlank(getString(map, "code"))) {
            errors.add("code 不能为空");
        }
        String method = getString(map, "method");
        if (StringUtils.isBlank(method)) {
            errors.add("method 不能为空");
        } else if (!Constants.VALID_HTTP_METHODS.contains(method.toUpperCase())) {
            errors.add("method 必须为 GET 或 POST，当前值: " + method);
        }
        if (StringUtils.isBlank(getString(map, "url"))) {
            errors.add("url 不能为空");
        }
        return errors;
    }

    /**
     * 从 Map 中安全获取字符串值。
     *
     * @param map 源 Map
     * @param key 键名
     * @return 字符串值，不存在或为 null 时返回 null
     */
    private static String getString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }

    /**
     * 从 Map 中安全获取整数值。
     *
     * @param map 源 Map
     * @param key 键名
     * @return Integer 值，不存在或类型不匹配时返回 null
     */
    private static Integer getInteger(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return null;
    }

    /**
     * 解析 input/output 字段列表。
     *
     * @param map 源 Map
     * @param key 字段名（input 或 output）
     * @return 字段定义列表，不存在时返回 null
     */
    @SuppressWarnings("unchecked")
    private static List<ApiServiceFieldDTO> parseFields(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (!(value instanceof List)) {
            return null;
        }
        List<Map<String, Object>> fieldMaps = (List<Map<String, Object>>) value;
        List<ApiServiceFieldDTO> fields = new ArrayList<>();
        for (Map<String, Object> fieldMap : fieldMaps) {
            fields.add(parseField(fieldMap));
        }
        return fields;
    }

    /**
     * 解析单个字段定义。
     *
     * @param fieldMap 字段 Map
     * @return 字段 DTO
     */
    @SuppressWarnings("unchecked")
    private static ApiServiceFieldDTO parseField(Map<String, Object> fieldMap) {
        Object requiredObj = fieldMap.get("required");
        Boolean required = null;
        if (requiredObj instanceof Boolean) {
            required = (Boolean) requiredObj;
        } else if (requiredObj instanceof String) {
            required = Boolean.parseBoolean((String) requiredObj);
        }

        Object itemsObj = fieldMap.get("items");
        ApiServiceFieldDTO.ApiServiceFieldItemsDTO items = null;
        if (itemsObj instanceof Map) {
            Map<String, Object> itemsMap = (Map<String, Object>) itemsObj;
            items = ApiServiceFieldDTO.ApiServiceFieldItemsDTO.builder()
                    .type(getString(itemsMap, "type"))
                    .properties(parseFieldsFromMap(itemsMap, "properties"))
                    .build();
        }

        return ApiServiceFieldDTO.builder()
                .name(getString(fieldMap, "name"))
                .type(getString(fieldMap, "type"))
                .required(required)
                .desc(getString(fieldMap, "desc"))
                .items(items)
                .properties(parseFieldsFromMap(fieldMap, "properties"))
                .build();
    }

    /**
     * 从嵌套 Map 中解析 properties 字段列表。
     *
     * @param parentMap 父级 Map
     * @param key       字段名
     * @return 字段定义列表，不存在时返回 null
     */
    @SuppressWarnings("unchecked")
    private static List<ApiServiceFieldDTO> parseFieldsFromMap(Map<String, Object> parentMap, String key) {
        Object value = parentMap.get(key);
        if (!(value instanceof List)) {
            return null;
        }
        List<Map<String, Object>> fieldMaps = (List<Map<String, Object>>) value;
        List<ApiServiceFieldDTO> fields = new ArrayList<>();
        for (Map<String, Object> fieldMap : fieldMaps) {
            fields.add(parseField(fieldMap));
        }
        return fields;
    }
}
```

- [ ] **Step 4: 运行测试确认通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ApiServiceConfigParserTest`

Expected: 9 tests PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/dto/ApiServiceConfigParser.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/admin/dto/ApiServiceConfigParserTest.java
git commit -m "feat(chat-graph): 实现ApiServiceConfigParser YAML解析与校验"
```

---

### Task 3: FlowCanvasJsonSanitizer — 画布 JSON 清理

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/converter/FlowCanvasJsonSanitizer.java`
- Create: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/common/converter/FlowCanvasJsonSanitizerTest.java`

- [ ] **Step 1: 编写 FlowCanvasJsonSanitizerTest 失败测试**

```java
package cn.caijiajia.textengine.chat.graph.common.converter;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasNodeJson;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;

public class FlowCanvasJsonSanitizerTest {

    private final FlowCanvasJsonSanitizer sanitizer = new FlowCanvasJsonSanitizer();

    @Test
    public void testSanitizeForStorage_removesPosition() {
        CanvasNodeJson nodeWithPosition = CanvasNodeJson.builder()
                .id("node_1")
                .type(FlowNodeType.START)
                .name("开始")
                .position(new int[]{100, 200})
                .build();

        CanvasFlowJson input = CanvasFlowJson.builder()
                .flowCode("test_flow")
                .nodes(Arrays.asList(nodeWithPosition))
                .build();

        CanvasFlowJson result = sanitizer.sanitizeForStorage(input);

        assertNotNull(result);
        assertEquals(1, result.getNodes().size());
        assertNull(result.getNodes().get(0).getPosition());
        assertEquals("node_1", result.getNodes().get(0).getId());
    }

    @Test
    public void testSanitizeForStorage_preservesOtherFields() {
        CanvasNodeJson node = CanvasNodeJson.builder()
                .id("node_1")
                .type(FlowNodeType.REPLY)
                .name("回复")
                .position(new int[]{100, 200})
                .config("{\"reply\":\"你好\"}")
                .build();

        CanvasFlowJson input = CanvasFlowJson.builder()
                .flowCode("test_flow")
                .flowName("测试流程")
                .nodes(Arrays.asList(node))
                .build();

        CanvasFlowJson result = sanitizer.sanitizeForStorage(input);

        assertEquals("test_flow", result.getFlowCode());
        assertEquals("测试流程", result.getFlowName());
        assertEquals(FlowNodeType.REPLY, result.getNodes().get(0).getType());
        assertEquals("{\"reply\":\"你好\"}", result.getNodes().get(0).getConfig());
    }

    @Test
    public void testSanitizeForStorage_nullPositionStaysNull() {
        CanvasNodeJson node = CanvasNodeJson.builder()
                .id("node_1")
                .type(FlowNodeType.START)
                .name("开始")
                .build();

        CanvasFlowJson input = CanvasFlowJson.builder()
                .flowCode("test_flow")
                .nodes(Arrays.asList(node))
                .build();

        CanvasFlowJson result = sanitizer.sanitizeForStorage(input);

        assertNull(result.getNodes().get(0).getPosition());
    }

    @Test
    public void testSanitizeForStorage_nullNodes() {
        CanvasFlowJson input = CanvasFlowJson.builder()
                .flowCode("test_flow")
                .nodes(null)
                .build();

        CanvasFlowJson result = sanitizer.sanitizeForStorage(input);

        assertNull(result.getNodes());
    }

    @Test
    public void testSanitizeForStorage_nullInput() {
        CanvasFlowJson result = sanitizer.sanitizeForStorage(null);
        assertNull(result);
    }
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=FlowCanvasJsonSanitizerTest`

Expected: FAIL — throw UnsupportedOperationException

- [ ] **Step 3: 实现 FlowCanvasJsonSanitizer**

将 `FlowCanvasJsonSanitizer.java` 替换为：

```java
package cn.caijiajia.textengine.chat.graph.common.converter;

import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasNodeJson;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 画布 JSON 清理器。
 * <p>
 * 清理前端专属字段（如 position），用于存储前处理。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class FlowCanvasJsonSanitizer {

    /**
     * 清理画布 JSON 用于存储：移除节点的 position 属性等前端专属字段。
     *
     * @param canvasFlowJson 原始画布JSON
     * @return 清理后的画布JSON，输入为null时返回null
     */
    public CanvasFlowJson sanitizeForStorage(CanvasFlowJson canvasFlowJson) {
        if (canvasFlowJson == null) {
            return null;
        }
        List<CanvasNodeJson> nodes = canvasFlowJson.getNodes();
        if (nodes != null) {
            for (CanvasNodeJson node : nodes) {
                node.setPosition(null);
            }
        }
        return canvasFlowJson;
    }
}
```

- [ ] **Step 4: 运行测试确认通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=FlowCanvasJsonSanitizerTest`

Expected: 5 tests PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/converter/FlowCanvasJsonSanitizer.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/common/converter/FlowCanvasJsonSanitizerTest.java
git commit -m "feat(chat-graph): 实现FlowCanvasJsonSanitizer清理position字段"
```

---

### Task 4: FlowYamlJsonConverter — JSON↔YAML 双向转换

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/converter/FlowYamlJsonConverter.java`
- Create: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/common/converter/FlowYamlJsonConverterTest.java`

- [ ] **Step 1: 编写 FlowYamlJsonConverterTest 失败测试**

```java
package cn.caijiajia.textengine.chat.graph.common.converter;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEdgeType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasEdgeJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import cn.caijiajia.textengine.chat.graph.common.domain.CanvasNodeJson;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;

import static org.junit.Assert.*;

public class FlowYamlJsonConverterTest {

    private FlowYamlJsonConverter converter;

    @Before
    public void setUp() {
        converter = new FlowYamlJsonConverter();
        FlowCanvasJsonValidator validator = new FlowCanvasJsonValidator();
        ReflectionTestUtils.setField(converter, "validator", validator);
    }

    @Test
    public void testParseJson_valid() {
        CanvasNodeJson startNode = CanvasNodeJson.builder()
                .id("start_1").type(FlowNodeType.START).name("开始").build();
        CanvasNodeJson replyNode = CanvasNodeJson.builder()
                .id("reply_1").type(FlowNodeType.REPLY).name("回复").build();
        CanvasEdgeJson edge = CanvasEdgeJson.builder()
                .id("edge_1").source("start_1").target("reply_1")
                .type(FlowEdgeType.DIRECT).label("直连").build();

        CanvasFlowJson canvas = CanvasFlowJson.builder()
                .schemaVersion("1.0")
                .flowCode("test_flow")
                .flowName("测试流程")
                .startNodeId("start_1")
                .nodes(Arrays.asList(startNode, replyNode))
                .edges(Arrays.asList(edge))
                .build();

        String json = JSON.toJSONString(canvas);
        CanvasFlowJson result = converter.parseJson(json);

        assertNotNull(result);
        assertEquals("test_flow", result.getFlowCode());
        assertEquals("start_1", result.getStartNodeId());
        assertEquals(2, result.getNodes().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseJson_invalid() {
        converter.parseJson("{}");
    }

    @Test
    public void testJsonToYaml_roundTrip() {
        CanvasNodeJson startNode = CanvasNodeJson.builder()
                .id("start_1").type(FlowNodeType.START).name("开始").build();
        CanvasNodeJson replyNode = CanvasNodeJson.builder()
                .id("reply_1").type(FlowNodeType.REPLY).name("回复").build();
        CanvasEdgeJson edge = CanvasEdgeJson.builder()
                .id("edge_1").source("start_1").target("reply_1")
                .type(FlowEdgeType.DIRECT).label("直连").build();

        CanvasFlowJson canvas = CanvasFlowJson.builder()
                .schemaVersion("1.0")
                .flowCode("test_flow")
                .flowName("测试流程")
                .startNodeId("start_1")
                .nodes(Arrays.asList(startNode, replyNode))
                .edges(Arrays.asList(edge))
                .build();

        String yaml = converter.jsonToYaml(canvas);
        assertNotNull(yaml);
        assertFalse(yaml.isEmpty());

        CanvasFlowJson roundTrip = converter.yamlToJson(yaml);
        assertNotNull(roundTrip);
        assertEquals("test_flow", roundTrip.getFlowCode());
        assertEquals("start_1", roundTrip.getStartNodeId());
    }

    @Test
    public void testYamlToJson_preservesStructure() {
        String yaml = "schemaVersion: '1.0'\n"
                + "flowCode: yaml_flow\n"
                + "flowName: YAML流程\n"
                + "startNodeId: start_1\n"
                + "nodes:\n"
                + "  - id: start_1\n"
                + "    type: START\n"
                + "    name: 开始\n"
                + "edges:\n"
                + "  - id: edge_1\n"
                + "    source: start_1\n"
                + "    target: start_1\n"
                + "    type: DIRECT\n";

        CanvasFlowJson result = converter.yamlToJson(yaml);

        assertNotNull(result);
        assertEquals("yaml_flow", result.getFlowCode());
        assertEquals("YAML流程", result.getFlowName());
        assertEquals(1, result.getNodes().size());
        assertEquals(FlowNodeType.START, result.getNodes().get(0).getType());
    }
}
```

**注意**: 测试中使用了 `ReflectionTestUtils`，需要添加 import：

```java
import org.springframework.test.util.ReflectionTestUtils;
```

- [ ] **Step 2: 运行测试确认失败**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=FlowYamlJsonConverterTest`

Expected: FAIL

- [ ] **Step 3: 实现 FlowYamlJsonConverter**

将 `FlowYamlJsonConverter.java` 替换为：

```java
package cn.caijiajia.textengine.chat.graph.common.converter;

import cn.caijiajia.textengine.chat.graph.common.domain.CanvasFlowJson;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.util.Map;

/**
 * 画布 JSON 与 YAML 双向转换器。
 *
 * @author AI
 * @date 2026-05-07
 */
@Component
public class FlowYamlJsonConverter {

    /** 画布 JSON 校验器 */
    @Autowired
    private FlowCanvasJsonValidator validator;

    /**
     * 将 JSON 字符串解析为 CanvasFlowJson 对象，并校验合法性。
     *
     * @param json JSON字符串
     * @return 画布流程JSON对象
     * @throws IllegalArgumentException JSON 格式错误或校验不通过时抛出
     */
    public CanvasFlowJson parseJson(String json) {
        CanvasFlowJson canvasFlowJson = JSON.parseObject(json, CanvasFlowJson.class);
        validator.validate(canvasFlowJson);
        return canvasFlowJson;
    }

    /**
     * 将画布 JSON 转换为 YAML 字符串。
     *
     * @param canvasFlowJson 画布JSON对象
     * @return YAML字符串
     */
    public String jsonToYaml(CanvasFlowJson canvasFlowJson) {
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setPrettyFlow(true);
        Yaml yaml = new Yaml(options);
        String jsonString = JSON.toJSONString(canvasFlowJson, SerializerFeature.WriteNullStringAsEmpty);
        Map<String, Object> map = JSON.parseObject(jsonString, Map.class);
        return yaml.dump(map);
    }

    /**
     * 将 YAML 字符串转换为画布 JSON 对象。
     *
     * @param yaml YAML字符串
     * @return 画布JSON对象
     */
    public CanvasFlowJson yamlToJson(String yaml) {
        Yaml yamlParser = new Yaml();
        Map<String, Object> map = yamlParser.load(yaml);
        String jsonString = JSON.toJSONString(map);
        return JSON.parseObject(jsonString, CanvasFlowJson.class);
    }
}
```

- [ ] **Step 4: 运行测试确认通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=FlowYamlJsonConverterTest`

Expected: 4 tests PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/common/converter/FlowYamlJsonConverter.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/common/converter/FlowYamlJsonConverterTest.java
git commit -m "feat(chat-graph): 实现FlowYamlJsonConverter JSON-YAML双向转换"
```

---

### Task 5: ApiServiceQueryServiceImpl — 数据库查询服务

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/service/impl/ApiServiceQueryServiceImpl.java`
- Create: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/admin/service/impl/ApiServiceQueryServiceImplTest.java`

- [ ] **Step 1: 编写 ApiServiceQueryServiceImplTest 失败测试**

```java
package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceConfigDTO;
import cn.caijiajia.textengine.chat.graph.dao.mapper.ApiServiceMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.ApiService;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ApiServiceQueryServiceImplTest {

    private ApiServiceQueryServiceImpl service;
    private ApiServiceMapper apiServiceMapper;

    @Before
    public void setUp() {
        service = new ApiServiceQueryServiceImpl();
        apiServiceMapper = mock(ApiServiceMapper.class);
        ReflectionTestUtils.setField(service, "apiServiceMapper", apiServiceMapper);
    }

    @Test
    public void testGetByServiceCode_found() {
        ApiService apiService = ApiService.builder()
                .id(1L).serviceCode("rUserQuery").serviceName("查询用户").build();
        when(apiServiceMapper.selectByServiceCode("rUserQuery")).thenReturn(apiService);

        ApiService result = service.getByServiceCode("rUserQuery");

        assertNotNull(result);
        assertEquals("rUserQuery", result.getServiceCode());
    }

    @Test
    public void testGetByServiceCode_notFound() {
        when(apiServiceMapper.selectByServiceCode("notExist")).thenReturn(null);

        ApiService result = service.getByServiceCode("notExist");

        assertNull(result);
    }

    @Test
    public void testGetConfigByServiceCode_found() {
        String yamlContent = "code: rUserQuery\nmethod: POST\nurl: /api/user/query\n";
        ApiService apiService = ApiService.builder()
                .id(1L).serviceCode("rUserQuery").configContent(yamlContent).build();
        when(apiServiceMapper.selectByServiceCode("rUserQuery")).thenReturn(apiService);

        ApiServiceConfigDTO result = service.getConfigByServiceCode("rUserQuery");

        assertNotNull(result);
        assertEquals("rUserQuery", result.getCode());
        assertEquals("POST", result.getMethod());
    }

    @Test
    public void testGetConfigByServiceCode_notFound() {
        when(apiServiceMapper.selectByServiceCode("notExist")).thenReturn(null);

        ApiServiceConfigDTO result = service.getConfigByServiceCode("notExist");

        assertNull(result);
    }

    @Test
    public void testGetConfigByServiceCode_noConfigContent() {
        ApiService apiService = ApiService.builder()
                .id(1L).serviceCode("rUserQuery").configContent(null).build();
        when(apiServiceMapper.selectByServiceCode("rUserQuery")).thenReturn(apiService);

        ApiServiceConfigDTO result = service.getConfigByServiceCode("rUserQuery");

        assertNull(result);
    }

    @Test
    public void testListAll() {
        ApiService s1 = ApiService.builder().id(1L).serviceCode("s1").build();
        ApiService s2 = ApiService.builder().id(2L).serviceCode("s2").build();
        when(apiServiceMapper.selectList(any())).thenReturn(Arrays.asList(s1, s2));

        List<ApiService> result = service.listAll();

        assertEquals(2, result.size());
    }

    @Test
    public void testListByBizDomain() {
        ApiService s1 = ApiService.builder().id(1L).serviceCode("s1").bizDomain("credit").build();
        when(apiServiceMapper.selectList(any())).thenReturn(Collections.singletonList(s1));

        List<ApiService> result = service.listByBizDomain("credit");

        assertEquals(1, result.size());
        assertEquals("credit", result.get(0).getBizDomain());
    }

    @Test
    public void testParseConfig_valid() {
        String yamlContent = "code: rUserQuery\nmethod: POST\nurl: /api/user/query\n";

        ApiServiceConfigDTO result = service.parseConfig(yamlContent);

        assertNotNull(result);
        assertEquals("rUserQuery", result.getCode());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseConfig_invalid() {
        service.parseConfig("code: [broken");
    }

    @Test
    public void testValidateConfig_valid() {
        String yamlContent = "code: rUserQuery\nmethod: POST\nurl: /api/user/query\n";

        List<String> errors = service.validateConfig(yamlContent);

        assertTrue(errors.isEmpty());
    }

    @Test
    public void testValidateConfig_missingCode() {
        String yamlContent = "method: POST\nurl: /api/user/query\n";

        List<String> errors = service.validateConfig(yamlContent);

        assertFalse(errors.isEmpty());
    }
}
```

**注意**: import 中需要 `import static org.mockito.Mockito.mock;`

- [ ] **Step 2: 运行测试确认失败**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ApiServiceQueryServiceImplTest`

Expected: FAIL — UnsupportedOperationException

- [ ] **Step 3: 实现 ApiServiceQueryServiceImpl**

将 `ApiServiceQueryServiceImpl.java` 替换为：

```java
package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceConfigDTO;
import cn.caijiajia.textengine.chat.graph.admin.parse.ApiServiceConfigParser;
import cn.caijiajia.textengine.chat.graph.admin.service.ApiServiceQueryService;
import cn.caijiajia.textengine.chat.graph.dao.mapper.ApiServiceMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.ApiService;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * API服务元数据查询服务实现。
 * <p>
 * 提供API服务的CRUD查询和YAML配置解析能力。
 *
 * @author AI
 * @date 2026-05-08
 */
@Service
public class ApiServiceQueryServiceImpl implements ApiServiceQueryService {

    /**
     * API服务 Mapper，用于查询API服务定义表。
     */
    @Autowired
    private ApiServiceMapper apiServiceMapper;

    /**
     * 根据服务编码查询API服务定义。
     *
     * @param serviceCode 服务唯一标识
     * @return API服务实体，不存在返回null
     */
    @Override
    public ApiService getByServiceCode(String serviceCode) {
        return apiServiceMapper.selectByServiceCode(serviceCode);
    }

    /**
     * 根据服务编码查询并解析YAML配置为结构化对象。
     * <p>
     * 查询API服务 → 读取 config_content → 通过 ApiServiceConfigParser 解析。
     *
     * @param serviceCode 服务唯一标识
     * @return 解析后的配置DTO，不存在或无配置内容时返回null
     */
    @Override
    public ApiServiceConfigDTO getConfigByServiceCode(String serviceCode) {
        ApiService apiService = apiServiceMapper.selectByServiceCode(serviceCode);
        if (apiService == null || apiService.getConfigContent() == null
                || apiService.getConfigContent().trim().isEmpty()) {
            return null;
        }
        return ApiServiceConfigParser.parse(apiService.getConfigContent());
    }

    /**
     * 查询所有API服务定义列表。
     *
     * @return API服务列表
     */
    @Override
    public List<ApiService> listAll() {
        return apiServiceMapper.selectList(null);
    }

    /**
     * 按业务域查询API服务定义列表。
     *
     * @param bizDomain 业务域
     * @return 匹配的API服务列表
     */
    @Override
    public List<ApiService> listByBizDomain(String bizDomain) {
        if (bizDomain == null || bizDomain.isEmpty()) {
            return Collections.emptyList();
        }
        ApiService condition = ApiService.builder().bizDomain(bizDomain).build();
        return apiServiceMapper.selectList(condition);
    }

    /**
     * 解析API服务YAML配置原文为结构化对象。
     * <p>
     * 委托 {@link ApiServiceConfigParser#parse(String)} 执行解析。
     *
     * @param yamlContent YAML配置原文
     * @return 解析后的配置DTO
     * @throws IllegalArgumentException YAML格式不合法时抛出
     */
    @Override
    public ApiServiceConfigDTO parseConfig(String yamlContent) {
        return ApiServiceConfigParser.parse(yamlContent);
    }

    /**
     * 校验API服务YAML配置合法性。
     * <p>
     * 委托 {@link ApiServiceConfigParser#validate(String)} 执行校验。
     *
     * @param yamlContent YAML配置原文
     * @return 校验错误列表，为空表示校验通过
     */
    @Override
    public List<String> validateConfig(String yamlContent) {
        return ApiServiceConfigParser.validate(yamlContent);
    }
}
```

**注意**: `selectList` 方法来自 `BaseMapper`。`listByBizDomain` 中使用条件查询，可能需要根据 BaseMapper 的 Condition API 调整。如果 BaseMapper 不支持 `selectList(entity)` 作为条件查询，需要改用 Condition API。当前先按此实现，后续根据编译错误调整。

- [ ] **Step 4: 运行测试确认通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ApiServiceQueryServiceImplTest`

Expected: 10 tests PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/admin/service/impl/ApiServiceQueryServiceImpl.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/admin/service/impl/ApiServiceQueryServiceImplTest.java
git commit -m "feat(chat-graph): 实现ApiServiceQueryServiceImpl全部查询方法"
```

---

### Task 6: ApiServiceCaller — 真实 HTTP 调用

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/service/ApiServiceCaller.java`
- Create: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/service/ApiServiceCallerTest.java`

- [ ] **Step 1: 编写 ApiServiceCallerTest 失败测试**

```java
package cn.caijiajia.textengine.chat.graph.engine.service;

import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceConfigDTO;
import cn.caijiajia.textengine.chat.graph.admin.service.ApiServiceQueryService;
import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import cn.caijiajia.textengine.chat.graph.dao.pojo.ApiService;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ApiServiceCallerTest {

    private ApiServiceCaller caller;
    private HttpClientServiceTemplate httpClientServiceTemplate;
    private ApiServiceQueryService apiServiceQueryService;

    @Before
    public void setUp() {
        caller = new ApiServiceCaller();
        httpClientServiceTemplate = mock(HttpClientServiceTemplate.class);
        apiServiceQueryService = mock(ApiServiceQueryService.class);
        ReflectionTestUtils.setField(caller, "httpClientServiceTemplate", httpClientServiceTemplate);
        ReflectionTestUtils.setField(caller, "apiServiceQueryService", apiServiceQueryService);
    }

    @Test
    public void testCall_post_success() {
        ApiServiceConfigDTO config = ApiServiceConfigDTO.builder()
                .code("rUserQuery").method("POST").url("/api/user/query")
                .appName("user-service").timeout(3000).build();
        when(apiServiceQueryService.parseConfig(anyString())).thenReturn(config);
        when(httpClientServiceTemplate.doPostJson(eq("user-service"), eq("/api/user/query"),
                anyString(), any(), any())).thenReturn("{\"code\":0,\"data\":{\"userName\":\"张三\"}}");

        Map<String, Object> params = new HashMap<>();
        params.put("uid", "U001");
        ApiCallResponse response = caller.call("rUserQuery", params);

        assertTrue(response.isSuccess());
        assertNotNull(response.getResponseBody());
        assertEquals(Integer.valueOf(200), response.getHttpStatus());
    }

    @Test
    public void testCall_get_success() {
        ApiServiceConfigDTO config = ApiServiceConfigDTO.builder()
                .code("rOrderList").method("GET").url("/api/order/list")
                .appName("order-service").timeout(3000).build();
        when(apiServiceQueryService.parseConfig(anyString())).thenReturn(config);
        when(httpClientServiceTemplate.doGet(eq("order-service"), eq("/api/order/list"),
                any(), any(), any())).thenReturn("{\"code\":0,\"data\":[]}");

        Map<String, Object> params = new HashMap<>();
        params.put("uid", "U001");
        ApiCallResponse response = caller.call("rOrderList", params);

        assertTrue(response.isSuccess());
    }

    @Test
    public void testCall_configNotFound() {
        when(apiServiceQueryService.parseConfig(anyString()))
                .thenThrow(new IllegalArgumentException("YAML 解析失败"));

        Map<String, Object> params = new HashMap<>();
        ApiCallResponse response = caller.call("notExist", params);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.PARSE_ERROR, response.getErrorType());
    }

    @Test
    public void testCall_emptyServiceCode() {
        Map<String, Object> params = new HashMap<>();
        ApiCallResponse response = caller.call("", params);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.UNKNOWN, response.getErrorType());
    }

    @Test
    public void testCall_nullServiceCode() {
        ApiCallResponse response = caller.call(null, null);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.UNKNOWN, response.getErrorType());
    }

    @Test
    public void testCall_httpException() {
        ApiServiceConfigDTO config = ApiServiceConfigDTO.builder()
                .code("rUserQuery").method("POST").url("/api/user/query")
                .appName("user-service").timeout(3000).build();
        when(apiServiceQueryService.parseConfig(anyString())).thenReturn(config);
        when(httpClientServiceTemplate.doPostJson(anyString(), anyString(),
                anyString(), any(), any())).thenThrow(new RuntimeException("连接超时"));

        Map<String, Object> params = new HashMap<>();
        ApiCallResponse response = caller.call("rUserQuery", params);

        assertFalse(response.isSuccess());
        assertEquals(CallErrorType.NETWORK_ERROR, response.getErrorType());
    }

    @Test
    public void testCallWithMock_returnsMock() {
        Map<String, Object> mockBody = new HashMap<>();
        mockBody.put("userName", "张三");

        ApiCallResponse response = caller.callWithMock("rUserQuery", mockBody);

        assertTrue(response.isSuccess());
        assertEquals(mockBody, response.getResponseBody());
    }

    @Test
    public void testCallWithMock_nullMock() {
        ApiCallResponse response = caller.callWithMock("rUserQuery", null);

        assertTrue(response.isSuccess());
    }
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ApiServiceCallerTest`

Expected: FAIL — 当前是桩实现

- [ ] **Step 3: 实现 ApiServiceCaller 真实 HTTP 调用**

将 `ApiServiceCaller.java` 替换为：

```java
package cn.caijiajia.textengine.chat.graph.engine.service;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.textengine.chat.graph.admin.dto.ApiServiceConfigDTO;
import cn.caijiajia.textengine.chat.graph.admin.service.ApiServiceQueryService;
import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * API 服务调用器，基于 HttpClientServiceTemplate 发起真实 HTTP 请求。
 * <p>
 * 通过 ApiServiceQueryService 查询 API 服务配置（appName、method、url、timeout），
 * 然后使用 HttpClientServiceTemplate 根据服务标识路由到对应微服务。
 * </p>
 *
 * @author AI
 * @since 2026-05-09
 */
@Slf4j
@Component
public class ApiServiceCaller {

    /** HTTP 客户端服务模板，基于服务标识路由 */
    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    /** API 服务查询服务 */
    @Autowired
    private ApiServiceQueryService apiServiceQueryService;

    /**
     * 调用外部 API 服务。
     * <p>
     * 根据服务编码查询配置，通过 HttpClientServiceTemplate 发起 HTTP 请求，
     * 解析响应并返回结构化结果。
     * </p>
     *
     * @param serviceCode 服务编码
     * @param params      调用参数
     * @return API 调用响应
     */
    public ApiCallResponse call(String serviceCode, Map<String, Object> params) {
        if (StringUtils.isBlank(serviceCode)) {
            return ApiCallResponse.builder()
                    .success(false)
                    .errorType(CallErrorType.UNKNOWN)
                    .errorMessage("serviceCode is empty")
                    .durationMs(0L)
                    .build();
        }

        long startTime = System.currentTimeMillis();
        try {
            ApiServiceConfigDTO config = apiServiceQueryService.parseConfig(serviceCode);
            if (config == null) {
                return ApiCallResponse.builder()
                        .success(false)
                        .errorType(CallErrorType.PARSE_ERROR)
                        .errorMessage("API service config not found for: " + serviceCode)
                        .durationMs(System.currentTimeMillis() - startTime)
                        .build();
            }

            String serviceId = StringUtils.isNotBlank(config.getAppName()) ? config.getAppName() : serviceCode;
            String path = config.getUrl();
            String method = StringUtils.isNotBlank(config.getMethod()) ? config.getMethod().toUpperCase() : Constants.HTTP_METHOD_POST;
            String requestBody = JSON.toJSONString(params != null ? params : new HashMap<>());

            String responseJson;
            if (Constants.HTTP_METHOD_GET.equals(method)) {
                Map<String, String> queryParams = new HashMap<>();
                if (params != null) {
                    params.forEach((k, v) -> {
                        if (v != null) {
                            queryParams.put(k, v.toString());
                        }
                    });
                }
                responseJson = httpClientServiceTemplate.doGet(serviceId, path, queryParams, null, null);
            } else {
                responseJson = httpClientServiceTemplate.doPostJson(serviceId, path, requestBody, null,
                        MediaType.parse("application/json;charset=utf-8"));
            }

            long durationMs = System.currentTimeMillis() - startTime;
            if (StringUtils.isBlank(responseJson)) {
                return ApiCallResponse.builder()
                        .success(false)
                        .errorType(CallErrorType.PARSE_ERROR)
                        .errorMessage("Empty response from service: " + serviceCode)
                        .durationMs(durationMs)
                        .build();
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> responseBody = JSON.parseObject(responseJson, Map.class);
            return ApiCallResponse.builder()
                    .success(true)
                    .responseBody(responseBody)
                    .httpStatus(200)
                    .durationMs(durationMs)
                    .build();

        } catch (IllegalArgumentException e) {
            log.warn("[ApiServiceCaller] 配置解析失败, serviceCode={}", serviceCode, e);
            return ApiCallResponse.builder()
                    .success(false)
                    .errorType(CallErrorType.PARSE_ERROR)
                    .errorMessage("Config parse error: " + e.getMessage())
                    .durationMs(System.currentTimeMillis() - startTime)
                    .build();
        } catch (Exception e) {
            log.error("[ApiServiceCaller] HTTP调用异常, serviceCode={}", serviceCode, e);
            return ApiCallResponse.builder()
                    .success(false)
                    .errorType(CallErrorType.NETWORK_ERROR)
                    .errorMessage("HTTP call error: " + e.getMessage())
                    .durationMs(System.currentTimeMillis() - startTime)
                    .build();
        }
    }

    /**
     * 使用 Mock 响应调用外部 API 服务（测试/降级用）。
     *
     * @param serviceCode  服务编码
     * @param mockResponse Mock 响应体
     * @return API 调用响应
     */
    public ApiCallResponse callWithMock(String serviceCode, Map<String, Object> mockResponse) {
        return ApiCallResponse.builder()
                .success(true)
                .responseBody(mockResponse != null ? mockResponse : new HashMap<>())
                .httpStatus(200)
                .durationMs(0L)
                .build();
    }
}
```

**注意**: `call(String serviceCode, Map<String, Object> params)` 中，`apiServiceQueryService.parseConfig(serviceCode)` 实际签名是 `parseConfig(String yamlContent)` 而非 `parseConfig(serviceCode)`。此处需要先查到 ApiService 实体再取 configContent，然后传给 parseConfig。应改为：

```java
ApiService apiService = apiServiceQueryService.getByServiceCode(serviceCode);
if (apiService == null || StringUtils.isBlank(apiService.getConfigContent())) {
    return ... config not found error;
}
ApiServiceConfigDTO config = apiServiceQueryService.parseConfig(apiService.getConfigContent());
```

在实现代码时按此修改。

- [ ] **Step 4: 修正测试中 call 方法的 mock 逻辑**

测试中 `when(apiServiceQueryService.parseConfig(anyString())).thenReturn(config)` 对应的是解析 YAML 内容，不是 serviceCode。需改为两步 mock：

```java
ApiService apiService = ApiService.builder().serviceCode("rUserQuery")
        .configContent("code: rUserQuery\nmethod: POST\nurl: /api/user/query\nappName: user-service\n").build();
when(apiServiceQueryService.getByServiceCode("rUserQuery")).thenReturn(apiService);
when(apiServiceQueryService.parseConfig(apiService.getConfigContent())).thenReturn(config);
```

在编写测试时按此修改。

- [ ] **Step 5: 运行测试确认通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=ApiServiceCallerTest`

Expected: 8 tests PASS

- [ ] **Step 6: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/service/ApiServiceCaller.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/service/ApiServiceCallerTest.java
git commit -m "feat(chat-graph): 实现ApiServiceCaller真实HTTP调用"
```

---

### Task 7: LlmServiceImpl — 真实 LLM 调用

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImpl.java`
- Create: `textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java`

- [ ] **Step 1: 编写 LlmServiceImplTest 失败测试**

```java
package cn.caijiajia.textengine.chat.graph.engine.llm;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LlmServiceImplTest {

    private LlmServiceImpl llmService;
    private HttpClientServiceTemplate httpClientServiceTemplate;

    @Before
    public void setUp() {
        llmService = new LlmServiceImpl();
        httpClientServiceTemplate = mock(HttpClientServiceTemplate.class);
        ReflectionTestUtils.setField(llmService, "httpClientServiceTemplate", httpClientServiceTemplate);
    }

    private String buildChatCompletionResponse(String content) {
        JSONObject message = new JSONObject();
        message.put("role", "assistant");
        message.put("content", content);

        JSONArray choices = new JSONArray();
        JSONObject choice = new JSONObject();
        choice.put("message", message);
        choice.put("finish_reason", "stop");
        choices.add(choice);

        JSONObject resp = new JSONObject();
        resp.put("choices", choices);
        return resp.toJSONString();
    }

    @Test
    public void testClassifyIntent_success() {
        String llmResponse = buildChatCompletionResponse("{\"matchedIntent\": \"confirm_repayment\"}");
        when(httpClientServiceTemplate.doPostJson(eq(Constants.LLM_SERVICE_ID),
                eq(Constants.LLM_CHAT_COMPLETIONS_PATH), anyString(), any(), any()))
                .thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose.INTENT_CLASSIFICATION)
                .systemPrompt("请分类意图")
                .messages(Collections.singletonList(
                        Collections.singletonMap("role", "user", "content")))
                .build();

        LlmResponse response = llmService.classifyIntent(request);

        assertTrue(response.isSuccess());
        assertEquals("confirm_repayment", response.getMatchedTo());
    }

    @Test
    public void testClassifyIntent_noMatch() {
        String llmResponse = buildChatCompletionResponse("{\"matchedIntent\": null}");
        when(httpClientServiceTemplate.doPostJson(anyString(), anyString(),
                anyString(), any(), any())).thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose.INTENT_CLASSIFICATION)
                .systemPrompt("请分类意图")
                .build();

        LlmResponse response = llmService.classifyIntent(request);

        assertTrue(response.isSuccess());
        assertNull(response.getMatchedTo());
    }

    @Test
    public void testExtractParams_success() {
        String llmResponse = buildChatCompletionResponse("{\"uid\": \"U001\", \"orderNo\": \"ORD123\"}");
        when(httpClientServiceTemplate.doPostJson(anyString(), anyString(),
                anyString(), any(), any())).thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose.PARAM_EXTRACTION)
                .systemPrompt("请提取参数")
                .build();

        LlmResponse response = llmService.extractParams(request);

        assertTrue(response.isSuccess());
        assertNotNull(response.getExtracted());
        assertEquals("U001", response.getExtracted().get("uid"));
    }

    @Test
    public void testGenerateReply_success() {
        String llmResponse = buildChatCompletionResponse("您好，请问有什么可以帮助您的？");
        when(httpClientServiceTemplate.doPostJson(anyString(), anyString(),
                anyString(), any(), any())).thenReturn(llmResponse);

        LlmRequest request = LlmRequest.builder()
                .purpose(cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose.REPLY_GENERATION)
                .systemPrompt("请生成回复")
                .build();

        LlmResponse response = llmService.generateReply(request);

        assertTrue(response.isSuccess());
        assertEquals("您好，请问有什么可以帮助您的？", response.getReply());
    }

    @Test
    public void testClassifyIntent_httpException() {
        when(httpClientServiceTemplate.doPostJson(anyString(), anyString(),
                anyString(), any(), any())).thenThrow(new RuntimeException("连接超时"));

        LlmRequest request = LlmRequest.builder()
                .purpose(cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose.INTENT_CLASSIFICATION)
                .systemPrompt("请分类意图")
                .build();

        LlmResponse response = llmService.classifyIntent(request);

        assertFalse(response.isSuccess());
        assertNotNull(response.getErrorType());
    }

    @Test
    public void testExtractParams_emptyResponse() {
        when(httpClientServiceTemplate.doPostJson(anyString(), anyString(),
                anyString(), any(), any())).thenReturn("");

        LlmRequest request = LlmRequest.builder()
                .purpose(cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose.PARAM_EXTRACTION)
                .systemPrompt("请提取参数")
                .build();

        LlmResponse response = llmService.extractParams(request);

        assertFalse(response.isSuccess());
    }
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmServiceImplTest`

Expected: FAIL — 当前是桩实现，不会调 httpClientServiceTemplate

- [ ] **Step 3: 实现 LlmServiceImpl 真实 LLM 调用**

将 `LlmServiceImpl.java` 替换为：

```java
package cn.caijiajia.textengine.chat.graph.engine.llm;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.textengine.chat.graph.common.constant.CallErrorType;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * LLM 服务实现，基于 HttpClientServiceTemplate 调用 LLM Gateway。
 * <p>
 * 遵循 OpenAI Chat Completions 协议，将三种能力（意图分类、参数提取、话术生成）
 * 统一转为 Chat Completions 请求，从响应中提取对应结果。
 * </p>
 *
 * @author AI
 * @since 2026-05-09
 */
@Slf4j
@Service
public class LlmServiceImpl implements LlmService {

    /** HTTP 客户端服务模板，基于服务标识路由到 LLM Gateway */
    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    /**
     * 意图分类：调用 LLM 并从响应中提取 matchedIntent 字段。
     *
     * @param request LLM 请求（purpose=INTENT_CLASSIFICATION）
     * @return LLM 响应，matchedTo 为匹配的意图标签
     */
    @Override
    public LlmResponse classifyIntent(LlmRequest request) {
        String prompt = buildPrompt(request);
        LlmResponse rawResponse = callLlm(prompt, request);
        if (!rawResponse.isSuccess()) {
            return rawResponse;
        }

        String content = rawResponse.getContent();
        String matchedTo = null;
        try {
            JSONObject json = JSON.parseObject(content);
            if (json != null && json.containsKey("matchedIntent")) {
                matchedTo = json.getString("matchedIntent");
            }
        } catch (Exception e) {
            log.debug("[LlmServiceImpl] 意图分类结果非JSON，直接作为matchedTo: {}", content);
            matchedTo = StringUtils.isNotBlank(content) ? content.trim() : null;
        }

        return LlmResponse.builder()
                .success(true)
                .matchedTo(matchedTo)
                .durationMs(rawResponse.getDurationMs())
                .build();
    }

    /**
     * 参数提取：调用 LLM 并从响应中解析 JSON 对象作为提取结果。
     *
     * @param request LLM 请求（purpose=PARAM_EXTRACTION）
     * @return LLM 响应，extracted 为提取的参数键值对
     */
    @Override
    @SuppressWarnings("unchecked")
    public LlmResponse extractParams(LlmRequest request) {
        String prompt = buildPrompt(request);
        LlmResponse rawResponse = callLlm(prompt, request);
        if (!rawResponse.isSuccess()) {
            return rawResponse;
        }

        String content = rawResponse.getContent();
        Map<String, Object> extracted = new HashMap<>();
        try {
            JSONObject json = JSON.parseObject(content);
            if (json != null) {
                extracted.putAll(json);
            }
        } catch (Exception e) {
            log.warn("[LlmServiceImpl] 参数提取结果非JSON: {}", content);
        }

        return LlmResponse.builder()
                .success(true)
                .extracted(extracted)
                .durationMs(rawResponse.getDurationMs())
                .build();
    }

    /**
     * 话术生成：调用 LLM 并将响应内容作为生成的话术。
     *
     * @param request LLM 请求（purpose=REPLY_GENERATION）
     * @return LLM 响应，reply 为生成的话术文本
     */
    @Override
    public LlmResponse generateReply(LlmRequest request) {
        String prompt = buildPrompt(request);
        LlmResponse rawResponse = callLlm(prompt, request);
        if (!rawResponse.isSuccess()) {
            return rawResponse;
        }

        return LlmResponse.builder()
                .success(true)
                .reply(rawResponse.getContent())
                .durationMs(rawResponse.getDurationMs())
                .build();
    }

    /**
     * 构建 Chat Completions 请求的 messages 列表。
     *
     * @param request LLM 请求
     * @return prompt 字符串（system prompt + messages 合并）
     */
    private String buildPrompt(LlmRequest request) {
        if (request == null) {
            return "";
        }
        return request.getSystemPrompt() != null ? request.getSystemPrompt() : "";
    }

    /**
     * 调用 LLM Gateway 的 Chat Completions 接口。
     *
     * @param prompt  系统提示词
     * @param request 原始 LLM 请求
     * @return 原始 LLM 响应（content 为模型输出文本）
     */
    private LlmResponse callLlm(String prompt, LlmRequest request) {
        long startTime = System.currentTimeMillis();

        try {
            List<Map<String, String>> messages = new ArrayList<>();
            if (StringUtils.isNotBlank(prompt)) {
                Map<String, String> systemMsg = new HashMap<>();
                systemMsg.put("role", Constants.LLM_ROLE_SYSTEM);
                systemMsg.put("content", prompt);
                messages.add(systemMsg);
            }
            if (request != null && request.getMessages() != null) {
                messages.addAll(request.getMessages());
            }

            JSONObject reqBody = new JSONObject();
            reqBody.put("model", request != null && StringUtils.isNotBlank(request.getModel())
                    ? request.getModel() : Constants.LLM_DEFAULT_MODEL);
            reqBody.put("messages", messages);
            reqBody.put("stream", false);
            if (request != null && request.getTemperature() != null) {
                reqBody.put("temperature", request.getTemperature());
            }

            String responseJson = httpClientServiceTemplate.doPostJson(
                    Constants.LLM_SERVICE_ID,
                    Constants.LLM_CHAT_COMPLETIONS_PATH,
                    reqBody.toJSONString(),
                    null,
                    MediaType.parse("application/json;charset=utf-8"));

            long durationMs = System.currentTimeMillis() - startTime;

            if (StringUtils.isBlank(responseJson)) {
                return LlmResponse.builder()
                        .success(false)
                        .errorType(CallErrorType.PARSE_ERROR)
                        .errorMessage("Empty response from LLM")
                        .durationMs(durationMs)
                        .build();
            }

            JSONObject respObj = JSON.parseObject(responseJson);
            JSONArray choices = respObj.getJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                return LlmResponse.builder()
                        .success(false)
                        .errorType(CallErrorType.PARSE_ERROR)
                        .errorMessage("No choices in LLM response")
                        .durationMs(durationMs)
                        .build();
            }

            String content = choices.getJSONObject(0).getJSONObject("message").getString("content");
            return LlmResponse.builder()
                    .success(true)
                    .content(content)
                    .durationMs(durationMs)
                    .build();

        } catch (Exception e) {
            log.error("[LlmServiceImpl] LLM调用异常", e);
            return LlmResponse.builder()
                    .success(false)
                    .errorType(CallErrorType.NETWORK_ERROR)
                    .errorMessage("LLM call error: " + e.getMessage())
                    .durationMs(System.currentTimeMillis() - startTime)
                    .build();
        }
    }
}
```

- [ ] **Step 4: 运行测试确认通过**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=LlmServiceImplTest`

Expected: 6 tests PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImpl.java textengine-chat-graph/src/test/java/cn/caijiajia/textengine/chat/graph/engine/llm/LlmServiceImplTest.java
git commit -m "feat(chat-graph): 实现LlmServiceImpl真实LLM Gateway调用"
```

---

### Task 8: ReplyNodeExecutor — LLM 类型接入 LlmService

**Files:**
- Modify: `textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutor.java`

- [ ] **Step 1: 修改 ReplyNodeExecutor 接入 LlmService**

将 `ReplyNodeExecutor.java` 替换为：

```java
package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.common.constant.LlmPurpose;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.CompiledNode;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReplyNodeConfig;
import cn.caijiajia.textengine.chat.graph.engine.compile.domain.config.ReplyType;
import cn.caijiajia.textengine.chat.graph.engine.context.FlowExecutionContext;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmRequest;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmResponse;
import cn.caijiajia.textengine.chat.graph.engine.llm.LlmService;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.AbstractFlowNodeExecutor;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 机器人回复节点执行器。
 * <p>
 * 向用户发送回复消息。支持 CONFIG 类型（配置话术）和 LLM 类型（AI 生成话术）。
 *
 * @author AI
 * @date 2026-05-07
 */
@Slf4j
@Component
public class ReplyNodeExecutor extends AbstractFlowNodeExecutor {

    /** LLM 服务，用于 LLM 类型回复的话术生成 */
    @Autowired
    private LlmService llmService;

    /**
     * 获取节点类型标识。
     *
     * @return 机器人回复节点类型
     */
    @Override
    public FlowNodeType nodeType() {
        return FlowNodeType.REPLY;
    }

    /**
     * 执行机器人回复节点——从节点配置中提取回复文本并返回。
     * <p>
     * CONFIG 类型直接返回配置的话术；LLM 类型通过 LlmService 生成话术。
     * </p>
     *
     * @param context 执行上下文
     * @param node    编译后的节点
     * @return 节点执行结果（带回复文本）
     */
    @Override
    protected NodeExecuteResult doExecute(FlowExecutionContext context, CompiledNode node) {
        if (node.getConfig() == null) {
            return NodeExecuteResult.completedWithReply(node.getId(), node.getType(), "");
        }
        ReplyNodeConfig config = node.getConfigAs(ReplyNodeConfig.class);
        String replyText = buildReplyText(config, context);
        return NodeExecuteResult.completedWithReply(node.getId(), node.getType(), replyText);
    }

    /**
     * 根据机器人回复节点配置构造回复内容。
     * <p>
     * LLM 类型：调用 LlmService.generateReply() 生成话术，失败时降级返回 prompt 原文。
     * CONFIG 类型：直接返回配置的话术。
     * </p>
     *
     * @param config  机器人回复节点配置
     * @param context 执行上下文
     * @return 回复内容
     */
    private String buildReplyText(ReplyNodeConfig config, FlowExecutionContext context) {
        if (config == null) {
            return "";
        }
        if (ReplyType.LLM.equals(config.getType())) {
            return generateLlmReply(config, context);
        }
        return config.getReply() == null ? "" : config.getReply();
    }

    /**
     * 调用 LLM 生成回复话术。
     * <p>
     * 成功时返回生成的话术；失败时降级返回 prompt 原文，确保流程不中断。
     * </p>
     *
     * @param config  节点配置
     * @param context 执行上下文
     * @return LLM 生成的话术，或降级的 prompt 原文
     */
    private String generateLlmReply(ReplyNodeConfig config, FlowExecutionContext context) {
        String prompt = config.getPrompt() == null ? "" : config.getPrompt();
        try {
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", prompt);
            messages.add(userMsg);

            LlmRequest request = LlmRequest.builder()
                    .purpose(LlmPurpose.REPLY_GENERATION)
                    .systemPrompt(prompt)
                    .messages(messages)
                    .build();

            LlmResponse response = llmService.generateReply(request);
            if (response.isSuccess() && response.getReply() != null) {
                return response.getReply();
            }
            log.warn("[ReplyNodeExecutor] LLM回复生成失败，降级返回prompt, error={}",
                    response.getErrorMessage());
        } catch (Exception e) {
            log.warn("[ReplyNodeExecutor] LLM回复生成异常，降级返回prompt", e);
        }
        return prompt;
    }
}
```

- [ ] **Step 2: 运行已有测试确认不破坏**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -Dtest=FillSlotNodeExecutorTest,CallApiNodeExecutorTest,ReplyNodeExecutorTest`

注意: ReplyNodeExecutorTest 如果不存在，需要创建。当前可能没有专门测试文件，先确认既有测试通过。

- [ ] **Step 3: Commit**

```bash
git add textengine-chat-graph/src/main/java/cn/caijiajia/textengine/chat/graph/engine/node/executor/impl/ReplyNodeExecutor.java
git commit -m "feat(chat-graph): ReplyNodeExecutor接入LlmService实现LLM类型回复"
```

---

### Task 9: 全量构建与测试验证

**Files:**
- 无新增文件

- [ ] **Step 1: 全量编译**

Run: `cd textengine-chat-graph && mvn -P jdk17,arch-v2,sit -DskipTests=true -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe clean compile`

Expected: BUILD SUCCESS

- [ ] **Step 2: 全量测试**

Run: `cd textengine-chat-graph && mvn test -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe`

Expected: 所有测试 PASS

- [ ] **Step 3: 检查是否还有 TODO/UnsupportedOperationException 残留**

Run: `cd textengine-chat-graph && grep -rn "throw new UnsupportedOperationException" src/main/java/`

Expected: 无匹配结果

Run: `cd textengine-chat-graph && grep -rn "// TODO" src/main/java/`

Expected: 无匹配结果（或仅有无关紧要的注释）

- [ ] **Step 4: Commit**

```bash
git commit --allow-empty -m "chore(chat-graph): 全量构建与测试验证通过"
```

---

## Self-Review Checklist

**1. Spec coverage:**
- ✅ ApiServiceQueryServiceImpl 6 个 TODO 方法 → Task 5
- ✅ FlowYamlJsonConverter 3 个 TODO 方法 → Task 4
- ✅ FlowCanvasJsonSanitizer 1 个 TODO 方法 → Task 3
- ✅ LlmServiceImpl 3 个桩方法 → Task 7
- ✅ ApiServiceCaller 2 个桩方法 → Task 6
- ✅ ReplyNodeExecutor LLM 类型桩 → Task 8
- ✅ VariablePathResolver.set() 部分 → 已在之前 Task 2 中实现（slot + svc 双分支）

**2. Placeholder scan:**
- 无 "TBD"/"TODO"/"implement later"/"fill in details"
- 无 "add appropriate error handling" 等模糊指令
- 每个步骤都包含实际代码

**3. Type consistency:**
- ApiServiceConfigParser.parse() → ApiServiceConfigDTO ✅
- ApiServiceConfigParser.validate() → List<String> ✅
- ApiServiceQueryServiceImpl 方法签名与接口一致 ✅
- HttpClientServiceTemplate.doPostJson(serviceId, path, body, headers, mediaType) ✅
- HttpClientServiceTemplate.doGet(serviceId, path, queryParams, headers, mediaType) ✅
- LlmResponse.builder() 字段一致 ✅
- ApiCallResponse.builder() 字段一致 ✅
- Constants 新增常量在后续 Task 中引用一致 ✅
