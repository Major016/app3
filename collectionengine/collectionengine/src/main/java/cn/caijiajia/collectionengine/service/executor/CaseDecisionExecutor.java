package cn.caijiajia.collectionengine.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collectionengine.bo.CaseDecisionContext;
import cn.caijiajia.collectionengine.bo.CaseInfoBo;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushCustomerInfoDf;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushCustomerInfoDfMapper;
import cn.caijiajia.collectionengine.service.CaseDecisionService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * @author xiongzixuan.
 * @date 2021/5/7.
 */
@Service
@Slf4j
public class CaseDecisionExecutor extends BatchExecutor<CaseInfoBo, CaseDecisionContext> {
    @Resource
    private Configs configs;
    @Resource
    private AdsAppCollectPushCustomerInfoDfMapper adsAppCollectPushCustomerInfoDfMapper;
    @Resource
    private CaseDecisionService caseDecisionService;

    @Override
    public BatchData<CaseInfoBo, CaseDecisionContext> getBatchData(BatchData<CaseInfoBo, CaseDecisionContext> data) {
        CaseDecisionContext caseDecisionContext = data.getParam();
        String batchNo = caseDecisionContext.getBatchNo();
        Integer pageSize = caseDecisionContext.getPageSize();
        Integer shardingItem = caseDecisionContext.getShardingItem();
        Integer shardingTotal = caseDecisionContext.getShardingTotal();
        String bizKey = caseDecisionContext.getBizKey();
        Integer etlId = getLastItem(data) != null ? getLastItem(data).getCustomerId().intValue() : 0;
        String jobType = caseDecisionContext.getJobType();
        log.info("get customer data,jobType:{},batchNo:{},shardingTotal:{},shardingItem:{},etlId:{},pageSize:{}", jobType, batchNo, shardingTotal, shardingItem, etlId, pageSize);
        // 读取数据
        List<AdsAppCollectPushCustomerInfoDf> adsAppCollectPushCustomerInfoDfList = adsAppCollectPushCustomerInfoDfMapper.listShardingPage(batchNo, shardingTotal, shardingItem, etlId, pageSize);
        if (CollectionUtils.isEmpty(adsAppCollectPushCustomerInfoDfList)) {
            data.setData(new ArrayList<>());
            log.info("data is empty,jobType:{},batchNo:{},shardingTotal:{},shardingItem:{},etlId:{},pageSize:{}", jobType, batchNo, shardingTotal, shardingItem, etlId, pageSize);
            return data;
        }
        // 组装数据
        List<CaseInfoBo> caseInfoBos = adsAppCollectPushCustomerInfoDfList.stream()
                .map(customerInfo ->
                        CaseInfoBo.builder()
                                .customerId(customerInfo.getEtlId().longValue())
                                .caseId(customerInfo.getBatchNo() + "_" + customerInfo.getCustomerNo())
                                .customerNo(customerInfo.getCustomerNo())
                                .uid(customerInfo.getUid())
                                .batchNo(customerInfo.getBatchNo())
                                .facts(JSON.parseObject(JSON.toJSONString(customerInfo), new TypeReference<Map<String, Object>>() {
                                }))
                                .outs(Maps.newHashMap())
                                .modelScoreType(caseDecisionContext.getModelScoreType())
                                .bizKey(bizKey)
                                .build())
                .sorted(Comparator.comparing(CaseInfoBo::getCustomerId))
                .collect(Collectors.toList());
        data.setData(caseInfoBos);
        return data;
    }

    @Override
    public void handle(CaseInfoBo caseInfoBo, BatchData<CaseInfoBo, CaseDecisionContext> batchData) throws Exception {
        try {
            CaseDecisionContext context = batchData.getParam();
            caseDecisionService.decision(caseInfoBo, context);
        } catch (Exception e) {
            log.error("分案失败,caseId:{},customerNo:{}", caseInfoBo.getCaseId(), caseInfoBo.getCustomerNo(), e);
        }
    }


    @Override
    protected int getThreadNum() {
        return configs.getCaseDecisionConfigBo().getThreadNum();
    }
}
