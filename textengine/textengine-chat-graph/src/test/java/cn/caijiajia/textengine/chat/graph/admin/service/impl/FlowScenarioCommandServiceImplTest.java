package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.textengine.chat.graph.admin.dto.ScenarioDTO;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.CommonValidator;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.FlowValidator;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.ScenarioValidator;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEnableStatus;
import cn.caijiajia.textengine.chat.graph.dao.FlowRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowScenarioRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowScenario;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * FlowScenarioCommandServiceImpl 单元测试。
 * <p>
 * 测试范围：场景的写操作（保存场景）。
 * <p>
 * 职责划分：
 * <ul>
 *   <li>数据异常判断（存在性）由 Service 层负责</li>
 *   <li>业务规则校验由 Validator 层负责</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-15
 */
@RunWith(MockitoJUnitRunner.class)
public class FlowScenarioCommandServiceImplTest {

    private static final String TENANT_CODE = "test_tenant";
    private static final String USER = "test_user";
    private static final String FLOW_CODE = "vas_refund";

    @Mock
    private FlowRepository flowRepository;

    @Mock
    private FlowScenarioRepository flowScenarioRepository;

    @Mock
    private ScenarioValidator scenarioValidator;

    @Mock
    private FlowValidator flowValidator;

    @Mock
    private CommonValidator commonValidator;

    @InjectMocks
    private FlowScenarioCommandServiceImpl flowScenarioCommandService;

    @Before
    public void setUp() {
        ParameterThreadLocal.setTenantCode(TENANT_CODE);
        ParameterThreadLocal.setName(USER);
    }

    @After
    public void tearDown() {
        ParameterThreadLocal.clear();
    }

    // ==================== saveScenario 测试 ====================

    /**
     * 测试保存场景-流程不存在时抛异常。
     */
    @Test(expected = CsFlowBizException.class)
    public void testSaveScenarioFlowNotFound() {
        String yamlContent = "- name: 测试场景";
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(null);

        flowScenarioCommandService.saveScenario(FLOW_CODE, yamlContent);
    }

    /**
     * 测试保存场景-流程停用时不允许编辑。
     */
    @Test(expected = CsFlowBizException.class)
    public void testSaveScenarioDisabledFlowCannotEdit() {
        String yamlContent = "- name: 测试场景";
        Flow flow = createFlow(FlowEnableStatus.DISABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);
        doThrow(new CsFlowBizException(CsFlowErrorCode.FLOW_NOT_ENABLED.getCode(),
                "流程已停用，不允许编辑"))
                .when(flowValidator).ensureNotDisabled(flow);

        flowScenarioCommandService.saveScenario(FLOW_CODE, yamlContent);
    }

    /**
     * 测试保存场景-YAML格式错误时抛异常。
     */
    @Test(expected = CsFlowBizException.class)
    public void testSaveScenarioInvalidYamlFormat() {
        String yamlContent = "invalid: yaml: : content";
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);

        flowScenarioCommandService.saveScenario(FLOW_CODE, yamlContent);
    }

    /**
     * 测试保存场景-验证器抛出名称为空异常时传播。
     * <p>
     * 使用合法 YAML（能通过解析），由 Validator 层抛出业务校验异常。
     */
    @Test
    public void testSaveScenarioValidatorThrowsNameEmptyError() {
        String yamlContent = "- name: 场景A\n  desc: 测试场景";
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);
        doThrow(new CsFlowBizException(CsFlowErrorCode.SCENARIO_NAME_EMPTY))
                .when(scenarioValidator).ensureScenarioRules(anyList());

        try {
            flowScenarioCommandService.saveScenario(FLOW_CODE, yamlContent);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.SCENARIO_NAME_EMPTY.getCode(), e.getCode());
        }
    }

    /**
     * 测试保存场景-验证器抛出名称重复异常时传播。
     */
    @Test
    public void testSaveScenarioValidatorThrowsNameDuplicatedError() {
        String yamlContent = "- name: 场景A\n- name: 场景A";
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);
        doThrow(new CsFlowBizException(CsFlowErrorCode.SCENARIO_NAME_DUPLICATED.getCode(),
                "场景名称重复: 场景A"))
                .when(scenarioValidator).ensureScenarioRules(anyList());

        try {
            flowScenarioCommandService.saveScenario(FLOW_CODE, yamlContent);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.SCENARIO_NAME_DUPLICATED.getCode(), e.getCode());
        }
    }

    /**
     * 测试保存场景-验证器抛出默认场景重复异常时传播。
     */
    @Test
    public void testSaveScenarioValidatorThrowsDefaultDuplicatedError() {
        String yamlContent = "- name: 场景A\n  default: true\n- name: 场景B\n  default: true";
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);
        doThrow(new CsFlowBizException(CsFlowErrorCode.SCENARIO_DEFAULT_DUPLICATED))
                .when(scenarioValidator).ensureScenarioRules(anyList());

        try {
            flowScenarioCommandService.saveScenario(FLOW_CODE, yamlContent);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.SCENARIO_DEFAULT_DUPLICATED.getCode(), e.getCode());
        }
    }

    /**
     * 测试保存场景-正常保存。
     */
    @Test
    public void testSaveScenarioSuccess() {
        String yamlContent = "- name: 场景A\n  default: true\n  desc: 测试场景描述";
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);
        when(commonValidator.requireOperator()).thenReturn(USER);

        flowScenarioCommandService.saveScenario(FLOW_CODE, yamlContent);

        // 验证调用了验证器
        verify(scenarioValidator).ensureScenarioRules(anyList());
        verify(flowScenarioRepository).deleteByFlowCode(FLOW_CODE);
        ArgumentCaptor<List<FlowScenario>> captor = ArgumentCaptor.forClass(List.class);
        verify(flowScenarioRepository).batchSave(captor.capture());

        List<FlowScenario> savedScenarios = captor.getValue();
        assertEquals(1, savedScenarios.size());
        assertEquals("场景A", savedScenarios.get(0).getScenarioName());
        assertTrue(savedScenarios.get(0).getIsDefault());
        // scenarioCode 是根据 name 生成的 MD5 摘要前12位
        assertNotNull(savedScenarios.get(0).getScenarioCode());
        assertEquals(12, savedScenarios.get(0).getScenarioCode().length());
    }

    /**
     * 测试保存场景-验证器接收正确的 ScenarioDTO 列表。
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testSaveScenarioValidatorReceivesCorrectDtos() {
        String yamlContent = "- name: 场景A\n  default: true\n- name: 场景B";
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);
        when(commonValidator.requireOperator()).thenReturn(USER);

        flowScenarioCommandService.saveScenario(FLOW_CODE, yamlContent);

        // 捕获传递给验证器的参数
        ArgumentCaptor<List<ScenarioDTO>> captor = ArgumentCaptor.forClass(List.class);
        verify(scenarioValidator).ensureScenarioRules(captor.capture());

        List<ScenarioDTO> capturedDtos = captor.getValue();
        assertEquals(2, capturedDtos.size());
        assertEquals("场景A", capturedDtos.get(0).getName());
        assertTrue(Boolean.TRUE.equals(capturedDtos.get(0).getIsDefault()));
        assertEquals("场景B", capturedDtos.get(1).getName());
        // 场景B 未设置 default，应为 null
        assertNull(capturedDtos.get(1).getIsDefault());
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建测试用流程对象。
     *
     * @param enableStatus 启用状态
     * @return 流程对象
     */
    private Flow createFlow(String enableStatus) {
        return Flow.builder()
                .flowCode(FLOW_CODE)
                .tenantCode(TENANT_CODE)
                .flowName("测试流程")
                .enableStatus(enableStatus)
                .build();
    }
}
