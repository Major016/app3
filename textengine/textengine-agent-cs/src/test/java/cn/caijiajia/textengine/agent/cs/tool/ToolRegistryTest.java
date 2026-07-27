package cn.caijiajia.textengine.agent.cs.tool;

import com.alibaba.fastjson.JSON;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ToolRegistry 单元测试
 *
 * <p>测试工具注册、查询和执行功能</p>
 * <p>注：本测试使用真实的 AnnoToolCaller 和 ConfigToolCaller 实例</p>
 */
@Slf4j
public class ToolRegistryTest {

    private ToolRegistry toolRegistry;
    private AnnoToolCaller annoToolCaller;
    private ConfigToolCaller configToolCaller;

    /**
     * 测试工具类
     */
    static class TestTools {
        @Tool("测试工具：返回问候语")
        public String greet(String name) {
            return "Hello, " + name + "!";
        }

        @Tool("测试工具：计算两数之和")
        public String add(int a, int b) {
            return String.valueOf(a + b);
        }

        @Tool("测试工具：获取用户信息")
        public String getUserInfo(String userId) {
            Map<String, Object> user = new HashMap<>();
            user.put("userId", userId);
            user.put("name", "Test User");
            user.put("email", "test@example.com");
            return JSON.toJSONString(user);
        }
    }

    @BeforeEach
    public void setUp() {
        // 创建真实的 Caller 实例
        annoToolCaller = new AnnoToolCaller();
        configToolCaller = new ConfigToolCaller();

        // 创建 ToolRegistry 并注入 Caller
        toolRegistry = new ToolRegistry(annoToolCaller, configToolCaller);
        toolRegistry.init();
    }

    @Test
    public void testRegisterToolProvider() {
        // 注册工具提供者
        TestTools tools = new TestTools();
        toolRegistry.register(tools);

        // 验证工具数量
        assertEquals(3, toolRegistry.getToolCount(), "应该注册3个工具");

        // 验证工具名称
        List<String> toolNames = toolRegistry.getAllToolNames();
        assertTrue(toolNames.contains("greet"), "应该包含 greet 工具");
        assertTrue(toolNames.contains("add"), "应该包含 add 工具");
        assertTrue(toolNames.contains("getUserInfo"), "应该包含 getUserInfo 工具");

        log.info("✓ 工具注册测试通过");
    }

    @Test
    public void testGetToolSpec() {
        TestTools tools = new TestTools();
        toolRegistry.register(tools);

        // 获取工具规范
        ToolSpecification spec = toolRegistry.getToolSpec("greet");
        assertNotNull(spec, "应该能获取到 greet 工具的规范");
        assertEquals("greet", spec.name(), "工具名称应该是 greet");
        assertTrue(spec.description().contains("问候语"), "描述应该包含'问候语'");

        log.info("✓ 获取工具规范测试通过");
    }

    @Test
    public void testGetAllToolSpecs() {
        TestTools tools = new TestTools();
        toolRegistry.register(tools);

        // 获取所有工具规范
        List<ToolSpecification> specs = toolRegistry.getAllToolSpecs();
        assertEquals(3, specs.size(), "应该有3个工具规范");

        // 验证每个规范都有名称和描述
        for (ToolSpecification spec : specs) {
            assertNotNull(spec.name(), "工具名称不应为空");
            assertNotNull(spec.description(), "工具描述不应为空");
            log.info("工具: name={}, description={}", spec.name(), spec.description());
        }

        log.info("✓ 获取所有工具规范测试通过");
    }

    @Test
    public void testGetToolSpecsByNames() {
        TestTools tools = new TestTools();
        toolRegistry.register(tools);

        // 按名称过滤工具
        List<String> filterNames = List.of("greet", "add");
        List<ToolSpecification> specs = toolRegistry.getToolSpecs(filterNames);

        assertEquals(2, specs.size(), "应该返回2个工具规范");
        assertTrue(specs.stream().anyMatch(s -> s.name().equals("greet")), "应该包含 greet");
        assertTrue(specs.stream().anyMatch(s -> s.name().equals("add")), "应该包含 add");

        log.info("✓ 按名称过滤工具测试通过");
    }

    @Test
    public void testExecuteTool() {
        TestTools tools = new TestTools();
        toolRegistry.register(tools);

        // 构造工具执行请求
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("name", "World");

        ToolExecutionRequest request = ToolExecutionRequest.builder()
                .name("greet")
                .arguments(JSON.toJSONString(arguments))
                .build();

        // 执行工具
        String result = toolRegistry.executeTool(request);

        assertNotNull(result, "执行结果不应为空");
        assertEquals("Hello, World!", result, "应该返回正确的问候语");

        log.info("✓ 工具执行测试通过: result={}", result);
    }

    @Test
    public void testExecuteToolWithMultipleParameters() {
        TestTools tools = new TestTools();
        toolRegistry.register(tools);

        // 构造工具执行请求（多个参数）
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("a", 10);
        arguments.put("b", 20);

        ToolExecutionRequest request = ToolExecutionRequest.builder()
                .name("add")
                .arguments(JSON.toJSONString(arguments))
                .build();

        // 执行工具
        String result = toolRegistry.executeTool(request);

        assertNotNull(result, "执行结果不应为空");
        assertEquals("30", result, "应该返回正确的计算结果");

        log.info("✓ 多参数工具执行测试通过: result={}", result);
    }

    @Test
    public void testExecuteToolWithJsonResult() {
        TestTools tools = new TestTools();
        toolRegistry.register(tools);

        // 构造工具执行请求
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("userId", "user123");

        ToolExecutionRequest request = ToolExecutionRequest.builder()
                .name("getUserInfo")
                .arguments(JSON.toJSONString(arguments))
                .build();

        // 执行工具
        String result = toolRegistry.executeTool(request);

        assertNotNull(result, "执行结果不应为空");
        assertTrue(result.contains("user123"), "结果应该包含 userId");
        assertTrue(result.contains("Test User"), "结果应该包含用户名");

        log.info("✓ JSON 结果工具执行测试通过: result={}", result);
    }

    @Test
    public void testExecuteNonExistentTool() {
        TestTools tools = new TestTools();
        toolRegistry.register(tools);

        // 构造不存在的工具请求
        ToolExecutionRequest request = ToolExecutionRequest.builder()
                .name("nonExistentTool")
                .arguments("{}")
                .build();

        // 执行不存在的工具应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            toolRegistry.executeTool(request);
        }, "执行不存在的工具应该抛出 IllegalArgumentException");

        log.info("✓ 执行不存在的工具测试通过");
    }

    @Test
    public void testExists() {
        TestTools tools = new TestTools();
        toolRegistry.register(tools);

        assertTrue(toolRegistry.exists("greet"), "greet 工具应该存在");
        assertTrue(toolRegistry.exists("add"), "add 工具应该存在");
        assertFalse(toolRegistry.exists("nonExistent"), "不存在的工具应该返回 false");

        log.info("✓ 工具存在性检查测试通过");
    }

    @Test
    public void testUnregister() {
        TestTools tools = new TestTools();
        toolRegistry.register(tools);

        assertEquals(3, toolRegistry.getToolCount(), "初始应该有3个工具");

        // 注销一个工具
        boolean result = toolRegistry.unregister("greet");
        assertTrue(result, "注销应该成功");
        assertEquals(2, toolRegistry.getToolCount(), "注销后应该剩2个工具");
        assertFalse(toolRegistry.exists("greet"), "greet 工具应该不存在了");

        // 注销不存在的工具
        result = toolRegistry.unregister("nonExistent");
        assertFalse(result, "注销不存在的工具应该返回 false");

        log.info("✓ 工具注销测试通过");
    }

    @Test
    public void testClear() {
        TestTools tools = new TestTools();
        toolRegistry.register(tools);

        assertEquals(3, toolRegistry.getToolCount(), "初始应该有3个工具");

        // 清空所有工具
        toolRegistry.clear();
        assertEquals(0, toolRegistry.getToolCount(), "清空后应该没有工具");
        assertTrue(toolRegistry.getAllToolNames().isEmpty(), "工具名称列表应该为空");

        log.info("✓ 清空工具测试通过");
    }

    @Test
    public void testRegisterMultipleProviders() {
        // 注册多个工具提供者
        TestTools tools1 = new TestTools();
        TestTools tools2 = new TestTools();

        toolRegistry.register(tools1);
        toolRegistry.register(tools2);

        // 第二次注册应该覆盖第一次
        assertEquals(3, toolRegistry.getToolCount(), "应该有3个工具（被覆盖）");

        log.info("✓ 注册多个提供者测试通过");
    }

    @Test
    public void testRegisterNull() {
        // 注册 null 应该被忽略
        toolRegistry.register(null);
        assertEquals(0, toolRegistry.getToolCount(), "注册 null 后工具数量应该为0");

        log.info("✓ 注册 null 测试通过");
    }

    @Test
    public void testRegisterEmptyProvider() {
        // 注册没有 @Tool 方法的对象
        Object emptyProvider = new Object();
        toolRegistry.register(emptyProvider);

        assertEquals(0, toolRegistry.getToolCount(), "注册空提供者后工具数量应该为0");

        log.info("✓ 注册空提供者测试通过");
    }
}
