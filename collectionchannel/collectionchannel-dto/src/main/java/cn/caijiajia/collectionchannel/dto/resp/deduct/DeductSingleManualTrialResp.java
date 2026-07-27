package cn.caijiajia.collectionchannel.dto.resp.deduct;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductLoanVO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 人工单个用户扣款-扣款试算响应
 *
 * @author shijianpeng
 */
@ApiModel("人工单个用户扣款-扣款试算响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeductSingleManualTrialResp extends BaseResp {
    private static final long serialVersionUID = 6655818347804659670L;
    /**
     * 订单
     */
    private List<DeductLoanVO> loans;
}
