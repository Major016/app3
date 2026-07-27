package cn.caijiajia.aresplus.dto.resp.reduction;

import cn.caijiajia.aresplus.dto.vo.contract.ContractVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ReductionSignInfoResp {

    @ApiModelProperty(value = "是否过期")
    private Boolean isExpired;
    @ApiModelProperty(value = "是否本人")
    private Boolean isSelf;
    @ApiModelProperty(value = "0:未签署 1:已签署 2:签署中 3:签署失败")
    private Integer notaryFlag;
    @ApiModelProperty(value = "减免单号")
    private List<String> orderNos;
    @ApiModelProperty(value = "协议目录")
    private List<ContractVO> contracts;
}
