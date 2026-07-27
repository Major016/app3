package cn.caijiajia.textengine.chat.graph.log.service.impl;

import cn.caijiajia.textengine.chat.graph.common.constant.TriggerType;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowVersionLogMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersionLog;
import cn.caijiajia.textengine.chat.graph.log.event.FlowVersionOperationEvent;
import cn.caijiajia.textengine.chat.graph.log.service.FlowVersionLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Date;
import java.util.concurrent.Executor;

/**
 * 流程版本日志服务实现。
 * <p>
 * 使用 flowLogExecutor 线程池异步写入日志到 flow_version_log 表。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
@Service
public class FlowVersionLogServiceImpl implements FlowVersionLogService {

    private static final Logger log = LoggerFactory.getLogger(FlowVersionLogServiceImpl.class);

    @Autowired
    @Qualifier("flowLogExecutor")
    private Executor flowLogExecutor;

    @Autowired
    private FlowVersionLogMapper flowVersionLogMapper;

    @Override
    public void submit(FlowVersionOperationEvent event) {
        flowLogExecutor.execute(() -> {
            try {
                FlowVersionLog logRecord = buildLogRecord(event);
                flowVersionLogMapper.save(logRecord);
            } catch (Exception e) {
                log.error("异步写入版本操作日志失败, flowCode={}, version={}, action={}",
                        event.getFlowCode(), event.getVersion(), event.getAction(), e);
            }
        });
    }

    /**
     * 构建日志记录实体。
     *
     * @param event 版本操作事件
     * @return 日志记录实体
     */
    private FlowVersionLog buildLogRecord(FlowVersionOperationEvent event) {
        Date now = Date.from(event.getTimestamp().atZone(ZoneId.systemDefault()).toInstant());
        return FlowVersionLog.builder()
                .tenantCode(event.getTenantCode())
                .flowCode(event.getFlowCode())
                .version(event.getVersion())
                .action(event.getAction().getCode())
                .fromStatus(event.getFromStatus())
                .toStatus(event.getToStatus())
                .operator(event.getOperator())
                .triggerType(resolveTriggerType(event).getCode())
                .remark(event.getRemark())
                .createdBy(event.getOperator())
                .updatedBy(event.getOperator())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    /**
     * 解析日志触发类型。
     *
     * @param event 版本操作事件
     * @return 触发类型，事件未指定时按手动触发处理
     */
    private TriggerType resolveTriggerType(FlowVersionOperationEvent event) {
        if (event.getTriggerType() == null) {
            return TriggerType.MANUAL;
        }
        return event.getTriggerType();
    }
}
