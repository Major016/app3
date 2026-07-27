package cn.caijiajia.collectioncore.service.predictcall;

import cn.caijiajia.collectioncore.common.req.PredictCallStrategyReq;
import cn.caijiajia.collectioncore.common.req.PredictSaveStrategyReq;
import cn.caijiajia.collectioncore.common.req.PredictUpdateStrategyReq;
import cn.caijiajia.collectioncore.common.resp.PhoneCodeResp;
import cn.caijiajia.collectioncore.common.resp.PredictListStrategyResp;
import cn.caijiajia.collectioncore.common.resp.PredictStrategyDetailResp;
import cn.caijiajia.collectioncore.common.vo.PredictCallStrategyVo;
import cn.caijiajia.collectioncore.common.vo.PredictListStrategyVo;
import cn.caijiajia.collectioncore.common.vo.RoundStrategyVo;
import cn.caijiajia.collectioncore.common.vo.StopCallStrategyVo;
import cn.caijiajia.collectioncore.config.structmap.PredictCallStructMapper;
import cn.caijiajia.collectioncore.domain.constants.ErrorResponseConstants;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallRoundStrategyConf;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallStopStrategyConf;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallStrategyConf;
import cn.caijiajia.collectioncore.repository.PredictCallRoundStrategyConfBoRepository;
import cn.caijiajia.collectioncore.repository.PredictCallStopStrategyConfBoRepository;
import cn.caijiajia.collectioncore.repository.PredictCallStrategyConfBoRepository;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.collectioncore.domain.constants.ErrorResponseConstants.PREDICT_CALL_STRATEGY_ERROR_CODE;
import static cn.caijiajia.collectioncore.domain.constants.ErrorResponseConstants.PREDICT_CALL_STRATEGY_ERROR_MSG;

@Service
@Slf4j
public class PredictCallStrategyService {


    @Autowired
    private PredictCallStructMapper predictCallStructMapper;

    @Autowired
    private PredictCallStrategyConfBoRepository predictCallStrategyConfBoRepository;

    @Autowired
    private PredictCallRoundStrategyService predictCallRoundStrategyService;

    @Autowired
    private PredictCallStopStrategyService predictCallStopStrategyService;

    @Autowired
    private PredictCallStrategyOperateService predictCallStrategyOperateService;

    @Autowired
    private PredictCallRoundStrategyConfBoRepository predictCallRoundStrategyConfBoRepository;

    @Autowired
    private PredictCallStopStrategyConfBoRepository predictCallStopStrategyConfBoRepository;

    @Autowired
    private AresFeignClient aresFeignClient;



    /**
     * 获取启用状态的策略
     *
     * @return
     */
    public List<PredictCallStrategyVo> listEnabledStrategy(String strategyCode) {
        List<PredictCallStrategyConf> predictCallStrategyConfs = predictCallStrategyConfBoRepository.listEnabledStrategy(strategyCode);
        return predictCallStrategyConfs.stream().map(e -> predictCallStructMapper.mapPredictCallStrategyVo(e)).collect(Collectors.toList());
    }


    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void saveStrategy(PredictSaveStrategyReq predictSaveStrategyReq) {
        String strategyName = predictSaveStrategyReq.getStrategyName();
        if(predictCallStrategyConfBoRepository.strategyNameExists(strategyName, predictSaveStrategyReq.getId())) {
            throw new CjjClientException(PREDICT_CALL_STRATEGY_ERROR_CODE,PREDICT_CALL_STRATEGY_ERROR_MSG);
        }
        String strategyCode = UUID.randomUUID().toString();

        if(CollectionUtils.isNotEmpty(predictSaveStrategyReq.getRoundStrategyList())){
            predictCallRoundStrategyService.savePredictCallRoundStrategyConf(predictSaveStrategyReq, strategyCode);
        }
        // 记录预测外呼停呼策略
        if(CollectionUtils.isNotEmpty(predictSaveStrategyReq.getStopCallStrategyList())){
            predictCallStopStrategyService.savePredictCallStopStrategyConf(predictSaveStrategyReq, strategyCode);
        }
        PredictCallStrategyConf predictCallStrategyConf = predictCallStructMapper.mapPredictCallStrategyConf(predictSaveStrategyReq);
        predictCallStrategyConf.setStrategyCode(strategyCode);
        // 记录预测外呼策略配置表
        predictCallStrategyConfBoRepository.save(predictCallStrategyConf);
        // 记录预测外呼策略配置表操作记录
        predictCallStrategyOperateService.savePredictCallStrategyOperateLog(predictCallStrategyConf, null);
    }


    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void updateStrategy(PredictUpdateStrategyReq predictUpdateStrategyReq) {
        String strategyName = predictUpdateStrategyReq.getStrategyName();
        if(predictCallStrategyConfBoRepository.strategyNameExists(strategyName, predictUpdateStrategyReq.getId())) {
            throw new CjjClientException(PREDICT_CALL_STRATEGY_ERROR_CODE,PREDICT_CALL_STRATEGY_ERROR_MSG);
        }
        PredictCallStrategyConf one = predictCallStrategyConfBoRepository.findOne(predictUpdateStrategyReq);
        if (one == null) {
            throw new CjjClientException(ErrorResponseConstants.PREDICT_CALL_CHECK_DATA_ERROR_CODE, ErrorResponseConstants.PREDICT_CALL_CHECK_DATA_ERROR_MSG);
        }
        String tenantCode = predictUpdateStrategyReq.getTenantCode();
        if (StringUtils.isNotBlank(tenantCode) && !tenantCode.equals(one.getTenantCode())) {
            throw new CjjClientException(ErrorResponseConstants.PREDICT_CALL_CHECK_TENANT_CODE_ERROR_CODE, ErrorResponseConstants.PREDICT_CALL_CHECK_TENANT_CODE_ERROR_MSG);
        }
        String oldValue = JSON.toJSONString(one);
        one.setStrategyName(predictUpdateStrategyReq.getStrategyName());
        one.setRuleCode(predictUpdateStrategyReq.getRuleCode());
        one.setStatus(predictUpdateStrategyReq.getStatus());
        one.setUpdatedBy(predictUpdateStrategyReq.getOperatorName());
        // 记录预测外呼策略配置表
        predictCallStrategyConfBoRepository.updateByPrimaryKey(one);
        // 记录预测外呼策略配置表操作记录
        predictCallStrategyOperateService.savePredictCallStrategyOperateLog(one, oldValue);
        //记录预测外呼轮次策略
        if(CollectionUtils.isNotEmpty(predictUpdateStrategyReq.getRoundStrategyList())){
            List<PredictCallRoundStrategyConf> allByCondition = predictCallRoundStrategyConfBoRepository.findAllByStrategyCode(one.getStrategyCode());
            List<Long> ids = allByCondition.stream().map(k -> k.getId()).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(ids)){
                predictCallRoundStrategyConfBoRepository.deleteByPrimaryKeys(ids);
            }
            predictCallRoundStrategyService.savePredictCallRoundStrategyConf(predictUpdateStrategyReq, one.getStrategyCode());
        }
        List<PredictCallStopStrategyConf> allByCondition = predictCallStopStrategyConfBoRepository.findAllByStrategyCode(one.getStrategyCode());
        List<Long> ids = allByCondition.stream().map(PredictCallStopStrategyConf::getId).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(ids)){
            predictCallStopStrategyConfBoRepository.deleteByPrimaryKeys(ids);
        }
        if(CollectionUtils.isNotEmpty(predictUpdateStrategyReq.getStopCallStrategyList())){
            predictCallStopStrategyService.savePredictCallStopStrategyConf(predictUpdateStrategyReq, one.getStrategyCode());
        }
    }


    /**
     * 策略详情
     * @param id
     * @return
     */
    public PredictStrategyDetailResp getStrategyDetail(Long id) {
        // 查询预测外呼策略配置表
        PredictCallStrategyConf predictCallStrategyConf = predictCallStrategyConfBoRepository.findByPrimaryKey(id);
        PredictStrategyDetailResp predictStrategyDetailResp = PredictStrategyDetailResp.builder().build();
        BeanUtils.copyProperties(predictCallStrategyConf, predictStrategyDetailResp);
        predictStrategyDetailResp.setOperatorName(predictCallStrategyConf.getUpdatedBy());
        // 查询预测外呼停呼策略
        List<PredictCallStopStrategyConf> predictCallStopStrategyConfs = predictCallStopStrategyConfBoRepository.findAllByStrategyCode(predictCallStrategyConf.getStrategyCode());
        if(CollectionUtils.isNotEmpty(predictCallStopStrategyConfs)){
            List<String> phoneCodes = new ArrayList<>();
            predictCallStopStrategyConfs.stream().forEach(v -> {
                String phoneCode = v.getPhoneCode();
                phoneCodes.addAll(Arrays.asList(phoneCode.split(",")));
            });
            List<PhoneCodeResp> phoneCode = CollectionUtils.isNotEmpty(phoneCodes) ? aresFeignClient.getPhoneCode(phoneCodes) : new ArrayList<>();
            Map<String, String> collect = phoneCode.stream().collect(Collectors.toMap(PhoneCodeResp::getPhoneCode, PhoneCodeResp::getPhoneCodeParaphrase));
            List<StopCallStrategyVo> stopCallStrategyVos = predictCallStopStrategyConfs.stream().
                    map(v -> {
                        StringJoiner joiner = new StringJoiner(",");
                        StopCallStrategyVo stopCallStrategyVo = predictCallStructMapper.mapStopCallStrategyVo(v);
                        String[] split = stopCallStrategyVo.getPhoneCode().split(",");
                        Arrays.stream(split).forEach(k -> joiner.add(collect.get(k)));
                        stopCallStrategyVo.setPhoneCodeParaphrase(joiner.toString());
                        return stopCallStrategyVo;
                    }).
                    collect(Collectors.toList());
            predictStrategyDetailResp.setStopCallStrategyList(stopCallStrategyVos);
        }
        // 查询预测外呼轮次策略
        List<PredictCallRoundStrategyConf> predictCallRoundStrategyConfs = predictCallRoundStrategyConfBoRepository.findAllByStrategyCode(predictCallStrategyConf.getStrategyCode());
        List<RoundStrategyVo> roundStrategyVos = predictCallRoundStrategyConfs.stream().map(
                v -> {
                    RoundStrategyVo roundStrategyVo = predictCallStructMapper.mapRoundStrategyVo(v);
                    roundStrategyVo.setActiveFlag(v.getActiveFlag());
                    roundStrategyVo.setCity(v.getCity());
                    return  roundStrategyVo;
                }).collect(Collectors.toList());
        predictStrategyDetailResp.setRoundStrategyList(roundStrategyVos);
        return predictStrategyDetailResp;
    }


    /**
     * 策略列表查询
     * @param predictCallStrategyReq
     * @return
     */
    public PredictListStrategyResp listStrategy(PredictCallStrategyReq predictCallStrategyReq) {
        PredictListStrategyResp predictListStrategyResp = new PredictListStrategyResp();
        List<PredictCallStrategyConf> predictCallStrategyConfs = predictCallStrategyConfBoRepository.findAllByConditionHints(predictCallStrategyReq);
        List<PredictListStrategyVo> predictListStrategyVos = predictCallStrategyConfs.stream().map(v -> {
            PredictListStrategyVo predictListStrategyVo = predictCallStructMapper.mapPredictListStrategyVo(v);
            // 查询总轮次
            long count = predictCallRoundStrategyConfBoRepository.countByCondition(v.getStrategyCode());
            predictListStrategyVo.setTotalRound(count);
            return predictListStrategyVo;
        }).collect(Collectors.toList());
        Long count = predictCallStrategyConfBoRepository.countByCondition(predictCallStrategyReq);
        predictListStrategyResp.setData(predictListStrategyVos);
        predictListStrategyResp.setTotal(count);
        return predictListStrategyResp;
    }
}
