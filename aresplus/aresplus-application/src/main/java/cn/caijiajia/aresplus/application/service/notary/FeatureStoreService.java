package cn.caijiajia.aresplus.application.service.notary;

import cn.caijiajia.collection.common.req.featurestore.FeatureStoreReq;
import cn.caijiajia.collection.common.resp.featurestore.FeatureStoreResp;
import cn.caijiajia.collection.feignclient.FeatureKeyFeignClient;
import cn.caijiajia.magicquery.service.FeatureIdTypeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 特征平台
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class FeatureStoreService {
    @Resource
    private FeatureKeyFeignClient featureKeyFeignClient;
    @Resource
    private FeatureIdTypeService featureIdTypeService;

    /**
     * 获取特征值
     *
     * @param featureKeyList key
     * @param identifier     主题域
     * @param idType         主题域类型
     * @return Map<String, String>
     */
    public Map<String, String> fetchFeatureValues(List<String> featureKeyList,
                                                  String identifier,
                                                  String idType) {
        // 新版本
        // 流水号
        String bizSerial = UUID.randomUUID().toString();
        // 参数
        Map<String, Object> params = new HashMap<>(1);
        params.put(featureIdTypeService.valueOf(idType).getObtainField(), identifier);
        // 获取魔方、特征值
        FeatureStoreReq req = new FeatureStoreReq();
        req.setBizSerial(bizSerial);
        req.setFeatureKeyList(featureKeyList);
        req.setParam(params);
        FeatureStoreResp resp = featureKeyFeignClient.getFeatureValue(req);
        if (resp == null) {
            return new HashMap<>(0);
        }
        return resp.getResult();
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
    public Map<String, String> getFeatureValue(String bizSerial, String uid, List<String> keys, Map<String, Object> params) {
        // 获取魔方、特征值
        FeatureStoreReq req = new FeatureStoreReq();
        req.setBizSerial(bizSerial);
        req.setUid(uid);
        req.setFeatureKeyList(keys);
        req.setParam(params);
        FeatureStoreResp resp = featureKeyFeignClient.getFeatureValue(req);
        if (resp == null) {
            return new HashMap<>(0);
        }
        return resp.getResult();
    }

    /**
     * 获取输入项
     *
     * @param bizSerial  流水号
     * @param uid        uid
     * @param featureKey 特征key
     * @return String
     */
    public String getFeatureValueByUid(String bizSerial, String uid, String featureKey) {
        Map<String, Object> params = new HashMap<>(1);
        params.put("uid", uid);
        Map<String, String> result = this.getFeatureValue(bizSerial, uid, Collections.singletonList(featureKey), params);
        log.debug("uid:{},result:{}", uid, result);
        if (result == null) {
            return StringUtils.EMPTY;
        }
        return result.get(featureKey);
    }

}
