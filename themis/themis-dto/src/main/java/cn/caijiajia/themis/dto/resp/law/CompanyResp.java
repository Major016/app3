package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * CompanyResp
 *
 * @author shijianpeng
 */
@ApiModel(value = "CompanyResp", description = "公司详情响应")
@Data
public class CompanyResp implements Serializable {
    private static final long serialVersionUID = -1890367965403251887L;
    @ApiModelProperty("组织机构")
    private List<String> dept;
    @ApiModelProperty("公司简称")
    private String shortName;
    @ApiModelProperty("公司代码")
    private String companyCode;
    @ApiModelProperty("公司类型")
    private String type;
    @ApiModelProperty("统一社会信用代码")
    private String socialCreditCode;
    @ApiModelProperty("法人代表")
    private String legalRepresentative;
    @ApiModelProperty("公司全称")
    private String fullName;
    @ApiModelProperty("开始作业时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date startWork;
    @ApiModelProperty("状态")
    private String status;
    @ApiModelProperty("公司地址")
    private String address;
    @ApiModelProperty("联系人姓名")
    private String contactName;
    @ApiModelProperty("联系人电话")
    private String contactPhone;
    @ApiModelProperty("联系人邮箱")
    private String contactEmail;
    @ApiModelProperty("业务模式")
    private List<String> lawsuitMode;
    @ApiModelProperty("受让主体类型")
    private List<String> assignedSubjectType;
    @ApiModelProperty("受让主体")
    private List<CompanyAssignedSubjectSimpleInfoResp> assignedSubjectInfo;
    @ApiModelProperty("官方电话")
    private String officialTel;
    @ApiModelProperty("对公还款账号")
    private List<CompanyCoprRepmtAccResp> coprRepmtAcc;


}
