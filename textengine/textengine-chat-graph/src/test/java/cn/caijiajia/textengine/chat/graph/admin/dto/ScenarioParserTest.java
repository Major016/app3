package cn.caijiajia.textengine.chat.graph.admin.dto;

import cn.caijiajia.textengine.chat.graph.admin.parse.result.ParseResult;
import cn.caijiajia.textengine.chat.graph.admin.parse.ScenarioParser;
import cn.caijiajia.textengine.chat.graph.admin.dto.ScenarioDTO;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * ScenarioParser 单元测试。
 * <p>
 * 测试范围：YAML 解析、转换、组装功能。
 *
 * @author wuyongle
 * @date 2026-05-14
 */
public class ScenarioParserTest {

    // ==================== parse 测试 ====================

    /**
     * 测试解析空内容返回空列表。
     */
    @Test
    public void testParseEmptyContent() {
        ParseResult<List<ScenarioDTO>> result = ScenarioParser.parse("");
        assertTrue(result.getData().isEmpty());
        assertTrue(result.isValid());

        result = ScenarioParser.parse(null);
        assertTrue(result.getData().isEmpty());
        assertTrue(result.isValid());

        result = ScenarioParser.parse("   ");
        assertTrue(result.getData().isEmpty());
        assertTrue(result.isValid());
    }

    /**
     * 测试解析单个场景。
     */
    @Test
    public void testParseSingleScenario() {
        String yaml = "- name: 场景A\n" +
                "  desc: 测试场景描述\n" +
                "  default: true";

        ParseResult<List<ScenarioDTO>> result = ScenarioParser.parse(yaml);

        assertTrue(result.isValid());
        assertEquals(1, result.getData().size());
        ScenarioDTO scenario = result.getData().get(0);
        assertEquals("场景A", scenario.getName());
        assertEquals("测试场景描述", scenario.getDesc());
        assertTrue(scenario.getIsDefault());
    }

    /**
     * 测试解析多个场景。
     */
    @Test
    public void testParseMultipleScenarios() {
        String yaml = "- name: 场景A\n" +
                "  default: true\n" +
                "- name: 场景B\n" +
                "  desc: 第二个场景";

        ParseResult<List<ScenarioDTO>> result = ScenarioParser.parse(yaml);

        assertTrue(result.isValid());
        assertEquals(2, result.getData().size());
        assertEquals("场景A", result.getData().get(0).getName());
        assertTrue(result.getData().get(0).getIsDefault());
        assertEquals("场景B", result.getData().get(1).getName());
        assertEquals("第二个场景", result.getData().get(1).getDesc());
    }

    /**
     * 测试解析包含消息的场景。
     */
    @Test
    public void testParseScenarioWithMessages() {
        String yaml = "- name: 带消息场景\n" +
                "  messages:\n" +
                "    - role: user\n" +
                "      content: 你好\n" +
                "    - role: assistant\n" +
                "      content: 你好，有什么可以帮助您？";

        ParseResult<List<ScenarioDTO>> result = ScenarioParser.parse(yaml);

        assertTrue(result.isValid());
        assertEquals(1, result.getData().size());
        ScenarioDTO scenario = result.getData().get(0);
        assertNotNull(scenario.getMessages());
        assertEquals(2, scenario.getMessages().size());
        assertEquals("user", scenario.getMessages().get(0).getRole());
        assertEquals("你好", scenario.getMessages().get(0).getContent());
        assertEquals("assistant", scenario.getMessages().get(1).getRole());
    }

    /**
     * 测试解析包含 vendorParams 和 startInputs 的场景。
     */
    @Test
    public void testParseScenarioWithParams() {
        String yaml = "- name: 带参数场景\n" +
                "  vendorParams:\n" +
                "    key1: value1\n" +
                "  startInputs:\n" +
                "    input1: test";

        ParseResult<List<ScenarioDTO>> result = ScenarioParser.parse(yaml);

        assertTrue(result.isValid());
        assertEquals(1, result.getData().size());
        ScenarioDTO scenario = result.getData().get(0);
        assertNotNull(scenario.getVendorParams());
        assertEquals("value1", scenario.getVendorParams().get("key1"));
        assertNotNull(scenario.getStartInputs());
        assertEquals("test", scenario.getStartInputs().get("input1"));
    }

    /**
     * 测试解析包含 mocks 的场景。
     */
    @Test
    public void testParseScenarioWithMocks() {
        String yaml = "- name: 带 Mock 场景\n" +
                "  mocks:\n" +
                "    apiService: success\n" +
                "    dbQuery:\n" +
                "      id: 123\n" +
                "      name: test";

        ParseResult<List<ScenarioDTO>> result = ScenarioParser.parse(yaml);

        assertTrue(result.isValid());
        assertEquals(1, result.getData().size());
        ScenarioDTO scenario = result.getData().get(0);
        assertNotNull(scenario.getMocks());
        assertEquals(2, scenario.getMocks().size());
        assertEquals("success", scenario.getMocks().get("apiService"));
        assertNotNull(scenario.getMocks().get("dbQuery"));
    }

    /**
     * 测试解析无效 YAML 格式返回错误。
     */
    @Test
    public void testParseInvalidYaml() {
        ParseResult<List<ScenarioDTO>> result = ScenarioParser.parse("invalid: yaml: : content");
        assertFalse(result.isValid());
        assertFalse(result.getErrors().isEmpty());
    }

    /**
     * 测试解析非列表格式 YAML 返回错误。
     */
    @Test
    public void testParseNonListYaml() {
        ParseResult<List<ScenarioDTO>> result = ScenarioParser.parse("name: 单个对象而非列表");
        assertFalse(result.isValid());
        assertFalse(result.getErrors().isEmpty());
    }

    /**
     * 测试解析缺少 name 字段的场景返回错误。
     */
    @Test
    public void testParseMissingName() {
        String yaml = "- desc: 无名称场景\n  default: true";
        ParseResult<List<ScenarioDTO>> result = ScenarioParser.parse(yaml);
        assertFalse(result.isValid());
        assertFalse(result.getErrors().isEmpty());
    }

    // ==================== toYaml 测试 ====================

    /**
     * 测试空场景转 YAML 返回空字符串。
     */
    @Test
    public void testToYamlNullScenario() {
        String result = ScenarioParser.toYaml(null);
        assertEquals("", result);
    }

    /**
     * 测试单个场景转 YAML。
     */
    @Test
    public void testToYamlSingleScenario() {
        ScenarioDTO scenario = ScenarioDTO.builder()
                .name("测试场景")
                .desc("场景描述")
                .isDefault(true)
                .build();

        String yaml = ScenarioParser.toYaml(scenario);

        assertNotNull(yaml);
        assertTrue(yaml.contains("name: 测试场景"));
        assertTrue(yaml.contains("desc: 场景描述"));
        assertTrue(yaml.contains("default: true"));
    }

    /**
     * 测试场景转 YAML 不包含 false 的 default 字段。
     */
    @Test
    public void testToYamlNonDefaultScenario() {
        ScenarioDTO scenario = ScenarioDTO.builder()
                .name("非默认场景")
                .isDefault(false)
                .build();

        String yaml = ScenarioParser.toYaml(scenario);

        assertNotNull(yaml);
        assertTrue(yaml.contains("name: 非默认场景"));
        // default: false 不应该出现在输出中
        assertFalse(yaml.contains("default"));
    }

    // ==================== assembleYaml 测试 ====================

    /**
     * 测试空列表组装返回空字符串。
     */
    @Test
    public void testAssembleYamlEmptyList() {
        String result = ScenarioParser.assembleYaml(Collections.emptyList());
        assertEquals("", result);

        result = ScenarioParser.assembleYaml(null);
        assertEquals("", result);
    }

    /**
     * 测试多个场景组装为完整 YAML。
     */
    @Test
    public void testAssembleYamlMultipleScenarios() {
        List<ScenarioDTO> scenarios = List.of(
                ScenarioDTO.builder().name("场景A").isDefault(true).build(),
                ScenarioDTO.builder().name("场景B").build()
        );

        String yaml = ScenarioParser.assembleYaml(scenarios);

        assertNotNull(yaml);
        assertTrue(yaml.contains("场景A"));
        assertTrue(yaml.contains("场景B"));
    }

    // ==================== 往返测试 ====================

    /**
     * 测试解析后转 YAML 再解析，数据一致。
     */
    @Test
    public void testRoundTrip() {
        String originalYaml = "- name: 场景A\n" +
                "  desc: 描述\n" +
                "  default: true";

        ParseResult<List<ScenarioDTO>> parsed = ScenarioParser.parse(originalYaml);
        assertTrue(parsed.isValid());
        String regenerated = ScenarioParser.assembleYaml(parsed.getData());
        ParseResult<List<ScenarioDTO>> reparsed = ScenarioParser.parse(regenerated);

        assertTrue(reparsed.isValid());
        assertEquals(1, reparsed.getData().size());
        assertEquals(parsed.getData().get(0).getName(), reparsed.getData().get(0).getName());
        assertEquals(parsed.getData().get(0).getDesc(), reparsed.getData().get(0).getDesc());
        assertEquals(parsed.getData().get(0).getIsDefault(), reparsed.getData().get(0).getIsDefault());
    }
}
