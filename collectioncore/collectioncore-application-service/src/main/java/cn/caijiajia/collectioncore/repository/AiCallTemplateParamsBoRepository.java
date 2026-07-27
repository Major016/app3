package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallTemplateParamsMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplateParams;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author xiongzixuan
 * @date 2021/7/12 6:24 PM
 */
@Repository
public class AiCallTemplateParamsBoRepository {

    @Resource
    private AiCallTemplateParamsMapper aiCallTemplateParamsMapper;

    public AiCallTemplateParams queryTemplateParamsByName(String paramName) {
        if(StringUtils.isBlank(paramName)){
            return null;
        }
        Condition<AiCallTemplateParams> graphCondition = new Condition<>(AiCallTemplateParams.class);
        graphCondition.and()
                .andEqual(AiCallTemplateParams::getParamName, paramName)
                .andEqual(AiCallTemplateParams::getDelFlag, 1);
        return aiCallTemplateParamsMapper.findOne(graphCondition);
    }

    public List<AiCallTemplateParams> queryTemplateParamsByNames(String paramNames) {
        if(StringUtils.isBlank(paramNames)){
            return null;
        }
        Condition<AiCallTemplateParams> graphCondition = new Condition<>(AiCallTemplateParams.class);
        graphCondition.and()
                .andIn(AiCallTemplateParams::getParamKey,paramNames.split(","))
                .andEqual(AiCallTemplateParams::getDelFlag, 1);
        return aiCallTemplateParamsMapper.findAllByCondition(graphCondition);
    }
    public List<AiCallTemplateParams> queryTemplateParamsByKeys(List<String> paramNames) {
        Condition<AiCallTemplateParams> graphCondition = new Condition<>(AiCallTemplateParams.class);
        graphCondition.and()
                .andIn(AiCallTemplateParams::getParamKey,paramNames)
                .andEqual(AiCallTemplateParams::getDelFlag, 1);
        return aiCallTemplateParamsMapper.findAllByCondition(graphCondition);
    }

    public long countByTemplateParamsKey(String paramKey){
        Condition<AiCallTemplateParams> condition = new Condition<>(AiCallTemplateParams.class);
        condition.and()
                .andEqual(AiCallTemplateParams::getParamKey, paramKey)
                .andEqual(AiCallTemplateParams::getDelFlag, true);
        return aiCallTemplateParamsMapper.countByCondition(condition);
    }

    public long countByTemplateParamsName(String paramName){
        Condition<AiCallTemplateParams> condition = new Condition<>(AiCallTemplateParams.class);
        condition.and()
                .andEqual(AiCallTemplateParams::getParamName, paramName)
                .andEqual(AiCallTemplateParams::getDelFlag, true);
        return aiCallTemplateParamsMapper.countByCondition(condition);
    }

}
