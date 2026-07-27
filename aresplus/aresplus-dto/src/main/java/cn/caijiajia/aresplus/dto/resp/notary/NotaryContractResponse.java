package cn.caijiajia.aresplus.dto.resp.notary;

import cn.caijiajia.aresplus.dto.model.NotaryContractModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


import java.util.Date;

/**
 * 公证协议信息返回类
 * @author liuyafei
 */
@Data
public class NotaryContractResponse extends NotaryContractModel {



    @ApiModelProperty(value = "合同名字")
    private String contractName;



    @ApiModelProperty(value = "签署日期")
    private Date agreementDate;

    @ApiModelProperty(value = "协议编号")
    private String contractNo;



}
