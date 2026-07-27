package cn.caijiajia.collection.service.datahub.task;

import cn.caijiajia.collection.amque.domain.MtNoanswerDetailInsExample;
import cn.caijiajia.collection.amque.mapper.MtNoanswerDetailInsMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.common.constant.JobTypes;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.CollectionFPdsNoanswerDetailIns;
import cn.caijiajia.collection.datahub.domain.CollectionFPdsNoanswerDetailInsExample;
import cn.caijiajia.collection.datahub.mapper.CollectionFPdsNoanswerDetailInsMapper;
import cn.caijiajia.collection.service.batch.CollectionBatchService;
import cn.caijiajia.collection.service.batch.JobTask;
import cn.caijiajia.collection.service.executor.collection.OutboundNoRespDetailExecutor;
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
public class OutboundNoRespDetailTaskImpl implements JobTask {

    @Autowired
    private CollectionFPdsNoanswerDetailInsMapper colNoAnswerDetailInsMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private MtNoanswerDetailInsMapper mtNoanswerDetailInsMapper;
    @Autowired
    private CollectionBatchService collectionBatchService;
    @Autowired
    private OutboundNoRespDetailExecutor OutboundNoRespDetailExecutor;

    @Override
    public void run(CollectionDailyBO collectionDailyBO) {
        try {
            collectionBatchService.process(this, collectionDailyBO, OutboundNoRespDetailExecutor);
        } catch (Exception e) {
            log.error("collectionDataHub - datahub.collection_f_pds_noanswer_detail_ins" +
                    "迁移amque.mt_noanswer_detail_ins异常; collectionDailyBO:{}", JSON.toJSONString(collectionDailyBO), e);
        }
    }

    @Override
    public int getBatchCountFromDb() {
        return configs.getBatchSelectLimit();
    }

    @Override
    public JobTypes getType() {
        return JobTypes.PROCESS_OUTBOUND_NO_RESP_DETAIL;
    }

    @Override
    public <T> List<T> getCommonData(int pageNo, int pageSize, Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        CollectionFPdsNoanswerDetailInsExample example = new CollectionFPdsNoanswerDetailInsExample();
        PageHelper.startPage(pageNo, pageSize);
        example.createCriteria().andBatNoEqualTo(batchNo);
        return (List<T>) colNoAnswerDetailInsMapper.selectByExample(example);
    }

    @Override
    public <T> List<T> getRetryData(List<String> keys) {
        return Lists.newArrayList();
    }

    @Override
    public int getBatchSum(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        CollectionFPdsNoanswerDetailInsExample example = new CollectionFPdsNoanswerDetailInsExample();
        example.createCriteria().andBatNoEqualTo(batchNo);
        return colNoAnswerDetailInsMapper.countByExample(example);
    }

    @Override
    public <T> List<T> processCommonData(List<T> dataList) {
        List<CollectionFPdsNoanswerDetailIns> list = (List<CollectionFPdsNoanswerDetailIns>) dataList;
        mtNoanswerDetailInsMapper.batchInsert(list);
        return Lists.newArrayList();
    }

    @Override
    public void deleteRecords(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);
        MtNoanswerDetailInsExample example = new MtNoanswerDetailInsExample();
        example.createCriteria().andBatNoEqualTo(batchNo);
        mtNoanswerDetailInsMapper.deleteByExample(example);
    }
}
