package cn.caijiajia.collectioncore.repository.aidecision;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision.EventDecisionRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.EventDecisionRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 事件驱动决策触发记录仓储层
 *
 * @author codex
 * @date 2026/06/08
 */
@Slf4j
@Repository
public class EventDecisionRecordRepository {

    @Resource
    private EventDecisionRecordMapper eventDecisionRecordMapper;

    /**
     * 新增事件触发记录。
     *
     * @param record record
     */
    public void insert(EventDecisionRecord record) {
        if (Objects.isNull(record)) {
            return;
        }
        eventDecisionRecordMapper.save(record);
    }

    /**
     * 根据 executionId 查询。
     *
     * @param executionId 执行唯一标识
     * @return EventDecisionRecord
     */
    public EventDecisionRecord queryByExecutionId(String executionId) {
        if (StringUtils.isBlank(executionId)) {
            return null;
        }
        return eventDecisionRecordMapper.selectByExecutionId(executionId);
    }

    /**
     * 根据 actionSerial 查询。
     *
     * @param actionSerial 模型实时响应唯一流水号
     * @return EventDecisionRecord
     */
    public EventDecisionRecord queryByActionSerial(String actionSerial) {
        if (StringUtils.isBlank(actionSerial)) {
            return null;
        }
        return eventDecisionRecordMapper.selectByActionSerial(actionSerial);
    }

    /**
     * PENDING -> QUEUED。
     *
     * @param id           主键
     * @param actionSerial 模型实时响应唯一流水号
     * @return 影响行数
     */
    public int pendingToQueued(Long id, String actionSerial) {
        if (Objects.isNull(id)) {
            return 0;
        }
        return eventDecisionRecordMapper.pendingToQueued(id, actionSerial);
    }

    /**
     * 更新为 ERROR。
     *
     * @param id 主键
     * @return 影响行数
     */
    public int updateToError(Long id) {
        if (Objects.isNull(id)) {
            return 0;
        }
        return eventDecisionRecordMapper.updateToError(id);
    }

    /**
     * QUEUED -> DONE。
     *
     * @param actionSerial 模型实时响应唯一流水号
     * @return 影响行数
     */
    public int queuedToDone(String actionSerial) {
        if (StringUtils.isBlank(actionSerial)) {
            return 0;
        }
        return eventDecisionRecordMapper.queuedToDone(actionSerial);
    }

    /**
     * 根据 actionSerial 标记为 SKIPPED。
     *
     * @param actionSerial 模型实时响应唯一流水号
     * @return 影响行数
     */
    public int markAsSkippedByActionSerial(String actionSerial) {
        if (StringUtils.isBlank(actionSerial)) {
            return 0;
        }
        return eventDecisionRecordMapper.markAsSkippedByActionSerial(actionSerial);
    }
}
