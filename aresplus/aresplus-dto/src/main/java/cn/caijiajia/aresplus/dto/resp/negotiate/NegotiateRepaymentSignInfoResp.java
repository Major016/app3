package cn.caijiajia.aresplus.dto.resp.negotiate;

import cn.caijiajia.aresplus.dto.vo.negotiate.NegotiateBankCardVO;
import cn.caijiajia.aresplus.dto.vo.negotiate.NegotiateInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 协商还款-获取协商还款信息响应
 *
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentSignInfoResp implements Serializable {
    private static final long serialVersionUID = 2862363258628509709L;
    @ApiModelProperty(value = "是否过期")
    private Boolean isExpired;
    @ApiModelProperty(value = "是否本人")
    private Boolean isSelf;
    @ApiModelProperty(value = "是否已签署")
    private Boolean isSign;
    @ApiModelProperty(value = "0 无赋强公证 1 待签署赋强公证 2 赋强公证中 3 已签署赋强公证 4 赋强公证签署失败")
    private Integer notaryFlag;
    @ApiModelProperty(value = "协商还款信息")
    private NegotiateInfoVO negotiateInfo;
    @ApiModelProperty(value = "银行卡信息")
    private NegotiateBankCardVO bankCard;
}
