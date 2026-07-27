package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot;

import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiTaskBatchListResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiTaskBatch;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * Title: AiTaskBatch
 * Description: AiTaskBatch
 * Copyright: 数禾科技 Copyright(c) 2025-10-22
 *
 * @author sukailiang
 */
@Component
public interface AiTaskBatchMapper extends BaseMapper<AiTaskBatch> {

    int batchUpdateAiTaskBatchStatus(@Param("entities") List<AiTaskBatch> aiTaskBatches);

    List<AiTaskBatchListResp> queryAiTaskBatchByCondition(@Param("taskNo") String taskNo);

    /**
     * 查询待开始的批次（状态为1且当前时间>=start_time）
     */
    List<AiTaskBatch> queryPendingBatchesToStart(@Param("currentTime") Date currentTime,
                                                  @Param("offset") int offset,
                                                  @Param("limit") int limit);

    /**
     * 查询所有运行中的批次（状态为2，不限制时间，用于检查明细完成情况）
     */
    List<AiTaskBatch> queryRunningBatches(@Param("offset") int offset,
                                           @Param("limit") int limit);

    /**
     * 查询运行中需要结束的批次（状态为2且当前时间>=end_time）
     */
    List<AiTaskBatch> queryRunningBatchesToEnd(@Param("currentTime") Date currentTime,
                                                @Param("offset") int offset,
                                                @Param("limit") int limit);

    /**
     * 查询暂停中需要结束的批次（状态为3且当前时间>=end_time）
     */
    List<AiTaskBatch> querySuspendedBatchesToEnd(@Param("currentTime") Date currentTime,
                                                  @Param("offset") int offset,
                                                  @Param("limit") int limit);

    /**
     * 批量更新批次状态
     */
    int batchUpdateStatus(@Param("batchIds") List<Long> batchIds, @Param("status") Integer status);

    /**
     * 查询指定任务的运行中批次
     */
    AiTaskBatch queryRunningBatchByTaskNo(@Param("taskNo") String taskNo);

}
