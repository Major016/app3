package cn.caijiajia.collection.delegator;

import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 *
 * @author changyong
 * @date 2020/4/29 | 2:16 下午
 *
 * @Description: 
 */
@Slf4j
@Component
public class CardengineFeignDelegator {
    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    public DefaultDebitCardResp fetchDefaultDebitCard(@RequestParam Map<String,String> params){

        return signDebitCardFeignClient.fetchDefaultDebitCard(params);
    }
}
