package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.PredictCallStrategyOperateLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallStrategyOperateLog;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

@Repository
public class PredictCallStrategyOperateLogBoRepository {

    @Resource
    private PredictCallStrategyOperateLogMapper predictCallStrategyOperateLogMapper;

    public int save(PredictCallStrategyOperateLog predictCallStrategyOperateLog) {
        return predictCallStrategyOperateLogMapper.save(predictCallStrategyOperateLog);
    }
}
