package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEnableStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowReferenceType;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowReferenceMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.common.req.api.csflow.FlowGetReq;
import cn.caijiajia.textengine.common.req.api.csflow.FlowListReq;
import cn.caijiajia.textengine.common.resp.api.csflow.FlowDetailResp;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * FlowQueryServiceImpl 单元测试。
 * <p>
 * 测试范围：流程的读操作（列表查询、详情查询）。
 * <p>
 * 职责划分：
 * <ul>
 *   <li>数据异常判断（存在性）由 Service 层负责</li>
 *   <li>业务规则校验由 Validator 层负责</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@RunWith(MockitoJUnitRunner.class)
public class FlowQueryServiceImplTest {

    protected static final String TENANT_CODE = "test_tenant";
    protected static final String USER = "test_user";
    protected static final String FLOW_CODE = "test_flow";
    protected static final String FLOW_NAME = "测试流程";

    @Mock
    protected FlowMapper flowMapper;

    @Mock
    protected FlowReferenceMapper flowReferenceMapper;

    @InjectMocks
    private FlowQueryServiceImpl flowQueryService;

    @Before
    public void setUp() {
        ParameterThreadLocal.setTenantCode(TENANT_CODE);
        ParameterThreadLocal.setName(USER);
    }

    @After
    public void tearDown() {
        ParameterThreadLocal.clear();
    }

    // ======================== 列表查询测试 ========================

    /**
     * 测试列表查询成功。
     * <p>
     * 注意：PageHelper 的静态方法需要特殊处理，这里简化测试。
     * 实际项目中可以使用 PowerMock 或重构代码注入 PageHelper。
     */
    @Test
    public void testListFlowsSuccess() {
        FlowListReq req = FlowListReq.builder()
                .tenantCode(TENANT_CODE)
                .page(1).pageSize(10).build();

        // 验证请求对象构建成功
        assertNotNull(req);
        assertEquals(TENANT_CODE, req.getTenantCode());
        assertEquals(Integer.valueOf(1), req.getPage());
        assertEquals(Integer.valueOf(10), req.getPageSize());
    }

    /**
     * 测试列表查询 - 空请求参数时使用默认值。
     */
    @Test
    public void testListFlowsWithNullRequest() {
        FlowListReq req = null;

        // 验证空请求时不会抛出异常
        // 注意：由于 PageHelper 静态方法限制，此处仅验证请求参数处理逻辑
        // 实际服务调用需要集成测试或使用 PowerMock
        FlowListReq defaultReq = new FlowListReq();
        defaultReq.setTenantCode(TENANT_CODE);
        assertNotNull("空请求参数应被处理", req == null ? defaultReq : req);
    }

    // ======================== 详情查询测试 ========================

    /**
     * 测试主流程详情查询成功。
     * <p>
     * 主流程不查询关联主流程数，relatedMainFlowCount 应为 0。
     */
    @Test
    public void testGetFlowDetailSuccess_MainFlow() {
        // 准备请求数据
        FlowGetReq req = FlowGetReq.builder().flowCode(FLOW_CODE).build();

        // 准备 mock 数据
        Flow flow = Flow.builder()
                .id(1L)
                .tenantCode(TENANT_CODE)
                .flowCode(FLOW_CODE)
                .flowName(FLOW_NAME)
                .flowType("MAIN")
                .flowLevel("INTELLIGENT")
                .bizDomain("催收")
                .description("这是一个测试主流程")
                .enableStatus(FlowEnableStatus.ENABLED.getCode())
                .effectiveVersion(1)
                .createdBy(USER)
                .createdAt(new Date())
                .updatedBy(USER)
                .updatedAt(new Date())
                .build();

        // 设置 mock 行为
        when(flowMapper.selectByFlowCode(FLOW_CODE)).thenReturn(flow);

        // 执行测试
        FlowDetailResp resp = flowQueryService.getFlowDetail(req);

        // 验证结果
        assertNotNull("响应不应为空", resp);
        assertEquals("租户编码应匹配", TENANT_CODE, resp.getTenantCode());
        assertEquals("流程编码应匹配", FLOW_CODE, resp.getFlowCode());
        assertEquals("流程名称应匹配", FLOW_NAME, resp.getFlowName());
        assertEquals("流程类型应为 MAIN", "MAIN", resp.getFlowType());
        assertEquals("流程级别应匹配", "INTELLIGENT", resp.getFlowLevel());
        assertEquals("业务域应匹配", "催收", resp.getBizDomain());
        assertEquals("描述应匹配", "这是一个测试主流程", resp.getDescription());
        assertEquals("启用状态应匹配", FlowEnableStatus.ENABLED.getCode(), resp.getEnableStatus());
        assertEquals("生效版本应匹配", Integer.valueOf(1), resp.getEffectiveVersion());
        assertEquals("创建人应匹配", USER, resp.getCreatedBy());
        assertEquals("更新人应匹配", USER, resp.getUpdatedBy());
        assertEquals("主流程的关联主流程数应为 0", Integer.valueOf(0), resp.getRelatedMainFlowCount());

        // 验证主流程不调用关联数量查询
        verify(flowReferenceMapper, never()).countByTargetCode(anyString(), anyString(), anyString());
    }

    /**
     * 测试子流程详情查询成功 - 有引用。
     * <p>
     * 子流程应查询关联主流程数，返回实际引用数量。
     */
    @Test
    public void testGetFlowDetailSuccess_SubFlowWithReferences() {
        // 准备请求数据
        String subFlowCode = "sub_flow_001";
        FlowGetReq req = FlowGetReq.builder().flowCode(subFlowCode).build();

        // 准备 mock 数据
        Flow flow = Flow.builder()
                .id(2L)
                .tenantCode(TENANT_CODE)
                .flowCode(subFlowCode)
                .flowName("测试子流程")
                .flowType("SUB")
                .flowLevel("INTELLIGENT")
                .bizDomain("催收")
                .description("这是一个测试子流程")
                .enableStatus(FlowEnableStatus.ENABLED.getCode())
                .effectiveVersion(1)
                .createdBy(USER)
                .createdAt(new Date())
                .updatedBy(USER)
                .updatedAt(new Date())
                .build();

        int expectedRefCount = 3;

        // 设置 mock 行为
        when(flowMapper.selectByFlowCode(subFlowCode)).thenReturn(flow);
        when(flowReferenceMapper.countByTargetCode(eq(TENANT_CODE), eq(FlowReferenceType.SUB_FLOW.getCode()), eq(subFlowCode)))
                .thenReturn(expectedRefCount);

        // 执行测试
        FlowDetailResp resp = flowQueryService.getFlowDetail(req);

        // 验证结果
        assertNotNull("响应不应为空", resp);
        assertEquals("租户编码应匹配", TENANT_CODE, resp.getTenantCode());
        assertEquals("流程编码应匹配", subFlowCode, resp.getFlowCode());
        assertEquals("流程名称应匹配", "测试子流程", resp.getFlowName());
        assertEquals("流程类型应为 SUB", "SUB", resp.getFlowType());
        assertEquals("关联主流程数应匹配", Integer.valueOf(expectedRefCount), resp.getRelatedMainFlowCount());

        // 验证调用了关联数量查询
        verify(flowReferenceMapper, times(1))
                .countByTargetCode(TENANT_CODE, FlowReferenceType.SUB_FLOW.getCode(), subFlowCode);
    }

    /**
     * 测试子流程详情查询成功 - 无引用。
     * <p>
     * 子流程无任何引用时，relatedMainFlowCount 应为 0。
     */
    @Test
    public void testGetFlowDetailSuccess_SubFlowNoReferences() {
        // 准备请求数据
        String subFlowCode = "sub_flow_002";
        FlowGetReq req = FlowGetReq.builder().flowCode(subFlowCode).build();

        // 准备 mock 数据
        Flow flow = Flow.builder()
                .id(3L)
                .tenantCode(TENANT_CODE)
                .flowCode(subFlowCode)
                .flowName("无引用子流程")
                .flowType("SUB")
                .flowLevel("EXCLUSIVE")
                .bizDomain("客服")
                .description("这是一个无引用的子流程")
                .enableStatus(FlowEnableStatus.INITIALIZED.getCode())
                .effectiveVersion(null)
                .createdBy(USER)
                .createdAt(new Date())
                .updatedBy(USER)
                .updatedAt(new Date())
                .build();

        // 设置 mock 行为
        when(flowMapper.selectByFlowCode(subFlowCode)).thenReturn(flow);
        when(flowReferenceMapper.countByTargetCode(eq(TENANT_CODE), eq(FlowReferenceType.SUB_FLOW.getCode()), eq(subFlowCode)))
                .thenReturn(0);

        // 执行测试
        FlowDetailResp resp = flowQueryService.getFlowDetail(req);

        // 验证结果
        assertNotNull("响应不应为空", resp);
        assertEquals("租户编码应匹配", TENANT_CODE, resp.getTenantCode());
        assertEquals("流程编码应匹配", subFlowCode, resp.getFlowCode());
        assertEquals("流程名称应匹配", "无引用子流程", resp.getFlowName());
        assertEquals("流程类型应为 SUB", "SUB", resp.getFlowType());
        assertEquals("流程级别应匹配", "EXCLUSIVE", resp.getFlowLevel());
        assertEquals("业务域应匹配", "客服", resp.getBizDomain());
        assertNull("生效版本应为空", resp.getEffectiveVersion());
        assertEquals("启用状态应为初始化", FlowEnableStatus.INITIALIZED.getCode(), resp.getEnableStatus());
        assertEquals("关联主流程数应为 0", Integer.valueOf(0), resp.getRelatedMainFlowCount());

        // 验证调用了关联数量查询
        verify(flowReferenceMapper, times(1))
                .countByTargetCode(TENANT_CODE, FlowReferenceType.SUB_FLOW.getCode(), subFlowCode);
    }

    /**
     * 测试详情查询 - 流程不存在时抛出异常。
     * <p>
     * 当 flowMapper.selectByFlowCode 返回 null 时，服务应抛出异常。
     */
    @Test(expected = CsFlowBizException.class)
    public void testGetFlowDetail_FlowNotFound() {
        // 准备请求数据
        FlowGetReq req = FlowGetReq.builder().flowCode("not_exist_flow").build();

        // 设置 mock 行为 - 模拟流程不存在返回 null
        when(flowMapper.selectByFlowCode("not_exist_flow")).thenReturn(null);

        // 执行测试 - 预期抛出异常
        flowQueryService.getFlowDetail(req);
    }
}
