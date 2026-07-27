package cn.caijiajia.textengine.chat.graph.log.service.impl;

import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowNodeInstanceLogMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowNodeInstanceLog;
import cn.caijiajia.textengine.chat.graph.config.FlowConfigs;
import cn.caijiajia.textengine.chat.graph.log.event.FlowLogEvent;
import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import cn.caijiajia.textengine.chat.graph.log.service.FlowNodeInstanceLogService;
import cn.caijiajia.textengine.common.log.detail.EdgeJumpDetail;
import cn.caijiajia.textengine.common.log.detail.FlowLogDetail;
import cn.caijiajia.textengine.common.log.detail.LlmCallDetail;
import cn.caijiajia.textengine.common.log.detail.ServiceCallDetail;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * 节点实例日志服务实现。
 * <p>
 * 使用 flowLogExecutor 线程池异步写入日志到数据库。
 *
 * @author AI
 * @date 2026-05-07
 */
@Service
public class FlowNodeInstanceLogServiceImpl implements FlowNodeInstanceLogService {

    private static final Logger log = LoggerFactory.getLogger(FlowNodeInstanceLogServiceImpl.class);

    @Autowired
    @Qualifier("flowLogExecutor")
    private Executor flowLogExecutor;
    @Autowired
    private FlowNodeInstanceLogMapper flowNodeInstanceLogMapper;
    /** 流程配置 */
    @Autowired
    private FlowConfigs flowConfigs;

    @Override
    public void submit(FlowLogEvent event) {
        if (event == null) {
            return;
        }
        submit(Collections.singletonList(event));
    }

    @Override
    public void submit(List<FlowLogEvent> events) {
        if (events == null || events.isEmpty()) {
            return;
        }
        List<FlowLogEvent> copiedEvents = new ArrayList<>(events);
        flowLogExecutor.execute(() -> {
            try {
                List<FlowNodeInstanceLog> logRecords = new ArrayList<>();
                for (FlowLogEvent event : copiedEvents) {
                    logRecords.add(toLogRecord(event));
                }
                batchInsert(logRecords);
            } catch (RuntimeException e) {
                log.error("异步批量写入节点实例日志失败, size={}", copiedEvents.size(), e);
            }
        });
    }

    /**
     * 转换日志记录。
     *
     * @param event 日志事件
     * @return 数据库日志记录
     */
    private FlowNodeInstanceLog toLogRecord(FlowLogEvent event) {
        Date now = new Date();
        String title = truncateTitle(defaultString(event.getTitle()));
        return FlowNodeInstanceLog.builder()
                .tenantCode(defaultString(event.getTenantCode()))
                .instanceId(defaultString(event.getInstanceId()))
                .nodeInstanceId(defaultString(event.getNodeInstanceId()))
                .seqNo(defaultInt(event.getSeqNo()))
                .logType(event.getLogType() != null ? event.getLogType().getCode() : "")
                .eventTime(now)
                .title(title)
                .durationMs(defaultInt(event.getDurationMs()))
                .logDetail(toLogDetailJson(event, now, title))
                .createdBy(Constants.SYS_USER)
                .updatedBy(Constants.SYS_USER)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    /**
     * 按配置批量插入日志记录。
     *
     * @param logRecords 日志记录列表
     */
    private void batchInsert(List<FlowNodeInstanceLog> logRecords) {
        int size = normalizeBatchSize();
        for (int start = 0; start < logRecords.size(); start += size) {
            int end = Math.min(start + size, logRecords.size());
            flowNodeInstanceLogMapper.batchInsert(logRecords.subList(start, end));
        }
    }

    /**
     * 获取有效批量大小。
     *
     * @return 批量大小
     */
    private int normalizeBatchSize() {
        Integer batchSize = flowConfigs == null || flowConfigs.getFlowLogConfig() == null
                ? null : flowConfigs.getFlowLogConfig().getBatchSize();
        return batchSize == null || batchSize <= 0 ? Constants.DEFAULT_FLOW_LOG_BATCH_SIZE : batchSize;
    }

    /**
     * 获取非 null 字符串。
     *
     * @param value 原始字符串
     * @return 非 null 字符串
     */
    private String defaultString(String value) {
        return value == null ? "" : value;
    }

    /**
     * 获取非 null 整数。
     *
     * @param value 原始整数
     * @return 非 null 整数
     */
    private Integer defaultInt(Integer value) {
        return value == null ? 0 : value;
    }

    /**
     * 将日志详情序列化为 JSON 对象字符串。
     *
     * @param event 日志事件
     * @param now   事件落库时间
     * @param title 受数据库字段长度约束后的标题
     * @return JSON 对象字符串
     */
    private String toLogDetailJson(FlowLogEvent event, Date now, String title) {
        FlowLogDetail detail = event.getLogDetail();
        if (detail == null) {
            detail = new EmptyFlowLogDetail();
        }
        fillCommonDetail(event, now, title, detail);
        normalizeDetail(detail);
        return JSON.toJSONString(detail);
    }

    /**
     * 补齐 PRD 要求的调试日志公共字段。
     *
     * @param event  日志事件
     * @param now    事件落库时间
     * @param title  受数据库字段长度约束后的标题
     * @param detail 日志详情
     */
    private void fillCommonDetail(FlowLogEvent event, Date now, String title, FlowLogDetail detail) {
        detail.setTs(now.getTime());
        detail.setType(event.getLogType() == null ? "" : event.getLogType().getCode());
        detail.setTitle(title);
        if (isCallDetail(detail)) {
            detail.setDurationMs(defaultInt(event.getDurationMs()));
        }
        detail.setNodeCode(defaultString(event.getNodeCode()));
        detail.setNodeName(defaultString(event.getNodeName()));
        detail.setNodeType(normalizeNodeType(event.getNodeType()));
        detail.setFlowCode(defaultString(event.getFlowCode()));
        detail.setFlowName(defaultString(event.getFlowName()));
        detail.setFlowVersion(defaultString(event.getFlowVersion()));
        detail.setRunMode(defaultString(event.getRunMode()));
    }

    /**
     * 规范化日志详情中 PRD 枚举字段的取值。
     *
     * @param detail 日志详情
     */
    private void normalizeDetail(FlowLogDetail detail) {
        if (detail instanceof EdgeJumpDetail) {
            EdgeJumpDetail edgeJumpDetail = (EdgeJumpDetail) detail;
            edgeJumpDetail.setEdgeType(normalizeEnumCode(edgeJumpDetail.getEdgeType()));
        }
        if (detail instanceof LlmCallDetail) {
            LlmCallDetail llmCallDetail = (LlmCallDetail) detail;
            llmCallDetail.setPurpose(normalizeLlmPurpose(llmCallDetail.getPurpose()));
        }
    }

    /**
     * 判断日志详情是否为外部调用事件详情。
     *
     * @param detail 日志详情
     * @return true 表示日志详情属于外部调用事件
     */
    private boolean isCallDetail(FlowLogDetail detail) {
        return detail instanceof LlmCallDetail || detail instanceof ServiceCallDetail;
    }

    /**
     * 规范化普通枚举编码。
     *
     * @param value 原始枚举编码
     * @return PRD 使用的大写枚举编码
     */
    private String normalizeEnumCode(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < value.length(); index++) {
            char ch = value.charAt(index);
            if (Character.isUpperCase(ch) && index > 0) {
                builder.append('_');
            }
            builder.append(Character.toUpperCase(ch));
        }
        return builder.toString();
    }

    /**
     * 规范化节点类型编码。
     *
     * @param value 原始节点类型编码
     * @return PRD 使用的节点类型编码
     */
    private String normalizeNodeType(String value) {
        if (value == null || value.isEmpty() || value.startsWith("SESSION_")) {
            return defaultString(value);
        }
        if (value.equals(value.toUpperCase())) {
            return value;
        }
        return normalizeEnumCode(value);
    }

    /**
     * 规范化 LLM 调用用途编码。
     *
     * @param purpose 原始调用用途
     * @return PRD 使用的调用用途
     */
    private String normalizeLlmPurpose(String purpose) {
        if ("INTENT_CLASSIFY".equals(purpose)) {
            return "INTENT";
        }
        if ("REPLY_GENERATE".equals(purpose)) {
            return "REPLY";
        }
        return purpose == null ? "" : purpose;
    }

    /**
     * 截断日志标题，避免用户输入或机器人回复直接作为标题时超过数据库字段长度。
     *
     * @param title 原始标题
     * @return 可安全落库的标题
     */
    private String truncateTitle(String title) {
        if (title == null || title.length() <= Constants.FLOW_LOG_TITLE_MAX_LENGTH) {
            return title;
        }
        return title.substring(0, Constants.FLOW_LOG_TITLE_MAX_LENGTH);
    }

    /**
     * 空日志详情，用于无特定参数的事件承载公共字段。
     */
    private static class EmptyFlowLogDetail extends FlowLogDetail {

        private static final long serialVersionUID = 1L;
    }
}
