package cn.caijiajia.aresplus.dto.vo.contract;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class ReductionContractInfoVO implements Serializable {

    private static final long serialVersionUID = -3209382960112491122L;

    @ApiModelProperty(value = "协议Code")
    private String contractCode;

    @ApiModelProperty(value = "协议内容[Htm文本，即富文本]")
    private String contractContent;

}
