package cn.caijiajia.collection.service.datahub.task;

import cn.caijiajia.collection.amque.domain.MtPunctualityOrderDataAllExample;
import cn.caijiajia.collection.amque.mapper.MtPunctualityOrderDataAllMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.common.constant.JobTypes;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.CollectionSPunctualityOrderDataAll;
import cn.caijiajia.collection.datahub.domain.CollectionSPunctualityOrderDataAllExample;
import cn.caijiajia.collection.datahub.mapper.CollectionSPunctualityOrderDataAllMapper;
import cn.caijiajia.collection.service.batch.CollectionBatchService;
import cn.caijiajia.collection.service.batch.JobTask;
import cn.caijiajia.collection.service.executor.collection.PunctualityOrderInfoExecutor;
import cn.caijiajia.collection.util.CommonUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
@Slf4j
@Service
public class PunctualityOrderInfoTaskImpl implements JobTask {
    @Autowired
    private CollectionSPunctualityOrderDataAllMapper colPunctualityOrderInfoMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private MtPunctualityOrderDataAllMapper mtPunctualityOrderDataAllMapper;
    @Autowired
    private CollectionBatchService collectionBatchService;
    @Autowired
    private PunctualityOrderInfoExecutor punctualityOrderInfoExecutor;

    @Override
    public void run(CollectionDailyBO collectionDailyBO) {
        try {
            collectionBatchService.process(this, collectionDailyBO, punctualityOrderInfoExecutor);
        } catch (Exception e) {
            log.error("collectionDataHub - datahub.collection_s_punctuality_order_data_all" +
                    "迁移amque.mt_punctuality_order_data_all异常; collectionDailyBO:{}", JSON.toJSONString(collectionDailyBO), e);
        }
    }

    @Override
    public int getBatchCountFromDb() {
        return configs.getBatchSelectLimit();
    }

    @Override
    public JobTypes getType() {
        return JobTypes.PROCESS_PUNCTUAL_ORDER_INFO;
    }

    @Override
    public <T> List<T> getCommonData(int pageNo, int pageSize, Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        CollectionSPunctualityOrderDataAllExample example = new CollectionSPunctualityOrderDataAllExample();
        PageHelper.startPage(pageNo, pageSize);
        example.createCriteria().andBatNoEqualTo(batchNo);
        return (List<T>) colPunctualityOrderInfoMapper.selectByExample(example);
    }

    @Override
    public <T> List<T> getRetryData(List<String> keys) {
        return Lists.newArrayList();
    }

    @Override
    public int getBatchSum(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        CollectionSPunctualityOrderDataAllExample example = new CollectionSPunctualityOrderDataAllExample();
        example.createCriteria().andBatNoEqualTo(batchNo);
        return colPunctualityOrderInfoMapper.countByExample(example);
    }

    @Override
    public <T> List<T> processCommonData(List<T> dataList) {
        List<CollectionSPunctualityOrderDataAll> list = (List<CollectionSPunctualityOrderDataAll>) dataList;
        mtPunctualityOrderDataAllMapper.batchInsert(list);
        return Lists.newArrayList();
    }

    @Override
    public void deleteRecords(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        MtPunctualityOrderDataAllExample example = new MtPunctualityOrderDataAllExample();
        example.createCriteria().andBatNoEqualTo(batchNo);
        mtPunctualityOrderDataAllMapper.deleteByExample(example);
    }
}
