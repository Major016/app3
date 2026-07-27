package cn.caijiajia.collection.service.executor.reminder;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.bo.reminder.ReminderTaskBatchBo;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.ReminderTaskConf;
import cn.caijiajia.collection.domain.ReminderTaskBatch;
import cn.caijiajia.collection.service.batch.ReminderTaskService;
import cn.caijiajia.collection.service.pipeline.repayment_reminder.outsource.AbstractReminderHandle;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/5/8 上午9:19
 * @Description: 并发处理外包状态同步到本地，只处理未停催的案件
 */
@Component
@Slf4j
public class ReminderUpdateCol2OutsourceExecutor extends BatchExecutor<ReminderTaskBatch, ReminderTaskBatchBo> {

    @Autowired
    private Configs configs;

    @Autowired
    private ReminderTaskService reminderTaskService;

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    protected int getThreadNum() {
        return configs.getReminderTaskConf().getThreadNum();
    }

    //获取collection.col_outsource_task已上传外包的数据
    @Override
    public BatchData<ReminderTaskBatch, ReminderTaskBatchBo> getBatchData(BatchData<ReminderTaskBatch, ReminderTaskBatchBo> batchData) {
        List<ReminderTaskBatch> datas = reminderTaskService.getUploadedBatchData(batchData);
//        log.info("查询到需要更新的数据为{}", JSONObject.toJSONString(datas));
        batchData.setData(datas);
        return batchData;
    }

    @Override
    public void execute(BatchData<ReminderTaskBatch, ReminderTaskBatchBo> data) {
        ReminderTaskBatchBo taskBatchBo = data.getParam();
        ReminderTaskConf.OutSourceConf outSourceConf = configs.getReminderTaskConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
        AbstractReminderHandle outSourceHandle = (AbstractReminderHandle) applicationContext.getBean(outSourceConf.getClazz());
        List<ReminderTaskBatch> colOutsourceTaskList = data.getData();
        outSourceHandle.updateOutsourceData(colOutsourceTaskList, taskBatchBo);
    }
}
