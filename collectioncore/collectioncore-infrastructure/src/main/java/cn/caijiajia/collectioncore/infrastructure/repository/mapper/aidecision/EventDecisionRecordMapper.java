package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.EventDecisionRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * 事件驱动决策触发记录 Mapper 接口
 *
 * @author codex
 * @date 2026/06/08
 */
public interface EventDecisionRecordMapper extends BaseMapper<EventDecisionRecord> {

    /**
     * 根据执行唯一标识查询记录。
     *
     * @param executionId 执行唯一标识
     * @return 事件决策记录
     */
    EventDecisionRecord selectByExecutionId(@Param("executionId") String executionId);

    /**
     * 根据模型流水号查询记录。
     *
     * @param actionSerial 模型实时响应唯一流水号
     * @return 事件决策记录
     */
    EventDecisionRecord selectByActionSerial(@Param("actionSerial") String actionSerial);

    /**
     * 回写同步 ack，状态由 PENDING 变为 QUEUED。
     *
     * @param id           主键
     * @param actionSerial 模型实时响应唯一流水号
     * @return 影响行数
     */
    int pendingToQueued(@Param("id") Long id,
                        @Param("actionSerial") String actionSerial);

    /**
     * 回写调用失败结果，状态变为 ERROR。
     *
     * @param id           主键
     * @return 影响行数
     */
    int updateToError(@Param("id") Long id);

    /**
     * 异步回调处理完成，状态由 QUEUED 变为 DONE。
     *
     * @param actionSerial 模型实时响应唯一流水号
     * @return 影响行数
     */
    int queuedToDone(@Param("actionSerial") String actionSerial);

    /**
     * 根据模型流水号标记为 SKIPPED。
     *
     * @param actionSerial 模型实时响应唯一流水号
     * @return 影响行数
     */
    int markAsSkippedByActionSerial(@Param("actionSerial") String actionSerial);
}
