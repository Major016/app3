package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionchannel.dto.req.card.CardPageReq;
import cn.caijiajia.collectionchannel.dto.resp.card.CardPageResp;
import cn.caijiajia.collectionchannel.dto.vo.card.CardVO;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.fintecher.fplms.common.constant.AresContstant;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.CardModel;
import cn.fintecher.fplms.service.model.response.CardResponse;
import cn.fintecher.fplms.service.repository.CaseInfoExtRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.service.enums.RemarkTypeEnum;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 银行卡
 *
 * @author shijianpeng
 */
@Service
public class CardService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private SystemLogService systemLogService;
    @Resource
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Resource
    private CaseInfoExtRepository caseInfoExtRepository;

    /**
     * 查询脱敏后的银行卡信息列表
     *
     * @param uid       uid
     * @param userModel userModel
     * @return CardResponse
     */
    public CardResponse queryDesensitizationCardList(String uid, UserModel userModel) {
        // 查询客户唯一标识
        String channelCustNo = caseInfoExtRepository.selectChannelCustNoByUid(uid);
        // 查询
        CardPageReq req = new CardPageReq();
        req.setUid(uid);
        req.setPageNum(1);
        req.setPageSize(Integer.MAX_VALUE);
        req.setTenantCode(userModel.getSelectTenantCode());
        req.setChannelCustNo(channelCustNo);
        CardPageResp cardPageResp = collectionChannelFeignClient.getCardList(req);
        if (cardPageResp == null) {
            return null;
        }
        List<CardVO> cardVOList = cardPageResp.getData();
        if (CollectionUtils.isEmpty(cardVOList)) {
            return null;
        }
        List<CardModel> cardModelList = new ArrayList<>();
        cardVOList.forEach(cardVO -> {
            CardModel cardModel = CardModel.builder()
                    .cardId(cardVO.getCardId())
                    .cardNo(PrivacyUtil.encryptBankAcct(cardVO.getCardNo()))
                    .bankName(cardVO.getBankName())
                    .cardTypeDesc(cardVO.getCardTypeDesc())
                    .defaultDesc(cardVO.getDefaultDesc())
                    .bindStatusDesc(cardVO.getBindStatusDesc())
                    .functionDesc(cardVO.getFunctionDesc())
                    .updatedAt(cardVO.getUpdatedAt()).build();
            cardModelList.add(cardModel);
        });
        this.sortCardList(cardModelList);
        CardResponse cardResponse = new CardResponse();
        cardResponse.setCards(cardModelList);
        return cardResponse;
    }

    /**
     * 查询未脱敏银行卡信息
     *
     * @param uid       uid
     * @param cardId    cardId
     * @param clientIp  clientIp
     * @param userModel userModel
     * @return String
     */
    public String queryNotDesensitizationCard(String uid, String cardId, String clientIp, UserModel userModel) {
        String caseNumber = caseInfoRepository.findCaseNumberByUidAndTenantCode(uid, userModel.getSelectTenantCode());
        return this.queryNotDesensitizationCard(uid, caseNumber, cardId, clientIp, userModel);
    }

    /**
     * 查询未脱敏银行卡信息
     *
     * @param uid        uid
     * @param caseNumber caseNumber
     * @param cardId     cardId
     * @param clientIp   clientIp
     * @param userModel  userModel
     * @return String
     */
    public String queryNotDesensitizationCard(String uid, String caseNumber, String cardId, String clientIp, UserModel userModel) {
        // 查询客户唯一标识
        String channelCustNo = caseInfoExtRepository.selectChannelCustNoByUid(uid);
        // 查询
        CardPageReq req = new CardPageReq();
        req.setUid(uid);
        req.setPageNum(1);
        req.setPageSize(Integer.MAX_VALUE);
        req.setTenantCode(userModel.getSelectTenantCode());
        req.setChannelCustNo(channelCustNo);
        CardPageResp cardPageResp = collectionChannelFeignClient.getCardList(req);
        if (cardPageResp == null) {
            return null;
        }
        List<CardVO> cardVOList = cardPageResp.getData();
        if (CollectionUtils.isEmpty(cardVOList)) {
            return null;
        }
        Optional<CardVO> cardVoOptional = cardVOList.stream()
                .filter(cardVO -> cardId.equals(cardVO.getCardId())).findFirst();
        if (cardVoOptional.isPresent()) {
            CardVO cardVO = cardVoOptional.get();
            systemLogService.saveLoginLogWhenLogin(userModel, clientIp, RemarkTypeEnum.CARD_DECODE.getDesc(), this.assembleCardAuditReason(caseNumber, cardVO), caseNumber);
            return cardVO.getCardNo();
        }
        return null;
    }

    /**
     * 银行卡自定义排序
     *
     * @param cardModelList 银行卡
     */
    private void sortCardList(List<CardModel> cardModelList) {
        final List<String> bindStatusIndexList = Arrays.asList("已绑定", "已解绑");
        final List<String> defaultIndexList = Arrays.asList(CommonFlag.YES.getDesc(), CommonFlag.NO.getDesc());
        Comparator<CardModel> byBindStatusDesc =
                Comparator.comparing(
                        cardModel ->
                                Optional.ofNullable(cardModel.getBindStatusDesc())
                                        .map(bindStatusIndexList::indexOf)
                                        .orElse(null),
                        Comparator.nullsLast(Comparator.naturalOrder()));
        Comparator<CardModel> byDefaultDesc =
                Comparator.comparing(
                        cardModel ->
                                Optional.ofNullable(cardModel.getDefaultDesc())
                                        .map(defaultIndexList::indexOf)
                                        .orElse(null),
                        Comparator.nullsLast(Comparator.naturalOrder()));
        Comparator<CardModel> byUpdateAt =
                Comparator.comparing(
                        CardModel::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
        cardModelList.sort(byBindStatusDesc.thenComparing(byDefaultDesc).thenComparing(byUpdateAt));
    }

    /**
     * 组装银行卡稽核原因
     *
     * @param caseNumber caseNumber
     * @param cardVO 卡信息
     * @return String
     */
    private String assembleCardAuditReason(String caseNumber, CardVO cardVO) {
        String cardNoEncrypt = PrivacyUtil.encryptBankAcct(cardVO.getCardNo());
        String cardTypeDesc = cardVO.getCardTypeDesc();
        String bankName = Optional.ofNullable(cardVO.getBankName()).orElse(StringUtils.EMPTY);
        return caseNumber + AresContstant.COLON_CHAR_EN + cardNoEncrypt + AresContstant.COLON_CHAR_EN + cardTypeDesc + AresContstant.COLON_CHAR_EN + bankName;
    }

}
