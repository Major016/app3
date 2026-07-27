package cn.caijiajia.aresplus.dto.resp.reduction;

import cn.caijiajia.aresplus.dto.vo.contract.ReductionContractInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ReductionContractInfoResp implements Serializable {
    private static final long serialVersionUID = 4341701406082768971L;
    @ApiModelProperty(value = "协议信息集合")
    private List<ReductionContractInfoVO> contractInfos;

}
