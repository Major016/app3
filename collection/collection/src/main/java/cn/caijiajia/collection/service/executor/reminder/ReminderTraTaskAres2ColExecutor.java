package cn.caijiajia.collection.service.executor.reminder;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.amque.mapper.TCollectionTaskMapper;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfoExample;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.ReminderTaskConf;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.collection.collectionengine.mapper.CollectionCaseInfoMapper;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectPushOrderInfoDf;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectPushOrderInfoDfExample;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushOrderInfoDfMapper;
import cn.caijiajia.collection.service.pipeline.repayment_reminder.outsource.AbstractReminderHandle;
import cn.caijiajia.collection.util.DateUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.util.DateUtil.now;

/**
 * @Auther: changyong
 * @Date: 2018/5/8 上午9:19
 * @Description: amque的任务数据迁移到collection中
 */
@Component
@Slf4j
public class ReminderTraTaskAres2ColExecutor extends BatchExecutor<CollectionCaseInfo, ReminderTaskBatchBo> {

    @Autowired
    private Configs configs;
    @Autowired
    private TCollectionTaskMapper tCollectionTaskMapper;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private CollectionCaseInfoMapper collectionCaseInfoMapper;
    @Autowired
    private AdsAppCollectPushOrderInfoDfMapper adsAppCollectPushOrderInfoDfMapper;

    @Override
    protected int getThreadNum() {
        return configs.getReminderTaskConf().getThreadNum();
    }

    //获取amque.t_collection_task催收任务数据
    @Override
    public BatchData<CollectionCaseInfo, ReminderTaskBatchBo> getBatchData(
            BatchData<CollectionCaseInfo, ReminderTaskBatchBo> batchData) {
        List<CollectionCaseInfo> curCollectionTasks = Lists.newArrayList();

        ReminderTaskBatchBo param = batchData.getParam();

        Integer pageLimit = this.configs.getReminderTaskConf().getTraTaskAmq2ColLimit();
        //获取上次处理的数据
        List<CollectionCaseInfo> data = batchData.getData();

        boolean notFirstPage = CollectionUtils.isNotEmpty(data);
        Long criticalId = 0l;
        if (notFirstPage && !param.getOutSourceId().startsWith("woyang")) {
            criticalId = data.get(data.size() - 1).getId();
        }
        if (notFirstPage && param.getOutSourceId().startsWith("woyang")) {
            criticalId = data.get(0).getDatahubCustomerId();
        }
//        CollectionCaseInfoExample caseExample  = new CollectionCaseInfoExample();
//        caseExample.setOrderByClause("id ASC LIMIT " + pageLimit);
//        CollectionCaseInfoExample.Criteria criteria = caseExample.createCriteria();
//        criteria.andCreatedAtBetween(DateUtils.getTimeAtStartOfDay(now()), DateUtils.getTimeAtEndOfDay(now()))
//                .andRuleCodeIn(param.getRuleCodes());
//
//        //上次处理的数据不为空，就根据上次的最大的哪个数据id 作为这次查询的最大值，来分页查询下一次的数据
//        if (notFirstPage) {
//            criteria.andIdGreaterThan(criticalId);
//        }
        List<CollectionCaseInfo> collectionCaseInfos = collectionCaseInfoMapper.queryCaseInfoByDateRuleId(DateUtils.getTimeAtStartOfDay(now())
                ,DateUtils.getTimeAtEndOfDay(now()),param.getRuleCodes(),criticalId);

        if(param.getOutSourceId().startsWith("woyang") && CollectionUtils.isNotEmpty(collectionCaseInfos)){

            AdsAppCollectPushOrderInfoDfExample example = new AdsAppCollectPushOrderInfoDfExample();
            example.createCriteria().andRcdTimBetween(DateUtils.getTimeAtStartOfDay(now()), DateUtils.getTimeAtEndOfDay(now()))
                    .andCustomerNoIn(collectionCaseInfos.stream().map(CollectionCaseInfo::getCustomerNo).collect(Collectors.toList()));
            List<AdsAppCollectPushOrderInfoDf> adsAppCollectPushOrderInfoDfs = adsAppCollectPushOrderInfoDfMapper.selectByExample(example);
            for (AdsAppCollectPushOrderInfoDf each : adsAppCollectPushOrderInfoDfs) {
                CollectionCaseInfo collectionCaseInfo = new CollectionCaseInfo();
                collectionCaseInfo.setId(each.getEtlId().longValue());
                collectionCaseInfo.setCustomerNo(each.getCustomerNo());
                collectionCaseInfo.setCaseId(each.getOrderNo());
                collectionCaseInfo.setDatahubCustomerId(collectionCaseInfos.get(collectionCaseInfos.size() - 1).getId());//用于存储分案信息中最大的id
                curCollectionTasks.add(collectionCaseInfo);
            }
            batchData.setData(curCollectionTasks);
        }else{

            batchData.setData(collectionCaseInfos);
        }
        return batchData;
    }

    //开启本地保存amque.t_collection_task催收任务数据，使用saveCollectionTaskBatchProcess来存储
    @Override
    public void handle(CollectionCaseInfo collectionCaseInfo, BatchData<CollectionCaseInfo, ReminderTaskBatchBo> batchData) {
        ReminderTaskBatchBo taskBatchBo = batchData.getParam();
        ReminderTaskConf.OutSourceConf outSourceConf = this.configs.getReminderTaskConf()
                .getOutSourceConfMap()
                .get(taskBatchBo.getOutSourceId());
        AbstractReminderHandle outSourceHandle =
                (AbstractReminderHandle) this.applicationContext.getBean(outSourceConf.getClazz());
        outSourceHandle.saveAresTaskForCollection(collectionCaseInfo, batchData.getParam());
    }

}
