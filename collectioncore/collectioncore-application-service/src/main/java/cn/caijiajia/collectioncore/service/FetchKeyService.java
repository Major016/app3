package cn.caijiajia.collectioncore.service;

import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.ParamExecuteContext;
import cn.caijiajia.collectioncore.domain.enums.FetchValueSource;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.service.systemparam.SystemTypeParamValueService;
import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.featurehub.common.resp.FeatureValueResp;
import cn.caijiajia.featurehub.feignclient.FeaturehubApiFeignClient;
import cn.caijiajia.magicquery.constant.MagicErrorCodeEnum;
import cn.caijiajia.magicquery.pojo.ComputeInsideValueBo;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @author xiongzixuan
 * @date 2021/7/17 11:38 上午
 */
@Service
@Slf4j
public class FetchKeyService {

    @Autowired
    private MagicQueryApiService magicQueryApiService;

    @Resource
    private FeaturehubApiFeignClient featurehubApiFeignClient;

    @Autowired
    private SystemTypeParamValueService systemTypeParamValueService;

    @Resource
    private Configs configs;


    /**
     * 获取取数key的值
     *
     * @param source source
     * @param fetchkeys fetchkeys
     * @param uid uid
     * @return Map<String, String>
     */
    public Map<String, String> getValue(String source, Map<String, String> fetchkeys, String uid) {
        return getValue(source, fetchkeys, ParamExecuteContext.builder()
                .uid(uid)
                .outParams(Collections.emptyMap())
                .build());
    }

    /**
     * 获取取数key的值
     *
     * @param source    source
     * @param fetchkeys fetchkeys
     * @param uid       uid
     * @param outParams 已取到的魔方/特征参数值
     * @return Map<String, String>
     */
    public Map<String, String> getValue(String source, Map<String, String> fetchkeys, String uid, Map<String, String> outParams) {
        return getValue(source, fetchkeys, ParamExecuteContext.builder()
                .uid(uid)
                .outParams(outParams)
                .build());
    }

    /**
     * 获取取数key的值
     *
     * @param source         source
     * @param fetchkeys      fetchkeys
     * @param executeContext 参数执行上下文
     * @return Map<String, String>
     */
    public Map<String, String> getValue(String source, Map<String, String> fetchkeys, ParamExecuteContext executeContext) {
        log.debug("FetchKeyService getValue executeContext = {}", JSON.toJSONString(executeContext));

        ParamExecuteContext context = Optional.ofNullable(executeContext).orElseGet(ParamExecuteContext::new);
        /*List<String> keys = (List<String>) fetchkeys.values();*/
        if (FetchValueSource.MAGIC.name().equals(source)) {
            List<String> keys = fetchkeys.values().parallelStream().collect(Collectors.toList());
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", context.getUid());
            // 调用魔方api获取key值
            CommonResponseV2 commonResponseV2 = magicQueryApiService.getValuesV2(context.getUid(), keys, params);
            // 解析key值并返回
            return resovle(commonResponseV2, fetchkeys);
        } else if (FetchValueSource.FEATURE_HUB.name().equals(source)) {
            List<String> keys = fetchkeys.values().parallelStream().collect(Collectors.toList());
            FeatureValueReq featureValueReq = new FeatureValueReq();
            featureValueReq.setFeatureList(StringUtils.join(keys, ","));
            featureValueReq.setIdentifier(context.getUid());
            featureValueReq.setIdType("UID");
            // 调用标签平台获取key值
            FeatureValueResp featureValueResp = new FeatureValueResp();
            try {
                featureValueResp = featurehubApiFeignClient.getFeatureValueByApi(featureValueReq);
            } catch (Exception e) {
                log.error("invoke featurehub error,uid:{}", context.getUid(), e);
            }
            // 解析key值并返回
            return resovle(featureValueResp, fetchkeys);
        } else if (FetchValueSource.SYSTEM_TYPE.name().equals(source)) {
            List<String> dialogueTempParams = Optional.ofNullable(configs.getAiCallTemplateParamsConfig().getDialogueTempParams()).orElseGet(ArrayList::new);
            dialogueTempParams.addAll(Optional.ofNullable(configs.getAiCallTemplateParamsConfig().getSystemIgnoreParams()).orElseGet(ArrayList::new));

            if (CollectionUtils.isEmpty(dialogueTempParams)) {
                return systemTypeParamValueService.getValue(fetchkeys, context);
            }

            //兼容以前的不为空的校验逻辑,在这里不需要计算的paramKey，业务可能会选，给出默认值
            Map<String, String> dialogueTempParamsDefaultValue = dialogueTempParams.stream()
                    .filter(fetchkeys::containsKey)
                    .collect(Collectors.toMap(Function.identity(), params -> ErrorResponseConstant.D_999, (o, n) -> n));

            Map<String, String> systemTypeFetchKeys = fetchkeys.entrySet().stream()
                    .filter(entry -> !dialogueTempParams.contains(entry.getValue()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            Map<String, String> value = systemTypeParamValueService.getValue(systemTypeFetchKeys, context);
            value.putAll(dialogueTempParamsDefaultValue);
            return value;
        } else {
            throw new CjjClientException(ErrorResponseConstant.FETCH_VALUE_SOURCE_ILLEGAL_CODE, String.format(ErrorResponseConstant.FETCH_VALUE_SOURCE_ILLEGAL_MSG, source));
        }
    }


    /**
     * 解析key返回结果
     *
     * @param resp
     * @param keys
     * @return
     */
    private Map<String, String> resovle(Object resp, Map<String, String> keys) {
        Map<String, String> values = Maps.newHashMap();
        if (resp instanceof CommonResponseV2) {
            CommonResponseV2 commonResponseV2 = (CommonResponseV2) resp;
            // 魔方响应不等于200，返回空
            if (commonResponseV2.getCode() != 200) {
                keys.forEach((key, value) -> values.put(key, ""));
                return values;
            }
            // 魔方响应等于200，解析每一个key的值
            Map<String, ComputeInsideValueBo> data = commonResponseV2.getData();
            keys.forEach((key, value) -> {
                ComputeInsideValueBo valueBo = data.get(value);
                values.put(key, MagicErrorCodeEnum.SUCCESS_CODE.getCode() == valueBo.getCode() ? valueBo.getValue().toString() : "");
            });
            return values;
        } else if (resp instanceof FeatureValueResp) {
            FeatureValueResp featureValueResp = (FeatureValueResp) resp;
            boolean hasValue = featureValueResp.getCode() != null && featureValueResp.getCode() == 0 && CollectionUtils.isNotEmpty(featureValueResp.getData());
            keys.forEach((key, value) -> values.put(key, hasValue ? featureValueResp.getData().get(0).get(value) : ""));
            return values;
        } else {
            throw new CjjClientException(ErrorResponseConstant.FETCH_RESP_ILLEGAL_CODE, ErrorResponseConstant.FETCH_RESP_ILLEGAL_MSG);
        }
    }
}
