package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.bo.OverdueUserLoginMsg;
import cn.caijiajia.collectionengine.bo.UserLoginMsg;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.producer.OverdueUserLoginProducer;
import cn.caijiajia.magicquery.constant.FeatureIdTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class OverdueUserLoginMsgService {
    @Resource
    private FeatureStoreService featureStoreService;
    @Autowired
    private Configs configs;

    @Autowired
    private OverdueUserLoginProducer overdueUserLoginProducer;



    public void compute(UserLoginMsg userLoginMsg) {
        if (!msgEffectTimeCompute()) {
            log.info("msg not effect time");
            return;
        }
        String featureValue = getFeatureValue(userLoginMsg.getUid());
        // 发送逾期用户登陆消息
        if("1".equals(featureValue)){
            OverdueUserLoginMsg overdueUserLoginMsg = buildOverdueUserLoginMsg(userLoginMsg.getUid());
            overdueUserLoginProducer.sendMsg(overdueUserLoginMsg);
        }
    }


    /**
     * 消息有效期
     * @return
     */
    private boolean msgEffectTimeCompute(){
        int effectFrom = Integer.parseInt(configs.getOverdueUserLoginMsgComputeConfig().get("effectfrom"));
        int effectTo = Integer.parseInt(configs.getOverdueUserLoginMsgComputeConfig().get("effectto"));
        LocalDateTime localDateTime = LocalDateTime.now();
        int hour = localDateTime.getHour();
        return hour >= effectFrom && hour < effectTo;
    }

    /**
     * 获取逾期用户标签值
     * @param uid
     * @return
     */
    private  String getFeatureValue(String uid){
        if(StringUtils.isBlank(uid)){
            return "";
        }
        String overdueUserFeatureKey = configs.getOverdueUserLoginMsgComputeConfig().get("overdueUserFeatureKey");
        // 获取特征
        Map<String, String> result = featureStoreService.fetchFeatureValues(overdueUserFeatureKey, uid, FeatureIdTypeEnum.UID.name());
        if (result == null) {
            return StringUtils.EMPTY;
        }
        return result.get(overdueUserFeatureKey);
    }

    /**
     * 构建逾期用户登陆消息
     *
     * @param uid
     * @return
     */
    private OverdueUserLoginMsg buildOverdueUserLoginMsg(String uid) {
        OverdueUserLoginMsg.ResultBo resultBo = OverdueUserLoginMsg.ResultBo.builder()
                .uid(uid)
                .currentTime(new Date())
                .remark("bigdata realtime compute")
                .build();
        return OverdueUserLoginMsg.builder()
                .result(resultBo)
                .serialId(UUID.randomUUID().toString())
                .notifyTime(new Date())
                .groupBy("")
                .build();
    }
}
