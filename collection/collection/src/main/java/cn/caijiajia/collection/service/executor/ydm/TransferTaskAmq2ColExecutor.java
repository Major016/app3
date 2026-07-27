package cn.caijiajia.collection.service.executor.ydm;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.amque.domain.TCollectionTask;
import cn.caijiajia.collection.amque.domain.TCollectionTaskExample;
import cn.caijiajia.collection.amque.mapper.TCollectionTaskMapper;
import cn.caijiajia.collection.bo.YdmTaskBatchBo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.datahub.domain.CollectionFCollectionAiTask;
import cn.caijiajia.collection.datahub.mapper.CollectionFCollectionAiTaskMapper;
import cn.caijiajia.collection.service.batch.CollectionTaskBatchService;
import cn.caijiajia.collection.util.DateUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.assertj.core.util.DateUtil.now;

/**
 * @Auther: changyong
 * @Date: 2018/5/8 上午9:19
 * @Description: amque的任务数据迁移到collection中
 */
@Component
@Slf4j
public class TransferTaskAmq2ColExecutor extends BatchExecutor<TCollectionTask, YdmTaskBatchBo> {

    @Autowired
    private Configs configs;

    @Autowired
    private TCollectionTaskMapper tCollectionTaskMapper;

    @Autowired
    private CollectionTaskBatchService collectionTaskBatchService;
    @Autowired
    private CollectionFCollectionAiTaskMapper aiTaskMapper;

    @Override
    protected int getThreadNum() {
        return configs.getYdmParam().getUploadThreadNum();
    }

    //获取amque.t_collection_task催收任务数据
    @Override
    public BatchData<TCollectionTask, YdmTaskBatchBo> getBatchData(BatchData<TCollectionTask, YdmTaskBatchBo> batchData) {
        List<TCollectionTask> collectionTasks = Lists.newArrayList();
        Map<String, String> manualQueue = configs.getManualQueue();
        if(manualQueue.containsKey(String.valueOf(batchData.getParam().getYdmQueueConf().getQueueId()))){
            //获取上次处理的数据
            List<TCollectionTask> LastCollectionTasks = batchData.getData();
            boolean notFirstPage = CollectionUtils.isNotEmpty(LastCollectionTasks);
            Long criticalId = null;
            if (notFirstPage) {
                criticalId = LastCollectionTasks.get(LastCollectionTasks.size() - 1).getId();
            }
            Integer intCriticalId = criticalId != null ? criticalId.intValue() : null;
            Integer pageLimit = configs.getYdmParam().getQueryBatchLimit();
            List<CollectionFCollectionAiTask> aiTasks = aiTaskMapper.selectByDatePageLimit(SourceCodeEnum.KL.name(), DateUtils.getTimeAtStartOfDay(now()), DateUtils.getTimeAtEndOfDay(now()), intCriticalId, pageLimit);
            for (CollectionFCollectionAiTask each : aiTasks) {
                TCollectionTask tCollectionTask = new TCollectionTask();
                tCollectionTask.setId(each.getEtlId().longValue());
                tCollectionTask.setIsLongTerm(each.getCusNo());
                tCollectionTask.setQueueId(batchData.getParam().getYdmQueueConf().getQueueId());
                collectionTasks.add(tCollectionTask);
            }
            batchData.setData(collectionTasks);
        }else{
            TCollectionTaskExample example = buildQueryExample(batchData);
            collectionTasks = tCollectionTaskMapper.selectByExample(example);
            batchData.setData(collectionTasks);
        }
        return batchData;
    }

    private TCollectionTaskExample buildQueryExample(BatchData<TCollectionTask, YdmTaskBatchBo> data) {
        Integer batchLimit = configs.getYdmParam().getQueryBatchLimit();

        //获取上次处理的数据
        List<TCollectionTask> collectionTasks = data.getData();

        YdmTaskBatchBo param = data.getParam();
        Date startDate = param.getStartDate();

        // 过滤状态
        List<Long> taskOptStatus = Lists.newArrayList();
//        73、74、75
        taskOptStatus.add(73l);
        taskOptStatus.add(74l);
        taskOptStatus.add(75l);
        TCollectionTaskExample example = new TCollectionTaskExample();
        example.setOrderByClause("id ASC LIMIT " + batchLimit);
        TCollectionTaskExample.Criteria criteria = example.createCriteria();
        criteria.andEnterDateBetween(DateUtils.getTimeAtStartOfDay(startDate), startDate)
                .andTaskOptStatusIn(taskOptStatus)
                .andQueueIdEqualTo(param.getYdmQueueConf().getQueueId());

        //上次处理的数据不为空，就根据上次的最大的哪个数据id 作为这次查询的最大值，来分页查询下一次的数据
        if (CollectionUtils.isNotEmpty(collectionTasks)) {
            criteria.andIdGreaterThan(collectionTasks.get(collectionTasks.size() - 1).getId());
        }

        return example;
    }

    //开启本地保存amque.t_collection_task催收任务数据，使用saveCollectionTaskBatchProcess来存储
    @Override
    public void handle(TCollectionTask tCollectionTask, BatchData<TCollectionTask, YdmTaskBatchBo> batchData) {
        String batchToken = batchData.getParam().getBatchToken();
        collectionTaskBatchService.saveTaskForCollection(tCollectionTask, batchToken);
    }

}
