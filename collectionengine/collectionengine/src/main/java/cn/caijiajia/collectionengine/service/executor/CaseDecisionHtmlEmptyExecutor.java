package cn.caijiajia.collectionengine.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collectionengine.bo.CaseDecisionContext;
import cn.caijiajia.collectionengine.bo.CaseInfoBo;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.datahub.AdsAppCollectPushCustomerInfoDf;
import cn.caijiajia.collectionengine.dto.AddEmptyTaskRequest;
import cn.caijiajia.collectionengine.mapper.datahub.AdsAppCollectPushCustomerInfoDfMapper;
import cn.caijiajia.collectionengine.service.CollectionEmptyTaskService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * @author feiyang.duan
 * @date 2021年08月04日
 */
@Service
@Slf4j
public class CaseDecisionHtmlEmptyExecutor extends BatchExecutor<CaseInfoBo, CaseDecisionContext> {

    @Autowired
    private Configs configs;

    @Resource
    private AdsAppCollectPushCustomerInfoDfMapper adsAppCollectPushCustomerInfoDfMapper;

    @Autowired
    private CollectionEmptyTaskService collectionEmptyTaskService;

    @Override
    public BatchData<CaseInfoBo, CaseDecisionContext> getBatchData(BatchData<CaseInfoBo, CaseDecisionContext> data) {
        if (data.getParam().isCaseFailed()) {
            data.setData(new ArrayList<>());
            return data;
        }
        CaseDecisionContext caseDecisionContext = data.getParam();
        AddEmptyTaskRequest addEmptyTaskRequest=caseDecisionContext.getAddEmptyTaskRequest();
        String jobType = caseDecisionContext.getJobType();
        String batchNo = caseDecisionContext.getBatchNo();
        Integer pageSize = caseDecisionContext.getPageSize();
        Integer shardingItem = caseDecisionContext.getShardingItem();
        Integer shardingTotal = caseDecisionContext.getShardingTotal();
        Integer etlId = getLastItem(data) != null ? getLastItem(data).getCustomerId().intValue() : 0;
        log.info("jobType:{},分案job分页起始etl_id大于:{},分页数:{}", caseDecisionContext.getJobType(), etlId, pageSize);
        List<AdsAppCollectPushCustomerInfoDf> customerInfos = adsAppCollectPushCustomerInfoDfMapper.listShardingPageWithCondition(batchNo, shardingTotal, shardingItem, etlId, pageSize,
                addEmptyTaskRequest.getUids(),addEmptyTaskRequest.getOverDueDayBegin(),addEmptyTaskRequest.getOverDueDayEnd(),addEmptyTaskRequest.getOverDueAmountBegin(),addEmptyTaskRequest.getOverDueAmountEnd(),
                addEmptyTaskRequest.getOverDueStage(),addEmptyTaskRequest.getDebtAmountBegin(),addEmptyTaskRequest.getDebtAmountEnd());
        List<CaseInfoBo> caseInfoBos = customerInfos.stream()
                .map(customerInfo -> CaseInfoBo.builder()
                        .customerId(customerInfo.getEtlId().longValue())
                        .caseId(customerInfo.getBatchNo() + "_" + customerInfo.getCustomerNo())
                        .customerNo(customerInfo.getCustomerNo())
                        .uid(customerInfo.getUid())
                        .batchNo(customerInfo.getBatchNo())
                        .facts(JSON.parseObject(JSON.toJSONString(customerInfo), Map.class))
                        .outs(Maps.newHashMap())
                        .jobType(jobType)
                        .taskId(caseDecisionContext.getTaskId())
                        .bizKey(caseDecisionContext.getBizKey())
                        .build())
                .sorted(Comparator.comparing(CaseInfoBo::getCustomerId))
                .collect(Collectors.toList());
        data.setData(caseInfoBos);
        return data;
    }

    @Override
    public void handle(CaseInfoBo caseInfoBo, BatchData<CaseInfoBo, CaseDecisionContext> batchData) throws Exception {
        try {
            // 上下文
            CaseDecisionContext context = batchData.getParam();
            collectionEmptyTaskService.runDecision(caseInfoBo, context);
        } catch (Exception e) {
            CaseDecisionContext context = batchData.getParam();
            context.setCaseFailed(true);
            log.error("分案空跑失败,caseId:{},customerNo:{},e:{}", caseInfoBo.getCaseId(), caseInfoBo.getCustomerNo(), e);
        }
    }


    @Override
    protected int getThreadNum() {
        return configs.getCaseDecisionConfigBo().getThreadNum();
    }
}
