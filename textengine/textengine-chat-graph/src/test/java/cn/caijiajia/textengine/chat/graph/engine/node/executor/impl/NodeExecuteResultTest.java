package cn.caijiajia.textengine.chat.graph.engine.node.executor.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEndReason;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowNodeType;
import cn.caijiajia.textengine.chat.graph.engine.node.executor.NodeExecuteResult;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * NodeExecuteResult 工厂方法单元测试。
 *
 * @author AI
 * @since 2026-05-09
 */
public class NodeExecuteResultTest {

    /**
     * 验证 waitingInput 工厂方法设置正确的字段值。
     */
    @Test
    public void waitingInputShouldSetCorrectFields() {
        NodeExecuteResult result = NodeExecuteResult.waitingInput(
                "node1", FlowNodeType.FILL_SLOT, "请输入您的姓名");

        assertEquals("node1", result.getNodeId());
        assertEquals(FlowNodeType.FILL_SLOT, result.getNodeType());
        assertEquals(FlowNodeStatus.WAITING_INPUT, result.getNodeStatus());
        assertEquals("请输入您的姓名", result.getReplyText());
        assertTrue(result.getWaitingInput());
        assertFalse(result.getFinished());
    }

    /**
     * 验证 finished 带 replyText 重载设置正确的字段值。
     */
    @Test
    public void finishedWithReplyShouldSetCorrectFields() {
        NodeExecuteResult result = NodeExecuteResult.finished(
                "node1", FlowNodeType.FILL_SLOT,
                FlowEndReason.STAY_COUNT_EXCEEDED,
                "采集超时");

        assertEquals("node1", result.getNodeId());
        assertEquals(FlowNodeType.FILL_SLOT, result.getNodeType());
        assertEquals(FlowEndReason.STAY_COUNT_EXCEEDED, result.getFinishReason());
        assertEquals("采集超时", result.getReplyText());
        assertTrue(result.getFinished());
        assertFalse(result.getWaitingInput());
    }
}
