package cn.caijiajia.collection.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.amque.domain.AmqueCustRemark;
import cn.caijiajia.collection.amque.mapper.AmqueCustRemarkMapper;
import cn.caijiajia.collection.configuration.BatchDataConfContext;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.CollectionCustRemark;
import cn.caijiajia.collection.datahub.mapper.CollectionCustRemarkMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.redis.client.DistributedLock;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.collection.configuration.BatchTypeEnum.USER_LABEL;


/**
 * 用户标签同步
 */
@Component
@Slf4j
public class UserLabelExecutor extends BatchExecutor<CollectionCustRemark, BatchDataConfContext> {

    @Autowired
    private Configs configs;

    @Autowired
    CollectionCustRemarkMapper collectionCustRemarkMapper;

    @Autowired
    AmqueCustRemarkMapper amqueCustRemarkMapper;

    @Autowired
    private DistributedLock distributedLock;

    public static final String USER_LABEL_KEY = "collection.userLabel.";



    @Override
    public BatchData<CollectionCustRemark, BatchDataConfContext> getBatchData(BatchData<CollectionCustRemark, BatchDataConfContext> batchData) {
        BatchDataConfContext batchDataConfContext = batchData.getParam();
        Date current = DateUtils.currentDay();
        if(StringUtils.isNotBlank(batchDataConfContext.getDay())){
            current = DateUtils.parseDateTime(batchDataConfContext.getDay(),"yyyy-MM-dd");
        }
        Integer batchLimit = batchDataConfContext.getLimit();
        Long lastId = getLastId(batchData);
        Condition<CollectionCustRemark> custRemarkCondition = new Condition<>(CollectionCustRemark.class);
        custRemarkCondition.and()
                .andEqual(CollectionCustRemark::getDay,DateFormatUtils.format(current,"yyyy-MM-dd"))
                .andGreaterThan(CollectionCustRemark::getEtlId, lastId);
        Hints hints = new Hints();
        hints.ignoreNullValue(true);
        hints.addSort("etl_id", Direction.ASC);
        PageHelper.startPage(1, batchLimit, false);
        List<CollectionCustRemark> list = collectionCustRemarkMapper.findAllByConditionHints(custRemarkCondition, hints);
        batchData.setData(list);
        return batchData;
    }


    private long getLastId(BatchData<CollectionCustRemark, BatchDataConfContext> data) {
        List<CollectionCustRemark> list = data.getData();
        if (CollectionUtils.isNotEmpty(list)) {
            return list.get(list.size() - 1).getEtlId();
        }
        return 0L;
    }


    @Override
    protected int getThreadNum() {
        Map<String, BatchDataConfContext> batchDataConfMap = configs.getBatchDataConfMap();
        BatchDataConfContext batchDataConfContext = batchDataConfMap.getOrDefault(USER_LABEL.name(),new BatchDataConfContext());
        Integer thread = batchDataConfContext.getThread();
        return thread;
    }

    @Override
    public void handle(CollectionCustRemark custRemark, BatchData<CollectionCustRemark, BatchDataConfContext> batchData) throws Exception {
        try{
            distributedLock.lock(USER_LABEL_KEY+custRemark.getBatNo()+custRemark.getUid());
            if(!this.checkDataExist(custRemark)) {
                AmqueCustRemark remark = new AmqueCustRemark();
                BeanUtils.copyProperties(custRemark,remark);
                amqueCustRemarkMapper.save(remark);
            }
        }catch (Exception e){
            log.warn("数据保存异常",e);
        }finally {
            distributedLock.unlock(USER_LABEL_KEY+custRemark.getBatNo()+custRemark.getUid());
        }
    }

    private boolean checkDataExist(CollectionCustRemark custRemark) {
        Condition<AmqueCustRemark> custRemarkCondition = new Condition<>(AmqueCustRemark.class);
        custRemarkCondition.and()
                .andEqual(AmqueCustRemark::getBatNo,custRemark.getBatNo())
                .andEqual(AmqueCustRemark::getUid,custRemark.getUid())
                .andEqual(AmqueCustRemark::getRmkKey,custRemark.getRmkKey());
        AmqueCustRemark record = amqueCustRemarkMapper.findOne(custRemarkCondition);
        return record != null;
    }
}