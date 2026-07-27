package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEnableStatus;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowScenarioMapper;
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * FlowScenarioQueryServiceImpl 单元测试。
 * <p>
 * 测试范围：场景的读操作（获取场景YAML、列表查询、详情查询）。
 * <p>
 * 职责划分：
 * <ul>
 *   <li>数据异常判断（存在性）由 Service 层负责</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-15
 */
@RunWith(MockitoJUnitRunner.class)
public class FlowScenarioQueryServiceImplTest {

    private static final String TENANT_CODE = "test_tenant";
    private static final String USER = "test_user";
    private static final String FLOW_CODE = "vas_refund";

    @Mock
    private FlowMapper flowMapper;

    @Mock
    private FlowScenarioMapper flowScenarioMapper;

    @InjectMocks
    private FlowScenarioQueryServiceImpl flowScenarioQueryService;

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
        when(flowMapper.selectByFlowCode(FLOW_CODE)).thenReturn(null);

        flowScenarioQueryService.getScenario(req);
    }

    /**
     * 测试获取场景-无场景时返回空字符串。
     */
    @Test
    public void testGetScenarioEmptyScenarios() {
        ScenarioGetReq req = ScenarioGetReq.builder().flowCode(FLOW_CODE).build();
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowMapper.selectByFlowCode(FLOW_CODE)).thenReturn(flow);
        when(flowScenarioMapper.selectByFlowCode(FLOW_CODE)).thenReturn(Collections.emptyList());

        ScenarioGetResp resp = flowScenarioQueryService.getScenario(req);

        assertEquals("", resp.getScenarioContent());
    }

    /**
     * 测试获取场景-正常返回场景YAML内容。
     */
    @Test
    public void testGetScenarioSuccess() {
        ScenarioGetReq req = ScenarioGetReq.builder().flowCode(FLOW_CODE).build();
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowMapper.selectByFlowCode(FLOW_CODE)).thenReturn(flow);

        FlowScenario scenario = FlowScenario.builder()
                .scenarioCode("scenario_1")
                .scenarioName("测试场景")
                .scenarioYaml("- name: 测试场景")
                .isDefault(true)
                .sortOrder(1)
                .build();
        when(flowScenarioMapper.selectByFlowCode(FLOW_CODE))
                .thenReturn(List.of(scenario));

        ScenarioGetResp resp = flowScenarioQueryService.getScenario(req);

        assertNotNull(resp.getScenarioContent());
        assertTrue(resp.getScenarioContent().contains("测试场景"));
    }

    /**
     * 测试获取场景-多场景时用换行分隔。
     */
    @Test
    public void testGetScenarioMultipleScenarios() {
        ScenarioGetReq req = ScenarioGetReq.builder().flowCode(FLOW_CODE).build();
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowMapper.selectByFlowCode(FLOW_CODE)).thenReturn(flow);

        FlowScenario scenario1 = FlowScenario.builder()
                .scenarioCode("scenario_1")
                .scenarioName("场景A")
                .scenarioYaml("- name: 场景A")
                .sortOrder(1)
                .build();
        FlowScenario scenario2 = FlowScenario.builder()
                .scenarioCode("scenario_2")
                .scenarioName("场景B")
                .scenarioYaml("- name: 场景B")
                .sortOrder(2)
                .build();
        when(flowScenarioMapper.selectByFlowCode(FLOW_CODE))
                .thenReturn(List.of(scenario1, scenario2));

        ScenarioGetResp resp = flowScenarioQueryService.getScenario(req);

        assertNotNull(resp.getScenarioContent());
        assertTrue(resp.getScenarioContent().contains("场景A"));
        assertTrue(resp.getScenarioContent().contains("场景B"));
        assertTrue(resp.getScenarioContent().contains("\n\n"));
    }

    // ==================== listScenarioNames 测试 ====================

    /**
     * 测试获取场景名称列表-流程不存在时抛异常。
     */
    @Test(expected = CsFlowBizException.class)
    public void testListScenarioNamesFlowNotFound() {
        ScenarioListReq req = ScenarioListReq.builder().flowCode(FLOW_CODE).build();
        when(flowMapper.selectByFlowCode(FLOW_CODE)).thenReturn(null);

        flowScenarioQueryService.listScenarioNames(req);
    }

    /**
     * 测试获取场景名称列表-无场景时返回空列表。
     */
    @Test
    public void testListScenarioNamesEmptyScenarios() {
        ScenarioListReq req = ScenarioListReq.builder().flowCode(FLOW_CODE).build();
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowMapper.selectByFlowCode(FLOW_CODE)).thenReturn(flow);
        when(flowScenarioMapper.selectByFlowCode(FLOW_CODE)).thenReturn(Collections.emptyList());

        List<ScenarioListResp> result = flowScenarioQueryService.listScenarioNames(req);

        assertTrue(result.isEmpty());
    }

    /**
     * 测试获取场景名称列表-正常返回场景列表。
     */
    @Test
    public void testListScenarioNamesSuccess() {
        ScenarioListReq req = ScenarioListReq.builder().flowCode(FLOW_CODE).build();
        Flow flow = createFlow(FlowEnableStatus.ENABLED.getCode());
        when(flowMapper.selectByFlowCode(FLOW_CODE)).thenReturn(flow);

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
        when(flowScenarioMapper.selectByFlowCode(FLOW_CODE)).thenReturn(scenarios);

        List<ScenarioListResp> result = flowScenarioQueryService.listScenarioNames(req);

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
     * 测试获取场景详情-流程不存在时抛异常。
     */
    @Test(expected = CsFlowBizException.class)
    public void testGetScenarioDetailFlowNotFound() {
        ScenarioDetailReq req = ScenarioDetailReq.builder()
                .flowCode(FLOW_CODE)
                .scenarioCode("scenario_1")
                .build();
        when(flowMapper.selectByFlowCode(FLOW_CODE)).thenReturn(null);

        flowScenarioQueryService.getScenarioDetail(req);
    }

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
        when(flowMapper.selectByFlowCode(FLOW_CODE)).thenReturn(flow);
        when(flowScenarioMapper.selectByCode(FLOW_CODE, "scenario_999")).thenReturn(null);

        // 当场景不存在时，应该抛出异常
        flowScenarioQueryService.getScenarioDetail(req);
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
        when(flowMapper.selectByFlowCode(FLOW_CODE)).thenReturn(flow);

        FlowScenario scenario = FlowScenario.builder()
                .scenarioCode("scenario_1")
                .scenarioName("测试场景")
                .scenarioYaml("- name: 测试场景\n  default: true")
                .isDefault(true)
                .build();
        when(flowScenarioMapper.selectByCode(FLOW_CODE, "scenario_1")).thenReturn(scenario);

        ScenarioDetailResp resp = flowScenarioQueryService.getScenarioDetail(req);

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