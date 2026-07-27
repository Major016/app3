package cn.caijiajia.textengine.chat.graph.log.service.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionAction;
import cn.caijiajia.textengine.chat.graph.common.constant.TriggerType;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowVersionLogMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersionLog;
import cn.caijiajia.textengine.chat.graph.log.event.FlowVersionOperationEvent;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.beans.factory.annotation.Qualifier;

import java.time.LocalDateTime;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * FlowVersionLogServiceImpl 单元测试。
 * <p>
 * 测试范围：异步日志提交、日志记录构建、异常处理。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
@RunWith(MockitoJUnitRunner.class)
public class FlowVersionLogServiceImplTest {

    private static final String TENANT_CODE = "test_tenant";
    private static final String FLOW_CODE = "vasRefundFlow";
    private static final String OPERATOR = "test_user";

    @Mock
    private FlowVersionLogMapper flowVersionLogMapper;

    @Mock
    @Qualifier("flowLogExecutor")
    private Executor flowLogExecutor;

    @InjectMocks
    private FlowVersionLogServiceImpl flowVersionLogService;

    private FlowVersionOperationEvent event;

    @Before
    public void setUp() {
        event = FlowVersionOperationEvent.builder()
                .tenantCode(TENANT_CODE)
                .flowCode(FLOW_CODE)
                .version(1)
                .action(FlowVersionAction.START_DRY_RUN)
                .fromStatus("DRAFT")
                .toStatus("DRY_RUN")
                .operator(OPERATOR)
                .triggerType(TriggerType.MANUAL)
                .remark("开始空跑")
                .timestamp(LocalDateTime.now())
                .build();

        // 模拟线程池立即执行
        doAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return null;
        }).when(flowLogExecutor).execute(any(Runnable.class));
    }

    /**
     * 测试异步提交日志成功。
     */
    @Test
    public void testSubmit_Success() {
        flowVersionLogService.submit(event);

        verify(flowLogExecutor).execute(any(Runnable.class));
        verify(flowVersionLogMapper).save(any(FlowVersionLog.class));
    }

    /**
     * 测试日志记录字段正确映射。
     */
    @Test
    public void testSubmit_FieldMapping() {
        ArgumentCaptor<FlowVersionLog> logCaptor = ArgumentCaptor.forClass(FlowVersionLog.class);

        flowVersionLogService.submit(event);

        verify(flowVersionLogMapper).save(logCaptor.capture());

        FlowVersionLog savedLog = logCaptor.getValue();
        assertEquals(TENANT_CODE, savedLog.getTenantCode());
        assertEquals(FLOW_CODE, savedLog.getFlowCode());
        assertEquals(Integer.valueOf(1), savedLog.getVersion());
        assertEquals(FlowVersionAction.START_DRY_RUN.getCode(), savedLog.getAction());
        assertEquals("DRAFT", savedLog.getFromStatus());
        assertEquals("DRY_RUN", savedLog.getToStatus());
        assertEquals(OPERATOR, savedLog.getOperator());
        assertEquals(TriggerType.MANUAL.getCode(), savedLog.getTriggerType());
        assertEquals("开始空跑", savedLog.getRemark());
    }

    /**
     * 测试不同操作类型的日志记录。
     */
    @Test
    public void testSubmit_DifferentActionTypes() {
        // 测试发布类型
        event.setAction(FlowVersionAction.PUBLISH);
        flowVersionLogService.submit(event);
        verify(flowVersionLogMapper).save(any(FlowVersionLog.class));

        // 测试回滚类型
        reset(flowVersionLogMapper);
        event.setAction(FlowVersionAction.ROLLBACK);
        flowVersionLogService.submit(event);
        verify(flowVersionLogMapper).save(any(FlowVersionLog.class));

        // 测试自动废弃类型
        reset(flowVersionLogMapper);
        event.setAction(FlowVersionAction.AUTO_DEPRECATE);
        flowVersionLogService.submit(event);
        verify(flowVersionLogMapper).save(any(FlowVersionLog.class));
    }

    /**
     * 测试日志写入异常 - 不应抛出异常。
     */
    @Test
    public void testSubmit_WriteException() {
        doThrow(new RuntimeException("数据库写入失败"))
                .when(flowVersionLogMapper).save(any(FlowVersionLog.class));

        // 不应抛出异常，应优雅处理
        flowVersionLogService.submit(event);

        verify(flowLogExecutor).execute(any(Runnable.class));
        verify(flowVersionLogMapper).save(any(FlowVersionLog.class));
    }

    /**
     * 测试空事件处理。
     */
    @Test
    public void testSubmit_NullFields() {
        FlowVersionOperationEvent emptyEvent = FlowVersionOperationEvent.builder()
                .tenantCode(TENANT_CODE)
                .flowCode(FLOW_CODE)
                .version(1)
                .action(FlowVersionAction.CREATE)
                .operator(OPERATOR)
                .timestamp(LocalDateTime.now())
                // fromStatus, toStatus, remark 为空
                .build();

        flowVersionLogService.submit(emptyEvent);

        verify(flowVersionLogMapper).save(any(FlowVersionLog.class));
    }

    /**
     * 测试静态工厂方法 manual()。
     */
    @Test
    public void testStaticFactory_Manual() {
        FlowVersionOperationEvent manualEvent = FlowVersionOperationEvent.manual(
                TENANT_CODE, FLOW_CODE, 1, FlowVersionAction.PUBLISH, OPERATOR);

        assertEquals(TENANT_CODE, manualEvent.getTenantCode());
        assertEquals(FLOW_CODE, manualEvent.getFlowCode());
        assertEquals(Integer.valueOf(1), manualEvent.getVersion());
        assertEquals(FlowVersionAction.PUBLISH, manualEvent.getAction());
        assertEquals(OPERATOR, manualEvent.getOperator());
        assertEquals(TriggerType.MANUAL, manualEvent.getTriggerType());
        assertNotNull(manualEvent.getTimestamp());
    }

    /**
     * 测试静态工厂方法 auto()。
     */
    @Test
    public void testStaticFactory_Auto() {
        FlowVersionOperationEvent autoEvent = FlowVersionOperationEvent.auto(
                TENANT_CODE, FLOW_CODE, 1, FlowVersionAction.END_DRY_RUN, "空跑到期自动结束");

        assertEquals(TENANT_CODE, autoEvent.getTenantCode());
        assertEquals(FLOW_CODE, autoEvent.getFlowCode());
        assertEquals(Integer.valueOf(1), autoEvent.getVersion());
        assertEquals(FlowVersionAction.END_DRY_RUN, autoEvent.getAction());
        assertEquals("system", autoEvent.getOperator());
        assertEquals(TriggerType.AUTO, autoEvent.getTriggerType());
        assertEquals("空跑到期自动结束", autoEvent.getRemark());
        assertNotNull(autoEvent.getTimestamp());
    }

    /**
     * 测试静态工厂方法 system()。
     */
    @Test
    public void testStaticFactory_System() {
        FlowVersionOperationEvent systemEvent = FlowVersionOperationEvent.system(
                TENANT_CODE, FLOW_CODE, 1, FlowVersionAction.AUTO_DEPRECATE, "版本自动废弃");

        assertEquals(TENANT_CODE, systemEvent.getTenantCode());
        assertEquals(FLOW_CODE, systemEvent.getFlowCode());
        assertEquals(Integer.valueOf(1), systemEvent.getVersion());
        assertEquals(FlowVersionAction.AUTO_DEPRECATE, systemEvent.getAction());
        assertEquals("system", systemEvent.getOperator());
        assertEquals(TriggerType.SYSTEM, systemEvent.getTriggerType());
        assertEquals("版本自动废弃", systemEvent.getRemark());
        assertNotNull(systemEvent.getTimestamp());
    }
}
