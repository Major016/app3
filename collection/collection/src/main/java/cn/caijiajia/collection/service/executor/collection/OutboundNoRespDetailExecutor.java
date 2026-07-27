package cn.caijiajia.collection.service.executor.collection;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.amque.mapper.MtNoanswerDetailInsMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.datahub.domain.CollectionFPdsNoanswerDetailIns;
import cn.caijiajia.collection.datahub.domain.CollectionFPdsNoanswerDetailInsExample;
import cn.caijiajia.collection.datahub.mapper.CollectionFPdsNoanswerDetailInsMapper;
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
public class OutboundNoRespDetailExecutor extends BatchExecutor<CollectionFPdsNoanswerDetailIns, CollectionDailyBO> {

    @Autowired
    private CollectionFPdsNoanswerDetailInsMapper noAnswerDetailInsMapper;
    @Autowired
    private MtNoanswerDetailInsMapper mtNoanswerDetailInsMapper;

    @Override
    public BatchData<CollectionFPdsNoanswerDetailIns, CollectionDailyBO> getBatchData(BatchData<CollectionFPdsNoanswerDetailIns, CollectionDailyBO> batchData) {
        CollectionDailyBO collectionDailyBO = batchData.getParam();
        CollectionFPdsNoanswerDetailInsExample example = new CollectionFPdsNoanswerDetailInsExample();
        example.or().andBatNoEqualTo(collectionDailyBO.getBatchNo()).andEtlIdGreaterThan(getLastId(batchData));
        example.setOrderByClause("etl_id ASC limit " + collectionDailyBO.getPageSize());
        List<CollectionFPdsNoanswerDetailIns> dataList = noAnswerDetailInsMapper.selectByExample(example);
        batchData.setData(dataList);
        return batchData;
    }

    private Integer getLastId(BatchData<CollectionFPdsNoanswerDetailIns, CollectionDailyBO> batchData) {
        Integer lastId = CollectionUtils.isEmpty(batchData.getData()) ?
                0 : FluentIterable.from(batchData.getData()).last().get().getEtlId();
        return lastId;
    }

    @Override
    public void execute(BatchData<CollectionFPdsNoanswerDetailIns, CollectionDailyBO> data) {
        mtNoanswerDetailInsMapper.batchInsert(data.getData());
    }
}
