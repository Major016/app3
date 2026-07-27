package cn.caijiajia.collectioncore.repository.aidecision;

import cn.caijiajia.collectioncore.common.resp.aiaction.ActionExecuteCount;
import cn.caijiajia.collectioncore.domain.enums.aiaction.ActionExecuteStatus;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision.ActionExecuteRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

/**
 * ai策略动作执行记录仓储层
 *
 * @author yaosongbing
 **/
@Slf4j
@Repository
public class ActionExecuteRepository {


    @Resource
    private ActionExecuteRecordMapper actionExecuteRecordMapper;


    /**
     * 新增
     *
     * @param record record
     */
    public void insert(ActionExecuteRecord record) {
        if (Objects.isNull(record)) {
            return;
        }
        actionExecuteRecordMapper.save(record);
    }


    /**
     * 主键更新
     *
     * @param record record
     */
    public void updateById(ActionExecuteRecord record) {
        if (Objects.isNull(record)) {
            return;
        }
        actionExecuteRecordMapper.updateByPrimaryKey(record);
    }


    /**
     * 更新执行状态
     *
     * @param executeStatus 执行状态
     * @param id            主键
     */
    public void updateExecuteStatusById(String executeStatus, Long id) {
        if (StringUtils.isBlank(executeStatus) || Objects.isNull(id)) {
            return;
        }
        ActionExecuteRecord updateExecuteStatus = ActionExecuteRecord.builder()
                .id(id)
                .executeStatus(executeStatus)
                .build();
        this.updateById(updateExecuteStatus);
    }

    /**
     * 根据业务流水号查询动作执行记录。
     *
     * @param bizSerial 业务流水号
     * @return 动作执行记录
     */
    public ActionExecuteRecord queryByBizSerial(String bizSerial) {
        if (StringUtils.isBlank(bizSerial)) {
            return null;
        }
        Condition<ActionExecuteRecord> condition = new Condition<>(ActionExecuteRecord.class);
        condition.and().andEqual(ActionExecuteRecord::getBizSerial, bizSerial);
        return actionExecuteRecordMapper.findOne(condition);
    }

    /**
     * 统计动作当日执行次数和成功次数。总次数排除 IGNORE，DISPATCHED 和 SUCCESS 均计为成功。
     *
     * @param record 动作执行记录
     * @return 动作执行统计
     */
    public ActionExecuteCount countTodayActionExecute(ActionExecuteRecord record) {
        if (Objects.isNull(record) || StringUtils.isBlank(record.getActionType())) {
            return ActionExecuteCount.builder().totalCount(0L).successCount(0L).build();
        }
        Date scheduleDate = Objects.nonNull(record.getScheduleDate()) ? record.getScheduleDate() : new Date();
        ActionExecuteCount count = actionExecuteRecordMapper.countByActionAndScheduleDate(
                record.getCaseId(),
                record.getUid(),
                record.getActionType(),
                scheduleDate,
                ActionExecuteStatus.IGNORE.name(),
                Arrays.asList(ActionExecuteStatus.PENDING.name(), ActionExecuteStatus.DISPATCHED.name(),
                        ActionExecuteStatus.EXECUTING.name(), ActionExecuteStatus.SUCCESS.name()));
        if (Objects.isNull(count)) {
            return ActionExecuteCount.builder().totalCount(0L).successCount(0L).build();
        }
        count.setTotalCount(Objects.nonNull(count.getTotalCount()) ? count.getTotalCount() : 0L);
        count.setSuccessCount(Objects.nonNull(count.getSuccessCount()) ? count.getSuccessCount() : 0L);
        return count;
    }

}
