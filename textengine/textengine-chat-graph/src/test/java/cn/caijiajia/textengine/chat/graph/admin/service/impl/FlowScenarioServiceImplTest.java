package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEnableStatus;
import cn.caijiajia.textengine.chat.graph.dao.FlowRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowScenarioRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowScenario;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioDetailReq;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioGetReq;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioListReq;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioDetailResp;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioGetResp;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioListResp;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * FlowScenarioServiceImpl 单元测试。
 * <p>
 * 测试范围：场景的读写操作（获取、保存、列表查询、详情查询）。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@RunWith(MockitoJUnitRunner.class)
public class FlowScenarioServiceImplTest {

    private static final String TENANT_CODE = "test_tenant";
    private static final String USER = "test_user";
    private static final String FLOW_CODE = "vas_refund";

    @Mock
    private FlowRepository flowRepository;

    @Mock
    private FlowScenarioRepository flowScenarioRepository;

    @InjectMocks
    private FlowScenarioServiceImpl flowScenarioService;

    @Before
    public void setUp() {
        ParameterThreadLocal.setTenantCode(TENANT_CODE);
        ParameterThreadLocal.setName(USER);
    }

    @After
    public void tearDown() {
        ParameterThreadLocal.clear();
    }

    // ==================== getScenario 测试 ====================

    /**
     * 测试获取场景-流程不存在时抛异常。
     */
    @Test(expected = CsFlowBizException.class)
    public void testGetScenarioFlowNotFound() {
        ScenarioGetReq req = ScenarioGetReq.builder().flowCode(FLOW_CODE).build();
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(null);

        flowScenarioService.getScenario(req);
    }

    /**
     * 测试获取场景-无场景时返回空字符串。
     */
    @Test
    public void testGetScenarioEmptyScenarios() {
        ScenarioGetReq req = ScenarioGetReq.builder().flowCode(FLOW_CODE).build();
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);
        when(flowScenarioRepository.findByFlowCode(FLOW_CODE)).thenReturn(Collections.emptyList());

        ScenarioGetResp resp = flowScenarioService.getScenario(req);

        assertEquals("", resp.getScenarioContent());
    }

    /**
     * 测试获取场景-正常返回场景YAML内容。
     */
    @Test
    public void testGetScenarioSuccess() {
        ScenarioGetReq req = ScenarioGetReq.builder().flowCode(FLOW_CODE).build();
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);

        FlowScenario scenario = FlowScenario.builder()
                .scenarioCode("scenario_1")
                .scenarioName("测试场景")
                .scenarioYaml("- name: 测试场景")
                .isDefault(true)
                .sortOrder(1)
                .build();
        when(flowScenarioRepository.findByFlowCode(FLOW_CODE))
                .thenReturn(List.of(scenario));

        ScenarioGetResp resp = flowScenarioService.getScenario(req);

        assertNotNull(resp.getScenarioContent());
        assertTrue(resp.getScenarioContent().contains("测试场景"));
    }

    // ==================== saveScenario 测试 ====================

    /**
     * 测试保存场景-流程不存在时抛异常。
     */
    @Test(expected = CsFlowBizException.class)
    public void testSaveScenarioFlowNotFound() {
        String yamlContent = "- name: 测试场景";
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(null);

        flowScenarioService.saveScenario(FLOW_CODE, yamlContent);
    }

    /**
     * 测试保存场景-流程停用时不允许编辑。
     */
    @Test(expected = CsFlowBizException.class)
    public void testSaveScenarioDisabledFlowCannotEdit() {
        String yamlContent = "- name: 测试场景";
        Flow flow = createFlow(FlowEnableStatus.DISABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);

        flowScenarioService.saveScenario(FLOW_CODE, yamlContent);
    }

    /**
     * 测试保存场景-YAML格式错误时抛异常。
     */
    @Test(expected = CsFlowBizException.class)
    public void testSaveScenarioInvalidYamlFormat() {
        String yamlContent = "invalid: yaml: : content";
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);

        flowScenarioService.saveScenario(FLOW_CODE, yamlContent);
    }

    /**
     * 测试保存场景-场景名称为空时抛异常。
     */
    @Test(expected = CsFlowBizException.class)
    public void testSaveScenarioNameEmpty() {
        String yamlContent = "- desc: 无名称场景\n  default: true";
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);

        flowScenarioService.saveScenario(FLOW_CODE, yamlContent);
    }

    /**
     * 测试保存场景-场景名称重复时抛异常。
     */
    @Test(expected = CsFlowBizException.class)
    public void testSaveScenarioNameDuplicated() {
        String yamlContent = "- name: 场景A\n- name: 场景A";
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);

        flowScenarioService.saveScenario(FLOW_CODE, yamlContent);
    }

    /**
     * 测试保存场景-多个默认场景时抛异常。
     */
    @Test(expected = CsFlowBizException.class)
    public void testSaveScenarioMultipleDefaultScenarios() {
        String yamlContent = "- name: 场景A\n  default: true\n- name: 场景B\n  default: true";
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);

        flowScenarioService.saveScenario(FLOW_CODE, yamlContent);
    }

    /**
     * 测试保存场景-正常保存。
     */
    @Test
    public void testSaveScenarioSuccess() {
        String yamlContent = "- name: 场景A\n  default: true\n  desc: 测试场景描述";
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);
        when(flowScenarioRepository.findMaxSortOrder(FLOW_CODE)).thenReturn(0);

        flowScenarioService.saveScenario(FLOW_CODE, yamlContent);

        verify(flowScenarioRepository).deleteByFlowCode(FLOW_CODE);
        ArgumentCaptor<List<FlowScenario>> captor = ArgumentCaptor.forClass(List.class);
        verify(flowScenarioRepository).batchSave(captor.capture());

        List<FlowScenario> savedScenarios = captor.getValue();
        assertEquals(1, savedScenarios.size());
        assertEquals("场景A", savedScenarios.get(0).getScenarioName());
        assertTrue(savedScenarios.get(0).getIsDefault());
        assertEquals("scenario_1", savedScenarios.get(0).getScenarioCode());
    }

    // ==================== listScenarioNames 测试 ====================

    /**
     * 测试获取场景名称列表-流程不存在时抛异常。
     */
    @Test(expected = CsFlowBizException.class)
    public void testListScenarioNamesFlowNotFound() {
        ScenarioListReq req = ScenarioListReq.builder().flowCode(FLOW_CODE).build();
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(null);

        flowScenarioService.listScenarioNames(req);
    }

    /**
     * 测试获取场景名称列表-无场景时返回空列表。
     */
    @Test
    public void testListScenarioNamesEmptyScenarios() {
        ScenarioListReq req = ScenarioListReq.builder().flowCode(FLOW_CODE).build();
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);
        when(flowScenarioRepository.findByFlowCode(FLOW_CODE)).thenReturn(Collections.emptyList());

        List<ScenarioListResp> result = flowScenarioService.listScenarioNames(req);

        assertTrue(result.isEmpty());
    }

    /**
     * 测试获取场景名称列表-正常返回场景列表。
     */
    @Test
    public void testListScenarioNamesSuccess() {
        ScenarioListReq req = ScenarioListReq.builder().flowCode(FLOW_CODE).build();
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);

        List<FlowScenario> scenarios = List.of(
                FlowScenario.builder()
                        .scenarioCode("scenario_1")
                        .scenarioName("场景A")
                        .isDefault(true)
                        .sortOrder(1)
                        .build(),
                FlowScenario.builder()
                        .scenarioCode("scenario_2")
                        .scenarioName("场景B")
                        .isDefault(false)
                        .sortOrder(2)
                        .build()
        );
        when(flowScenarioRepository.findByFlowCode(FLOW_CODE)).thenReturn(scenarios);

        List<ScenarioListResp> result = flowScenarioService.listScenarioNames(req);

        assertEquals(2, result.size());
        assertEquals("scenario_1", result.get(0).getScenarioCode());
        assertEquals("场景A", result.get(0).getName());
        assertTrue(result.get(0).getIsDefault());
        assertEquals("scenario_2", result.get(1).getScenarioCode());
        assertEquals("场景B", result.get(1).getName());
        assertFalse(result.get(1).getIsDefault());
    }

    // ==================== getScenarioDetail 测试 ====================

    /**
     * 测试获取场景详情-场景不存在时抛异常。
     */
    @Test(expected = CsFlowBizException.class)
    public void testGetScenarioDetailNotFound() {
        ScenarioDetailReq req = ScenarioDetailReq.builder()
                .flowCode(FLOW_CODE)
                .scenarioCode("scenario_999")
                .build();
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);
        when(flowScenarioRepository.findByCode(FLOW_CODE, "scenario_999")).thenReturn(null);

        // 当场景不存在时，应该抛出异常
        flowScenarioService.getScenarioDetail(req);
    }

    /**
     * 测试获取场景详情-正常返回场景详情。
     */
    @Test
    public void testGetScenarioDetailSuccess() {
        ScenarioDetailReq req = ScenarioDetailReq.builder()
                .flowCode(FLOW_CODE)
                .scenarioCode("scenario_1")
                .build();
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);

        FlowScenario scenario = FlowScenario.builder()
                .scenarioCode("scenario_1")
                .scenarioName("测试场景")
                .scenarioYaml("- name: 测试场景\n  default: true")
                .isDefault(true)
                .build();
        when(flowScenarioRepository.findByCode(FLOW_CODE, "scenario_1")).thenReturn(scenario);

        ScenarioDetailResp resp = flowScenarioService.getScenarioDetail(req);

        assertEquals("scenario_1", resp.getScenarioCode());
        assertEquals("测试场景", resp.getScenarioName());
        assertTrue(resp.getIsDefault());
        assertNotNull(resp.getScenarioYaml());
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
                .flowName("测试流程")
                .enableStatus(enableStatus)
                .build();
    }
}
