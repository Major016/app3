package cn.caijiajia.collection.service.avaya;

import cn.caijiajia.awsservice.S3StoreMapper;
import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.bo.avaya.AvayaRecordBo;
import cn.caijiajia.collection.bo.avaya.DelRecordBeginTaskBo;
import cn.caijiajia.collection.common.constant.CommonStatusEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.delegator.AvayaDelegator;
import cn.caijiajia.collection.domain.AvayaRecord;
import cn.caijiajia.collection.domain.AvayaRecordExample;
import cn.caijiajia.collection.mapper.AvayaRecordMapper;
import cn.caijiajia.collection.service.RecordInfoService;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 *
 */
@Component
@Slf4j
public class DelRecordExecutor extends BatchExecutor<AvayaRecord, DelRecordBeginTaskBo> {

    @Autowired
    private Configs configs;

    @Autowired
    AvayaRecordMapper avayaRecordMapper;

    @Autowired
    AvayaDelegator avayaDelegator;

    @Autowired
    RecordInfoService recordInfoService;

    @Autowired
    S3StoreMapper recordS3BoStoreMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Override
    protected int getThreadNum() {
        return configs.getAvayaDelConf().getThreadNum();
    }

    @Override
    public BatchData<AvayaRecord, DelRecordBeginTaskBo> getBatchData(BatchData<AvayaRecord, DelRecordBeginTaskBo> batchData) {

        AvayaRecordExample example = new AvayaRecordExample();
        example.createCriteria()
                .andStatusEqualTo(CommonStatusEnum.DONE.toString())
                .andUpdatedAtLessThan(DateUtils.addDays(new Date(), -90));
        example.setOrderByClause(" updated_at asc limit " + configs.getAvayaDelConf().getPageSize());
        List<AvayaRecord> currData = avayaRecordMapper.selectByExample(example);

        // 送下一页数据去处理
        batchData.setData(currData);

        return batchData;
    }

    @Override
    public void handle(AvayaRecord data, BatchData<AvayaRecord, DelRecordBeginTaskBo> batchData) {

        String key = "record.del."+data.getCallId();
        try {
            distributedLock.lock(key, 300);
            // 迁移到s3上
            // 如果s3本身有数据，累计
            List<AvayaRecordBo> list = recordS3BoStoreMapper.getList(AvayaRecordBo.class, data.getCallId());
            AvayaRecordBo avayaRecordBo = new AvayaRecordBo();
            BeanUtils.copyProperties(data, avayaRecordBo);
            list.add(avayaRecordBo);
            recordS3BoStoreMapper.insertList(list);

            // 删除db中的数据
            avayaRecordMapper.deleteByPrimaryKey(data.getId());
        } finally {
            distributedLock.unlock(key);
        }

    }

}
