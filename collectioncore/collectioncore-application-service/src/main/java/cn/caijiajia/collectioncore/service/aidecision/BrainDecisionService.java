package cn.caijiajia.collectioncore.service.aidecision;

import cn.caijiajia.collectioncore.common.req.aidecision.DailyTimelineInitReq;
import cn.caijiajia.collectioncore.domain.bo.aidecision.ExecutionTimelineBo;
import cn.caijiajia.collectioncore.domain.enums.aidecision.ExecutionTimelineStatus;
import cn.caijiajia.collectioncore.domain.enums.aidecision.TriggerType;
import cn.caijiajia.collectioncore.repository.aidecision.ExecutionTimelineRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.*;

/**
 * 大脑决策服务
 * <p>
 * 大脑产出的时间线数据实时落入 execution_timeline 表。
 * 供上层业务逻辑（如每日初始化 Job）调用，将案件当日执行计划写入时间线。
 * </p>
 *
 * @author claude
 * @date 2026/05/11
 */
@Service
@Slf4j
public class BrainDecisionService {

    @Autowired
    private ExecutionTimelineRepository executionTimelineRepository;

    /**
     * 初始化案件每日执行时间线
     * <p>
     * 由上层业务逻辑（如每日初始化 Job）调用，将案件当日执行计划写入 execution_timeline 表。
     * 内置幂等判断：若该案件当日已有时间线记录则跳过，避免重复写入；
     * 行级幂等由 uk_case_date_time 唯一索引 + DuplicateKeyException 兜底。
     * </p>
     *
     * @param req 初始化请求
     * @return true=初始化成功，false=跳过（已存在或参数不合法）
     */
    public boolean initDailyTimeline(DailyTimelineInitReq req) {
        if (req == null) {
            log.warn("initDailyTimeline: req 为空，跳过");
            return false;
        }

        String caseId = req.getCaseId();
        String uid = req.getUid();
        String scheduleDateStr = req.getScheduleDate();
        List<DailyTimelineInitReq.TimelineNode> timelineList = req.getTimelineList();

        // 参数校验
        if (StringUtils.isBlank(caseId)) {
            log.warn("initDailyTimeline: caseId 为空，跳过");
            return false;
        }
        if (StringUtils.isBlank(scheduleDateStr)) {
            log.warn("initDailyTimeline: scheduleDate 为空，跳过: caseId={}", caseId);
            return false;
        }
        if (CollectionUtils.isEmpty(timelineList)) {
            log.warn("initDailyTimeline: timelineList 为空，跳过: caseId={}", caseId);
            return false;
        }

        // 解析 scheduleDate 字符串为 Date，格式："2015-01-01"
        Date scheduleDate;
        try {
            scheduleDate = DateUtils.parseDate(scheduleDateStr, "yyyy-MM-dd");
        } catch (ParseException e) {
            log.error("initDailyTimeline: scheduleDate 格式解析失败: caseId={}, scheduleDate={}", caseId, scheduleDateStr, e);
            return false;
        }

        // 幂等判断：该案件当日已有时间线记录则跳过
        if (executionTimelineRepository.existsByCaseAndDate(caseId, scheduleDate)) {
            log.info("案件当日时间线已存在，跳过初始化: caseId={}, scheduleDate={}", caseId, scheduleDateStr);
            return false;
        }

        // 组装 BO 列表
        List<ExecutionTimelineBo> boList = new ArrayList<>(timelineList.size());
        for (DailyTimelineInitReq.TimelineNode node : timelineList) {
            if (node == null) {
                log.warn("initDailyTimeline: timelineList 中存在 null 元素，跳过: caseId={}", caseId);
                continue;
            }
            if (StringUtils.isBlank(node.getActionType()) || StringUtils.isBlank(node.getPlannedTime())) {
                log.warn("initDailyTimeline: 节点缺少 actionType 或 plannedTime，跳过: caseId={}, node={}", caseId, node);
                continue;
            }

            // 解析 plannedTime 字符串为 Date，格式："2026-05-08T14:00:00"
            Date plannedTime;
            try {
                plannedTime = parseIso8601(node.getPlannedTime());
            } catch (ParseException e) {
                log.error("initDailyTimeline: plannedTime 格式解析失败: caseId={}, plannedTime={}", caseId, node.getPlannedTime(), e);
                continue;
            }

            ExecutionTimelineBo bo = new ExecutionTimelineBo();
            bo.setExecutionId(UUID.randomUUID().toString());
            bo.setCaseId(caseId);
            bo.setUid(uid);
            bo.setScheduleDate(scheduleDate);
            bo.setActionType(node.getActionType());
            bo.setPlannedTime(plannedTime);

            // 判断 plannedTime 是否在执行窗口（08:00~21:00）内，不在则标记为 SKIPPED
            Calendar cal = Calendar.getInstance();
            cal.setTime(plannedTime);
            int hour = cal.get(Calendar.HOUR_OF_DAY);
            if (hour < 8 || hour >= 21) {
                bo.setStatus(ExecutionTimelineStatus.SKIPPED.getCode());
                log.info("计划时间在执行窗口外，标记为 SKIPPED: caseId={}, plannedTime={}", caseId, node.getPlannedTime());
            } else {
                bo.setStatus(ExecutionTimelineStatus.PENDING.getCode());
            }

            bo.setIsFallback(false);
            bo.setTriggerType(node.getTriggerType() != null ? node.getTriggerType() : TriggerType.ON_TIMER.getCode());
            bo.setReasoning(node.getReasoning());
            bo.setCreatedBy("BRAIN_INIT");
            bo.setUpdatedBy("BRAIN_INIT");
            boList.add(bo);
        }

        if (boList.isEmpty()) {
            log.warn("initDailyTimeline: 过滤后无有效节点，跳过写入: caseId={}", caseId);
            return false;
        }

        // 批量写入（内部事务 + DuplicateKeyException 幂等兜底）
        executionTimelineRepository.batchInsert(boList);
        log.info("初始化案件每日时间线完成: caseId={}, scheduleDate={}, 节点数={}", caseId, scheduleDateStr, boList.size());
        return true;
    }

    /**
     * 解析 ISO8601 格式的时间字符串
     * <p>
     * 支持格式：2026-05-08T14:00:00 或 2026-05-08T14:00:00+08:00
     * </p>
     *
     * @param iso8601Str ISO8601 格式时间字符串
     * @return Date 对象
     * @throws ParseException 解析异常
     */
    private Date parseIso8601(String iso8601Str) throws ParseException {
        String dateStr = iso8601Str;
        int tzIndex = dateStr.indexOf('+');
        if (tzIndex > 0) {
            dateStr = dateStr.substring(0, tzIndex);
        }
        if (dateStr.endsWith("Z")) {
            dateStr = dateStr.substring(0, dateStr.length() - 1);
        }
        dateStr = dateStr.replace("T", " ");
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(dateStr);
    }
}
