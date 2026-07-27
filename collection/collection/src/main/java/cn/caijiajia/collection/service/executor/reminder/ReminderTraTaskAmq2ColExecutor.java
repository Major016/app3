package cn.caijiajia.collection.service.executor.reminder;

import static org.assertj.core.util.DateUtil.now;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.amque.domain.TCollectionTask;
import cn.caijiajia.collection.amque.domain.TCollectionTaskExample;
import cn.caijiajia.collection.amque.mapper.TCollectionTaskMapper;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.ReminderTaskConf;
import cn.caijiajia.collection.service.pipeline.repayment_reminder.outsource.AbstractReminderHandle;
import cn.caijiajia.collection.util.DateUtils;
import com.google.common.collect.Lists;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * @Auther: changyong
 * @Date: 2018/5/8 上午9:19
 * @Description: amque的任务数据迁移到collection中
 */
@Component
@Slf4j
public class ReminderTraTaskAmq2ColExecutor extends BatchExecutor<TCollectionTask, ReminderTaskBatchBo> {

    @Autowired
    private Configs configs;
    @Autowired
    private TCollectionTaskMapper tCollectionTaskMapper;
    @Autowired
    private ApplicationContext applicationContext;

    @Override
    protected int getThreadNum() {
        return configs.getReminderTaskConf().getThreadNum();
    }

    //获取amque.t_collection_task催收任务数据
    @Override
    public BatchData<TCollectionTask, ReminderTaskBatchBo> getBatchData(
            BatchData<TCollectionTask, ReminderTaskBatchBo> batchData) {
        TCollectionTaskExample example = buildQueryExample(batchData);
        List<TCollectionTask> collectionTasks = this.tCollectionTaskMapper.selectByExample(example);
        batchData.setData(collectionTasks);
        return batchData;
    }

    private TCollectionTaskExample buildQueryExample(BatchData<TCollectionTask, ReminderTaskBatchBo> data) {
        Integer pageLimit = this.configs.getReminderTaskConf().getTraTaskAmq2ColLimit();

        //获取上次处理的数据
        List<TCollectionTask> collectionTasks = data.getData();

        ReminderTaskBatchBo param = data.getParam();
        ReminderTaskConf.OutSourceConf outSourceConf = this.configs.getReminderTaskConf()
                .getOutSourceConfMap()
                .get(param.getOutSourceId());

        TCollectionTaskExample example = new TCollectionTaskExample();
        example.setOrderByClause("id ASC LIMIT " + pageLimit);
        TCollectionTaskExample.Criteria criteria = example.createCriteria();
        criteria.andEnterDateBetween(DateUtils.getTimeAtStartOfDay(now()), DateUtils.getTimeAtEndOfDay(now()))
                .andTaskOptStatusIn(Lists.newArrayList(73L, 74L, 75L))
                .andQueueIdEqualTo(outSourceConf.getQueueId());

        //上次处理的数据不为空，就根据上次的最大的哪个数据id 作为这次查询的最大值，来分页查询下一次的数据
        if (CollectionUtils.isNotEmpty(collectionTasks)) {
            criteria.andIdGreaterThan(collectionTasks.get(collectionTasks.size() - 1).getId());
        }

        return example;
    }

    //开启本地保存amque.t_collection_task催收任务数据，使用saveCollectionTaskBatchProcess来存储
    @Override
    public void handle(TCollectionTask tCollectionTask, BatchData<TCollectionTask, ReminderTaskBatchBo> batchData) {
        ReminderTaskBatchBo taskBatchBo = batchData.getParam();
        ReminderTaskConf.OutSourceConf outSourceConf = this.configs.getReminderTaskConf()
                .getOutSourceConfMap()
                .get(taskBatchBo.getOutSourceId());
        AbstractReminderHandle outSourceHandle =
                (AbstractReminderHandle) this.applicationContext.getBean(outSourceConf.getClazz());
        outSourceHandle.saveTaskForCollection(tCollectionTask, batchData.getParam());
    }

}
