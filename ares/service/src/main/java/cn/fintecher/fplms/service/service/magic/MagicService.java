package cn.fintecher.fplms.service.service.magic;

import cn.caijiajia.collection.common.req.featurestore.FeatureStoreReq;
import cn.caijiajia.collection.common.resp.featurestore.FeatureStoreResp;
import cn.caijiajia.collection.feignclient.FeatureKeyFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class MagicService {
    @Resource
    private FeatureKeyFeignClient featureKeyFeignClient;

    /**
     * 获取魔方、特征输入项值
     *
     * @param uid    uid
     * @param keys   输入项key
     * @param params 参数
     * @return Map<String, String>
     */
    public Map<String, String> getValue(String uid, List<String> keys, Map<String, Object> params) {
        // 流水号
        String bizSerial = UUID.randomUUID().toString();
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

}
