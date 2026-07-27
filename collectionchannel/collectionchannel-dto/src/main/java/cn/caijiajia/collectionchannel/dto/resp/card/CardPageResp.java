package cn.caijiajia.collectionchannel.dto.resp.card;

import cn.caijiajia.collectionchannel.dto.resp.PageBaseResp;
import cn.caijiajia.collectionchannel.dto.vo.card.CardVO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 银行卡分页
 *
 * @author shijianpeng
 */
@ApiModel("银行卡分页响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class CardPageResp extends PageBaseResp<CardVO> {
    private static final long serialVersionUID = -3268251226138322807L;
}
