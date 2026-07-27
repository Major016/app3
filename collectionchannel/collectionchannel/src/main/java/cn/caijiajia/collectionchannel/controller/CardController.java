package cn.caijiajia.collectionchannel.controller;

import cn.caijiajia.collectionchannel.aop.TenantCode;
import cn.caijiajia.collectionchannel.application.service.card.CardStrategy;
import cn.caijiajia.collectionchannel.dto.req.card.CardPageReq;
import cn.caijiajia.collectionchannel.dto.resp.card.CardPageResp;
import cn.caijiajia.collectionchannel.infrastructure.context.TenantContextHolder;
import cn.caijiajia.collectionchannel.infrastructure.dto.TenantConfig;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * Card
 *
 * @author shijianpeng
 */
@RestController
public class CardController {

    @Resource
    private List<CardStrategy> cardStrategyList;

    /**
     * 银行卡查询
     *
     * @param cardPageReq req
     * @return CardPageResp resp
     */
    @TenantCode
    @GetMapping("/card/list")
    public CardPageResp getCardList(@Valid CardPageReq cardPageReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return CardPageResp.notSupport(new CardPageResp());
        }
        Optional<CardStrategy> cardStrategyOptional = cardStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (cardStrategyOptional.isPresent()) {
            CardStrategy cardStrategy = cardStrategyOptional.get();
            return cardStrategy.getCardList(cardPageReq);
        }
        return CardPageResp.notSupport(new CardPageResp());
    }

    /**
     * 银行卡查询
     *
     * @param cardPageReq req
     * @return CardPageResp resp
     */
    @TenantCode
    @PostMapping("/card/list")
    public CardPageResp getCardListV2(@Valid @RequestBody CardPageReq cardPageReq) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return CardPageResp.notSupport(new CardPageResp());
        }
        Optional<CardStrategy> cardStrategyOptional = cardStrategyList.stream()
                .filter(item -> item.getChannelTenantCode().name().equals(tenantConfig.getChannelTenantCode()))
                .findFirst();
        if (cardStrategyOptional.isPresent()) {
            CardStrategy cardStrategy = cardStrategyOptional.get();
            return cardStrategy.getCardList(cardPageReq);
        }
        return CardPageResp.notSupport(new CardPageResp());
    }

}
