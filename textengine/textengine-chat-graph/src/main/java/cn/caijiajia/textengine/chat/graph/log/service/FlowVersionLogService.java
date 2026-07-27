package cn.caijiajia.textengine.chat.graph.log.service;

import cn.caijiajia.textengine.chat.graph.log.event.FlowVersionOperationEvent;

/**
 * 流程版本日志服务接口。
 * <p>
 * 异步记录流程版本的变更操作日志到 flow_version_log 表。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
public interface FlowVersionLogService {

    /**
     * 异步提交版本操作日志。
     * <p>
     * 将操作事件提交到线程池异步写入 flow_version_log 表。
     *
     * @param event 版本操作事件
     */
    void submit(FlowVersionOperationEvent event);
}
