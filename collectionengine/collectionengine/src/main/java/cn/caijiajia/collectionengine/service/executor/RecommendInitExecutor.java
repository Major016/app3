package cn.caijiajia.collectionengine.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collectionengine.bo.RecommendInitJobContext;
import cn.caijiajia.collectionengine.common.constant.CaseStatusEnum;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfo;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfoExample;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendCaseInfo;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendScoreInfo;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushM1S1RecommendScoreTableDf;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushM1S1RecommendScoreTableDfExample;
import cn.caijiajia.collectionengine.enums.AllocatedStatus;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionCaseInfoMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.RecommendCaseInfoMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.RecommendScoreInfoMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushM1S1RecommendScoreTableDfMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/15
 */
@Service
@Slf4j
public class RecommendInitExecutor extends BatchExecutor<CollectionCaseInfo, RecommendInitJobContext> {
    @Resource
    private CollectionCaseInfoMapper collectionCaseInfoMapper;
    @Resource
    private RecommendCaseInfoMapper recommendCaseInfoMapper;
    @Resource
    private RecommendScoreInfoMapper recommendScoreInfoMapper;
    @Resource
    private AdsAppCollectPushM1S1RecommendScoreTableDfMapper adsAppCollectPushM1S1RecommendScoreTableDfMapper;

    @Override
    public BatchData<CollectionCaseInfo, RecommendInitJobContext> getBatchData(BatchData<CollectionCaseInfo, RecommendInitJobContext> batchData) {
        RecommendInitJobContext param = batchData.getParam();
        Integer pageSize = param.getPageSize();
        String ruleCode = param.getRuleCode();
        Date currentDate = param.getCurrentDate();

        CollectionCaseInfoExample collectionCaseInfoExample = new CollectionCaseInfoExample();
        collectionCaseInfoExample.createCriteria()
                .andRuleCodeEqualTo(ruleCode)
                .andCreatedAtGreaterThan(currentDate)
                .andIdGreaterThan(getLastItem(batchData) != null ? getLastItem(batchData).getId() : 0);
        collectionCaseInfoExample.setOrderByClause("id asc limit " + pageSize);
        List<CollectionCaseInfo> collectionCaseInfos = collectionCaseInfoMapper.selectByExample(collectionCaseInfoExample);
        batchData.setData(collectionCaseInfos);
        return batchData;
    }

    @Override
    public void execute(BatchData<CollectionCaseInfo, RecommendInitJobContext> data) {
        RecommendInitJobContext param = data.getParam();
        List<CollectionCaseInfo> collectionCaseInfos = data.getData();
        Long recommendCountLeft = param.getRecommendCountLeft();
        List<Long> collectorIdList = param.getCollectorIdList();
        String ruleCode = param.getRuleCode();
        //组装RecommendCaseInfo和RecommendScoreInfo
        ArrayList<RecommendCaseInfo> recommendCaseInfos = new ArrayList<>();
        for (CollectionCaseInfo collectionCaseInfo : collectionCaseInfos) {
            ArrayList<RecommendScoreInfo> recommendScoreInfos = new ArrayList<>();
            String uid = collectionCaseInfo.getUid();
            String customerNo = collectionCaseInfo.getCustomerNo();
            RecommendCaseInfo recommendCaseInfo = new RecommendCaseInfo();
            recommendCaseInfo.setRecommendCountLeft(recommendCountLeft);
            recommendCaseInfo.setUid(uid);
            recommendCaseInfo.setCaseStatus(CaseStatusEnum.PENDING.name());
            recommendCaseInfo.setCaseNumber(customerNo);
            recommendCaseInfo.setRuleCode(ruleCode);
            recommendCaseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED.name());
            recommendCaseInfos.add(recommendCaseInfo);
            for (Long collectorId : collectorIdList) {
                RecommendScoreInfo recommendScoreInfo = new RecommendScoreInfo();
                AdsAppCollectPushM1S1RecommendScoreTableDfExample adsAppCollectPushM1S1RecommendScoreTableDfExample = new AdsAppCollectPushM1S1RecommendScoreTableDfExample();
                adsAppCollectPushM1S1RecommendScoreTableDfExample.createCriteria()
                        .andCollectorIdEqualTo(collectorId)
                        .andCaseNumberEqualTo(customerNo);
                List<AdsAppCollectPushM1S1RecommendScoreTableDf> adsAppCollectPushM1S1RecommendScoreTableDfs = adsAppCollectPushM1S1RecommendScoreTableDfMapper.selectByExample(adsAppCollectPushM1S1RecommendScoreTableDfExample);
                Double score = 0.5;
                if (CollectionUtils.isNotEmpty(adsAppCollectPushM1S1RecommendScoreTableDfs)) {
                    score = adsAppCollectPushM1S1RecommendScoreTableDfs.get(0).getScore();
                } else {
                    log.error("【RecommendInitExecutor】未匹配到离线模型分 collectorId： " + collectorId + "customerNo： " + customerNo);
                }
                recommendScoreInfo.setCaseNumber(customerNo);
                recommendScoreInfo.setUid(uid);
                recommendScoreInfo.setCollectorId(collectorId);
                recommendScoreInfo.setScore(score);
                recommendScoreInfo.setMessageTime(new Date());
                recommendScoreInfos.add(recommendScoreInfo);
            }
            recommendScoreInfoMapper.batchInsert(recommendScoreInfos);
        }
        recommendCaseInfoMapper.batchInsert(recommendCaseInfos);
    }
}
