package cn.caijiajia.collectionchannel.application.service.card.shuhe;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.collectionchannel.application.service.card.CardStrategy;
import cn.caijiajia.collectionchannel.dto.req.card.CardPageReq;
import cn.caijiajia.collectionchannel.dto.resp.card.CardPageResp;
import cn.caijiajia.collectionchannel.dto.vo.card.CardVO;
import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.enums.CommonFlag;
import cn.caijiajia.collectionchannel.infrastructure.enums.shuhe.CardTypeDesc;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.paymentengine.common.request.DefaultDebitCardReq;
import cn.caijiajia.paymentengine.common.response.DefaultDebitCardResp;
import cn.caijiajia.paymentengine.common.vo.DefaultCardVo;
import cn.caijiajia.paymentengine.feignclient.CardDataFeignClient;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 银行卡-数禾
 *
 * @author shijianpeng
 */
@Service
public class ShuHeCardStrategy extends CardStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private CardDataFeignClient cardDataFeignClient;
    @Resource
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;
    @Resource
    private Configs configs;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.SHU_HE;
    }

    @Override
    public CardPageResp getCardList(CardPageReq cardPageReq) {
        String uid = cardPageReq.getUid();
        CardBriefsResp cardBriefsResp = customerCardFeignClientProxy.getCardBindsV2(uid);
        CardPageResp cardPageResp = CardPageResp.success(new CardPageResp());
        if (cardBriefsResp == null || CollectionUtils.isEmpty(cardBriefsResp.getCardBriefs())) {
            cardPageResp.initEmptyPage();
            return cardPageResp;
        }
        List<CardBriefsResp.CardBrief> allCardBriefList = cardBriefsResp.getCardBriefs();
        List<List<CardBriefsResp.CardBrief>> cardBriefPageList = Lists.partition(allCardBriefList,
                cardPageReq.getPageSize());
        Integer pageNum = cardPageReq.getPageNum();
        if (pageNum > cardBriefPageList.size()) {
            cardPageResp.initEmptyPage();
            return cardPageResp;
        }
        List<CardBriefsResp.CardBrief> cardBriefList = cardBriefPageList.get(pageNum - 1);
        Map<Function, Set<String>> defaultDebitCardNoMap = cardBriefList.stream()
                .map(CardBriefsResp.CardBrief::getFunctions)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .distinct()
                .collect(Collectors.toMap(function -> function, function -> this.getDefaultDebitCardList(uid, function), (v1, v2) -> v2));
        List<CardVO> cardVoList = this.assembleCardList(cardBriefList, defaultDebitCardNoMap);
        cardPageResp.setTotal((long) cardVoList.size());
        cardPageResp.setPageNum(cardPageReq.getPageNum());
        cardPageResp.setPageSize(cardPageReq.getPageSize());
        cardPageResp.setData(cardVoList);
        return cardPageResp;
    }

    /**
     * 获取默认银行卡号
     *
     * @param uid uid
     * @return List<String> 银行卡号
     */
    private Set<String> getDefaultDebitCardList(String uid, Function function) {
        DefaultDebitCardReq defaultDebitCardReq = DefaultDebitCardReq.builder().uid(uid).cardChannel(function).build();
        DefaultDebitCardResp defaultDebitCardResp = null;
        try {
            defaultDebitCardResp = cardDataFeignClient.getDefaultDebitCardList(defaultDebitCardReq);
        } catch (Exception e) {
            logger.error("error,uid:{}", uid, e);
        }
        return Optional.ofNullable(defaultDebitCardResp).flatMap(response -> Optional.ofNullable(response.getDefaultCardVoList()))
                .map(defaultCardList -> defaultCardList.stream().map(DefaultCardVo::getCardNo).collect(Collectors.toSet())).orElse(Collections.emptySet());
    }

    /**
     * 判断是否是默认卡
     *
     * @param cardBrief             银行卡信息
     * @param defaultDebitCardNoMap 渠道默认银行卡Map
     * @return boolean true 是 false 否
     */
    private boolean judgeDefaultCard(CardBriefsResp.CardBrief cardBrief, Map<Function, Set<String>> defaultDebitCardNoMap) {
        List<Function> functionList = cardBrief.getFunctions();
        String cardNo = cardBrief.getCardNo();
        if (CollectionUtils.isEmpty(functionList)) {
            return false;
        }
        return functionList.stream().anyMatch(function -> {
            Set<String> defaultDebitCardNoSet = defaultDebitCardNoMap.get(function);
            if (CollectionUtils.isEmpty(defaultDebitCardNoSet)) {
                return false;
            }
            return defaultDebitCardNoSet.contains(cardNo);
        });
    }

    /**
     * 组装银行卡信息
     *
     * @param cardBriefList         银行卡信息
     * @param defaultDebitCardNoMap 渠道默认银行卡Map
     * @return List<CardVO> 银行卡信息
     */
    private List<CardVO> assembleCardList(List<CardBriefsResp.CardBrief> cardBriefList, Map<Function, Set<String>> defaultDebitCardNoMap) {
        return cardBriefList.stream().map(cardBrief -> {
                    CardVO cardVo = new CardVO();
                    cardVo.setCardId(cardBrief.getCardId());
                    cardVo.setCardNo(cardBrief.getCardNo());
                    cardVo.setBankName(cardBrief.getBankName());
                    cardVo.setCardTypeDesc(this.getCardTypeDesc(cardBrief.getCardType()));
                    cardVo.setDefaultDesc(this.judgeDefaultCard(cardBrief, defaultDebitCardNoMap) ?
                            CommonFlag.YES.getDesc() : CommonFlag.NO.getDesc());
                    cardVo.setBindStatusDesc(cardBrief.getBindStatus());
                    cardVo.setFunctionDesc(this.assembleFunctionDesc(cardBrief.getFunctions()));
                    cardVo.setUpdatedAt(cardBrief.getUpdatedAt());
                    return cardVo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取卡类型描述
     *
     * @param cardType cardType
     * @return String
     */
    private String getCardTypeDesc(CardType cardType) {
        return Optional.ofNullable(cardType)
                .flatMap(item -> Optional.ofNullable(CardTypeDesc.getByCardType(item.name())))
                .map(CardTypeDesc::getDesc)
                .orElse(StringUtils.EMPTY);
    }

    /**
     * 组装银行卡渠道描述
     *
     * @param functions 银行卡渠道
     * @return String 银行卡渠道描述
     */
    private String assembleFunctionDesc(List<Function> functions) {
        if (CollectionUtils.isEmpty(functions)) {
            return StringUtils.EMPTY;
        }
        Map<String, String> cardFunctionConfig = configs.getCardFunctionConfig();
        return functions.stream()
                .map(Enum::name)
                .map(name -> cardFunctionConfig.getOrDefault(name, name))
                .collect(Collectors.joining(","));
    }

}
