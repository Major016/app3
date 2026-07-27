package cn.caijiajia.textengine.chat.graph.admin.service.validator;

import cn.caijiajia.textengine.chat.graph.admin.dto.ScenarioDTO;
import cn.caijiajia.textengine.chat.graph.admin.parse.ScenarioValidator;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * ScenarioValidator 单元测试。
 * <p>
 * 测试范围：场景业务规则校验方法。
 * <p>
 * 注意：Validator 只负责纯内存业务规则校验，不涉及数据库查询。
 *
 * @author wuyongle
 * @date 2026-05-14
 */
public class ScenarioValidatorTest {

    // ==================== validate 测试 ====================

    /**
     * 测试有效场景列表校验通过。
     */
    @Test
    public void testValidate_Success() {
        List<ScenarioDTO> scenarios = new ArrayList<>();
        scenarios.add(ScenarioDTO.builder()
                .name("年卡订单可无忧退")
                .isDefault(true)
                .build());
        scenarios.add(ScenarioDTO.builder()
                .name("查询订单API异常")
                .build());

        List<ValidationError> errors = ScenarioValidator.validate(scenarios);
        assertTrue("有效场景应无错误", errors.isEmpty());
    }

    /**
     * 测试空列表校验通过。
     */
    @Test
    public void testValidate_EmptyList() {
        List<ValidationError> errors = ScenarioValidator.validate(Collections.emptyList());
        assertTrue("空列表应无错误", errors.isEmpty());
    }

    /**
     * 测试 null 列表校验通过。
     */
    @Test
    public void testValidate_NullList() {
        List<ValidationError> errors = ScenarioValidator.validate(null);
        assertTrue("null列表应无错误", errors.isEmpty());
    }

    // ==================== 场景名称非空校验 ====================

    /**
     * 测试场景名称为 null 时返回错误。
     */
    @Test
    public void testValidate_NameNull() {
        List<ScenarioDTO> scenarios = new ArrayList<>();
        scenarios.add(ScenarioDTO.builder()
                .name(null)
                .isDefault(true)
                .build());

        List<ValidationError> errors = ScenarioValidator.validate(scenarios);
        assertFalse("名称为null应有错误", errors.isEmpty());
        assertTrue(errors.get(0).getMessage().contains("名称不能为空"));
    }

    /**
     * 测试场景名称为空字符串时返回错误。
     */
    @Test
    public void testValidate_NameEmpty() {
        List<ScenarioDTO> scenarios = new ArrayList<>();
        scenarios.add(ScenarioDTO.builder()
                .name("")
                .build());

        List<ValidationError> errors = ScenarioValidator.validate(scenarios);
        assertFalse("名称为空应有错误", errors.isEmpty());
        assertTrue(errors.get(0).getMessage().contains("名称不能为空"));
    }

    /**
     * 测试场景名称为纯空格时返回错误。
     */
    @Test
    public void testValidate_NameBlank() {
        List<ScenarioDTO> scenarios = new ArrayList<>();
        scenarios.add(ScenarioDTO.builder()
                .name("   ")
                .build());

        List<ValidationError> errors = ScenarioValidator.validate(scenarios);
        assertFalse("名称为空格应有错误", errors.isEmpty());
        assertTrue(errors.get(0).getMessage().contains("名称不能为空"));
    }

    // ==================== 场景名称唯一性校验 ====================

    /**
     * 测试场景名称重复时返回错误。
     */
    @Test
    public void testValidate_NameDuplicated() {
        List<ScenarioDTO> scenarios = new ArrayList<>();
        scenarios.add(ScenarioDTO.builder().name("场景A").build());
        scenarios.add(ScenarioDTO.builder().name("场景A").build());

        List<ValidationError> errors = ScenarioValidator.validate(scenarios);
        assertFalse("名称重复应有错误", errors.isEmpty());
        assertTrue(errors.get(0).getMessage().contains("名称重复"));
        assertTrue(errors.get(0).getMessage().contains("场景A"));
    }

    // ==================== 默认场景唯一性校验 ====================

    /**
     * 测试多个默认场景时返回错误。
     */
    @Test
    public void testValidate_MultipleDefault() {
        List<ScenarioDTO> scenarios = new ArrayList<>();
        scenarios.add(ScenarioDTO.builder().name("场景A").isDefault(true).build());
        scenarios.add(ScenarioDTO.builder().name("场景B").isDefault(true).build());

        List<ValidationError> errors = ScenarioValidator.validate(scenarios);
        assertFalse("多个默认场景应有错误", errors.isEmpty());
        assertTrue(errors.get(0).getMessage().contains("默认场景"));
    }

    /**
     * 测试仅一个默认场景时校验通过。
     */
    @Test
    public void testValidate_SingleDefault() {
        List<ScenarioDTO> scenarios = new ArrayList<>();
        scenarios.add(ScenarioDTO.builder().name("场景A").isDefault(true).build());
        scenarios.add(ScenarioDTO.builder().name("场景B").build());

        List<ValidationError> errors = ScenarioValidator.validate(scenarios);
        assertTrue("仅一个默认场景应无错误", errors.isEmpty());
    }

    /**
     * 测试无默认场景时校验通过。
     */
    @Test
    public void testValidate_NoDefault() {
        List<ScenarioDTO> scenarios = new ArrayList<>();
        scenarios.add(ScenarioDTO.builder().name("场景A").build());
        scenarios.add(ScenarioDTO.builder().name("场景B").build());

        List<ValidationError> errors = ScenarioValidator.validate(scenarios);
        assertTrue("无默认场景应无错误", errors.isEmpty());
    }

    /**
     * 测试 default 字段为 false 时不计入默认场景。
     */
    @Test
    public void testValidate_DefaultFalse() {
        List<ScenarioDTO> scenarios = new ArrayList<>();
        scenarios.add(ScenarioDTO.builder().name("场景A").isDefault(false).build());
        scenarios.add(ScenarioDTO.builder().name("场景B").isDefault(false).build());

        List<ValidationError> errors = ScenarioValidator.validate(scenarios);
        assertTrue("default=false应无错误", errors.isEmpty());
    }

    // ==================== 综合测试 ====================

    /**
     * 测试完整的业务场景数据校验通过。
     */
    @Test
    public void testValidate_FullScenarioData() {
        List<ScenarioDTO> scenarios = new ArrayList<>();

        Map<String, Object> vendorParams1 = new LinkedHashMap<>();
        vendorParams1.put("isLoggedIn", "1");
        vendorParams1.put("uid", "test_user_001");

        scenarios.add(ScenarioDTO.builder()
                .name("年卡订单,可无忧退")
                .isDefault(true)
                .desc("已登录,1笔年卡非联运非续期")
                .vendorParams(vendorParams1)
                .build());

        Map<String, Object> vendorParams2 = new LinkedHashMap<>();
        vendorParams2.put("isLoggedIn", "1");
        vendorParams2.put("uid", "test_user_api_error");

        scenarios.add(ScenarioDTO.builder()
                .name("已登录,查询订单API异常")
                .vendorParams(vendorParams2)
                .build());

        List<ValidationError> errors = ScenarioValidator.validate(scenarios);
        assertTrue("完整数据应无错误", errors.isEmpty());
    }
}
