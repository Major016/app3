package cn.caijiajia.collection.service.executor.reminder;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.common.constant.ReminderTaskStatusEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.ReminderTaskConf;
import cn.caijiajia.collection.domain.ReminderTaskBatch;
import cn.caijiajia.collection.domain.ReminderTaskBatchExample;
import cn.caijiajia.collection.mapper.ReminderTaskBatchMapper;
import cn.caijiajia.collection.service.pipeline.repayment_reminder.outsource.AbstractReminderHandle;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/5/8 上午9:19
 * @Description: 上传数据到外包服务器
 */
@Component
@Slf4j
public class ReminderTraAresData2OutExecutor extends BatchExecutor<ReminderTaskBatch, ReminderTaskBatchBo> {

    @Autowired
    private Configs configs;

    @Autowired
    private ReminderTaskBatchMapper reminderTaskBatchMapper;

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    protected int getThreadNum() {
        return configs.getC2OParamConf().getThreadNum();
    }

    //获取amque.t_collection_task催收任务数据
    @Override
    public BatchData<ReminderTaskBatch, ReminderTaskBatchBo> getBatchData(BatchData<ReminderTaskBatch, ReminderTaskBatchBo> batchData) {
        ReminderTaskBatchExample example = buildQueryExample(batchData);
        List collectionTasks = reminderTaskBatchMapper.selectByExample(example);
        batchData.setData(collectionTasks);
        return batchData;
    }

    private ReminderTaskBatchExample buildQueryExample(BatchData<ReminderTaskBatch, ReminderTaskBatchBo> data) {

        Integer batchLimit = configs.getReminderTaskConf().getUploadLimit();

        ReminderTaskBatchExample example = new ReminderTaskBatchExample();
        example.setOrderByClause("id ASC LIMIT " + batchLimit);
        example.createCriteria()
                .andBatchNoEqualTo(data.getParam().getBatchNo())
                .andStatusEqualTo(ReminderTaskStatusEnum.INIT.name());

        return example;
    }

    @Override
    public void execute(BatchData<ReminderTaskBatch, ReminderTaskBatchBo> batchData) {
        ReminderTaskBatchBo taskBatchBo = batchData.getParam();
        List<ReminderTaskBatch> data = batchData.getData();
        ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
        if (CollectionUtils.isNotEmpty(data)) {
            AbstractReminderHandle outSourceHandle = (AbstractReminderHandle) applicationContext.getBean(outSourceConf.getClazz());
            outSourceHandle.uploadAresData(data, taskBatchBo);
        }

        try {
            Thread.sleep(1000);
        } catch (Exception e){
        }

    }

}
