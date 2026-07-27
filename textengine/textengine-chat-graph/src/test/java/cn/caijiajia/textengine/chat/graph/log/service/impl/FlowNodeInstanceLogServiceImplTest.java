package cn.caijiajia.textengine.chat.graph.log.service.impl;

import cn.caijiajia.textengine.chat.graph.config.FlowConfigs;
import cn.caijiajia.textengine.chat.graph.config.configbean.FlowLogConfig;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowNodeInstanceLogMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstanceLog;
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import cn.caijiajia.textengine.common.enums.csflow.DebugLogType;
import cn.caijiajia.textengine.common.log.detail.EdgeJumpDetail;
import cn.caijiajia.textengine.common.log.detail.LlmCallDetail;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 节点实例日志服务测试。
 *
 * @author AI
 * @since 2026-05-20
 */
public class FlowNodeInstanceLogServiceImplTest {

    /**
     * 验证批量提交日志时按配置 batchSize 切分后批量写入。
     */
    @Test
    public void submitShouldSplitBatchInsertByConfiguredBatchSize() {
        FlowNodeInstanceLogMapper logMapper = Mockito.mock(FlowNodeInstanceLogMapper.class);
        FlowNodeInstanceLogServiceImpl service = new FlowNodeInstanceLogServiceImpl();
        ReflectionTestUtils.setField(service, "flowNodeInstanceLogMapper", logMapper);
        ReflectionTestUtils.setField(service, "flowLogExecutor", directExecutor());
        ReflectionTestUtils.setField(service, "flowConfigs", flowConfigs(2));

        service.submit(events(5));

        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(logMapper, Mockito.times(3)).batchInsert(captor.capture());
        assertEquals(2, captor.getAllValues().get(0).size());
        assertEquals(2, captor.getAllValues().get(1).size());
        assertEquals(1, captor.getAllValues().get(2).size());
    }

    /**
     * 验证日志详情落库时补齐 PRD 公共字段，并规范化 detail 内的枚举编码。
     */
    @Test
    public void submitShouldPersistCommonFieldsAndNormalizeDetailEnums() {
        FlowNodeInstanceLogMapper logMapper = Mockito.mock(FlowNodeInstanceLogMapper.class);
        FlowNodeInstanceLogServiceImpl service = new FlowNodeInstanceLogServiceImpl();
        ReflectionTestUtils.setField(service, "flowNodeInstanceLogMapper", logMapper);
        ReflectionTestUtils.setField(service, "flowLogExecutor", directExecutor());
        ReflectionTestUtils.setField(service, "flowConfigs", flowConfigs(10));

        service.submit(FlowLogEvent.builder()
                .tenantCode("T001")
                .instanceId("FI001")
                .nodeInstanceId("NI001")
                .nodeCode("start")
                .nodeName("开始")
                .nodeType("START")
                .flowCode("vasInvoice")
                .flowName("发票流程")
                .flowVersion("3")
                .runMode("TEST")
                .seqNo(1)
                .logType(DebugLogType.EDGE_JUMP)
                .title("边跳转")
                .durationMs(0)
                .logDetail(EdgeJumpDetail.builder()
                        .edgeType("userSay")
                        .targetNodeCode("confirm")
                        .targetNodeName("确认")
                        .build())
                .build());

        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(logMapper).batchInsert(captor.capture());
        FlowNodeInstanceLog logRecord = (FlowNodeInstanceLog) captor.getValue().get(0);
        JSONObject detail = JSON.parseObject(logRecord.getLogDetail());
        assertTrue(detail.getLongValue("ts") > 0L);
        assertEquals("EDGE_JUMP", detail.getString("type"));
        assertEquals("边跳转", detail.getString("title"));
        assertTrue(!detail.containsKey("durationMs"));
        assertEquals("start", detail.getString("nodeCode"));
        assertEquals("开始", detail.getString("nodeName"));
        assertEquals("START", detail.getString("nodeType"));
        assertEquals("vasInvoice", detail.getString("flowCode"));
        assertEquals("发票流程", detail.getString("flowName"));
        assertEquals("3", detail.getString("flowVersion"));
        assertEquals("TEST", detail.getString("runMode"));
        assertEquals("USER_SAY", detail.getString("edgeType"));
    }

    /**
     * 验证 LLM 调用用途按会话日志 PRD 输出。
     */
    @Test
    public void submitShouldNormalizeLlmPurpose() {
        FlowNodeInstanceLogMapper logMapper = Mockito.mock(FlowNodeInstanceLogMapper.class);
        FlowNodeInstanceLogServiceImpl service = new FlowNodeInstanceLogServiceImpl();
        ReflectionTestUtils.setField(service, "flowNodeInstanceLogMapper", logMapper);
        ReflectionTestUtils.setField(service, "flowLogExecutor", directExecutor());
        ReflectionTestUtils.setField(service, "flowConfigs", flowConfigs(10));

        service.submit(FlowLogEvent.builder()
                .tenantCode("T001")
                .instanceId("FI001")
                .nodeInstanceId("NI001")
                .seqNo(1)
                .logType(DebugLogType.LLM_CALL)
                .title("LLM INTENT_CLASSIFY")
                .durationMs(12)
                .logDetail(LlmCallDetail.builder()
                        .purpose("INTENT_CLASSIFY")
                        .success(true)
                        .build())
                .build());

        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(logMapper).batchInsert(captor.capture());
        FlowNodeInstanceLog logRecord = (FlowNodeInstanceLog) captor.getValue().get(0);
        JSONObject detail = JSON.parseObject(logRecord.getLogDetail());
        assertEquals("INTENT", detail.getString("purpose"));
        assertEquals(12, detail.getIntValue("durationMs"));
    }

    /**
     * 验证标题入库前会按数据库字段长度截断，并同步写入日志详情公共字段。
     */
    @Test
    public void submitShouldTruncateLongTitleBeforePersisting() {
        FlowNodeInstanceLogMapper logMapper = Mockito.mock(FlowNodeInstanceLogMapper.class);
        FlowNodeInstanceLogServiceImpl service = new FlowNodeInstanceLogServiceImpl();
        ReflectionTestUtils.setField(service, "flowNodeInstanceLogMapper", logMapper);
        ReflectionTestUtils.setField(service, "flowLogExecutor", directExecutor());
        ReflectionTestUtils.setField(service, "flowConfigs", flowConfigs(10));
        String longTitle = repeat("用户输入", 100);

        service.submit(FlowLogEvent.builder()
                .tenantCode("T001")
                .instanceId("FI001")
                .nodeInstanceId("NI001")
                .seqNo(1)
                .logType(DebugLogType.USER_INPUT)
                .title(longTitle)
                .durationMs(0)
                .build());

        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);
        Mockito.verify(logMapper).batchInsert(captor.capture());
        FlowNodeInstanceLog logRecord = (FlowNodeInstanceLog) captor.getValue().get(0);
        JSONObject detail = JSON.parseObject(logRecord.getLogDetail());
        assertEquals(Constants.FLOW_LOG_TITLE_MAX_LENGTH, logRecord.getTitle().length());
        assertEquals(Constants.FLOW_LOG_TITLE_MAX_LENGTH, detail.getString("title").length());
        assertEquals(logRecord.getTitle(), detail.getString("title"));
    }

    /**
     * 构造直接执行任务的 Executor。
     *
     * @return 直接执行任务的 Executor
     */
    private Executor directExecutor() {
        return Runnable::run;
    }

    /**
     * 构造流程配置。
     *
     * @param batchSize 批量入库数量
     * @return 流程配置
     */
    private FlowConfigs flowConfigs(Integer batchSize) {
        FlowConfigs flowConfigs = new FlowConfigs();
        ReflectionTestUtils.setField(flowConfigs, "flowLogConfig", FlowLogConfig.builder()
                .batchSize(batchSize)
                .build());
        return flowConfigs;
    }

    /**
     * 构造日志事件列表。
     *
     * @param size 事件数量
     * @return 日志事件列表
     */
    private List<FlowLogEvent> events(int size) {
        List<FlowLogEvent> events = new ArrayList<FlowLogEvent>();
        for (int index = 0; index < size; index++) {
            events.add(FlowLogEvent.builder()
                    .tenantCode("T001")
                    .instanceId("FI001")
                    .nodeInstanceId("NI" + index)
                    .seqNo(index + 1)
                    .logType(DebugLogType.LLM_CALL)
                    .title("节点执行")
                    .durationMs(1)
                    .build());
        }
        return events;
    }

    /**
     * 重复字符串。
     *
     * @param value 原始字符串
     * @param times 重复次数
     * @return 重复后的字符串
     */
    private String repeat(String value, int times) {
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < times; index++) {
            builder.append(value);
        }
        return builder.toString();
    }
}
