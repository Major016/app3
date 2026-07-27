package cn.caijiajia.themis.dto.resp.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * CompanyCoprRepmtAccResp
 *
 */
@Data
@ApiModel(value = "CompanyCoprRepmtAccResp", description = "查询公司对公还款账号响应实体")
public class CompanyCoprRepmtAccResp {
    @ApiModelProperty("账号名字")
    private String accountName;
    @ApiModelProperty("开户行")
    private String openBank;
    @ApiModelProperty("银行账号")
    private String accountNumber;
}
