package cn.caijiajia.aresplus.dto.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
/**
 * 诉讼协议基础类
 * @author liuyafei
 */
@Data
public class NotaryContractModel{
    @ApiModelProperty(value = "合同类型")
    private String contractType;

    @ApiModelProperty(value = "合同模版编号")
    private String contractCode;
}
