package cn.caijiajia.collectioncore.common.req.aidecision;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 每日执行时间线初始化请求
 * <p>
 * 供上层业务逻辑（如每日初始化 Job）调用 BrainDecisionService.initDailyTimeline 时使用，
 * 封装案件当日执行计划的全部输入参数。
 * </p>
 *
 * @author claude
 * @date 2026/05/12
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DailyTimelineInitReq {

    /**
     * 案件号（必填）
     */
    private String caseId;

    /**
     * 用户 ID（必填），大脑/小脑用此 ID 从记忆系统和特征平台查询数据
     */
    private String uid;

    /**
     * 所属日期（必填）
     */
    private String scheduleDate;

    /**
     * 执行节点列表（必填，至少包含一条）
     */
    private List<TimelineNode> timelineList;

    // ==================== 时间线节点 ====================

    /**
     * 时间线节点 - 单个执行计划
     * <p>
     * 封装大脑产出的单个执行节点信息。
     * </p>
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class TimelineNode {

        /**
         * 动作类型：CALL_SELF / CALL_THIRD / SEND_SMS / DEDUCTION
         *
         * @see cn.caijiajia.collectioncore.domain.enums.aidecision.ActionType
         */
        private String actionType;

        /**
         * 计划执行时间（必填）
         */
        private String plannedTime;

        /**
         * 触发类型：ON_TIMER(定时) / ON_EVENT(事件)，默认 ON_TIMER
         *
         * @see cn.caijiajia.collectioncore.domain.enums.aidecision.TriggerType
         */
        private String triggerType;

        /**
         * 决策说明
         */
        private String reasoning;
    }
}
