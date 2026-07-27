package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.Education;
import cn.fintecher.fplms.common.enums.Marital;
import cn.fintecher.fplms.common.enums.PersonalIdType;
import cn.fintecher.fplms.common.enums.Sex;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: jpp
 * @CreateDate: 2021/6/17
 * @Description:
 */
@Data
public class CasePersonalResponse {

    @ApiModelProperty("年龄")
    private String age;

    @ApiModelProperty(value = "民族")
    private String customerNation;

    @ApiModelProperty("学历")
    private String educationDegree;

    @ApiModelProperty(value = "证件号码")
    private String idCard;

    @ApiModelProperty(value = "学历")
    private Education education;

    @ApiModelProperty(value = "婚姻状况")
    private String marital;

    @ApiModelProperty("证件地址")
    private String idCardAddress;

    @ApiModelProperty("所属城市")
    private String customerCity;

    @ApiModelProperty("公司名称")
    private String companyName;

    @ApiModelProperty("审核通过时间")
    private String verifyTime;

    @ApiModelProperty("默认扣款卡银行")
    private String bankName;

    @ApiModelProperty("默认扣款卡号")
    private String cardNo;

    @ApiModelProperty("最近一次登录app时间")
    private String appTime;

    @ApiModelProperty("最近LBS地址")
    private String lbs;

    @ApiModelProperty("邮箱")
    private String email;

}
