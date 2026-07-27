package cn.caijiajia.collection.service.executor.collectioncj;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecords;
import cn.caijiajia.collection.service.OutsourcingCollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/5/8 上午9:19
 * @Description: 处理云电猫催记数据的状态
 */
@Component
public class YdmStatusCuijiSyncExecutor extends BatchExecutor<OutsourcingCollectionRecords, Object> {

    @Autowired
    private Configs configs;

    @Autowired
    private OutsourcingCollectionService outsourcingCollectionService;

    @Override
    protected int getThreadNum() {
        return configs.getOutsourcingRecordConf().getThreadNum();
    }

    @Override
    public BatchData<OutsourcingCollectionRecords, Object> getBatchData(BatchData<OutsourcingCollectionRecords, Object> batchData) {
        List<OutsourcingCollectionRecords> datas = outsourcingCollectionService.getYdmOutRecordNullStatus(configs.getOutsourcingRecordConf().getPageSize());
        batchData.setData(datas);
        return batchData;
    }

    @Override
    public void handle(OutsourcingCollectionRecords data, BatchData<OutsourcingCollectionRecords, Object> batchData) {
        outsourcingCollectionService.updateYdmCuiStatus(data);
    }
}
