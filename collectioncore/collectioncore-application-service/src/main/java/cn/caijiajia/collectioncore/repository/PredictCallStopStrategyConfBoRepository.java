package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.PredictCallStopStrategyConfMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallStopStrategyConf;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Repository
public class PredictCallStopStrategyConfBoRepository {

    @Resource
    private PredictCallStopStrategyConfMapper predictCallStopStrategyConfMapper;


    /**
     * 根据策略code查询停催策略
     * @param strategyCode
     * @return
     */
    public List<PredictCallStopStrategyConf> select(String strategyCode){
        Condition<PredictCallStopStrategyConf> condition = new Condition<>(PredictCallStopStrategyConf.class);
        condition.and().andEqual(PredictCallStopStrategyConf::getStrategyCode, strategyCode);
        return predictCallStopStrategyConfMapper.findAllByCondition(condition);
    }

    public int saveAll(Iterable<PredictCallStopStrategyConf> collection) {
        return predictCallStopStrategyConfMapper.saveAll(collection);
    }


    public List<PredictCallStopStrategyConf> findAllByStrategyCode(String strategyCode) {
        Condition<PredictCallStopStrategyConf> condition = new Condition<>(PredictCallStopStrategyConf.class);
        condition.and().andEqual(PredictCallStopStrategyConf::getStrategyCode, strategyCode);
        return predictCallStopStrategyConfMapper.findAllByCondition(condition);
    }

    public void deleteByPrimaryKeys(Iterable<Long> ids) {
        predictCallStopStrategyConfMapper.deleteByPrimaryKeys(ids);
    }

    public boolean phoneCodeExists(String code, Long id, String strategyCode) {
        Condition<PredictCallStopStrategyConf> condition = new Condition<>(PredictCallStopStrategyConf.class);
        condition.and().andEqual(PredictCallStopStrategyConf::getStrategyCode, strategyCode).
                andLike(PredictCallStopStrategyConf::getPhoneCode, "%" + code + "%");
        if(!Objects.isNull(id)){
            condition.and().andNotEqual(PredictCallStopStrategyConf::getId, id);
        }
        PredictCallStopStrategyConf one = predictCallStopStrategyConfMapper.findOne(condition);
        return !Objects.isNull(one);
    }

    public PredictCallStopStrategyConf findByPhoneCode(String strategyCode, String phoneCode) {
        Condition<PredictCallStopStrategyConf> condition = new Condition<>(PredictCallStopStrategyConf.class);
        condition.and().andEqual(PredictCallStopStrategyConf::getStrategyCode, strategyCode)
                .andLike(PredictCallStopStrategyConf::getPhoneCode, "%" + phoneCode + "%");
        return predictCallStopStrategyConfMapper.findOne(condition);
    }
}
