package cn.caijiajia.collectionchannel.application.service.card.wytj;

import cn.caijiajia.collectionchannel.application.service.card.shuhe.ShuHeCardStrategy;
import cn.caijiajia.collectionchannel.dto.req.card.CardPageReq;
import cn.caijiajia.collectionchannel.dto.resp.card.CardPageResp;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 银行卡-万音调解
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class WytjCardStrategy extends ShuHeCardStrategy {

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.WYTJ;
    }

    @Override
    public CardPageResp getCardList(CardPageReq cardPageReq) {
        // 渠道客户唯一标识
        String channelCustNo = cardPageReq.getChannelCustNo();
        if (StringUtils.isBlank(channelCustNo)) {
            log.info("channelCustNo is blank,req:{}", cardPageReq);
            return null;
        }
        // 替换Uid
        cardPageReq.setUid(channelCustNo);
        return super.getCardList(cardPageReq);
    }

}
