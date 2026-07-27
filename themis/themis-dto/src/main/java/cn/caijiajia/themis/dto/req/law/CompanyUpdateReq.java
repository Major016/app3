package cn.caijiajia.themis.dto.req.law;

import cn.caijiajia.themis.dto.resp.law.CompanyCoprRepmtAccResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * CompanyUpdateReq
 *
 * @author shijianpeng
 */
@ApiModel(value = "CompanyUpdateReq", description = "公司编辑请求")
@Data
public class CompanyUpdateReq implements Serializable {
    private static final long serialVersionUID = 5541169440807643851L;
    @ApiModelProperty(value = "公司Id", hidden = true)
    private Long companyId;
    @ApiModelProperty("公司Code")
    @NotBlank(message = "公司Code不能为空")
    private String companyCode;
    @ApiModelProperty("公司类型:ASSET-资处")
    @NotBlank(message = "公司类型不能为空")
    private String type;
    @ApiModelProperty("统一社会信用代码")
    @NotBlank(message = "统一社会信用代码不能为空")
    private String socialCreditCode;
    @ApiModelProperty("法人代表")
    @NotBlank(message = "法人代表不能为空")
    private String legalRepresentative;
    @ApiModelProperty("公司全称")
    @NotBlank(message = "公司全称不能为空")
    private String fullName;
    @ApiModelProperty("公司地址")
    @NotBlank(message = "公司地址不能为空")
    private String address;
    @ApiModelProperty("业务模式:DEBT_FOR_DEBT-债转诉讼，PROXY-代理诉讼,ASSET_DISPOSAL-资产处置")
    @NotEmpty(message = "业务模式不能为空")
    private List<String> lawsuitMode;
    @ApiModelProperty("受让主体:SELF-本公司，OTHER-其他主体")
    private List<String> assignedSubjectType;
    @ApiModelProperty("受让主体")
    private List<CompanyAssignedSubjectInfoUpdateReq> assignedSubjectInfo;
    @ApiModelProperty("官方电话")
    private String officialTel;
    @ApiModelProperty("对公还款账号")
    private List<CompanyCoprRepmtAccResp> coprRepmtAcc;
}
