package cn.caijiajia.aresplus.dto.req.notary;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
/**
 * 诉讼对账请求类
 * @author liuyafei
 */
@Data
public class ReconContractRequest{

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "协议编号")
    private String contractCode;

    @ApiModelProperty(value = "uid")
    private String uid;

    @ApiModelProperty(value = "操作人")
    private String operator;

}
