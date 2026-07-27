package cn.caijiajia.aresplus.dto.resp.negotiate;

import cn.caijiajia.aresplus.dto.vo.negotiate.NegotiateContractVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentContractListResp implements Serializable {
    private static final long serialVersionUID = -1561816316264939008L;
    @ApiModelProperty(value = "协议信息")
    private List<NegotiateContractVO> contracts;
}
