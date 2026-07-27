package cn.caijiajia.aresplus.dto.resp.notary;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 协议对账返回类
 * @author liuyafei
 */
@Data
public class ReconContractResponse{

    @ApiModelProperty(value = "模版号")
    private String templateCode;

    @ApiModelProperty(value = "对账状态")
    private String reconStatus;

    @ApiModelProperty(value = "对账信息")
    private String reconDesc;
}
