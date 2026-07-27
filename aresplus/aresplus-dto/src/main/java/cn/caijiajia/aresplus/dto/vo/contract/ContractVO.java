package cn.caijiajia.aresplus.dto.vo.contract;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class ContractVO implements Serializable {
    private static final long serialVersionUID = -4200126060113997334L;
    @ApiModelProperty(value = "协议Code")
    private String contractCode;
    @ApiModelProperty(value = "协议名字")
    private String contractName;
}
