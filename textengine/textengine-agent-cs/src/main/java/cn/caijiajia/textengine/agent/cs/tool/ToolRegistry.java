package cn.caijiajia.textengine.agent.cs.tool;

import cn.caijiajia.textengine.agent.cs.config.CsAgentProperties;
import com.alibaba.fastjson.JSON;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.agent.tool.ToolSpecifications;
import dev.langchain4j.model.chat.request.json.JsonArraySchema;
import dev.langchain4j.model.chat.request.json.JsonBooleanSchema;
import dev.langchain4j.model.chat.request.json.JsonIntegerSchema;
import dev.langchain4j.model.chat.request.json.JsonNumberSchema;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.chat.request.json.JsonSchemaElement;
import dev.langchain4j.model.chat.request.json.JsonStringSchema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 工具注册中心
 *
 * <p>基于 Langchain4j 的 Tool 机制实现</p>
 * <p>负责管理所有可用的工具，提供工具查询和执行能力</p>
 *
 * <p>支持两种工具注册方式，统一存储在 tools Map 中，通过 ToolEntry 的 toolType 枚举区分：</p>
 * <ul>
 *   <li>ANNOTATION → 注解工具，委托给 AnnoToolCaller 执行</li>
 *   <li>CONFIGURATION → 动态配置工具，委托给 ConfigToolCaller 执行</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-05
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolRegistry {

    private final AnnoToolCaller annotatedToolCaller;
    private final ConfigToolCaller configToolCaller;

    /**
     * 工具存储
     * Key: 工具名称
     * Value: ToolEntry
     */
    private final Map<String, ToolEntry> tools = new ConcurrentHashMap<>();

    /**
     * 初始化
     */
    @PostConstruct
    public void init() {
        log.info("ToolRegistry 初始化完成");
    }

    /**
     * 注册工具提供者（注解方式）
     *
     * <p>扫描 toolProvider 对象中所有 @Tool 方法，生成 ToolSpecification 并注册</p>
     *
     * <p>注册流程：</p>
     * <ol>
     *   <li>使用 Langchain4j 的 ToolSpecifications.toolSpecificationsFrom() 提取工具元数据</li>
     *   <li>通过反射扫描 toolProvider 的所有方法，找到标注了 @Tool 的方法</li>
     *   <li>构建工具名称到 Method 的映射（工具名称默认是方法名，可通过 @Tool.name() 指定）</li>
     *   <li>为每个工具创建 ToolEntry，存储 ToolSpecification、toolProvider 和 Method</li>
     *   <li>将 ToolEntry 存入 tools Map，Key 为工具名称</li>
     * </ol>
     *
     * @param toolProvider 包含 @Tool 方法的对象（通常是 Spring Bean）
     */
    public void register(Object toolProvider) {
        if (toolProvider == null) {
            log.warn("尝试注册 null toolProvider，忽略");
            return;
        }

        try {
            // 1. 使用 Langchain4j 提取 ToolSpecification
            List<ToolSpecification> specs = ToolSpecifications.toolSpecificationsFrom(toolProvider);

            if (specs.isEmpty()) {
                log.warn("toolProvider 中没有 @Tool 方法: class={}", toolProvider.getClass().getName());
                return;
            }

            // 2. 构建方法映射（工具名称 -> Method）
            Map<String, Method> methodMap = new HashMap<>();
            for (Method method : toolProvider.getClass().getDeclaredMethods()) {
                Tool toolAnnotation = method.getAnnotation(Tool.class);
                if (toolAnnotation != null) {
                    // 工具名称：优先使用 @Tool.name()，否则使用方法名
                    String toolName = toolAnnotation.name();
                    if (toolName == null || toolName.isEmpty()) {
                        toolName = method.getName();
                    }
                    // 设置可访问（支持 private 方法）
                    method.setAccessible(true);
                    methodMap.put(toolName, method);
                }
            }

            // 3. 注册每个工具
            for (ToolSpecification spec : specs) {
                String toolName = spec.name();
                Method method = methodMap.get(toolName);

                if (method == null) {
                    log.error("无法找到工具对应的方法: toolName={}", toolName);
                    continue;
                }

                // 创建 ToolEntry
                ToolEntry entry = new ToolEntry();
                entry.setToolType(ToolType.ANNOTATION);
                entry.setSpecification(spec);
                entry.setToolProvider(toolProvider);
                entry.setMethod(method);

                tools.put(toolName, entry);

                log.info("注册工具成功: name={}, provider={}", toolName, toolProvider.getClass().getSimpleName());
            }

            log.info("注册 toolProvider 完成: class={}, toolCount={}",
                    toolProvider.getClass().getSimpleName(), specs.size());

        } catch (Exception e) {
            log.error("注册 toolProvider 失败: class={}", toolProvider.getClass().getName(), e);
        }
    }

    /**
     * 批量注册工具提供者
     *
     * @param toolProviders 工具提供者列表
     */
    public void registerAll(List<Object> toolProviders) {
        if (toolProviders == null || toolProviders.isEmpty()) {
            return;
        }
        toolProviders.forEach(this::register);
    }

    /**
     * 注册动态配置工具（JSON 声明式）
     *
     * @param spec    工具规范（传给 LLM 的元数据）
     * @param toolDef 工具定义（包含 HTTP 配置、fixedParams、fixedUrlParams 等）
     */
    public void registerApiTool(ToolSpecification spec, CsAgentProperties.ToolDef toolDef) {
        String toolName = spec.name();

        ToolEntry entry = new ToolEntry();
        entry.setToolType(ToolType.CONFIGURATION);
        entry.setSpecification(spec);
        entry.setApiToolDef(toolDef);

        tools.put(toolName, entry);
        log.info("注册动态配置工具成功: name={}, path={}", toolName, toolDef.getHttp().getPath());
    }

    /**
     * 从 ToolsConfig 加载动态配置工具定义列表
     *
     * <p>从 {@link CsAgentProperties.ToolsConfig} 读取工具配置，
     * 解析 JSON 格式的工具定义列表。</p>
     *
     * @param toolsConfig 工具配置（来自 CsAgentProperties）
     * @return ToolDef 列表
     */
    public List<CsAgentProperties.ToolDef> loadApiToolConfig(CsAgentProperties.ToolsConfig toolsConfig) {
        // 解析 JSON 格式的工具定义列表
        String definitions = toolsConfig.getDefinitions();
        if (StringUtils.isBlank(definitions)) {
            log.info("动态配置工具定义列表为空");
            return new ArrayList<>();
        }

        try {
            List<CsAgentProperties.ToolDef> toolDefs = JSON.parseArray(definitions, CsAgentProperties.ToolDef.class);
            List<CsAgentProperties.ToolDef> result = toolDefs != null ? toolDefs : new ArrayList<>();

            log.info("动态配置工具配置加载成功: toolCount={}", result.size());
            return result;
        } catch (Exception e) {
            log.error("解析动态配置工具定义 JSON 失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 将 ToolDef 转换为 Langchain4j ToolSpecification
     *
     * <p>构建 JSON Schema 参数定义，fixedParams/fixedUrlParams 不暴露给 LLM</p>
     *
     * @param def 工具定义
     * @return Langchain4j ToolSpecification
     */
    public ToolSpecification toToolSpecification(CsAgentProperties.ToolDef def) {
        JsonObjectSchema.Builder schemaBuilder = JsonObjectSchema.builder();
        List<String> requiredFields = new ArrayList<>();

        if (def.getParams() != null) {
            for (CsAgentProperties.ParamDef param : def.getParams()) {
                JsonSchemaElement element = mapToJsonSchema(param);
                schemaBuilder.addProperty(param.getName(), element);

                if (param.isRequired()) {
                    requiredFields.add(param.getName());
                }
            }
        }

        if (!requiredFields.isEmpty()) {
            schemaBuilder.required(requiredFields);
        }

        return ToolSpecification.builder()
                .name(def.getName())
                .description(def.getDescription())
                .parameters(schemaBuilder.build())
                .build();
    }

    /**
     * 将 ParamDef 映射为 Langchain4j JSON Schema 元素
     *
     * @param param 参数定义
     * @return JsonSchemaElement
     */
    private JsonSchemaElement mapToJsonSchema(CsAgentProperties.ParamDef param) {
        String type = param.getType() != null ? param.getType().toLowerCase() : "string";
        String desc = param.getDescription();

        // 处理 array<T> 泛型语法，如 array<string>、array<integer>
        if (type.startsWith("array<") && type.endsWith(">")) {
            String itemType = type.substring(6, type.length() - 1).trim();
            return JsonArraySchema.builder()
                    .description(desc)
                    .items(mapItemType(itemType))
                    .build();
        }

        return switch (type) {
            case "integer" -> JsonIntegerSchema.builder().description(desc).build();
            case "number" -> JsonNumberSchema.builder().description(desc).build();
            case "boolean" -> JsonBooleanSchema.builder().description(desc).build();
            case "array" -> JsonArraySchema.builder()
                    .description(desc)
                    .items(new JsonStringSchema())
                    .build();
            case "object" -> JsonObjectSchema.builder().description(desc).build();
            default -> JsonStringSchema.builder().description(desc).build();
        };
    }

    /**
     * 将 array 泛型中的元素类型映射为 JsonSchemaElement
     *
     * @param itemType 元素类型（如 string、integer、number、boolean）
     * @return JsonSchemaElement
     */
    private JsonSchemaElement mapItemType(String itemType) {
        return switch (itemType) {
            case "integer" -> new JsonIntegerSchema();
            case "number" -> new JsonNumberSchema();
            case "boolean" -> new JsonBooleanSchema();
            default -> new JsonStringSchema();
        };
    }

    /**
     * 获取所有 ToolSpecification
     *
     * <p>用于传给 LLM，告诉 LLM 有哪些工具可用</p>
     *
     * @return ToolSpecification 列表
     */
    public List<ToolSpecification> getAllToolSpecs() {
        return tools.values().stream()
                .map(entry -> entry.specification)
                .collect(Collectors.toList());
    }

    /**
     * 根据工具名称列表获取 ToolSpecification
     *
     * <p>用于过滤工具，例如根据 SKILL 限制可用工具</p>
     *
     * @param toolNames 工具名称列表
     * @return ToolSpecification 列表
     */
    public List<ToolSpecification> getToolSpecs(List<String> toolNames) {
        if (toolNames == null || toolNames.isEmpty()) {
            return List.of();
        }
        return toolNames.stream()
                .map(tools::get)
                .filter(entry -> entry != null)
                .map(entry -> entry.specification)
                .collect(Collectors.toList());
    }

    /**
     * 执行工具
     *
     * <p>根据 ToolEntry 中的 toolType 枚举判断工具类型，委托给对应的 Caller 执行</p>
     *
     * @param request 工具执行请求（LLM 返回的）
     * @return 工具执行结果（String 格式）
     * @throws IllegalArgumentException 如果工具不存在
     * @throws RuntimeException         如果工具执行失败
     */
    public String executeTool(ToolExecutionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("ToolExecutionRequest 不能为 null");
        }

        String toolName = request.name();
        ToolEntry entry = tools.get(toolName);

        if (entry == null) {
            throw new IllegalArgumentException("工具不存在: " + toolName);
        }

        // 根据 toolType 枚举委托给对应的 Caller
        return switch (entry.toolType) {
            case ANNOTATION -> annotatedToolCaller.execute(
                    toolName,
                    entry.toolProvider,
                    entry.method,
                    request
            );
            case CONFIGURATION -> configToolCaller.execute(
                    toolName,
                    entry.apiToolDef,
                    request
            );
        };
    }

    /**
     * 获取工具数量
     *
     * @return 工具数量
     */
    public int getToolCount() {
        return tools.size();
    }

    /**
     * 检查工具是否存在
     *
     * @param toolName 工具名称
     * @return 是否存在
     */
    public boolean exists(String toolName) {
        return toolName != null && tools.containsKey(toolName);
    }

    /**
     * 获取工具 ToolSpecification
     *
     * @param toolName 工具名称
     * @return ToolSpecification，不存在返回 null
     */
    public ToolSpecification getToolSpec(String toolName) {
        ToolEntry entry = tools.get(toolName);
        return entry != null ? entry.specification : null;
    }

    /**
     * 获取所有工具名称
     *
     * @return 工具名称列表
     */
    public List<String> getAllToolNames() {
        return List.copyOf(tools.keySet());
    }

    /**
     * 注销工具
     *
     * @param toolName 工具名称
     * @return 是否注销成功
     */
    public boolean unregister(String toolName) {
        return tools.remove(toolName) != null;
    }

    /**
     * 清空所有工具
     */
    public void clear() {
        tools.clear();
    }

    /**
     * 工具类型枚举
     */
    @Getter
    @AllArgsConstructor
    public enum ToolType {

        /**
         * 注解工具（@Tool 方式），通过反射调用
         */
        ANNOTATION("注解工具"),

        /**
         * 动态配置工具（YAML 声明式），通过 HttpClientServiceTemplate 发起 HTTP 请求
         */
        CONFIGURATION("动态配置工具");

        private final String description;
    }

    /**
     * 统一工具条目
     *
     * <p>注解工具和动态配置工具共用同一个 ToolEntry，通过 toolType 枚举区分：</p>
     * <ul>
     *   <li>ANNOTATION：设置 toolProvider + method</li>
     *   <li>CONFIGURATION：设置 apiToolDef</li>
     * </ul>
     */
    @Data
    private static class ToolEntry {

        /**
         * 工具类型
         */
        private ToolType toolType;

        /**
         * 工具规范（元数据）
         * 包含工具名称、描述、参数 JSON Schema
         */
        private ToolSpecification specification;

        // ---- 注解工具字段 ----

        /**
         * 工具提供者（包含 @Tool 方法的对象）
         * 用于反射调用时的 target 对象
         */
        private Object toolProvider;

        /**
         * 工具方法（@Tool 标注的方法）
         * 用于反射调用
         */
        private Method method;

        // ---- 动态配置工具字段 ----

        /**
         * 工具定义（包含 HTTP 配置、fixedParams、fixedUrlParams 等），动态配置工具时有值
         */
        private CsAgentProperties.ToolDef apiToolDef;
    }
}
