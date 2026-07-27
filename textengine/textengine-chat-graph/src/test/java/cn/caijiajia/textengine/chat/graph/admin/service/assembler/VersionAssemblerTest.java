package cn.caijiajia.textengine.chat.graph.admin.service.assembler;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.textengine.chat.graph.admin.service.ApiServiceQueryService;
import cn.caijiajia.textengine.chat.graph.dao.FlowStatisticRepository;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowReferenceMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import cn.caijiajia.textengine.common.resp.api.csflow.VersionGetResp;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * VersionAssembler 单元测试。
 * <p>
 * 测试范围：版本详情响应的组装逻辑。
 *
 * @author wuyongle
 * @date 2026-05-12
 */
@RunWith(MockitoJUnitRunner.class)
public class VersionAssemblerTest {

    /** 测试用流程编码 */
    private static final String FLOW_CODE = "test_flow_001";

    /** 测试用流程名称 */
    private static final String FLOW_NAME = "测试流程";

    /** 测试用版本号 */
    private static final Integer VERSION = 1;

    /** 测试用租户编码 */
    private static final String TENANT_CODE = "test_tenant";

    /** 测试用用户 */
    private static final String USER = "test_user";

    @Mock
    private FlowMapper flowMapper;

    @Mock
    private FlowStatisticRepository flowStatisticRepository;

    @Mock
    private FlowReferenceMapper flowReferenceMapper;

    @Mock
    private ApiServiceQueryService apiServiceQueryService;

    @InjectMocks
    private VersionAssembler versionAssembler;

    /** 测试用的流程实体 */
    private Flow flow;

    /** 测试用的版本实体 */
    private FlowVersion flowVersion;

    /**
     * 初始化测试数据。
     * <p>
     * 在每个测试方法执行前，构建默认的 Flow 和 FlowVersion 对象。
     */
    @Before
    public void setUp() {
        // 初始化流程实体
        flow = Flow.builder()
                .id(1L)
                .tenantCode(TENANT_CODE)
                .flowCode(FLOW_CODE)
                .flowName(FLOW_NAME)
                .description("这是一个测试流程")
                .flowType("MAIN")
                .flowLevel("INTELLIGENT")
                .bizDomain("催收")
                .enableStatus("ENABLED")
                .effectiveVersion(1)
                .createdBy(USER)
                .createdAt(new Date())
                .updatedBy(USER)
                .updatedAt(new Date())
                .build();

        // 初始化版本实体
        flowVersion = FlowVersion.builder()
                .id(1L)
                .tenantCode(TENANT_CODE)
                .flowCode(FLOW_CODE)
                .version(VERSION)
                .status("DRAFT")
                .configContent("config: test")
                .canvasLayout("{\"nodes\":[]}")
                .remark("初始版本")
                .createdBy(USER)
                .createdAt(new Date())
                .updatedBy(USER)
                .updatedAt(new Date())
                .build();

        // 默认 mock：统计查询返回空列表
        when(flowStatisticRepository.findByFlowCodeAndVersion(any(), any()))
                .thenReturn(new ArrayList<>());

        // 默认 mock：子流程引用查询返回空列表（lenient 因为只有子流程才用到）
        lenient().when(flowReferenceMapper.selectRelatedFlowsBySubFlowCode(any(), any()))
                .thenReturn(new ArrayList<>());

        // 默认 mock：API 服务配置查询返回 null（lenient 因为不是所有测试都会用到）
        lenient().when(apiServiceQueryService.getConfigByServiceCode(any()))
                .thenReturn(null);
    }

    // ======================== assemble 方法测试 ========================

    /**
     * 测试正常组装版本详情。
     * <p>
     * 前置条件：流程存在，版本信息完整。
     * 预期结果：返回完整的 VersionGetResp，flowInfo 不为空且字段正确。
     */
    @Test
    public void testAssemble_Success() {
        // 设置 mock 行为 - 流程查询返回正常数据
        when(flowMapper.findOne(any(Condition.class))).thenReturn(flow);

        // 执行测试
        VersionGetResp resp = versionAssembler.assemble(flowVersion);

        // 验证结果
        assertNotNull("响应不应为空", resp);
        assertEquals("版本号应匹配", VERSION, resp.getVersion());
        assertEquals("备注应匹配", "初始版本", resp.getRemark());
        assertEquals("状态应匹配", "DRAFT", resp.getStatus());

        // 验证 flowInfo
        assertNotNull("flowInfo 不应为空", resp.getFlowInfo());
        assertEquals("流程编码应匹配", FLOW_CODE, resp.getFlowInfo().getFlowCode());
        assertEquals("流程名称应匹配", FLOW_NAME, resp.getFlowInfo().getFlowName());
        assertEquals("描述应匹配", "这是一个测试流程", resp.getFlowInfo().getDescription());
        assertEquals("流程类型应匹配", "MAIN", resp.getFlowInfo().getFlowType());
        assertEquals("流程级别应匹配", "INTELLIGENT", resp.getFlowInfo().getFlowLevel());
        assertEquals("业务域应匹配", "催收", resp.getFlowInfo().getBizDomain());
        assertEquals("启用状态应匹配", "ENABLED", resp.getFlowInfo().getEnableStatus());
        assertEquals("生效版本应匹配", Integer.valueOf(1), resp.getFlowInfo().getEffectiveVersion());
        assertEquals("更新人应匹配", USER, resp.getFlowInfo().getUpdatedBy());
        assertNotNull("更新时间不应为空", resp.getFlowInfo().getUpdatedAt());

        // 验证 Condition 参数
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Condition<Flow>> conditionCaptor = ArgumentCaptor.forClass(Condition.class);
        verify(flowMapper, times(1)).findOne(conditionCaptor.capture());
        assertNotNull("Condition 不应为空", conditionCaptor.getValue());
    }

    /**
     * 测试流程不存在时 flowInfo 为 null。
     * <p>
     * 前置条件：flowMapper.findOne 返回 null。
     * 预期结果：flowInfo 为 null，其他字段正常返回。
     */
    @Test
    public void testAssemble_FlowNotFound() {
        // 设置 mock 行为 - 流程查询返回 null
        when(flowMapper.findOne(any(Condition.class))).thenReturn(null);

        // 执行测试
        VersionGetResp resp = versionAssembler.assemble(flowVersion);

        // 验证结果
        assertNotNull("响应不应为空", resp);
        assertEquals("版本号应匹配", VERSION, resp.getVersion());
        assertEquals("备注应匹配", "初始版本", resp.getRemark());
        assertEquals("状态应匹配", "DRAFT", resp.getStatus());

        // flowInfo 应为 null
        assertNull("flowInfo 应为 null", resp.getFlowInfo());

        // 验证调用了 flowMapper
        verify(flowMapper, times(1)).findOne(any(Condition.class));
    }

    /**
     * 测试包含画布布局。
     * <p>
     * 前置条件：版本实体包含 canvasLayout 数据。
     * 预期结果：响应中的 canvasLayout 字段正确返回。
     */
    @Test
    public void testAssemble_WithCanvasLayout() {
        // 准备测试数据 - 设置画布布局
        String canvasLayout = "{\"nodes\":[{\"id\":\"node1\",\"type\":\"start\",\"x\":100,\"y\":100}]}";
        flowVersion.setCanvasLayout(canvasLayout);

        // 设置 mock 行为
        when(flowMapper.findOne(any(Condition.class))).thenReturn(flow);

        // 执行测试
        VersionGetResp resp = versionAssembler.assemble(flowVersion);

        // 验证结果
        assertNotNull("响应不应为空", resp);
        assertEquals("画布布局应匹配", canvasLayout, resp.getCanvasLayout());
        assertNotNull("flowInfo 不应为空", resp.getFlowInfo());
        assertEquals("流程编码应匹配", FLOW_CODE, resp.getFlowInfo().getFlowCode());
    }

    /**
     * 测试包含配置内容。
     * <p>
     * 前置条件：版本实体包含 configContent 数据（YAML 格式）。
     * 预期结果：响应中的 configContent 字段正确返回。
     */
    @Test
    public void testAssemble_WithConfigContent() {
        // 准备测试数据 - 设置配置内容（YAML 格式）
        String configContent = "version: 1\n" +
                "nodes:\n" +
                "  - code: start\n" +
                "    type: start\n" +
                "    name: 开始节点\n";
        flowVersion.setConfigContent(configContent);

        // 设置 mock 行为
        when(flowMapper.findOne(any(Condition.class))).thenReturn(flow);

        // 执行测试
        VersionGetResp resp = versionAssembler.assemble(flowVersion);

        // 验证结果
        assertNotNull("响应不应为空", resp);
        assertEquals("配置内容应匹配", configContent, resp.getConfigContent());
        assertNotNull("flowInfo 不应为空", resp.getFlowInfo());
        assertEquals("流程编码应匹配", FLOW_CODE, resp.getFlowInfo().getFlowCode());
    }

    /**
     * 测试空画布布局和空配置内容。
     * <p>
     * 前置条件：版本实体的 canvasLayout 和 configContent 为 null。
     * 预期结果：响应中对应字段为 null，不抛出异常。
     */
    @Test
    public void testAssemble_WithNullCanvasLayoutAndConfigContent() {
        // 准备测试数据 - 设置为 null
        flowVersion.setCanvasLayout(null);
        flowVersion.setConfigContent(null);

        // 设置 mock 行为
        when(flowMapper.findOne(any(Condition.class))).thenReturn(flow);

        // 执行测试
        VersionGetResp resp = versionAssembler.assemble(flowVersion);

        // 验证结果
        assertNotNull("响应不应为空", resp);
        assertNull("画布布局应为 null", resp.getCanvasLayout());
        assertNull("配置内容应为 null", resp.getConfigContent());
        assertNotNull("flowInfo 不应为空", resp.getFlowInfo());
    }

    /**
     * 测试不同版本状态。
     * <p>
     * 前置条件：版本状态为 PUBLISHED。
     * 预期结果：响应中的 status 字段正确返回。
     */
    @Test
    public void testAssemble_WithDifferentStatus() {
        // 准备测试数据 - 设置为已发布状态
        flowVersion.setStatus("PUBLISHED");
        flowVersion.setPublishedAt(new Date());

        // 设置 mock 行为
        when(flowMapper.findOne(any(Condition.class))).thenReturn(flow);

        // 执行测试
        VersionGetResp resp = versionAssembler.assemble(flowVersion);

        // 验证结果
        assertNotNull("响应不应为空", resp);
        assertEquals("状态应为 PUBLISHED", "PUBLISHED", resp.getStatus());
    }

    /**
     * 测试流程信息字段完整性。
     * <p>
     * 前置条件：流程实体所有字段都有值。
     * 预期结果：flowInfo 中所有字段都正确映射。
     */
    @Test
    public void testAssemble_FlowInfoFieldCompleteness() {
        // 准备测试数据 - 设置所有字段
        flow.setFlowCode("complete_flow");
        flow.setFlowName("完整流程");
        flow.setDescription("完整描述");
        flow.setFlowType("SUB");
        flow.setFlowLevel("EXCLUSIVE");
        flow.setBizDomain("客服");
        flow.setEnableStatus("DISABLED");
        flow.setEffectiveVersion(5);
        flow.setUpdatedBy("admin");
        Date updateTime = new Date();
        flow.setUpdatedAt(updateTime);

        // 设置 mock 行为
        when(flowMapper.findOne(any(Condition.class))).thenReturn(flow);

        // 执行测试
        VersionGetResp resp = versionAssembler.assemble(flowVersion);

        // 验证所有字段
        assertNotNull("响应不应为空", resp);
        VersionGetResp.FlowInfo flowInfo = resp.getFlowInfo();
        assertNotNull("flowInfo 不应为空", flowInfo);
        assertEquals("流程编码应匹配", "complete_flow", flowInfo.getFlowCode());
        assertEquals("流程名称应匹配", "完整流程", flowInfo.getFlowName());
        assertEquals("描述应匹配", "完整描述", flowInfo.getDescription());
        assertEquals("流程类型应匹配", "SUB", flowInfo.getFlowType());
        assertEquals("流程级别应匹配", "EXCLUSIVE", flowInfo.getFlowLevel());
        assertEquals("业务域应匹配", "客服", flowInfo.getBizDomain());
        assertEquals("启用状态应匹配", "DISABLED", flowInfo.getEnableStatus());
        assertEquals("生效版本应匹配", Integer.valueOf(5), flowInfo.getEffectiveVersion());
        assertEquals("更新人应匹配", "admin", flowInfo.getUpdatedBy());
        assertEquals("更新时间应匹配", updateTime, flowInfo.getUpdatedAt());
    }
}
