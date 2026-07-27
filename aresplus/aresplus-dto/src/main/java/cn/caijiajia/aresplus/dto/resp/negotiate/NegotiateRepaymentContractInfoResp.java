package cn.caijiajia.aresplus.dto.resp.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 协商还款-获取协议信息响应
 *
 * @author shijianpeng
 */
@Data
public class NegotiateRepaymentContractInfoResp implements Serializable {
    private static final long serialVersionUID = -1982505392233673489L;
    @ApiModelProperty(value = "协议内容[Html富文本]")
    private String contractContent;
}
