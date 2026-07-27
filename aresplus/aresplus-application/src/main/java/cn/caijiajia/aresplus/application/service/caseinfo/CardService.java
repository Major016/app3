package cn.caijiajia.aresplus.application.service.caseinfo;

import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectionchannel.dto.resp.card.CardPageResp;
import cn.caijiajia.collectionchannel.dto.vo.card.CardVO;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

/**
 * CardService
 *
 * @author shijianpeng
 */
@Service
public class CardService {
    @Resource
    private CollectionChannelFeignClient collectionChannelFeignClient;

    /**
     * 获取默认银行卡
     *
     * @param uid uid
     * @return CardVO
     */
    public CardVO getDefaultCardByUid(String uid) {
        CardPageResp cardPageResp = collectionChannelFeignClient.getCardList(uid, 1, Integer.MAX_VALUE, Tenant.SHUHE.getCode());
        if (cardPageResp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取银行卡信息失败，请稍后重试！");
        }
        List<CardVO> cardVOList = cardPageResp.getData();
        if (CollectionUtils.isEmpty(cardVOList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取银行卡信息失败，请稍后重试！");
        }
        Optional<CardVO> cardVoOptional = cardVOList.stream().filter(cardVo -> "是".equals(cardVo.getDefaultDesc())).findFirst();
        if (cardVoOptional.isPresent()) {
            return cardVoOptional.get();
        }
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取银行卡信息失败，请稍后重试！");
    }
}
