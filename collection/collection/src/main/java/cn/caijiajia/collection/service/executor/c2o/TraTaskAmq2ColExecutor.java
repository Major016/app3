package cn.caijiajia.collection.service.executor.c2o;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.amque.domain.TCollectionTask;
import cn.caijiajia.collection.amque.domain.TCollectionTaskExample;
import cn.caijiajia.collection.amque.mapper.TCollectionTaskMapper;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectAiAssistCustomerDetailRestworkersDf;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectAiAssistCustomerDetailRestworkersDfMapper;
import cn.caijiajia.collection.service.pipeline.c2o.outsource.AbstractOutSourceHandle;
import cn.caijiajia.collection.util.DateUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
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
public class
TraTaskAmq2ColExecutor extends BatchExecutor<TCollectionTask, C2OTaskBatchBo> {

    @Autowired
    private Configs configs;

    @Autowired
    private TCollectionTaskMapper tCollectionTaskMapper;

    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private AdsAppCollectAiAssistCustomerDetailRestworkersDfMapper adsAppCollectAiAssistCustomerDetailRestworkersDfMapper;

    @Override
    protected int getThreadNum() {
        return configs.getC2OParamConf().getThreadNum();
    }

    //获取amque.t_collection_task催收任务数据
    @Override
    public BatchData<TCollectionTask, C2OTaskBatchBo> getBatchData(BatchData<TCollectionTask, C2OTaskBatchBo> batchData) {
        List<TCollectionTask> curCollectionTasks = Lists.newArrayList();

        C2OTaskBatchBo param = batchData.getParam();
        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(param.getOutSourceId());
        Object taskHandle = applicationContext.getBean(outSourceConf.getClazz());

        Integer pageLimit = configs.getC2OParamConf().getTraTaskAmq2ColLimit();
        //获取上次处理的数据
        List<TCollectionTask> LastCollectionTasks = batchData.getData();

        boolean notFirstPage = CollectionUtils.isNotEmpty(LastCollectionTasks);
        Long criticalId = null;
        if (notFirstPage) {
            criticalId = LastCollectionTasks.get(LastCollectionTasks.size() - 1).getId();
        }
        Map<String, String> manualQueue = configs.getManualQueue();
        // 排休自催案件单独处理
        if (manualQueue.containsKey(String.valueOf(batchData.getParam().getOutSourceId()))) {
            //获取上次处理的数据
            Date date = new Date();
            String dateStr = new DateTime(date).toString(DateUtils.YMD);
            Integer intCriticalId = criticalId != null ? criticalId.intValue() : null;
            List<AdsAppCollectAiAssistCustomerDetailRestworkersDf> aiTasks = adsAppCollectAiAssistCustomerDetailRestworkersDfMapper.selectByDatePageLimit(SourceCodeEnum.KL.name(), intCriticalId,dateStr, pageLimit);
            for (AdsAppCollectAiAssistCustomerDetailRestworkersDf each : aiTasks) {
                TCollectionTask tCollectionTask = new TCollectionTask();
                tCollectionTask.setId(each.getId().longValue());
                tCollectionTask.setIsLongTerm(each.getCusNo());
                tCollectionTask.setQueueId(Long.valueOf(StringUtils.substringAfterLast(batchData.getParam().getOutSourceId(),"kunli_")));
                curCollectionTasks.add(tCollectionTask);
            }
        } else {
            TCollectionTaskExample example = new TCollectionTaskExample();
            example.setOrderByClause("id ASC LIMIT " + pageLimit);
            TCollectionTaskExample.Criteria criteria = example.createCriteria();
            criteria.andEnterDateBetween(DateUtils.getTimeAtStartOfDay(now()), DateUtils.getTimeAtEndOfDay(now()))
                    .andTaskOptStatusIn(Lists.newArrayList(73L, 74L, 75L))
                    .andQueueIdEqualTo(outSourceConf.getQueueId());

            //上次处理的数据不为空，就根据上次的最大的哪个数据id 作为这次查询的最大值，来分页查询下一次的数据
            if (notFirstPage) {
                criteria.andIdGreaterThan(criticalId);
            }
            curCollectionTasks = tCollectionTaskMapper.selectByExample(example);
        }

        batchData.setData(curCollectionTasks);
        return batchData;
    }

    //开启本地保存amque.t_collection_task催收任务数据，使用saveCollectionTaskBatchProcess来存储
    @Override
    public void handle(TCollectionTask tCollectionTask, BatchData<TCollectionTask, C2OTaskBatchBo> batchData) {
        C2OTaskBatchBo param = batchData.getParam();
        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(param.getOutSourceId());
        AbstractOutSourceHandle outSourceHandle = (AbstractOutSourceHandle) applicationContext.getBean(outSourceConf.getClazz());
        outSourceHandle.saveTaskForCollection(tCollectionTask, batchData.getParam());
    }

}
