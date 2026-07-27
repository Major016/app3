package cn.caijiajia.collection.service;

import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.DefaultDebitCardQueryV2Req;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardV2Resp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.FutureTask;

/**
 * @author xiongzixuan
 * @date 2021/6/23 10:27 AM
 */
@Service
@Slf4j
public class UserExtendInfoService {

    @Autowired
    private Configs configs;

    @Autowired
    private AppInfo appInfo;

    @Autowired
    @Qualifier("taskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private FeatureStoreService featureStoreService;

    @Resource
    private SignDebitCardFeignClient signDebitCardFeignClient;

    @Resource
    private CreditAccountFeignClient creditAccountFeignClient;




    /**
     * 获取用户扩展信息
     * @param uid
     * @return
     */
    public Map<String,String> getUserExtendInfo(String uid,SystemNoCode systemNo,String businessType) {
        // 获取用户默认卡信息
        FutureTask<DefaultDebitCardV2Resp> userDefaultCard = getUserDefaultCard(uid, systemNo, businessType);
        // 获取用户额度
        FutureTask<List<GetLimitResp>> userLimit = getUserLimit(uid);
        // 其他用户扩展信息通过调用魔方key和标签获取值
        Map<String,String> userExtendInfoKeys = configs.getUserExtendInfoKeys();
        List<String> keys = Lists.newArrayList(userExtendInfoKeys.values());
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid",uid);
        // 解析key结果
        Map<String, String> values = featureStoreService.getValue(uid, keys, params);
        values = this.resolve(values, userExtendInfoKeys);
        // 用户扩展信息赋值
        setUserDefaultCard(values,userDefaultCard);
        setUserHeavyAuditPassTime(values,userLimit);
        return values;
    }

    /**
     * 获取用户管制码
     *
     * @param uid uid
     * @return Map<String, String>
     */
    public Map<String, String> getBlockCode(String uid) {
        // 其他用户扩展信息通过调用魔方key和标签获取值
        Map<String, String> userExtendInfoKeys = configs.getUserExtendInfoKeys();
        if (userExtendInfoKeys == null) {
            return null;
        }
        String magicKey = userExtendInfoKeys.get("blockCode");
        if (StringUtils.isBlank(magicKey)) {
            return null;
        }
        List<String> keys = Collections.singletonList(magicKey);
        Map<String, Object> params = new HashMap<>(1);
        params.put("uid", uid);
        // 解析key结果
        Map<String, String> values = featureStoreService.getValue(uid, keys, params);
        values = this.resolve(values, userExtendInfoKeys);
        return values;
    }

    /**
     * 解析魔方key返回结果
     *
     * @param values 结果
     * @param userExtendInfoKeys   userExtendInfoKeys
     * @return Map<String, String>
     */
    private Map<String, String> resolve(Map<String, String> values, Map<String, String> userExtendInfoKeys) {
        Map<String, String> newValues = new HashMap<>(userExtendInfoKeys.size());
        userExtendInfoKeys.forEach((key, value) -> {
            newValues.put(key, values.get(value));
        });
        return newValues;
    }

    /**
     * 获取用户默认卡
     * @param uid
     * @param systemNo
     * @param businessType
     * @return
     */
    private FutureTask<DefaultDebitCardV2Resp> getUserDefaultCard(String uid,SystemNoCode systemNo,String businessType){
        // 创建futureTask任务
        FutureTask<DefaultDebitCardV2Resp> futureTask = new FutureTask<>(() -> {
            DefaultDebitCardQueryV2Req req = DefaultDebitCardQueryV2Req.builder()
                    .systemNo(systemNo)
                    .businessType(businessType)
                    .build();
            req.setUid(uid);
            req.setRequestSource(appInfo.getAppName());
            DefaultDebitCardV2Resp defaultDebitCardV2Resp = null;
            try {
                defaultDebitCardV2Resp = signDebitCardFeignClient.fetchDefaultDebitCardV2(req);
            } catch (Exception e) {
                log.error("call cardengine error",e);
            }
            defaultDebitCardV2Resp = Optional.ofNullable(defaultDebitCardV2Resp).orElse(new DefaultDebitCardV2Resp());
            return defaultDebitCardV2Resp;
        });
        // 提交任务
        threadPoolTaskExecutor.submit(futureTask);
        return futureTask;
    }


    /**
     * 获取用户额度
     * @param uid
     * @return
     */
    private FutureTask<List<GetLimitResp>> getUserLimit(String uid){
        // 创建futureTask任务
        FutureTask<List<GetLimitResp>> futureTask = new FutureTask<>(() -> {
            GetLimitReq req = GetLimitReq.builder().uid(uid).requireMarketLimit(false).build();
            List<GetLimitResp> getLimitResps = Lists.newArrayList();
            try {
                getLimitResps = creditAccountFeignClient.listLimitsV1(req);
            } catch (Exception e) {
                log.error("call riskaccountengine error", e);
            }
            return getLimitResps;
        });
        // 提交任务
        threadPoolTaskExecutor.submit(futureTask);
        return futureTask;
    }


    /**
     * 设置用户默认卡信息
     * @param values
     * @param userDefaultCard
     */
    private void setUserDefaultCard(Map<String,String> values,FutureTask<DefaultDebitCardV2Resp> userDefaultCard){
        try {
            values.put("defaultDeductCardBank",userDefaultCard.get().getCardBankName());
            values.put("defaultDeductCardNo",userDefaultCard.get().getCardNo());
        } catch (Exception e) {
            log.error("获取用户默认卡信息异常",e);
        }
    }


    /**
     * 设置重资产过审时间
     * @param values
     * @param userLimit
     */
    private void setUserHeavyAuditPassTime(Map<String,String> values,FutureTask<List<GetLimitResp>> userLimit){
        List<GetLimitResp> limitResps=Lists.newArrayList();
        try {
             limitResps = userLimit.get();
        } catch (Exception e) {
            log.error("获取用户额度信息异常",e);
        }
        Optional<GetLimitResp> limitResp = limitResps.stream()
                .filter(e -> BusinessTypeEnum.heavyBusinessTypeList().contains(BusinessTypeEnum.valueOf(e.getBusinessType())))
                .sorted(Comparator.comparing(GetLimitResp::getCreatedDate))
                .findFirst();
        values.put("heavyAuditPassTime",limitResp.isPresent()? DateUtils.convert2Str(limitResp.get().getCreatedDate(),DateUtils.YMDHMS2):"");
    }



}
