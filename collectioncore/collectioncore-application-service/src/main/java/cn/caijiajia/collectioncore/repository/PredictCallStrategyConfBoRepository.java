package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.common.req.PredictCallStrategyReq;
import cn.caijiajia.collectioncore.common.req.PredictStrategyReq;
import cn.caijiajia.collectioncore.domain.enums.PredictCallStrategyStatusEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.PredictCallStrategyConfMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallStrategyConf;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.github.pagehelper.PageHelper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Repository
public class PredictCallStrategyConfBoRepository {

    @Resource
    private PredictCallStrategyConfMapper predictCallStrategyConfMapper;

    public List<PredictCallStrategyConf> listEnabledStrategy(String strategyCode){
        Condition<PredictCallStrategyConf> condition = new Condition<>(PredictCallStrategyConf.class);
        QueryCondition<PredictCallStrategyConf> queryCondition = condition.and().andEqual(PredictCallStrategyConf::getStatus, PredictCallStrategyStatusEnum.ENABLED.name());
        if(StringUtils.isNotBlank(strategyCode)){
            queryCondition.andEqual(PredictCallStrategyConf::getStrategyCode,strategyCode);
        }
        return predictCallStrategyConfMapper.findAllByCondition(condition);
    }

    public int save(PredictCallStrategyConf predictCallStrategyConf) {
        PredictCallStrategyConf strategyConf = predictCallStrategyConfMapper.findByPrimaryKey(predictCallStrategyConf.getId());
        if(Objects.isNull(strategyConf)){
            return predictCallStrategyConfMapper.save(predictCallStrategyConf);
        }else {
            return predictCallStrategyConfMapper.updateByPrimaryKey(predictCallStrategyConf);
        }
    }

    public int updateByPrimaryKey(PredictCallStrategyConf predictCallStrategyConf) {
        return predictCallStrategyConfMapper.updateByPrimaryKey(predictCallStrategyConf);
    }

    public PredictCallStrategyConf findOne(PredictStrategyReq predictStrategyReq) {
        Condition<PredictCallStrategyConf> condition = new Condition<>(PredictCallStrategyConf.class);
        condition.and().andEqual(PredictCallStrategyConf::getId, predictStrategyReq.getId());
        return predictCallStrategyConfMapper.findOne(condition);
    }

    public PredictCallStrategyConf findByPrimaryKey(Long id) {
        return predictCallStrategyConfMapper.findByPrimaryKey(id);
    }

    public List<PredictCallStrategyConf> findAllByConditionHints(PredictCallStrategyReq predictCallStrategyReq) {
        Condition<PredictCallStrategyConf> condition = new Condition<>(PredictCallStrategyConf.class);

        if(StringUtils.isNotEmpty(predictCallStrategyReq.getStrategyName())){
            condition.and().andLike(PredictCallStrategyConf::getStrategyName, predictCallStrategyReq.getStrategyName() + "%");
        }
        if(StringUtils.isNotEmpty(predictCallStrategyReq.getStatus())){
            condition.and().andEqual(PredictCallStrategyConf::getStatus, predictCallStrategyReq.getStatus());
        }
        if(StringUtils.isNotEmpty(predictCallStrategyReq.getRuleCode())){
            condition.and().andEqual(PredictCallStrategyConf::getRuleCode, predictCallStrategyReq.getRuleCode());
        }
        if(StringUtils.isNotBlank(predictCallStrategyReq.getTenantCode())){
            condition.and().andEqual(PredictCallStrategyConf::getTenantCode, predictCallStrategyReq.getTenantCode());
        }
        PageHelper.startPage(predictCallStrategyReq.getPageNum(), predictCallStrategyReq.getPageSize());


        List<PredictCallStrategyConf> PredictCallStrategyConfs = predictCallStrategyConfMapper.findAllByConditionHints(condition, new Hints<>().addSort("id", Direction.DESC));
        return PredictCallStrategyConfs;
    }

    public Long countByCondition(PredictCallStrategyReq predictCallStrategyReq) {
        Condition<PredictCallStrategyConf> condition = new Condition<>(PredictCallStrategyConf.class);
        if(StringUtils.isNotEmpty(predictCallStrategyReq.getStrategyName())){
            condition.and().andEqual(PredictCallStrategyConf::getStrategyName, predictCallStrategyReq.getStrategyName());
        }
        if(StringUtils.isNotEmpty(predictCallStrategyReq.getStatus())){
            condition.and().andEqual(PredictCallStrategyConf::getStatus, predictCallStrategyReq.getStatus());
        }
        if(StringUtils.isNotEmpty(predictCallStrategyReq.getRuleCode())){
            condition.and().andLike(PredictCallStrategyConf::getRuleCode, "%"+predictCallStrategyReq.getRuleCode()+"%");
        }
        if(StringUtils.isNotBlank(predictCallStrategyReq.getTenantCode())){
            condition.and().andEqual(PredictCallStrategyConf::getTenantCode, predictCallStrategyReq.getTenantCode());
        }
        return predictCallStrategyConfMapper.countByCondition(condition);
    }

    public boolean strategyNameExists(String strategyName, Long id) {
        Condition<PredictCallStrategyConf> condition = new Condition<>(PredictCallStrategyConf.class);
        condition.and().andEqual(PredictCallStrategyConf::getStrategyName, strategyName);
        if(!Objects.isNull(id)){
            condition.and().andNotEqual(PredictCallStrategyConf::getId, id);
        }
        PredictCallStrategyConf one = predictCallStrategyConfMapper.findOne(condition);
        return !Objects.isNull(one);
    }


    public boolean ruleCodeExists(String code, Long id) {
        Condition<PredictCallStrategyConf> condition = new Condition<>(PredictCallStrategyConf.class);
        QueryCondition<PredictCallStrategyConf> queryCondition = condition.and().andLike(PredictCallStrategyConf::getRuleCode, "%" + code + "%").
                andEqual(PredictCallStrategyConf::getStatus, PredictCallStrategyStatusEnum.ENABLED);
        if(!Objects.isNull(id)){
            queryCondition.andNotEqual(PredictCallStrategyConf::getId, id);
        }
        PredictCallStrategyConf one = predictCallStrategyConfMapper.findOne(condition);
        return !Objects.isNull(one);
    }

    public PredictCallStrategyConf findByRuleCode(String ruleCode) {
        Condition<PredictCallStrategyConf> condition = new Condition<>(PredictCallStrategyConf.class);
        condition.and().andLike(PredictCallStrategyConf::getRuleCode, "%" + ruleCode + "%").
                andEqual(PredictCallStrategyConf::getStatus, PredictCallStrategyStatusEnum.ENABLED);
        PredictCallStrategyConf one = predictCallStrategyConfMapper.findOne(condition);
        return one;
    }

}
