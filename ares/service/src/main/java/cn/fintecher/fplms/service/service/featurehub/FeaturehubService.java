package cn.fintecher.fplms.service.service.featurehub;

import cn.caijiajia.collection.common.req.featurestore.FeatureStoreReq;
import cn.caijiajia.collection.common.resp.featurestore.FeatureStoreResp;
import cn.caijiajia.collection.feignclient.FeatureKeyFeignClient;
import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.magicquery.service.FeatureIdTypeService;
import cn.fintecher.fplms.service.constant.Constant;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FeaturehubService {
    @Resource
    private FeatureKeyFeignClient featureKeyFeignClient;
    @Resource
    private FeatureIdTypeService featureIdTypeService;

    /**
     * 获取值
     *
     * @param featureValueReq req
     * @return Map<String, String>
     */
    public Map<String, String> getValue(FeatureValueReq featureValueReq) {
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
        List<String> keys = Lists.newArrayList(featureList.split(Constant.COMMA_EN));
        // 参数
        Map<String, Object> params = new HashMap<>(1);
        params.put(featureIdTypeService.valueOf(idType).getObtainField(), identifier);
        // 获取魔方、特征值
        FeatureStoreReq req = new FeatureStoreReq();
        req.setBizSerial(bizSerial);
        req.setFeatureKeyList(keys);
        req.setParam(params);
        FeatureStoreResp resp = featureKeyFeignClient.getFeatureValue(req);
        if (resp == null) {
            return new HashMap<>(0);
        }
        return resp.getResult();
    }
}
