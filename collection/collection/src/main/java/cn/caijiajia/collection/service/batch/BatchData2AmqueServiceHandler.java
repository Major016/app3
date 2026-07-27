package cn.caijiajia.collection.service.batch;


import cn.caijiajia.collection.configuration.BatchDataConfContext;
import cn.caijiajia.collection.configuration.BatchTypeEnum;
import cn.caijiajia.collection.datahub.mapper.CollectionCustRemarkMapper;
import cn.caijiajia.collection.mapper.BatchJobStatusMapper;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class BatchData2AmqueServiceHandler {

    @Autowired
    BatchJobStatusMapper batchJobStatusMapper;

    @Autowired
    ApplicationContext applicationContext;

    @Autowired
    CollectionCustRemarkMapper collectionCustRemarkMapper;


    public void loadData2Amque(BatchDataConfContext batchDataConfContext) {
        BatchTypeEnum batchType = batchDataConfContext.getBatchType();
        BatchTaskHandler handler = (BatchTaskHandler) applicationContext.getBean(batchType.getHandlerBeanName());
        //job幂等判断
        if(!handler.effitive(batchDataConfContext)){
            log.warn("job 幂等判断忽略，job类型:{},job上下文:{}",batchDataConfContext.getBatchType(), JSONObject.toJSONString(batchDataConfContext));
            return;
        }
        //数据是否就绪
        if(!handler.checkDataReady(batchDataConfContext)){
            log.warn("数据未准备就绪，job上下文：{}",JSONObject.toJSONString(batchDataConfContext));
           return;
        }
        //执行逻辑
        handler.execute(batchDataConfContext);
        //后置处理
        handler.afterProcess(batchDataConfContext);
    }

}
