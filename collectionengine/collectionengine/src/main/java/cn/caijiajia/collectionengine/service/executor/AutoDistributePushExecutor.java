package cn.caijiajia.collectionengine.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collectionengine.bo.AutoDistributePushContext;
import cn.caijiajia.collectionengine.common.constant.CaseStatusEnum;
import cn.caijiajia.collectionengine.domain.ares.PlcRecommendCase;
import cn.caijiajia.collectionengine.domain.ares.PlcRecommendScoreInfo;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendCaseInfo;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendCaseInfoExample;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendScoreInfo;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendScoreInfoExample;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushCustomerInfoDf;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushCustomerInfoDfExample;
import cn.caijiajia.collectionengine.enums.AllocatedStatus;
import cn.caijiajia.collectionengine.mapper.ares.PlcRecommendCaseMapper;
import cn.caijiajia.collectionengine.mapper.ares.PlcRecommendRuleFlagMapper;
import cn.caijiajia.collectionengine.mapper.ares.PlcRecommendScoreInfoMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.RecommendCaseInfoMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.RecommendScoreInfoMapper;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushCustomerInfoDfMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/19
 */
@Service
@Slf4j
public class AutoDistributePushExecutor extends BatchExecutor<RecommendCaseInfo, AutoDistributePushContext> {
    @Resource
    private PlcRecommendCaseMapper plcRecommendCaseMapper;
    @Resource
    private PlcRecommendRuleFlagMapper plcRecommendRuleFlagMapper;
    @Resource
    private RecommendCaseInfoMapper recommendCaseInfoMapper;
    @Resource
    private PlcRecommendScoreInfoMapper plcRecommendScoreInfoMapper;
    @Resource
    private AdsAppCollectPushCustomerInfoDfMapper adsAppCollectPushCustomerInfoDfMapper;
    @Resource
    private RecommendScoreInfoMapper recommendScoreInfoMapper;

    @Override
    public BatchData<RecommendCaseInfo, AutoDistributePushContext> getBatchData(BatchData<RecommendCaseInfo, AutoDistributePushContext> batchData) {
        AutoDistributePushContext param = batchData.getParam();
        Integer pageSize = param.getPageSize();
        String ruleCode = param.getRuleCode();
        Date currentDate = param.getCurrentDate();
        RecommendCaseInfoExample recommendCaseInfoExample = new RecommendCaseInfoExample();
        recommendCaseInfoExample.createCriteria()
                .andCreatedAtGreaterThan(currentDate)
                .andRuleCodeEqualTo(ruleCode)
                .andAllocatedStatusEqualTo(AllocatedStatus.TO_BE_DISTRIBUTED.name())
                .andIdGreaterThan(getLastItem(batchData) != null ? getLastItem(batchData).getId() : 0);
        recommendCaseInfoExample.setOrderByClause("id asc limit " + pageSize);
        log.info("【AutoDistributePushExecutor】规则码{},分页数{},",ruleCode,pageSize);
        List<RecommendCaseInfo> recommendCaseInfos = recommendCaseInfoMapper.selectByExample(recommendCaseInfoExample);
        batchData.setData(recommendCaseInfos);
        return batchData;
    }

    @Override
    public void execute(BatchData<RecommendCaseInfo, AutoDistributePushContext> data) {
        List<RecommendCaseInfo> recommendCaseInfoList = data.getData();
        AutoDistributePushContext param = data.getParam();
        String ruleCode = param.getRuleCode();
        String batchNo = param.getBatchNo();
        List<PlcRecommendCase> plcRecommendCases = new ArrayList<>();
        for (RecommendCaseInfo recommendCaseInfo : recommendCaseInfoList) {
            PlcRecommendCase plcRecommendCase = new PlcRecommendCase();
            plcRecommendCase.setBatchNo(batchNo);
            plcRecommendCase.setRuleCode(ruleCode);
            plcRecommendCase.setCaseNumber(recommendCaseInfo.getCaseNumber());
            plcRecommendCases.add(plcRecommendCase);
            //获取逾期天数
            AdsAppCollectPushCustomerInfoDfExample adsAppCollectPushCustomerInfoDfExample = new AdsAppCollectPushCustomerInfoDfExample();
            adsAppCollectPushCustomerInfoDfExample.createCriteria()
                    .andBatchNoEqualTo(batchNo)
                    .andUidEqualTo(recommendCaseInfo.getUid());
            List<AdsAppCollectPushCustomerInfoDf> adsAppCollectPushCustomerInfoDfs = adsAppCollectPushCustomerInfoDfMapper.selectByExample(adsAppCollectPushCustomerInfoDfExample);

            if(CollectionUtils.isEmpty(adsAppCollectPushCustomerInfoDfs) || Objects.isNull(adsAppCollectPushCustomerInfoDfs.get(0).getOverdueDays())){
                log.info("【AutoDistributePushExecutor 未从推送表查询到客户逾期天数信息 uid:{}",recommendCaseInfo.getUid());
                continue;
            }
            Long overdueDays = adsAppCollectPushCustomerInfoDfs.get(0).getOverdueDays();

            RecommendScoreInfoExample recommendScoreInfoExample = new RecommendScoreInfoExample();
            recommendScoreInfoExample.createCriteria()
                    .andCaseNumberEqualTo(recommendCaseInfo.getCaseNumber());
            List<RecommendScoreInfo> recommendScoreInfos = recommendScoreInfoMapper.selectByExample(recommendScoreInfoExample);
            List<PlcRecommendScoreInfo> plcRecommendScoreInfoList = new ArrayList<>();
            for (RecommendScoreInfo recommendScoreInfo : recommendScoreInfos) {
                PlcRecommendScoreInfo plcRecommendScoreInfo = new PlcRecommendScoreInfo();
                plcRecommendScoreInfo.setScore(recommendScoreInfo.getScore());
                plcRecommendScoreInfo.setBatchNo(batchNo);
                plcRecommendScoreInfo.setCollectorId(recommendScoreInfo.getCollectorId());
                plcRecommendScoreInfo.setUid(recommendScoreInfo.getUid());
                plcRecommendScoreInfo.setCaseNumber(recommendCaseInfo.getCaseNumber());
                plcRecommendScoreInfo.setRuleCode(recommendCaseInfo.getRuleCode());
                plcRecommendScoreInfo.setOverdueDays(overdueDays);
                plcRecommendScoreInfoList.add(plcRecommendScoreInfo);
            }
            plcRecommendScoreInfoMapper.batchInsert(plcRecommendScoreInfoList);
        }
        if(CollectionUtils.isNotEmpty(plcRecommendCases)){
            log.info("【AutoDistributePushExecutor】规则码{},已结清过滤后，推送数{},",ruleCode,plcRecommendCases.size());
            plcRecommendCaseMapper.batchInsert(plcRecommendCases);
        }
    }
}
