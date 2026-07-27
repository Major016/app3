package cn.caijiajia.collectionchannel.dto.resp.loan;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanStageVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 订单分期
 *
 * @author shijianpeng
 */
@ApiModel("订单分期响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class LoanStageResp extends BaseResp {
    private static final long serialVersionUID = -4619348590409810251L;
    @ApiModelProperty("订单分期")
    private List<LoanStageVO> loanStageVOList;
}
