package cn.caijiajia.collectioncore.service.predictcall;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallStrategyConf;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallStrategyOperateLog;
import cn.caijiajia.collectioncore.repository.PredictCallStrategyOperateLogBoRepository;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class PredictCallStrategyOperateService {

    @Autowired
    private PredictCallStrategyOperateLogBoRepository predictCallStrategyOperateLogBoRepository;


    /**
     * 保存预测外呼侧露操作日志
     * @param predictCallStrategyConf
     * @param oldValue
     */
    public void savePredictCallStrategyOperateLog(PredictCallStrategyConf predictCallStrategyConf, String oldValue){
        PredictCallStrategyOperateLog predictCallStrategyOperateLog = new PredictCallStrategyOperateLog();
        predictCallStrategyOperateLog.setStrategyCode(predictCallStrategyConf.getStrategyCode());
        predictCallStrategyOperateLog.setOperateCode(UUID.randomUUID().toString());
        predictCallStrategyOperateLog.setNewValue(JSON.toJSONString(predictCallStrategyConf));
        predictCallStrategyOperateLog.setOldValue(oldValue);
        predictCallStrategyOperateLog.setCreatedBy(predictCallStrategyConf.getUpdatedBy());
        predictCallStrategyOperateLog.setUpdatedBy(predictCallStrategyConf.getUpdatedBy());
        predictCallStrategyOperateLogBoRepository.save(predictCallStrategyOperateLog);
    }
}
