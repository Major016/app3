package cn.caijiajia.textengine.chat.graph.log.service;

import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;

import java.util.List;

/**
 * 节点实例日志服务接口。
 * <p>
 * 异步提交日志事件到数据库。
 *
 * @author AI
 * @date 2026-05-07
 */
public interface FlowNodeInstanceLogService {

    /**
     * 异步提交节点执行日志。
     *
     * @param event 日志事件
     */
    void submit(FlowLogEvent event);

    /**
     * 异步批量提交节点执行日志。
     *
     * @param events 日志事件列表
     */
    void submit(List<FlowLogEvent> events);
}
