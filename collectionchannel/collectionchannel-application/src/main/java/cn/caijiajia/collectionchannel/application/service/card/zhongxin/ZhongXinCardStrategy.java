package cn.caijiajia.collectionchannel.application.service.card.zhongxin;

import cn.caijiajia.collectionchannel.application.service.card.CardStrategy;
import cn.caijiajia.collectionchannel.infrastructure.enums.CommonFlag;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.dto.req.card.CardPageReq;
import cn.caijiajia.collectionchannel.dto.resp.card.CardPageResp;
import cn.caijiajia.collectionchannel.dto.vo.card.CardVO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantCaseExtInfoDAO;
import cn.caijiajia.collectionchannel.infrastructure.po.TenantCaseExtInfo;
import cn.caijiajia.guaranteefront.common.utils.MD5Util;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;

/**
 * 银行卡-中信
 *
 * @author shijianpeng
 */
@Service
public class ZhongXinCardStrategy extends CardStrategy {
    @Resource
    private TenantCaseExtInfoDAO tenantCaseExtInfoDAO;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.ZHONG_XIN;
    }

    @Override
    public CardPageResp getCardList(CardPageReq cardPageReq) {
        CardPageResp cardPageResp = CardPageResp.success(new CardPageResp());
        String uid = cardPageReq.getUid();
        TenantCaseExtInfo tenantCaseExtInfo = tenantCaseExtInfoDAO.selectByTenantCodeAndUid(super.getTenantCode(), uid);
        if (tenantCaseExtInfo == null) {
            cardPageResp.initEmptyPage();
            return cardPageResp;
        }
        String defaultDeductCardNo = tenantCaseExtInfo.getDefaultDeductCardNo();
        String defaultDeductBankName = tenantCaseExtInfo.getDefaultDeductBankName();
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
