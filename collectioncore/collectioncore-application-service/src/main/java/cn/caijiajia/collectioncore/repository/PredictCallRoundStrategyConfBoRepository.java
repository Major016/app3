package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.PredictCallRoundStrategyConfMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallRoundStrategyConf;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class PredictCallRoundStrategyConfBoRepository {

    @Resource
    private PredictCallRoundStrategyConfMapper predictCallRoundStrategyConfMapper;


    /**
     * 根据策略code获取轮次
     * @param strategyCode
     * @return
     */
    public List<PredictCallRoundStrategyConf> getRoundStrategy(String strategyCode){
        Condition<PredictCallRoundStrategyConf> condition = new Condition<>(PredictCallRoundStrategyConf.class);
        condition.and().andEqual(PredictCallRoundStrategyConf::getStrategyCode,strategyCode);
        return predictCallRoundStrategyConfMapper.findAllByCondition(condition);
    }

    public List<PredictCallRoundStrategyConf> getRoundStrategyByRoundNumberAndStrategyCode(int roundNumber,String strategyCode){
        Condition<PredictCallRoundStrategyConf> condition = new Condition<>(PredictCallRoundStrategyConf.class);
        condition.and().andEqual(PredictCallRoundStrategyConf::getStrategyCode,strategyCode).
                andEqual(PredictCallRoundStrategyConf::getRoundNumber,roundNumber);
        return predictCallRoundStrategyConfMapper.findAllByCondition(condition);
    }

    public int saveAll(Iterable<PredictCallRoundStrategyConf> collection) {
        return predictCallRoundStrategyConfMapper.saveAll(collection);
    }


    public int deleteByPrimaryKeys(Iterable<Long> ids) {
        return predictCallRoundStrategyConfMapper.deleteByPrimaryKeys(ids);
    }

    public List<PredictCallRoundStrategyConf> findAllByStrategyCode(String strategyCode) {
        Condition<PredictCallRoundStrategyConf> condition = new Condition<>(PredictCallRoundStrategyConf.class);
        condition.and().andEqual(PredictCallRoundStrategyConf::getStrategyCode, strategyCode);
        return predictCallRoundStrategyConfMapper.findAllByCondition(condition);
    }

    public long countByCondition(String strategyCode) {
        Condition<PredictCallRoundStrategyConf> condition = new Condition<>(PredictCallRoundStrategyConf.class);
        condition.and().andEqual(PredictCallRoundStrategyConf::getStrategyCode, strategyCode);
        return predictCallRoundStrategyConfMapper.countByCondition(condition);
    }
}
