package cn.caijiajia.collection.service.executor.c2o;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.ColOutsourceTask;
import cn.caijiajia.collection.service.batch.ColOutsourceTaskService;
import cn.caijiajia.collection.service.pipeline.c2o.outsource.AbstractOutSourceHandle;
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
public class UpdateCol2OutsourceExecutor extends BatchExecutor<ColOutsourceTask, C2OTaskBatchBo> {

    @Autowired
    private Configs configs;

    @Autowired
    private ColOutsourceTaskService colOutsourceTaskService;

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    protected int getThreadNum() {
        return configs.getC2OParamConf().getThreadNum();
    }

    //获取collection.col_outsource_task已上传外包的数据
    @Override
    public BatchData<ColOutsourceTask, C2OTaskBatchBo> getBatchData(BatchData<ColOutsourceTask, C2OTaskBatchBo> batchData) {
        List<ColOutsourceTask> datas = colOutsourceTaskService.getUploadedBatchData(batchData);
        batchData.setData(datas);
        return batchData;
    }

    @Override
    public void execute(BatchData<ColOutsourceTask, C2OTaskBatchBo> data) {
        C2OTaskBatchBo taskBatchBo = data.getParam();
        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
        AbstractOutSourceHandle outSourceHandle = (AbstractOutSourceHandle) applicationContext.getBean(outSourceConf.getClazz());
        List<ColOutsourceTask> colOutsourceTaskList = data.getData();
        outSourceHandle.updateOutsourceData(colOutsourceTaskList, taskBatchBo);
    }
}
