package cn.caijiajia.collection.service;

import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.req.featurestore.FeatureStoreReq;
import cn.caijiajia.collection.common.resp.featurestore.FeatureStoreResp;
import cn.caijiajia.collection.configuration.SwitchConfigs;
import cn.caijiajia.collection.converter.FeatureStoreConverter;
import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.featurehub.feignclient.FeaturehubApiFeignClient;
import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.service.FeatureIdTypeService;
import cn.caijiajia.magicquery.service.FeatureQueryApiService;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 特征平台
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class FeatureStoreService {
    @Resource
    private MagicQueryApiService magicQueryApiService;
    @Resource
    private FeaturehubApiFeignClient featurehubApiFeignClient;
    @Resource
    private FeatureQueryApiService featureQueryApiService;
    @Resource
    private FeatureIdTypeService featureIdTypeService;
    @Resource
    private SwitchConfigs switchConfigs;
    @Resource
    private FeatureStoreConverter featureStoreConverter;

    /**
     * 获取魔方、特征输入项值
     *
     * @param uid    uid
     * @param keys   输入项key
     * @param params 参数
     * @return Map<String, String>
     * @see FeatureStoreService#fetchFeatureValues(String, List, Map)
     */
    @Deprecated
    public Map<String, String> getValue(String uid, List<String> keys, Map<String, Object> params) {
        // 新版本
        // 流水号
        String bizSerial = UUID.randomUUID().toString();
        // 获取魔方、特征值
        return this.fetchFeatureValues(bizSerial, uid, keys, params);
    }

    /**
     * 获取特征值
     *
     * @param featureValueReq featureValueReq
     * @return Map<String, String>
     * @see FeatureStoreService#fetchFeatureValues(String, List, Map)
     */
    @Deprecated
    public Map<String, String> fetchFeatureValues(FeatureValueReq featureValueReq) {
        // key
        String featureList = featureValueReq.getFeatureList();
        // 主题域
        String identifier = featureValueReq.getIdentifier();
        // 主题域类型
        String idType = featureValueReq.getIdType();
        // 新版本
        // 流水号
        String bizSerial = UUID.randomUUID().toString();
        // 特征key
        List<String> keys = Lists.newArrayList(featureList.split(CollectionConstants.COMMA_EN));
        // 参数
        Map<String, Object> params = Maps.newHashMap();
        params.put(featureIdTypeService.valueOf(idType).getObtainField(), identifier);
        // 获取魔方、特征值
        return this.fetchFeatureValues(bizSerial, keys, params);
    }

    /**
     * 查询特征平台
     *
     * @param req req
     * @return FeatureStoreResp
     */
    public FeatureStoreResp getFeatureValue(FeatureStoreReq req) {
        // 特征Key必须要有
        List<String> featureKeyList = req.getFeatureKeyList();
        if (CollectionUtils.isEmpty(featureKeyList)) {
            FeatureStoreResp resp = new FeatureStoreResp();
            resp.setResult(new HashMap<>());
            return resp;
        }
        // 组装请求信息
        FetchFeatureReq fetchFeatureReq = featureStoreConverter.featureStoreReq2FetchFeatureReq(req);
        // 组装调用者信息
        CallerInfoReq callerInfoReq = this.assembleSystemNormalRun();
        fetchFeatureReq.setCallerInfo(callerInfoReq);
        // 调用
        Map<String, String> results = this.fetchFeatureValues(fetchFeatureReq);
        // 组装结果
        FeatureStoreResp resp = new FeatureStoreResp();
        resp.setResult(results);
        return resp;
    }

    /**
     * 获取输入项
     *
     * @param bizSerial bizSerial
     * @param keys      key
     * @param params    params
     * @return Map<String, String>
     */
    public Map<String, String> fetchFeatureValues(String bizSerial, List<String> keys, Map<String, Object> params) {
        // 组装调用者信息
        CallerInfoReq callerInfoReq = this.assembleSystemNormalRun();
        // 组装请求信息
        FetchFeatureReq req = FetchFeatureReq.builder()
                .callerInfo(callerInfoReq)
                .bizSerial(bizSerial)
                .featureKeyList(keys)
                .param(params)
                .build();
        // 调用
        return this.fetchFeatureValues(req);
    }

    /**
     * 获取输入项
     *
     * @param bizSerial bizSerial
     * @param uid       uid
     * @param keys      key
     * @param params    params
     * @return Map<String, String>
     */
    public Map<String, String> fetchFeatureValues(String bizSerial, String uid, List<String> keys, Map<String, Object> params) {
        // 组装调用者信息
        CallerInfoReq callerInfoReq = this.assembleSystemNormalRun();
        // 组装请求信息
        FetchFeatureReq req = FetchFeatureReq.builder()
                .callerInfo(callerInfoReq)
                .bizSerial(bizSerial)
                .uid(uid)
                .featureKeyList(keys)
                .param(params)
                .build();
        // 调用
        return this.fetchFeatureValues(req);
    }

    /**
     * 获取输入项
     *
     * @param req req
     * @return Map<String, String>
     */
    private Map<String, String> fetchFeatureValues(FetchFeatureReq req) {
        // 特征Key
        List<String> keys = req.getFeatureKeyList();
        // 参数
        Map<String, Object> params = req.getParam();
        // 结果
        Map<String, FetchFeatureResultResp> result;
        try {
            // 调用特征获取
            result = featureQueryApiService.fetchFeatureValues(req);
        } catch (Exception e) {
            log.error("fetchFeatureValues error,keys:{},params:{}", keys, params, e);
            return new HashMap<>(0);
        }
        if (result == null) {
            log.error("fetchFeatureValues error,keys:{},params:{}", keys, params);
            return new HashMap<>(0);
        }
        Map<String, String> values = new HashMap<>(keys.size());
        // 遍历key，获取值
        result.forEach((key, fetchFeatureResultResp) -> {
            // 是否成功
            if (fetchFeatureResultResp.isSuccessInclude21000()) {
                Object value = fetchFeatureResultResp.getResult();
                values.put(key, value == null ? StringUtils.EMPTY : value.toString());
            }
        });
        return values;
    }

    /**
     * 组装系统、正常运行调用信息
     *
     * @return CallerInfoReq
     */
    private CallerInfoReq assembleSystemNormalRun() {
        return CallerInfoReq.builder()
                .callerType(CallerTypeEnum.SYSTEM)
                .callerStatus(CallerStatusEnum.NORMAL_RUN)
                .build();
    }
}
