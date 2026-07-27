package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.Sex;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class EnterpriseResponse extends PersonalBaseResponse {

    @ApiModelProperty("统一社会信用代码")
    private String creditCode;

    @ApiModelProperty("注册地所在城市")
    private String registeredCity;

    @ApiModelProperty("注册地址")
    private String registeredAddress;

    @ApiModelProperty("经营地地址")
    private String businessAddress;

    @ApiModelProperty("法人姓名")
    private String legalName;

    @ApiModelProperty("法人身份证")
    private String legalIdCard;

    @ApiModelProperty("法人性别")
    private Sex legalSex;

    @ApiModelProperty("注册资本")
    private BigDecimal registeredCapital;

    @ApiModelProperty("法人手机号")
    private String legalMobileNo;

    @ApiModelProperty("核心企业编号")
    private String coreEnterpriseNo;

    @ApiModelProperty("核心企业名称")
    private String coreEnterpriseName;

    @ApiModelProperty("核心企业联系人姓名")
    private String coreEnterpriseContName;

    @ApiModelProperty("核心企业联系人电话")
    private String coreEnterpriseContPhone;
}
