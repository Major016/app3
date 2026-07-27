package cn.caijiajia.collectionchannel.dto.resp.repay;

import cn.caijiajia.collectionchannel.dto.resp.PageBaseResp;
import cn.caijiajia.collectionchannel.dto.vo.Repay.DeductBillInfoVo;
import io.swagger.annotations.ApiModel;
import lombok.*;

/**
 * 还款交易明细查询
 *
 */
@ApiModel("还款交易明细查询响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeductBillResp extends PageBaseResp<DeductBillInfoVo> {
    private static final long serialVersionUID = -4760471721103346327L;
}
