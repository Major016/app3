package cn.caijiajia.aresplus.dto.vo.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 协议信息
 *
 * @author shijianpeng
 */
@Data
public class NegotiateContractVO implements Serializable {
    private static final long serialVersionUID = -1211727701604480634L;
    @ApiModelProperty(value = "协议Code")
    private String contractCode;
    @ApiModelProperty(value = "协议名字")
    private String contractName;
}
