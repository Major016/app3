package cn.caijiajia.collectioncore.service.predictcall;

import cn.caijiajia.collectioncore.common.vo.ConditionVo;
import cn.caijiajia.collectioncore.common.vo.CustomAttributeVo;
import cn.caijiajia.collectioncore.common.vo.RoundStrategyVo;
import cn.caijiajia.collectioncore.common.vo.StopCallStrategyVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.enums.PredictCallConditionEnum;
import cn.caijiajia.collectioncore.repository.PredictCallStopStrategyConfBoRepository;
import cn.caijiajia.collectioncore.repository.PredictCallStrategyConfBoRepository;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.collectioncore.domain.constants.ErrorResponseConstants.*;
import static cn.caijiajia.collectioncore.domain.constants.ErrorResponseConstants.PREDICT_CALL_CONDITION_KEY_MSG;

@Service
@Slf4j
public class PredictCallCheckService {

    @Autowired
    private Configs configs;

    @Autowired
    private PredictCallStrategyConfBoRepository predictCallStrategyConfBoRepository;

    @Autowired
    private PredictCallStopStrategyConfBoRepository predictCallStopStrategyConfBoRepository;



    public void checkPushTime(List<RoundStrategyVo> roundStrategyList) {
        roundStrategyList.sort(Comparator.comparing(RoundStrategyVo::getPushTime));
        for (int i = 0; i < roundStrategyList.size(); i++) {
            Integer roundNumber = roundStrategyList.get(i).getRoundNumber();
            if(roundNumber != i + 1){
                throw new CjjClientException(PREDICT_CALL_CHECK_PUSH_TIME_ERROR_CODE,PREDICT_CALL_CHECK_PUSH_TIME_ERROR_MSG);
            }
        }
    }


    public void checkRuleCode(String ruleCode, Long id){
        if(StringUtils.isEmpty(ruleCode)){
            throw new CjjClientException(PREDICT_CALL_RULECODE_EMPTY_CODE, PREDICT_CALL_RULECODE_EMPTY_MSG);
        }
        List<String> ruleCodes = Arrays.asList(ruleCode.split(","));
        Set<String> ruleCodeSet = new HashSet<>(ruleCodes);
        if(ruleCodeSet.size() != ruleCodes.size()){
            throw new CjjClientException(PREDICT_CALL_RULECODE_ERROR_CODE, PREDICT_CALL_RULECODE_ERROR_MSG);
        }
        for (String code: ruleCodes) {
            if(predictCallStrategyConfBoRepository.ruleCodeExists(code, id)) {
                throw new CjjClientException(PREDICT_CALL_RULECODE_ERROR_CODE, PREDICT_CALL_RULECODE_ERROR_MSG);
            }
        }
    }


    public void checkPhoneCode(List<StopCallStrategyVo> stopCallStrategyList, Long id, String strategyCode){
        if(CollectionUtils.isEmpty(stopCallStrategyList)) {
            return;
        }
        LinkedList<String> codes = new LinkedList<>();
        stopCallStrategyList.stream().forEach(
                call -> {
                    String phoneCode = call.getPhoneCode();
                    String[] split = phoneCode.split(",");
                    codes.addAll(Arrays.asList(split));
                });
        Set<String> set = new HashSet<>(codes);
        if(set.size() != codes.size()){
            throw new CjjClientException(PREDICT_CALL_PHONECODE_ERROR_CODE, PREDICT_CALL_PHONECODE_ERROR_MSG);
        }
        for (String code: codes) {
            if(predictCallStopStrategyConfBoRepository.phoneCodeExists(code, id, strategyCode)) {
                throw new CjjClientException(PREDICT_CALL_PHONECODE_ERROR_CODE, PREDICT_CALL_PHONECODE_ERROR_MSG);
            }
        }
    }


    public String checkCondition(String condition) {
        //校验表达式
        Map<String, List> predictCallCondition = configs.getPredictCallCondition();
        CustomAttributeVo customAttributeVo = JSONObject.parseObject(condition, CustomAttributeVo.class);
        //转实体失败 格式检验失败
        if (Objects.isNull(customAttributeVo)) {
            throw new CjjClientException(PREDICT_CALL_CHECK_CONDITION_CODE, PREDICT_CALL_CHECK_CONDITION_MSG);
        }
        String relation = customAttributeVo.getRelation();
        List<List<ConditionVo>> ConditionVos = customAttributeVo.getConditionListGroup();
        //表达式大于2 校验连接符 OR AND
        if(!Objects.isNull(ConditionVos) && ConditionVos.size() > 1 && !StringUtils.equalsAny(relation, PredictCallConditionEnum.OR.name(), PredictCallConditionEnum.AND.name())){
            throw new CjjClientException(PREDICT_CALL_CONDITION_OPERATOR_CODE, PREDICT_CALL_CONDITION_OPERATOR_MSG);
        }
        //表达式为空，返回空串
        if(CollectionUtils.isEmpty(ConditionVos)){
            return "";
        }
        for (List<ConditionVo> conditionVoList: ConditionVos) {
            for (ConditionVo conditionVo: conditionVoList) {
                String key = conditionVo.getKey();
                if(predictCallCondition.get("number").contains(key)){
                    checkNumber(conditionVo);
                }else if(predictCallCondition.get("string").contains(key)){
                    checkString(conditionVo);
                } else {
                    // 未知类型
                    throw new CjjClientException(PREDICT_CALL_CONDITION_KEY_CODE, PREDICT_CALL_CONDITION_KEY_MSG);
                }
            }
        }
        return JSON.toJSONString(customAttributeVo);
    }


    void checkNumber(ConditionVo conditionVo){
        //校验数值类型
        if(StringUtils.equalsAny(conditionVo.getOperator(),
                PredictCallConditionEnum.EQUALS.name(),
                PredictCallConditionEnum.NOT_EQUALS.name(),
                PredictCallConditionEnum.LESS.name(),
                PredictCallConditionEnum.GREATER.name(),
                PredictCallConditionEnum.LESS_OR_EQUALS.name(),
                PredictCallConditionEnum.GREATER_OR_EQUALS.name())){
            try {
                //转数值失败报错
                Long val = new Long(conditionVo.getValue().toString());
                conditionVo.setValue(new BigDecimal(conditionVo.getValue().toString()));
            }catch (Exception e){
                throw new CjjClientException(PREDICT_CALL_CONDITION_VAL_CODE, PREDICT_CALL_CONDITION_VAL_MSG);
            }
        }else if(StringUtils.equals(conditionVo.getOperator(), PredictCallConditionEnum.BETWEEN.name())){
            try {
                //转数组
                String[] longs = conditionVo.getValue().toString().split(",");
                if(longs.length > 2){
                    throw new CjjClientException(PREDICT_CALL_CONDITION_VAL_CODE, PREDICT_CALL_CONDITION_VAL_MSG);
                }
                conditionVo.setValue(Arrays.asList(longs).stream().map(v -> Long.parseLong(v)).collect(Collectors.toList()));
            }catch (Exception e){
                throw new CjjClientException(PREDICT_CALL_CONDITION_VAL_CODE, PREDICT_CALL_CONDITION_VAL_MSG);
            }
        }else {
            //未知条件
            throw new CjjClientException(PREDICT_CALL_CONDITION_OPERATOR_CODE, PREDICT_CALL_CONDITION_OPERATOR_MSG);
        }
    }

    void checkString(ConditionVo conditionVo){
        // 校验字符串类型
        if(!StringUtils.equalsAny(conditionVo.getOperator(),
                PredictCallConditionEnum.EQUALS.name(),
                PredictCallConditionEnum.NOT_EQUALS.name(),
                PredictCallConditionEnum.IN.name())){
            throw new CjjClientException(PREDICT_CALL_CONDITION_KEY_CODE, PREDICT_CALL_CONDITION_KEY_MSG);
        }else {
            if(StringUtils.equals(conditionVo.getOperator(),PredictCallConditionEnum.IN.name())){
                //转数组
                String[] split = conditionVo.getValue().toString().split(",");
                conditionVo.setValue(Arrays.asList(split));
            }else {
                conditionVo.setValue(conditionVo.getValue().toString());
            }
        }
    }

}
