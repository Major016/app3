package cn.caijiajia.collectioncore.service.predictcall;

import cn.caijiajia.collectioncore.common.req.PredictStrategyReq;
import cn.caijiajia.collectioncore.common.vo.StopCallStrategyVo;
import cn.caijiajia.collectioncore.config.structmap.PredictCallStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallStopStrategyConf;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallStrategyConf;
import cn.caijiajia.collectioncore.repository.PredictCallStopStrategyConfBoRepository;
import cn.caijiajia.collectioncore.repository.PredictCallStrategyConfBoRepository;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
public class PredictCallStopStrategyService {

    @Autowired
    private PredictCallStructMapper predictCallStructMapper;

    @Autowired
    private PredictCallCheckService predictCallCheckService;

    @Autowired
    private PredictCallStopStrategyConfBoRepository predictCallStopStrategyConfBoRepository;

    @Autowired
    private PredictCallStrategyConfBoRepository predictCallStrategyConfBoRepository;


    /**
     * 执行停催策略
     *
     * @param phoneCode
     * @param stopStrategyConfs
     * @return
     */
    public String executeStopStrategy(String phoneCode, List<PredictCallStopStrategyConf> stopStrategyConfs) {
        Map<String, String> stopStrategyMap = Maps.newHashMap();
        if (CollectionUtils.isEmpty(stopStrategyConfs)) {
            return "";
        }
        for (PredictCallStopStrategyConf stopStrategyConf : stopStrategyConfs) {
            String[] phoneCodes = stopStrategyConf.getPhoneCode().split(",");
            for (String code : phoneCodes) {
                stopStrategyMap.put(code, stopStrategyConf.getStopType());
            }
        }
        return stopStrategyMap.get(phoneCode);
    }


    /**
     * 保存预测外呼停催策略
     *
     * @param predictStrategyReq
     * @param strategyCode
     */
    public void savePredictCallStopStrategyConf(PredictStrategyReq predictStrategyReq, String strategyCode){
        predictCallCheckService.checkPhoneCode(predictStrategyReq.getStopCallStrategyList(), predictStrategyReq.getId(), strategyCode);
        LinkedList<PredictCallStopStrategyConf> predictCallStopStrategyConfs = new LinkedList<>();
        List<StopCallStrategyVo> callStrategyList = predictStrategyReq.getStopCallStrategyList();
        for (StopCallStrategyVo stopCallStrategyVo: callStrategyList) {
            PredictCallStopStrategyConf predictCallStopStrategyConf = predictCallStructMapper.mapPredictCallStopStrategyConf(stopCallStrategyVo);
            predictCallStopStrategyConf.setStopStrategyCode(UUID.randomUUID().toString());
            predictCallStopStrategyConf.setStrategyCode(strategyCode);
            predictCallStopStrategyConf.setCreatedBy(predictStrategyReq.getOperatorName());
            predictCallStopStrategyConf.setUpdatedBy(predictStrategyReq.getOperatorName());
            predictCallStopStrategyConfs.add(predictCallStopStrategyConf);
        }
        predictCallStopStrategyConfBoRepository.saveAll(predictCallStopStrategyConfs);
    }


    /**
     * 获取停催类型
     * @param phoneCode
     * @return
     */
    public String getStopType(String ruleCode, String phoneCode) {
        PredictCallStrategyConf strategyConf = predictCallStrategyConfBoRepository.findByRuleCode(ruleCode);
        if(!Objects.isNull(strategyConf)){
            PredictCallStopStrategyConf predictCallStopStrategyConf = predictCallStopStrategyConfBoRepository.findByPhoneCode(strategyConf.getStrategyCode(), phoneCode);
            if(!Objects.isNull(predictCallStopStrategyConf)){
                String stopType = predictCallStopStrategyConf.getStopType();
                return stopType;
            }
        }
        return null;
    }
}
