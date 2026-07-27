package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.Education;
import cn.fintecher.fplms.common.enums.Marital;
import cn.fintecher.fplms.common.enums.PersonalIdType;
import cn.fintecher.fplms.common.enums.Sex;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: qijigui
 * @CreateDate: 2019/3/18 11:47
 * @Description:
 */
@Data
public class PersonalResponse extends PersonalBaseResponse {

    @ApiModelProperty("英文名")
    private String englishName;

    @ApiModelProperty(value = "性别")
    private Sex sex;

    @ApiModelProperty("国籍")
    private String nationality;

    @ApiModelProperty("生日")
    private Date birthday;

    @ApiModelProperty(value = "证件类型")
    private PersonalIdType idType;

    @ApiModelProperty(value = "证件号码")
    private String idCard;

    @ApiModelProperty(value = "学历")
    private Education education;

    @ApiModelProperty("客户等级")
    private String personalRank;

    @ApiModelProperty(value = "婚姻状况")
    private Marital marital;

    @ApiModelProperty("单位名称")
    private String companyName;

    @ApiModelProperty("家庭地址所在城市")
    private String homeAddressCity;

    @ApiModelProperty("毕业院校")
    private String graduateSchool;

    @ApiModelProperty("入学时间")
    private Date enrollmentTime;

    @ApiModelProperty("毕业时间")
    private Date graduationTime;

    @ApiModelProperty("收入")
    private String income;

    @ApiModelProperty(value = "联系人姓名")
    private String contName;

    @ApiModelProperty("联系人单位名称")
    private String contCompanyName;

    @ApiModelProperty("邮箱")
    private String email;

}
