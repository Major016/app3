package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.PhoneStatus;
import cn.fintecher.fplms.common.enums.Relationship;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author: qijigui
 * @CreateDate: 2019/3/15 11:17
 * @Description:
 */
@Data
public class PersonalContactResponse {

    @ApiModelProperty("联系人姓名")
    private String contName;

    @ApiModelProperty("关系")
    private Relationship relation;

    @ApiModelProperty("客户Id")
    private Long personalId;

    @ApiModelProperty("案件id")
    private Long caseId;

    @ApiModelProperty("申请号")
    private String caseNumber;

    @ApiModelProperty("欠款金额")
    private BigDecimal overdueAmount;

    @ApiModelProperty("客户姓名")
    private String personalName;

    @ApiModelProperty("身份证号")
    private String idCard;

    @ApiModelProperty("逾期天数")
    private Integer overdueDays;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("状态")
    private PhoneStatus phoneStatus;

    @ApiModelProperty("联系人id")
    private Long id;

    @ApiModelProperty("邮箱")
    private String contEmail;
}
