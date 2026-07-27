package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * CompanyAssignedSubjectInfoUpdateReq
 *
 * @author shijianpeng
 */
@ApiModel(value = "CompanyAssignedSubjectInfoUpdateReq", description = "案件池查询请求")
@Data
public class CompanyAssignedSubjectInfoUpdateReq implements Serializable {
    private static final long serialVersionUID = 7945737411514193032L;
    @ApiModelProperty("公司全称")
    @NotBlank(message = "公司全称不能为空")
    private String fullName;
    @ApiModelProperty("统一社会信用代码")
    @NotBlank(message = "统一社会信用代码不能为空")
    private String socialCreditCode;
    @ApiModelProperty("法人代表")
    @NotBlank(message = "法人代表不能为空")
    private String legalRepresentative;
    @ApiModelProperty("公司地址")
    @NotBlank(message = "公司地址不能为空")
    private String address;
}
