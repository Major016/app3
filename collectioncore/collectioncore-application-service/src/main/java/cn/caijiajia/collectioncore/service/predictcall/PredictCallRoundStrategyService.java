package cn.caijiajia.collectioncore.service.predictcall;

import cn.caijiajia.collectioncore.common.req.PredictStrategyReq;
import cn.caijiajia.collectioncore.common.vo.PredictCallRoundStrategyVo;
import cn.caijiajia.collectioncore.common.vo.RoundStrategyVo;
import cn.caijiajia.collectioncore.config.structmap.PredictCallStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallRoundStrategyConf;
import cn.caijiajia.collectioncore.repository.PredictCallRoundStrategyConfBoRepository;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PredictCallRoundStrategyService {

    @Autowired
    private PredictCallStructMapper predictCallStructMapper;

    @Autowired
    private PredictCallRoundStrategyConfBoRepository predictCallRoundStrategyConfBoRepository;

    @Autowired
    private PredictCallCheckService predictCallCheckService;

    /**
     * 查询轮次策略
     *
     * @param strategyCode
     * @return
     */
    public List<PredictCallRoundStrategyVo> listRoundStrategy(String strategyCode) {
        List<PredictCallRoundStrategyConf> roundStrategyList = predictCallRoundStrategyConfBoRepository.getRoundStrategy(strategyCode);
        return roundStrategyList.stream().map(e -> {
            PredictCallRoundStrategyVo predictCallRoundStrategyVo = predictCallStructMapper.mapPredictCallRoundStrategyVo(e);
                predictCallRoundStrategyVo.setActiveFlag(e.getActiveFlag());
                predictCallRoundStrategyVo.setCity(e.getCity());
                return  predictCallRoundStrategyVo;
                }).collect(Collectors.toList());
    }


    /** 保存轮次策略
     * @param predictStrategyReq
     * @param strategyCode
     */
    public void savePredictCallRoundStrategyConf(PredictStrategyReq predictStrategyReq, String strategyCode){
        predictCallCheckService.checkRuleCode(predictStrategyReq.getRuleCode(), predictStrategyReq.getId());
        predictCallCheckService.checkPushTime(predictStrategyReq.getRoundStrategyList());
        LinkedList<PredictCallRoundStrategyConf> predictCallRoundStrategyConfs = new LinkedList<>();
        List<RoundStrategyVo> roundStrategyList = predictStrategyReq.getRoundStrategyList();
        for (RoundStrategyVo roundStrategyVo: roundStrategyList) {
            if(ObjectUtils.isEmpty(roundStrategyVo.getActiveFlag())){
                throw new CjjClientException(10009,"请校验活动切分和城市参数");
            }else {
                if(roundStrategyVo.getActiveFlag().equals("Y") && ObjectUtils.isEmpty(roundStrategyVo.getCity()) ||
                        roundStrategyVo.getActiveFlag().equals("N") && !ObjectUtils.isEmpty(roundStrategyVo.getCity())) {
                    throw new CjjClientException(10009,"请校验活动切分和城市参数");
                }
            }

            PredictCallRoundStrategyConf predictCallRoundStrategyConf = predictCallStructMapper.mapPredictCallRoundStrategyConf(roundStrategyVo);
            predictCallRoundStrategyConf.setCondition(predictCallCheckService.checkCondition(roundStrategyVo.getCondition()));
            predictCallRoundStrategyConf.setRoundStrategyCode(UUID.randomUUID().toString());
            predictCallRoundStrategyConf.setStrategyCode(strategyCode);
            predictCallRoundStrategyConf.setCreatedBy(predictStrategyReq.getOperatorName());
            predictCallRoundStrategyConf.setUpdatedBy(predictStrategyReq.getOperatorName());
            predictCallRoundStrategyConf.setCity(roundStrategyVo.getCity());
            predictCallRoundStrategyConf.setActiveFlag(roundStrategyVo.getActiveFlag());
            predictCallRoundStrategyConfs.add(predictCallRoundStrategyConf);
        }
        predictCallRoundStrategyConfBoRepository.saveAll(predictCallRoundStrategyConfs);
    }



}
