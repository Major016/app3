package cn.caijiajia.collectionengine.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collectionengine.bo.MigrateDateContext;
import cn.caijiajia.collectionengine.domain.ares.MtModelDecisionResult;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushModelDecisionDf;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushModelDecisionDfExample;
import cn.caijiajia.collectionengine.mapper.ares.MtModelDecisionResultMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushModelDecisionDfMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/11/24
 */
@Service
@Slf4j
public class ModelDecisionResultMigrateExecutor extends BatchExecutor<AdsAppCollectPushModelDecisionDf, MigrateDateContext> {

    @Resource
    private AdsAppCollectPushModelDecisionDfMapper adsAppCollectPushModelDecisionDfMapper;
    @Resource
    private MtModelDecisionResultMapper mtModelDecisionResultMapper;

    @Override
    public BatchData<AdsAppCollectPushModelDecisionDf, MigrateDateContext> getBatchData(BatchData<AdsAppCollectPushModelDecisionDf, MigrateDateContext> batchData) {
        MigrateDateContext param = batchData.getParam();
        AdsAppCollectPushModelDecisionDfExample adsAppCollectPushModelDecisionDfExample = new AdsAppCollectPushModelDecisionDfExample();
        adsAppCollectPushModelDecisionDfExample.createCriteria()
                .andBatchNoEqualTo(param.getBatchNo())
                .andIdGreaterThan(getLastItem(batchData)!=null?getLastItem(batchData).getId():0);
        adsAppCollectPushModelDecisionDfExample.setOrderByClause("id asc limit "+param.getPageSize());
        List<AdsAppCollectPushModelDecisionDf> modelDecisionDfs = adsAppCollectPushModelDecisionDfMapper.selectByExample(adsAppCollectPushModelDecisionDfExample);
        batchData.setData(modelDecisionDfs);
        return batchData;
    }

    @Override
    public void execute(BatchData<AdsAppCollectPushModelDecisionDf, MigrateDateContext> data) {
        List<AdsAppCollectPushModelDecisionDf> modelDecisionDfs = data.getData();
        List<MtModelDecisionResult> mtModelDecisionResults = modelDecisionDfs.stream().map(modelDecisionDf -> {
            MtModelDecisionResult mtModelDecisionResult = new MtModelDecisionResult();
            BeanUtils.copyProperties(modelDecisionDf, mtModelDecisionResult);
            mtModelDecisionResult.setCreatedAt(new Date());
            mtModelDecisionResult.setUpdatedAt(new Date());
            return mtModelDecisionResult;
        }).collect(Collectors.toList());
        mtModelDecisionResultMapper.batchInsert(mtModelDecisionResults);
    }
}
