package cn.caijiajia.collectioncore.repository.dxaicall;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.dxaicll.DxAiCallTaskLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallTaskLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * DxAiCallTaskLogRepository
 *
 * @author liuxiang2640
 * @date 2024/09/04
 */
@Slf4j
@Repository
public class DxAiCallTaskLogRepository {

    @Resource
    private DxAiCallTaskLogMapper dxAiCallTaskLogMapper;

    /**
     * 落地电销AI外呼任务，已经存在的名单捕获唯一键异常，不影响未接收的任务
     *
     * @param taskList 名单任务
     */
    public void saveList(List<DxAiCallTaskLog> taskList) {
        taskList.forEach(task -> {
            try {
                dxAiCallTaskLogMapper.save(task);
            } catch (DuplicateKeyException e) {
                log.warn("orderId,{},名单已存在；忽略", task.getOrderId(), e);
            }
        });
    }

    /**
     * get by orederId
     *
     * @param orderId 名单id
     * @return 外呼任务
     */
    public DxAiCallTaskLog getByOrderId(String orderId) {
        Condition<DxAiCallTaskLog> graphCondition = new Condition<>(DxAiCallTaskLog.class);
        graphCondition.and()
                .andEqual(DxAiCallTaskLog::getOrderId, orderId);
        return dxAiCallTaskLogMapper.findOne(graphCondition);
    }

    /**
     * 更新名单参数
     *
     * @param updateRecord 更新记录
     */
    public void updateById(DxAiCallTaskLog updateRecord) {
        dxAiCallTaskLogMapper.updateByPrimaryKey(updateRecord);
    }
}
