package cn.fintecher.fplms.common.model.response;

import cn.fintecher.fplms.common.enums.Education;
import cn.fintecher.fplms.common.enums.Marital;
import cn.fintecher.fplms.common.enums.PersonalIdType;
import cn.fintecher.fplms.common.enums.Sex;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author
 */
@Data
public class PersonalInfoResponse {

    @ApiModelProperty(value = "客户ID")
    private Long id;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "学历")
    private Education education;

    @ApiModelProperty(value = "婚姻状况")
    private Marital marital;

    @ApiModelProperty(value = "手机号码")
    private String mobileNo;

    @ApiModelProperty(value = "邮件地址")
    private String personalEmail;

    @ApiModelProperty(value = "证件类型")
    private PersonalIdType idType;

    @ApiModelProperty(value = "证件号码")
    private String idCard;

    @ApiModelProperty(value = "发证机关")
    private String idLicence;

    @ApiModelProperty(value = "证件到期日期")
    private Date idCardExpirationDate;

    @ApiModelProperty(value = "身份证地址")
    private String idCardAddress;

    @ApiModelProperty(value = "家庭地址")
    private String houseAddress;

    @ApiModelProperty(value = "居住地址")
    private String localAddress;

    @ApiModelProperty(value = "家庭座机")
    private String localPhone;

    @ApiModelProperty(value = "现居住迁入时间")
    private Date currentLocalDate;

    @ApiModelProperty(value = "居住房屋所有权")
    private String localHomePower;

    @ApiModelProperty(value = "单位名称")
    private String companyName;

    @ApiModelProperty("单位地址")
    private String address;

    @ApiModelProperty("单位电话")
    private String phone;

    @ApiModelProperty(value = "驾照号码")
    private String licenseNo;

    @ApiModelProperty(value = "车牌号")
    private String carNo;

    @ApiModelProperty(value = "年龄")
    private Integer age;

    @ApiModelProperty(value = "性别")
    private Sex sex;

    @ApiModelProperty(value = "国家")
    private String nationality;

















}
