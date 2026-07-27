package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * The type Company assigned subject info resp.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/13
 */
@Data
@ApiModel(value = "CompanyAssignedSubjectInfoResp",description = "查询公司受让主体响应实体")
public class CompanyAssignedSubjectInfoResp {
    private Long id;

    @ApiModelProperty("公司code")
    private String companyCode;

    @ApiModelProperty("受让主体公司全称")
    private String fullName;

    @ApiModelProperty("受让主体统一社会信用代码")
    private String socialCreditCode;

    @ApiModelProperty("受让主体法人代表")
    private String legalRepresentative;

    @ApiModelProperty("受让主体公司地址")
    private String address;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
}
