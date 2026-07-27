package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * CompanyListResp
 *
 * @author shijianpeng
 */
@ApiModel(value = "CompanyListResp", description = "公司列表响应")
@Data
public class CompanyListResp implements Serializable {
    private static final long serialVersionUID = -5711730447621901011L;
    @ApiModelProperty("公司全称")
    private String fullName;
    @ApiModelProperty("公司简称")
    private String shortName;
    @ApiModelProperty("公司Code")
    private String companyCode;
    @ApiModelProperty("公司类型")
    private String type;
    @ApiModelProperty("联系人姓名")
    private String contactName;
    @ApiModelProperty("联系人电话")
    private String contactPhone;
    @ApiModelProperty("联系人邮箱")
    private String contactEmail;
    @ApiModelProperty("状态")
    private String status;
    @ApiModelProperty("创建人")
    private String createdBy;
    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @ApiModelProperty("更新人")
    private String updatedBy;
    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
}
