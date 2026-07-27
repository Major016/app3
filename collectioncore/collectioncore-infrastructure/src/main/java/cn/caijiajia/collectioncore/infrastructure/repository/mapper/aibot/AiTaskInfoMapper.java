package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot;

import cn.caijiajia.collectioncore.common.req.deepspeaker.AiTaskManageListReq;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiTaskManageListResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiTaskInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * Title: AiTaskManageInfo
 * Description: AiTaskManageInfo
 * Copyright: 数禾科技 Copyright(c) 2025-10-22
 *
 * @author sukailiang
 */
@Component
public interface AiTaskInfoMapper extends BaseMapper<AiTaskInfo> {

    List<AiTaskInfo> queryAiTaskManageInfoByCondition(@Param("todayZero") Date todayZero, @Param("todayLast") Date todayLast, @Param("pageSize") Integer pageSize, @Param("offset") Integer offset);

    List<AiTaskManageListResp> queryAiTaskManagerByCondition(@Param("queryCondition") AiTaskManageListReq queryCondition);

    List<AiTaskManageListResp> queryAiTestTaskManagerByCondition(@Param("queryCondition") AiTaskManageListReq queryCondition);

    /**
     * 查询待开始的任务（状态为1且当前时间>=start_time）
     */
    List<AiTaskInfo> queryPendingTasksToStart(@Param("currentTime") Date currentTime,
                                               @Param("offset") int offset,
                                               @Param("limit") int limit);

    /**
     * 查询运行中需要结束的任务（状态为2且当前时间>=end_time）
     */
    List<AiTaskInfo> queryRunningTasksToEnd(@Param("currentTime") Date currentTime,
                                             @Param("offset") int offset,
                                             @Param("limit") int limit);

    /**
     * 查询暂停中需要结束的任务（状态为3且当前时间>=end_time）
     */
    List<AiTaskInfo> querySuspendedTasksToEnd(@Param("currentTime") Date currentTime,
                                               @Param("offset") int offset,
                                               @Param("limit") int limit);

    /**
     * 批量更新任务状态
     */
    int batchUpdateStatus(@Param("taskIds") List<Long> taskIds, @Param("status") Integer status);

    /**
     * 根据租户列表查询任务信息
     */
    List<AiTaskInfo> queryTaskInfosByTenant(@Param("tenantList") List<String> tenantList);

}
