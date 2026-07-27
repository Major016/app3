package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.BadgeAchieveTaskMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;


/**
 * BadgeAchieveTaskDetailDAO
 *
 * @author qiumingli
 */
public interface BadgeAchieveTaskDAO extends BadgeAchieveTaskMapper {

    /**
     * 根据key获取第一个taskId
     *
     * @param badgeKey badgeKey
     * @return String
     */
    String getFirstTaskIdByBadgeKey(String badgeKey);

    /**
     * 统计指定徽章在给定日期范围内的非终态任务数量。
     *
     * @param badgeKey   徽章代码
     * @param tenantCode 业务线(租户)代码
     * @param dayStart   当天起始时间（含）
     * @param dayEnd     次日起始时间（不含）
     * @return 计数
     */
    int countNonTerminalByBadgeAndDate(@Param("badgeKey") String badgeKey,
                                       @Param("tenantCode") String tenantCode,
                                       @Param("dayStart") Date dayStart,
                                       @Param("dayEnd") Date dayEnd);

    /**
     * 统计指定徽章的非终态任务总数（不限定日期）。
     *
     * @param badgeKey   徽章代码
     * @param tenantCode 业务线(租户)代码
     * @return 计数
     */
    int countNonTerminalByBadge(@Param("badgeKey") String badgeKey, @Param("tenantCode") String tenantCode);

    /**
     * 查询指定任务类型的任务列表
     *
     * @param taskType   任务类型
     * @param taskStatus 任务状态
     * @return List<String>
     */
    List<String> selectByTryRunTaskType(@Param("taskType") byte taskType, @Param("taskStatus") byte taskStatus);
}
