package cn.caijiajia.themis.dto.resp.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * CompanyAssignedSubjectSimpleInfoResp
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "CompanyAssignedSubjectSimpleInfoResp", description = "查询公司受让主体响应实体")
public class CompanyAssignedSubjectSimpleInfoResp {
    @ApiModelProperty("受让主体公司全称")
    private String fullName;
    @ApiModelProperty("受让主体统一社会信用代码")
    private String socialCreditCode;
    @ApiModelProperty("受让主体法人代表")
    private String legalRepresentative;
    @ApiModelProperty("受让主体公司地址")
    private String address;
}
