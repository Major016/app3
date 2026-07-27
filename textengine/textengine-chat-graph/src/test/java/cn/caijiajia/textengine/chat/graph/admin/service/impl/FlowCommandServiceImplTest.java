package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.CommonValidator;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.FlowValidator;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEnableStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.dao.FlowRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowStatisticRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowVersionRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import cn.caijiajia.textengine.chat.graph.log.service.FlowVersionLogService;
import cn.caijiajia.textengine.common.req.api.csflow.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * FlowCommandServiceImpl 单元测试。
 * <p>
 * 测试范围：流程的写操作（创建、删除、启停、修改）。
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
public class FlowCommandServiceImplTest {

    protected static final String TENANT_CODE = "test_tenant";
    protected static final String USER = "test_user";
    protected static final String FLOW_CODE = "test_flow";
    protected static final String FLOW_NAME = "测试流程";

    @Mock
    protected FlowRepository flowRepository;

    @Mock
    protected FlowVersionRepository flowVersionRepository;

    @Mock
    protected FlowStatisticRepository flowStatisticRepository;

    @Mock
    protected CommonValidator commonValidator;

    @Mock
    protected FlowValidator flowValidator;

    @Mock
    protected FlowVersionLogService flowVersionLogService;

    @InjectMocks
    private FlowCommandServiceImpl flowCommandService;

    @Before
    public void setUp() {
        ParameterThreadLocal.setTenantCode(TENANT_CODE);
        ParameterThreadLocal.setName(USER);
    }

    @After
    public void tearDown() {
        ParameterThreadLocal.clear();
    }

    // ======================== 新建流程测试 ========================

    /**
     * 测试新建流程成功，自动创建草稿版本1。
     */
    @Test
    public void testCreateFlowSuccess() {
        FlowCreateReq req = FlowCreateReq.builder()
                .tenantCode(TENANT_CODE)
                .flowCode(FLOW_CODE)
                .flowType("MAIN")
                .build();

        when(commonValidator.requireOperator()).thenReturn(USER);
        doNothing().when(flowValidator).ensureCodeValid(FLOW_CODE, null);
        doNothing().when(flowRepository).save(any(Flow.class));
        doNothing().when(flowVersionRepository).saveVersion(any(FlowVersion.class));

        flowCommandService.createFlow(req);

        verify(commonValidator).requireOperator();
        verify(flowValidator).ensureCodeValid(FLOW_CODE, null);
        verify(flowRepository, times(1)).save(any(Flow.class));
        verify(flowVersionRepository, times(1)).saveVersion(argThat(v ->
                v.getFlowCode().equals(FLOW_CODE) &&
                v.getVersion().equals(1) &&
                v.getStatus().equals(FlowVersionStatus.DRAFT.getCode())
        ));
    }

    /**
     * 测试新建流程失败-流程编码已存在。
     */
    @Test(expected = CsFlowBizException.class)
    public void testCreateFlowCodeExists() {
        FlowCreateReq req = FlowCreateReq.builder()
                .tenantCode(TENANT_CODE)
                .flowCode(FLOW_CODE)
                .build();

        when(commonValidator.requireOperator()).thenReturn(USER);
        doThrow(new CsFlowBizException(CsFlowErrorCode.FLOW_CODE_EXISTS.getCode(),
                "流程编码已存在: " + FLOW_CODE))
                .when(flowValidator).ensureCodeValid(FLOW_CODE, null);

        flowCommandService.createFlow(req);
    }

    // ======================== 修改基本信息测试 ========================

    /**
     * 测试修改基本信息成功。
     */
    @Test
    public void testUpdateFlowBasicInfoSuccess() {
        FlowUpdateReq req = FlowUpdateReq.builder()
                .flowCode(FLOW_CODE)
                .flowName("新流程名称")
                .build();

        Flow existingFlow = Flow.builder()
                .id(1L).flowCode(FLOW_CODE).flowName("旧流程名称")
                .build();

        when(commonValidator.requireOperator()).thenReturn(USER);
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(existingFlow);
        doNothing().when(flowValidator).ensureNameUnique("新流程名称", FLOW_CODE);

        flowCommandService.updateFlowBasicInfo(req);

        // 验证调用了 updateByPrimaryKey，传入包含更新字段的新对象
        verify(flowRepository, times(1)).updateByPrimaryKey(any(Flow.class));
    }

    /**
     * 测试修改基本信息失败-流程不存在。
     */
    @Test(expected = CsFlowBizException.class)
    public void testUpdateFlowBasicInfoFlowNotFound() {
        FlowUpdateReq req = FlowUpdateReq.builder()
                .flowCode("non_exist")
                .flowName("新流程名称")
                .build();

        when(commonValidator.requireOperator()).thenReturn(USER);
        when(flowRepository.findByFlowCode("non_exist")).thenReturn(null);

        flowCommandService.updateFlowBasicInfo(req);
    }

    // ======================== 删除流程测试 ========================

    /**
     * 测试删除流程成功。
     */
    @Test
    public void testDeleteFlowSuccess() {
        FlowDeleteReq req = FlowDeleteReq.builder().flowCode(FLOW_CODE).build();
        Flow flow = Flow.builder().id(1L).flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.INITIALIZED.getCode())
                .effectiveVersion(null).build();

        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);
        when(flowRepository.deleteIfMatch(1L, FlowEnableStatus.INITIALIZED.getCode())).thenReturn(1);
        when(flowVersionRepository.deleteByFlowCode(FLOW_CODE)).thenReturn(1);
        doNothing().when(flowStatisticRepository).deleteByFlowCode(FLOW_CODE);

        flowCommandService.deleteFlow(req);

        verify(flowValidator).ensureDeleteAllowed(flow);
        verify(flowRepository).deleteIfMatch(1L, FlowEnableStatus.INITIALIZED.getCode());
        verify(flowVersionRepository).deleteByFlowCode(FLOW_CODE);
        verify(flowStatisticRepository).deleteByFlowCode(FLOW_CODE);
    }

    /**
     * 测试删除流程失败-流程不存在。
     */
    @Test(expected = CsFlowBizException.class)
    public void testDeleteFlowFlowNotFound() {
        FlowDeleteReq req = FlowDeleteReq.builder().flowCode("non_exist").build();

        when(flowRepository.findByFlowCode("non_exist")).thenReturn(null);

        flowCommandService.deleteFlow(req);
    }

    // ======================== 启用流程测试 ========================

    /**
     * 测试启用流程成功。
     */
    @Test
    public void testEnableFlowSuccess() {
        FlowEnableReq req = FlowEnableReq.builder().flowCode(FLOW_CODE).build();
        Flow flow = Flow.builder().id(1L).flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.DISABLED.getCode())
                .effectiveVersion(1).build();

        when(commonValidator.requireOperator()).thenReturn(USER);
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);
        when(flowRepository.updateIfMatch(any(Flow.class), eq(FlowEnableStatus.DISABLED.getCode()))).thenReturn(1);

        flowCommandService.enableFlow(req);

        verify(flowValidator).ensureEnableAllowed(flow);
        verify(flowRepository).updateIfMatch(any(Flow.class), eq(FlowEnableStatus.DISABLED.getCode()));
    }

    /**
     * 测试启用流程失败-流程不存在。
     */
    @Test(expected = CsFlowBizException.class)
    public void testEnableFlowFlowNotFound() {
        FlowEnableReq req = FlowEnableReq.builder().flowCode("non_exist").build();

        when(commonValidator.requireOperator()).thenReturn(USER);
        when(flowRepository.findByFlowCode("non_exist")).thenReturn(null);

        flowCommandService.enableFlow(req);
    }

    // ======================== 停用流程测试 ========================

    /**
     * 测试停用流程成功。
     */
    @Test
    public void testDisableFlowSuccess() {
        FlowDisableReq req = FlowDisableReq.builder().flowCode(FLOW_CODE).build();
        Flow flow = Flow.builder().id(1L).flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();

        when(commonValidator.requireOperator()).thenReturn(USER);
        when(flowRepository.findByFlowCode(FLOW_CODE)).thenReturn(flow);
        when(flowRepository.updateIfMatch(any(Flow.class), eq(FlowEnableStatus.ENABLED.getCode()))).thenReturn(1);

        flowCommandService.disableFlow(req);

        verify(flowValidator).ensureDisableAllowed(flow);
        verify(flowRepository).updateIfMatch(any(Flow.class), eq(FlowEnableStatus.ENABLED.getCode()));
    }

    /**
     * 测试停用流程失败-流程不存在。
     */
    @Test(expected = CsFlowBizException.class)
    public void testDisableFlowFlowNotFound() {
        FlowDisableReq req = FlowDisableReq.builder().flowCode("non_exist").build();

        when(commonValidator.requireOperator()).thenReturn(USER);
        when(flowRepository.findByFlowCode("non_exist")).thenReturn(null);

        flowCommandService.disableFlow(req);
    }
}
