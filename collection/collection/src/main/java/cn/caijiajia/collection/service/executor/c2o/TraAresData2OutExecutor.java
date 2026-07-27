package cn.caijiajia.collection.service.executor.c2o;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.ColOutsourceTask;
import cn.caijiajia.collection.domain.ColOutsourceTaskExample;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import cn.caijiajia.collection.service.pipeline.c2o.outsource.AbstractOutSourceHandle;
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
public class TraAresData2OutExecutor extends BatchExecutor<ColOutsourceTask, C2OTaskBatchBo> {

    @Autowired
    private Configs configs;

    @Autowired
    private ColOutsourceTaskMapper colOutsourceTaskMapper;

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    protected int getThreadNum() {
        return configs.getC2OParamConf().getThreadNum();
    }

    //获取amque.t_collection_task催收任务数据
    @Override
    public BatchData<ColOutsourceTask, C2OTaskBatchBo> getBatchData(BatchData<ColOutsourceTask, C2OTaskBatchBo> batchData) {
        ColOutsourceTaskExample example = buildQueryExample(batchData);
        List collectionTasks = colOutsourceTaskMapper.selectByExample(example);
        batchData.setData(collectionTasks);
        return batchData;
    }

    private ColOutsourceTaskExample buildQueryExample(BatchData<ColOutsourceTask, C2OTaskBatchBo> data) {
        C2OTaskBatchBo param = data.getParam();
        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(param.getOutSourceId());
        Integer batchLimit = outSourceConf.getUploadLimit();

        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
        example.setOrderByClause("id ASC LIMIT " + batchLimit);
        example.createCriteria()
                .andBatchNoEqualTo(data.getParam().getBatchNo())
                .andStatusEqualTo(Col2OutsourceTaskStatusEnum.INIT.name());

        return example;
    }

    @Override
    public void execute(BatchData<ColOutsourceTask, C2OTaskBatchBo> batchData) {
        C2OTaskBatchBo taskBatchBo = batchData.getParam();
        List<ColOutsourceTask> data = batchData.getData();
        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(taskBatchBo.getOutSourceId());
        if (CollectionUtils.isNotEmpty(data)) {
            AbstractOutSourceHandle outSourceHandle = (AbstractOutSourceHandle) applicationContext.getBean(outSourceConf.getClazz());
            outSourceHandle.uploadAresData(data, taskBatchBo);
        }

        try {
            Thread.sleep(1000);
        } catch (Exception e){
        }

    }

}
