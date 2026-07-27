package cn.caijiajia.collectionchannel.dto.resp.loan;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 订单信息
 *
 * @author shijianpeng
 */
@ApiModel("订单信息响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class LoanResp extends BaseResp {
    private static final long serialVersionUID = -6676391632211113042L;
    @ApiModelProperty("订单")
    private List<LoanVO> loanVOList;
}
