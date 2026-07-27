package cn.caijiajia.collectioncore.repository.aidecision;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision.EventExecuteRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.EventExecuteRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * ai策略事件执行记录仓储层
 *
 * @author yaosongbing
 **/
@Slf4j
@Repository
public class EventExecuteRepository {


    @Resource
    private EventExecuteRecordMapper eventExecuteRecordMapper;


    /**
     * 新增
     *
     * @param record record
     */
    public void insert(EventExecuteRecord record) {
        if (Objects.isNull(record)) {
            return;
        }
        eventExecuteRecordMapper.save(record);
    }


    /**
     * 主键更新
     *
     * @param record record
     */
    public void updateById(EventExecuteRecord record) {
        if (Objects.isNull(record)) {
            return;
        }

        eventExecuteRecordMapper.updateByPrimaryKey(record);
    }


}
