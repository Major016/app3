package cn.caijiajia.collection.service;


import cn.caijiajia.card.common.resp.CardBindRecordResp;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.collection.bo.CardBindRecordBo;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * card的feign代理，用于改造对接客户中心sdk
 */
@Service
@Slf4j
public class CardFeignProxyService {
    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    /**
     * 根据银行卡id获取银行卡信息,代理 card/cards/{cardId}
     *
     * @param cardId 卡id
     * @return 卡信息
     */
    public CardWrapper getCardByCardId(String cardId) {
        return customerCardFeignClientProxy.getCardByCardId(null, cardId);
    }

    /**
     * 获得客户绑卡信息,代理 /card/cardBind/{uid}
     *
     * @param uid 用户id
     * @return 卡信息
     */
    public CardBriefsResp getCardBinds(String uid) {
        return customerCardFeignClientProxy.getCardBinds(uid);
    }

    /**
     * 获取绑卡解绑卡记录,代理/card/card/getCardBindRecords
     *
     * @param uid 用户id
     * @return 绑卡解绑记录
     */
    public List<CardBindRecordBo> getBindOrUnbindInfo(String uid) {
        List<CardBindRecordResp> bindOrUnbindInfo = customerCardFeignClientProxy.getBindOrUnbindInfo(uid);
        return JSON.parseArray(JSON.toJSONString(bindOrUnbindInfo), CardBindRecordBo.class);
    }

}
