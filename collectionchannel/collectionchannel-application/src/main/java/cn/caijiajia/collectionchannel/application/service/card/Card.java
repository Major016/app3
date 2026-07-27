package cn.caijiajia.collectionchannel.application.service.card;

import cn.caijiajia.collectionchannel.dto.req.card.CardPageReq;
import cn.caijiajia.collectionchannel.dto.resp.card.CardPageResp;

/**
 * 银行卡
 *
 * @author shijianpeng
 */
public interface Card {

    /**
     * 银行卡查询
     *
     * @param cardPageReq req
     * @return CardPageResp resp
     */
    CardPageResp getCardList(CardPageReq cardPageReq);

}
