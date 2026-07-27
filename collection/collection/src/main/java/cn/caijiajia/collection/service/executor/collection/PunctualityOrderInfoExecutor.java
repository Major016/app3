package cn.caijiajia.collection.service.executor.collection;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.amque.mapper.MtPunctualityOrderDataAllMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.datahub.domain.CollectionSPunctualityOrderDataAll;
import cn.caijiajia.collection.datahub.domain.CollectionSPunctualityOrderDataAllExample;
import cn.caijiajia.collection.datahub.mapper.CollectionSPunctualityOrderDataAllMapper;
import com.google.common.collect.FluentIterable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
@Component
public class PunctualityOrderInfoExecutor extends BatchExecutor<CollectionSPunctualityOrderDataAll, CollectionDailyBO> {

    @Autowired
    private CollectionSPunctualityOrderDataAllMapper colPunctualityOrderDataAllMapper;
    @Autowired
    private MtPunctualityOrderDataAllMapper mtPunctualityOrderDataAllMapper;

    @Override
    public BatchData<CollectionSPunctualityOrderDataAll, CollectionDailyBO> getBatchData(BatchData<CollectionSPunctualityOrderDataAll, CollectionDailyBO> batchData) {
        CollectionDailyBO collectionDailyBO = batchData.getParam();
        CollectionSPunctualityOrderDataAllExample example = new CollectionSPunctualityOrderDataAllExample();
        example.createCriteria().andBatNoEqualTo(collectionDailyBO.getBatchNo()).andEtlIdGreaterThan(getLastId(batchData));
        example.setOrderByClause("etl_id ASC limit " + collectionDailyBO.getPageSize());
        List<CollectionSPunctualityOrderDataAll> dataList = colPunctualityOrderDataAllMapper.selectByExample(example);
        batchData.setData(dataList);
        return batchData;
    }

    private Integer getLastId(BatchData<CollectionSPunctualityOrderDataAll, CollectionDailyBO> batchData) {
        Integer lastId = CollectionUtils.isEmpty(batchData.getData()) ?
                0 : FluentIterable.from(batchData.getData()).last().get().getEtlId();
        return lastId;
    }

    @Override
    public void execute(BatchData<CollectionSPunctualityOrderDataAll, CollectionDailyBO> data) {
        mtPunctualityOrderDataAllMapper.batchInsert(data.getData());
    }

}
