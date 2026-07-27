package cn.caijiajia.textengine.chat.graph.admin.dto;

import cn.caijiajia.textengine.chat.graph.admin.parse.ApiServiceConfigParser;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * API 服务 YAML 配置解析工具单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class ApiServiceConfigParserTest {

    /**
     * 验证最小 YAML 配置可以解析基础字段。
     */
    @Test
    public void testParseConfig_minimal() {
        String yaml = "code: queryOrder\n"
                + "method: GET\n"
                + "url: /orders/query\n";

        ApiServiceConfigDTO config = ApiServiceConfigParser.parse(yaml);

        assertEquals("queryOrder", config.getCode());
        assertEquals("GET", config.getMethod());
        assertEquals("/orders/query", config.getUrl());
        assertNull(config.getInput());
        assertNull(config.getOutput());
    }

    /**
     * 验证完整 YAML 配置可以解析描述、应用、超时、入参和出参。
     */
    @Test
    public void testParseConfig_fullFields() {
        String yaml = "code: queryOrder\n"
                + "desc: 查询订单\n"
                + "appName: order-center\n"
                + "method: POST\n"
                + "url: /orders/query\n"
                + "timeout: 5000\n"
                + "input:\n"
                + "  - name: orderNo\n"
                + "    type: string\n"
                + "    required: true\n"
                + "    desc: 订单号\n"
                + "  - name: customer\n"
                + "    type: object\n"
                + "    required: false\n"
                + "    properties:\n"
                + "      - name: customerId\n"
                + "        type: string\n"
                + "        desc: 客户编号\n"
                + "output:\n"
                + "  - name: items\n"
                + "    type: array\n"
                + "    desc: 明细列表\n"
                + "    items:\n"
                + "      type: object\n"
                + "      properties:\n"
                + "        - name: amount\n"
                + "          type: number\n"
                + "          desc: 金额\n";

        ApiServiceConfigDTO config = ApiServiceConfigParser.parse(yaml);

        assertEquals("查询订单", config.getDesc());
        assertEquals("order-center", config.getAppName());
        assertEquals(Integer.valueOf(5000), config.getTimeout());
        assertEquals(2, config.getInput().size());
        assertEquals(Boolean.TRUE, config.getInput().get(0).getRequired());
        assertEquals("customerId", config.getInput().get(1).getProperties().get(0).getName());
        assertEquals("object", config.getOutput().get(0).getItems().getType());
        assertEquals("amount", config.getOutput().get(0).getItems().getProperties().get(0).getName());
    }

    /**
     * 验证顶层数组响应体 schema 可以解析为无名称的 outputSchema。
     */
    @Test
    public void testParseConfig_topLevelArrayOutputSchema() {
        String yaml = "code: rCmnUserTags\n"
                + "method: GET\n"
                + "url: /api/user/tags\n"
                + "output:\n"
                + "  type: array\n"
                + "  desc: 用户标签列表\n"
                + "  items:\n"
                + "    type: object\n"
                + "    properties:\n"
                + "      - name: tagValue\n"
                + "        type: string\n"
                + "        desc: 标签值\n";

        ApiServiceConfigDTO config = ApiServiceConfigParser.parse(yaml);

        assertNull(config.getOutput());
        assertNotNull(config.getOutputSchema());
        assertNull(config.getOutputSchema().getName());
        assertEquals("array", config.getOutputSchema().getType());
        assertEquals("object", config.getOutputSchema().getItems().getType());
        assertEquals("tagValue", config.getOutputSchema().getItems().getProperties().get(0).getName());
    }

    /**
     * 验证 null YAML 配置会被拒绝。
     */
    @Test(expected = IllegalArgumentException.class)
    public void testParseConfig_nullInput() {
        ApiServiceConfigParser.parse(null);
    }

    /**
     * 验证空 YAML 配置会被拒绝。
     */
    @Test(expected = IllegalArgumentException.class)
    public void testParseConfig_emptyInput() {
        ApiServiceConfigParser.parse("   ");
    }

    /**
     * 验证合法 YAML 配置没有校验错误。
     */
    @Test
    public void testValidateConfig_valid() {
        String yaml = "code: queryOrder\n"
                + "method: POST\n"
                + "url: /orders/query\n";

        List<String> errors = ApiServiceConfigParser.validate(yaml);

        assertTrue(errors.isEmpty());
    }

    /**
     * 验证字段列表中缺少 name 时会返回校验错误。
     */
    @Test
    public void testValidateConfig_missingFieldName() {
        String yaml = "code: queryOrder\n"
                + "method: POST\n"
                + "url: /orders/query\n"
                + "output:\n"
                + "  - type: string\n"
                + "    desc: 订单号\n";

        List<String> errors = ApiServiceConfigParser.validate(yaml);

        assertContains(errors, "name");
    }

    /**
     * 验证字段名不是 camelCase 时会返回校验错误。
     */
    @Test
    public void testValidateConfig_invalidCamelCaseFieldName() {
        String yaml = "code: queryOrder\n"
                + "method: POST\n"
                + "url: /orders/query\n"
                + "output:\n"
                + "  - name: order_no\n"
                + "    type: string\n"
                + "    desc: 订单号\n";

        List<String> errors = ApiServiceConfigParser.validate(yaml);

        assertContains(errors, "camelCase");
    }

    /**
     * 验证顶层响应体 schema 不能填写 name。
     */
    @Test
    public void testValidateConfig_topLevelSchemaWithName() {
        String yaml = "code: rCmnUserTags\n"
                + "method: GET\n"
                + "url: /api/user/tags\n"
                + "output:\n"
                + "  name: tags\n"
                + "  type: array\n"
                + "  items:\n"
                + "    type: object\n"
                + "    properties:\n"
                + "      - name: tagValue\n"
                + "        type: string\n";

        List<String> errors = ApiServiceConfigParser.validate(yaml);

        assertContains(errors, "name");
    }

    /**
     * 验证缺少 code 时返回对应错误。
     */
    @Test
    public void testValidateConfig_missingCode() {
        String yaml = "method: GET\n"
                + "url: /orders/query\n";

        List<String> errors = ApiServiceConfigParser.validate(yaml);

        assertContains(errors, "code");
    }

    /**
     * 验证非法 HTTP method 时返回对应错误。
     */
    @Test
    public void testValidateConfig_invalidMethod() {
        String yaml = "code: queryOrder\n"
                + "method: DELETE\n"
                + "url: /orders/query\n";

        List<String> errors = ApiServiceConfigParser.validate(yaml);

        assertContains(errors, "method");
    }

    /**
     * 验证缺少 url 时返回对应错误。
     */
    @Test
    public void testValidateConfig_missingUrl() {
        String yaml = "code: queryOrder\n"
                + "method: GET\n";

        List<String> errors = ApiServiceConfigParser.validate(yaml);

        assertContains(errors, "url");
    }

    /**
     * 验证 YAML 格式错误时提前返回 YAML 错误。
     */
    @Test
    public void testValidateConfig_invalidYaml() {
        String yaml = "code: queryOrder\n"
                + "method: [GET\n"
                + "url: /orders/query\n";

        List<String> errors = ApiServiceConfigParser.validate(yaml);

        assertEquals(1, errors.size());
        assertContains(errors, "YAML");
    }

    /**
     * 断言错误列表中存在指定关键字。
     *
     * @param errors 错误列表
     * @param keyword 关键字
     */
    private void assertContains(List<String> errors, String keyword) {
        assertNotNull(errors);
        assertFalse(errors.isEmpty());
        assertTrue(errors.stream().anyMatch(error -> error.contains(keyword)));
    }
}
