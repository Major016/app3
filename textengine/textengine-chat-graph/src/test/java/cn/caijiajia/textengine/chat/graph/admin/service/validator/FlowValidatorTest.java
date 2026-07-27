package cn.caijiajia.textengine.chat.graph.admin.service.validator;

import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEnableStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.dao.FlowRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowVersionRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

/**
 * FlowValidator 单元测试。
 * <p>
 * 测试范围：
 * <ul>
 *   <li>纯校验方法：仅做校验，由调用方提供实体</li>
 *   <li>组合方法：查询+校验一体化</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-12
 */
@RunWith(MockitoJUnitRunner.class)
public class FlowValidatorTest {

    @Mock
    private FlowRepository flowRepository;

    @Mock
    private FlowVersionRepository flowVersionRepository;

    @InjectMocks
    private FlowValidator flowValidator;

    private Flow testFlow;

    /**
     * 测试前初始化。
     */
    @Before
    public void setUp() {
        // 构建测试用的流程实体
        testFlow = Flow.builder()
                .id(1L)
                .tenantCode("TENANT_001")
                .flowCode("test_flow")
                .flowName("测试流程")
                .flowType("MAIN")
                .enableStatus(FlowEnableStatus.ENABLED.getCode())
                .effectiveVersion(1)
                .build();
    }

    // ==================== 组合方法测试（查询+校验） ====================

    // ==================== requireFlowByCode 测试 ====================

    /**
     * 测试 requireFlowByCode 方法 - 流程存在时返回流程实体。
     */
    @Test
    public void testRequireFlowByCode_Success() {
        // Given
        String flowCode = "test_flow";
        when(flowRepository.findByFlowCode(flowCode)).thenReturn(testFlow);

        // When
        Flow result = flowValidator.requireFlowByCode(flowCode);

        // Then
        assertNotNull(result);
        assertSame(testFlow, result);
    }

    /**
     * 测试 requireFlowByCode 方法 - 流程不存在时抛出异常。
     */
    @Test
    public void testRequireFlowByCode_NotFound() {
        // Given
        String flowCode = "non_existent_flow";
        when(flowRepository.findByFlowCode(flowCode)).thenReturn(null);

        // When & Then
        try {
            flowValidator.requireFlowByCode(flowCode);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.FLOW_NOT_EXISTS.getCode(), e.getCode());
        }
    }

    // ==================== requireFlowNotDisabled 测试 ====================

    /**
     * 测试 requireFlowNotDisabled 方法 - 流程存在且未停用时返回流程实体。
     */
    @Test
    public void testRequireFlowNotDisabled_Success() {
        // Given
        String flowCode = "test_flow";
        Flow enabledFlow = Flow.builder()
                .flowCode(flowCode)
                .enableStatus(FlowEnableStatus.ENABLED.getCode())
                .build();
        when(flowRepository.findByFlowCode(flowCode)).thenReturn(enabledFlow);

        // When
        Flow result = flowValidator.requireFlowNotDisabled(flowCode);

        // Then
        assertNotNull(result);
        assertEquals(FlowEnableStatus.ENABLED.getCode(), result.getEnableStatus());
    }

    /**
     * 测试 requireFlowNotDisabled 方法 - 流程不存在时抛出异常。
     */
    @Test
    public void testRequireFlowNotDisabled_NotFound() {
        // Given
        String flowCode = "non_existent_flow";
        when(flowRepository.findByFlowCode(flowCode)).thenReturn(null);

        // When & Then
        try {
            flowValidator.requireFlowNotDisabled(flowCode);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.FLOW_NOT_EXISTS.getCode(), e.getCode());
        }
    }

    /**
     * 测试 requireFlowNotDisabled 方法 - 流程已停用时抛出异常。
     */
    @Test
    public void testRequireFlowNotDisabled_Disabled() {
        // Given
        String flowCode = "disabled_flow";
        Flow disabledFlow = Flow.builder()
                .flowCode(flowCode)
                .enableStatus(FlowEnableStatus.DISABLED.getCode())
                .build();
        when(flowRepository.findByFlowCode(flowCode)).thenReturn(disabledFlow);

        // When & Then
        try {
            flowValidator.requireFlowNotDisabled(flowCode);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.FLOW_DISABLED.getCode(), e.getCode());
        }
    }

    // ==================== 纯校验方法测试 ====================

    // ==================== validateFlowCodeUnique 测试 ====================

    /**
     * 测试 validateFlowCodeUnique 方法 - 流程编码不存在时校验通过。
     * <p>
     * 前置条件：数据库中不存在指定编码的流程。
     * 预期结果：方法正常执行，不抛出异常。
     */
    @Test
    public void testValidateFlowCodeUnique_Success() {
        // Given
        String flowCode = "new_flow";
        when(flowRepository.findByFlowCode(flowCode)).thenReturn(null);

        // When & Then - 不应抛出异常
        flowValidator.validateFlowCodeUnique(flowCode);
    }

    /**
     * 测试 validateFlowCodeUnique 方法 - 流程编码已存在时抛出异常。
     * <p>
     * 前置条件：数据库中已存在指定编码的流程。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 FLOW_ALREADY_EXISTS。
     */
    @Test
    public void testValidateFlowCodeUnique_AlreadyExists() {
        // Given
        String flowCode = "existing_flow";
        Flow existingFlow = Flow.builder().flowCode(flowCode).build();
        when(flowRepository.findByFlowCode(flowCode)).thenReturn(existingFlow);

        // When & Then
        try {
            flowValidator.validateFlowCodeUnique(flowCode);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.FLOW_ALREADY_EXISTS.getCode(), e.getCode());
        }
    }

    // ==================== validateFlowNameUnique 测试 ====================

    /**
     * 测试 validateFlowNameUnique 方法 - 流程名称不存在时校验通过。
     * <p>
     * 前置条件：数据库中不存在指定名称的流程（排除自身后）。
     * 预期结果：方法正常执行，不抛出异常。
     */
    @Test
    public void testValidateFlowNameUnique_Success() {
        // Given
        String flowName = "新流程名称";
        String excludeFlowCode = "existing_flow";
        when(flowRepository.findByFlowNameExcluding(flowName, excludeFlowCode)).thenReturn(null);

        // When & Then - 不应抛出异常
        flowValidator.validateFlowNameUnique(flowName, excludeFlowCode);
    }

    /**
     * 测试 validateFlowNameUnique 方法 - 流程名称已存在时抛出异常。
     * <p>
     * 前置条件：数据库中已存在指定名称的流程（排除自身后）。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 FLOW_NAME_ALREADY_EXISTS。
     */
    @Test
    public void testValidateFlowNameUnique_AlreadyExists() {
        // Given
        String flowName = "已存在的流程名称";
        String excludeFlowCode = "some_flow";
        Flow existingFlow = Flow.builder().flowCode("other_flow").flowName(flowName).build();
        when(flowRepository.findByFlowNameExcluding(flowName, excludeFlowCode)).thenReturn(existingFlow);

        // When & Then
        try {
            flowValidator.validateFlowNameUnique(flowName, excludeFlowCode);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.FLOW_NAME_ALREADY_EXISTS.getCode(), e.getCode());
        }
    }

    /**
     * 测试 validateFlowNameUnique 方法 - 排除自身后名称唯一时校验通过。
     * <p>
     * 前置条件：只有自身使用该名称，排除后名称唯一。
     * 预期结果：方法正常执行，不抛出异常。
     */
    @Test
    public void testValidateFlowNameUnique_SelfExcluded() {
        // Given
        String flowName = "测试流程";
        String excludeFlowCode = "test_flow";
        // 排除自身后没有其他流程使用该名称
        when(flowRepository.findByFlowNameExcluding(flowName, excludeFlowCode)).thenReturn(null);

        // When & Then - 不应抛出异常
        flowValidator.validateFlowNameUnique(flowName, excludeFlowCode);
    }

    // ==================== validateFlowExists 测试 ====================

    /**
     * 测试 validateFlowExists 方法 - 流程存在时校验通过。
     * <p>
     * 前置条件：传入非空的流程实体。
     * 预期结果：方法正常执行，不抛出异常。
     */
    @Test
    public void testValidateFlowExists_Success() {
        // Given
        Flow flow = Flow.builder().flowCode("test_flow").build();

        // When & Then - 不应抛出异常
        flowValidator.validateFlowExists(flow, "test_flow");
    }

    /**
     * 测试 validateFlowExists 方法 - 流程为 null 时抛出异常。
     * <p>
     * 前置条件：传入 null 的流程实体。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 FLOW_NOT_EXISTS。
     */
    @Test
    public void testValidateFlowExists_NotExists() {
        // When & Then
        try {
            flowValidator.validateFlowExists(null, "non_existent_flow");
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.FLOW_NOT_EXISTS.getCode(), e.getCode());
        }
    }

    // ==================== validateFlowNotDisabled 测试 ====================

    /**
     * 测试 validateFlowNotDisabled 方法 - 流程未停用时校验通过。
     * <p>
     * 前置条件：流程状态为启用或初始化。
     * 预期结果：方法正常执行，不抛出异常。
     */
    @Test
    public void testValidateFlowNotDisabled_Success() {
        // Given
        Flow flow = Flow.builder()
                .enableStatus(FlowEnableStatus.ENABLED.getCode())
                .build();

        // When & Then - 不应抛出异常
        flowValidator.validateFlowNotDisabled(flow);
    }

    /**
     * 测试 validateFlowNotDisabled 方法 - 流程已停用时抛出异常。
     * <p>
     * 前置条件：流程状态为停用。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 FLOW_DISABLED。
     */
    @Test
    public void testValidateFlowNotDisabled_Disabled() {
        // Given
        Flow flow = Flow.builder()
                .enableStatus(FlowEnableStatus.DISABLED.getCode())
                .build();

        // When & Then
        try {
            flowValidator.validateFlowNotDisabled(flow);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.FLOW_DISABLED.getCode(), e.getCode());
        }
    }

    // ==================== ensureDeletable 测试 ====================

    /**
     * 测试 ensureDeletable 方法 - 无生效版本且无进行中版本时校验通过。
     * <p>
     * 前置条件：流程没有生效版本，也没有空跑/灰度中的版本。
     * 预期结果：方法正常执行，不抛出异常。
     */
    @Test
    public void testEnsureDeletable_Success() {
        // Given
        Flow flow = Flow.builder()
                .flowCode("test_flow")
                .effectiveVersion(null) // 无生效版本
                .build();
        List<FlowVersion> activeVersions = Collections.emptyList(); // 无进行中版本

        when(flowVersionRepository.findByCodeAndStatus(anyString(), anyList())).thenReturn(activeVersions);

        // When & Then - 不应抛出异常
        flowValidator.ensureDeletable(flow);
    }

    /**
     * 测试 ensureDeletable 方法 - 存在生效版本时抛出异常。
     * <p>
     * 前置条件：流程有生效版本。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 FLOW_HAS_EFFECTIVE_VERSION。
     */
    @Test
    public void testEnsureDeletable_HasEffectiveVersion() {
        // Given
        Flow flow = Flow.builder()
                .flowCode("test_flow")
                .effectiveVersion(1) // 有生效版本
                .build();
        List<FlowVersion> activeVersions = Collections.emptyList();

        // When & Then
        try {
            flowValidator.ensureDeletable(flow);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.FLOW_HAS_EFFECTIVE_VERSION.getCode(), e.getCode());
        }
    }

    /**
     * 测试 ensureDeletable 方法 - 存在空跑中版本时抛出异常。
     * <p>
     * 前置条件：流程没有生效版本，但存在空跑中的版本。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 FLOW_HAS_ACTIVE_VERSION。
     */
    @Test
    public void testEnsureDeletable_HasDryRunVersion() {
        // Given
        Flow flow = Flow.builder()
                .flowCode("test_flow")
                .effectiveVersion(null)
                .build();
        FlowVersion dryRunVersion = FlowVersion.builder()
                .flowCode("test_flow")
                .version(1)
                .status(FlowVersionStatus.DRY_RUN.getCode())
                .build();
        List<FlowVersion> activeVersions = Arrays.asList(dryRunVersion);

        when(flowVersionRepository.findByCodeAndStatus(anyString(), anyList())).thenReturn(activeVersions);

        // When & Then
        try {
            flowValidator.ensureDeletable(flow);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.FLOW_HAS_ACTIVE_VERSION.getCode(), e.getCode());
        }
    }

    /**
     * 测试 ensureDeletable 方法 - 存在灰度中版本时抛出异常。
     * <p>
     * 前置条件：流程没有生效版本，但存在灰度中的版本。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 FLOW_HAS_ACTIVE_VERSION。
     */
    @Test
    public void testEnsureDeletable_HasGrayVersion() {
        // Given
        Flow flow = Flow.builder()
                .flowCode("test_flow")
                .effectiveVersion(null)
                .build();
        FlowVersion grayVersion = FlowVersion.builder()
                .flowCode("test_flow")
                .version(1)
                .status(FlowVersionStatus.GRAY.getCode())
                .build();
        List<FlowVersion> activeVersions = Arrays.asList(grayVersion);

        when(flowVersionRepository.findByCodeAndStatus(anyString(), anyList())).thenReturn(activeVersions);

        // When & Then
        try {
            flowValidator.ensureDeletable(flow);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.FLOW_HAS_ACTIVE_VERSION.getCode(), e.getCode());
        }
    }

    // ==================== validateEnableable 测试 ====================

    /**
     * 测试 validateEnableable 方法 - 流程已发布过时校验通过。
     * <p>
     * 前置条件：流程存在生效版本。
     * 预期结果：方法正常执行，不抛出异常。
     */
    @Test
    public void testValidateEnableable_Success() {
        // Given
        Flow flow = Flow.builder()
                .flowCode("test_flow")
                .effectiveVersion(1) // 存在生效版本
                .build();

        // When & Then - 不应抛出异常
        flowValidator.validateEnableable(flow);
    }

    /**
     * 测试 validateEnableable 方法 - 流程未发布过时抛出异常。
     * <p>
     * 前置条件：流程不存在生效版本。
     * 预期结果：抛出 CsFlowBizException 异常，错误码为 FLOW_NOT_PUBLISHED。
     */
    @Test
    public void testValidateEnableable_NotPublished() {
        // Given
        Flow flow = Flow.builder()
                .flowCode("test_flow")
                .effectiveVersion(null) // 未发布过
                .build();

        // When & Then
        try {
            flowValidator.validateEnableable(flow);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.FLOW_NOT_PUBLISHED.getCode(), e.getCode());
        }
    }
}
