package cn.caijiajia.collectionchannel.application.service.card.bpo;

import cn.caijiajia.collectionchannel.application.service.card.CardStrategy;
import cn.caijiajia.collectionchannel.dto.req.card.CardPageReq;
import cn.caijiajia.collectionchannel.dto.resp.card.CardPageResp;
import cn.caijiajia.collectionchannel.dto.vo.card.CardVO;
import cn.caijiajia.collectionchannel.infrastructure.enums.CommonFlag;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.infrastructure.mapper.AdsAppCollectPushTobCustomerInfoDfMapper;
import cn.caijiajia.collectionchannel.infrastructure.po.AdsAppCollectPushTobCustomerInfoDf;
import cn.caijiajia.collectionchannel.infrastructure.po.AdsAppCollectPushTobCustomerInfoDfExample;
import cn.caijiajia.guaranteefront.common.utils.MD5Util;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;


import java.util.*;


/**
 * 卡-Bpo模式
 *
 * @author duanchengmin
 * @version 1.0
 * @date 2023 /1/30 14:57 查询银行卡信息-你我贷
 */
@Service
public class BpoCardStrategy extends CardStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private AdsAppCollectPushTobCustomerInfoDfMapper adsAppCollectPushTobCustomerInfoDfMapper;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.BPO;
    }

    @Override
    public CardPageResp getCardList(CardPageReq cardPageReq) {
        CardPageResp cardPageResp = new CardPageResp();
        String uid = cardPageReq.getUid();
        AdsAppCollectPushTobCustomerInfoDfExample adsAppCollectPushTobCustomerInfoDfExample=new AdsAppCollectPushTobCustomerInfoDfExample();
        adsAppCollectPushTobCustomerInfoDfExample.createCriteria().andCuidEqualTo(uid);
        List<AdsAppCollectPushTobCustomerInfoDf> adsAppCollectPushTobCustomerInfoDfs=adsAppCollectPushTobCustomerInfoDfMapper.selectByExample(adsAppCollectPushTobCustomerInfoDfExample);
        if (CollectionUtils.isEmpty(adsAppCollectPushTobCustomerInfoDfs)) {
            cardPageResp.initEmptyPage();
            return cardPageResp;
        }
        String defaultDeductCardNo = adsAppCollectPushTobCustomerInfoDfs.get(0).getDefaultDeductCardNo();
        String defaultDeductBankName = adsAppCollectPushTobCustomerInfoDfs.get(0).getDefaultDeductBankName();
        if (StringUtils.isBlank(defaultDeductCardNo) && StringUtils.isBlank(defaultDeductBankName)) {
            cardPageResp.initEmptyPage();
            return cardPageResp;
        }
        CardVO cardVO = new CardVO();
        cardVO.setCardId(MD5Util.md5Hex(defaultDeductCardNo));
        cardVO.setCardNo(defaultDeductCardNo);
        cardVO.setBankName(defaultDeductBankName);
        cardVO.setDefaultDesc(CommonFlag.YES.getDesc());
        cardPageResp.setTotal(1L);
        cardPageResp.setPageNum(1);
        cardPageResp.setPageSize(cardPageReq.getPageSize());
        cardPageResp.setData(Collections.singletonList(cardVO));
        return cardPageResp;
    }
}
