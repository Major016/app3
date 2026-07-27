package cn.caijiajia.collectionchannel.dto.resp.loan;

import cn.caijiajia.collectionchannel.dto.resp.PageBaseResp;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单信息
 *
 * @author shijianpeng
 */
@ApiModel("订单信息响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class LoanPageResp extends PageBaseResp<LoanVO> {
    private static final long serialVersionUID = -6676391632211113042L;
}
