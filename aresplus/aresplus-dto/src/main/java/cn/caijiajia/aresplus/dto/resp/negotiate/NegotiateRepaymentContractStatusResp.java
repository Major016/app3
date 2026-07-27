package cn.caijiajia.aresplus.dto.resp.negotiate;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author shijianpeng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NegotiateRepaymentContractStatusResp implements Serializable {
    private static final long serialVersionUID = 1654489148444525912L;
    @ApiModelProperty(value = "状态: 0 未签署 1 已签署")
    private String status;
}
