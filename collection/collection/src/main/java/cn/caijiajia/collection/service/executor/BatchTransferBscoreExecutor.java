package cn.caijiajia.collection.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.RiskCustomBehaviorScoreCard;
import cn.caijiajia.collection.datahub.domain.RiskCustomBehaviorScoreCardExample;
import cn.caijiajia.collection.datahub.mapper.RiskCustomBehaviorScoreCardMapper;
import cn.caijiajia.collection.domain.RiskBscoreCard;
import cn.caijiajia.collection.mapper.RiskBscoreCardMapper;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class BatchTransferBscoreExecutor extends BatchExecutor<RiskCustomBehaviorScoreCard, Long> {

    @Autowired
    private Configs configs;
    @Autowired
    private RiskBscoreCardMapper riskBscoreCardMapper;
    @Autowired
    private RiskCustomBehaviorScoreCardMapper riskCustomBehaviorScoreCardMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Override
    public BatchData<RiskCustomBehaviorScoreCard, Long> getBatchData(BatchData<RiskCustomBehaviorScoreCard, Long> batchData) {
        List<RiskCustomBehaviorScoreCard> list = getDatahubBscoreList(batchData);
        batchData.setData(list);
        return batchData;
    }

    private List<RiskCustomBehaviorScoreCard> getDatahubBscoreList(BatchData<RiskCustomBehaviorScoreCard, Long> data) {
        Integer batchLimit = configs.getOutSourceJobConf().getBatchLimit();
        Long lastId = getLastId(data);
        RiskCustomBehaviorScoreCardExample example = new RiskCustomBehaviorScoreCardExample();
        example.setOrderByClause("etl_id ASC LIMIT " + batchLimit);
        example.createCriteria()
                .andEtlIdGreaterThan(lastId.intValue());
        return riskCustomBehaviorScoreCardMapper.selectByExample(example);
    }

    private long getLastId(BatchData<RiskCustomBehaviorScoreCard, Long> data) {
        List<RiskCustomBehaviorScoreCard> riskCustomBehaviorScoreCards = data.getData();
        if (CollectionUtils.isNotEmpty(riskCustomBehaviorScoreCards)) {
            return riskCustomBehaviorScoreCards.get(riskCustomBehaviorScoreCards.size() - 1).getEtlId();
        }
        return 0L;
    }


    @Override
    protected int getThreadNum() {
        return configs.getOutSourceJobConf().getThreadNum();
    }

    @Override
    public void handle(RiskCustomBehaviorScoreCard riskCustomBehaviorScoreCard, BatchData<RiskCustomBehaviorScoreCard, Long> batchData) throws Exception {
        distributedLock.lock("TRANSFER_BSOCRE:" + riskCustomBehaviorScoreCard.getUid());
        try {


            RiskBscoreCard riskBscoreCard = new RiskBscoreCard();
            BeanUtils.copyProperties(riskCustomBehaviorScoreCard, riskBscoreCard);
            riskBscoreCardMapper.insertSelective(riskBscoreCard);


        } finally {
            distributedLock.unlock("TRANSFER_BSOCRE:" + riskCustomBehaviorScoreCard.getUid());

        }


    }
}