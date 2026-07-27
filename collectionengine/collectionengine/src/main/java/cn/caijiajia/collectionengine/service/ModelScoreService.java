package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushModelScoreBackUpResultDfExample;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushUserCmModelScoreDfExample;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushModelScoreBackUpResultDfMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushUserCmModelScoreDfMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalTime;

/**
 * @Author dengyuanshuai
 * @Description 模型分切换相关
 * @Date 2022/2/25
 */
@Service
@Slf4j
public class ModelScoreService {
    @Resource
    private AdsAppCollectPushModelScoreBackUpResultDfMapper adsAppCollectPushModelScoreBackUpResultDfMapper;
    @Resource
    private AdsAppCollectPushUserCmModelScoreDfMapper adsAppCollectPushUserCmModelScoreDfMapper;

   public  boolean modelScoreToggle(String modelScoreToggleTimeThreshold){
       LocalTime thresholdTime = LocalTime.parse(modelScoreToggleTimeThreshold);
       return LocalTime.now().isAfter(thresholdTime);
   }

   public boolean primaryModelScoreReady(String batchNo){
       AdsAppCollectPushUserCmModelScoreDfExample example = new AdsAppCollectPushUserCmModelScoreDfExample();
       example.createCriteria().andBatchNoEqualTo(batchNo);
       return adsAppCollectPushUserCmModelScoreDfMapper.countByExample(example) > 0;
   }

   public boolean backUpModelScoreReady(String batchNo){
       AdsAppCollectPushModelScoreBackUpResultDfExample example = new AdsAppCollectPushModelScoreBackUpResultDfExample();
       example.createCriteria().andBatchNoEqualTo(batchNo).andBatchStatusEqualTo("1");
       return adsAppCollectPushModelScoreBackUpResultDfMapper.countByExample(example) > 0;
   }

}
