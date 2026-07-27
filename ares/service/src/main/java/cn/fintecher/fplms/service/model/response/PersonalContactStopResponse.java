package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ApplyType;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 电催案件结清案件查询Response
 * @Date 2018/9/27
 */
@Data
public class PersonalContactStopResponse  {

    private Long id;

    @ApiModelProperty(notes = "联系人表ID")
    private long contId;

    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @ApiModelProperty(notes = "客户姓名")
    private String customerName;

    @ApiModelProperty(notes = "用户id（数禾）")
    private String uid;

    @ApiModelProperty(notes = "联系人姓名")
    private String contName;

    @ApiModelProperty(notes = "联系信息值")
    private String contValue;

    @ApiModelProperty(notes = "社会关系")
    private String socialRelation;

    @ApiModelProperty("停催电话时间")
    private Date stopPhoneDate;

    @ApiModelProperty("停催电话到期时间")
    private Date stopPhoneDueDate;

    @ApiModelProperty("停催短信时间")
    private Date stopSmsDate;

    @ApiModelProperty("停催短信到期时间")
    private Date stopSmsDueDate;

    @ApiModelProperty(notes = "短信停催原因")
    private String stopSmsReason;
    @ApiModelProperty(notes = "电话停催原因")
    private String stopPhoneReason;
    @ApiModelProperty(notes = "短信申请人")
    private String smsApplyRealName;
    /*@ApiModelProperty("短信申请人Id")
    private Long smsApplyId;*/
    @ApiModelProperty(notes = "电话申请人")
    private String phoneApplyRealName;
    /*@ApiModelProperty("电话申请人Id")
    private Long phoneApplyId;*/
    @ApiModelProperty(notes = "短信状态")
    @Enumerated(EnumType.STRING)
    private ApplyType smsStatus;
    @ApiModelProperty(notes = "电话状态")
    @Enumerated(EnumType.STRING)
    private ApplyType phoneStatus;
    @ApiModelProperty(notes = "短信停催备注")
    private String stopSmsRemark;
    @ApiModelProperty(notes = "电话停催备注")
    private String stopPhoneRemark;



    @ApiModelProperty(notes = "申请人")
    private String applyRealName;
    @ApiModelProperty(notes = "解除申请人")
    private String removeRealName;
    @ApiModelProperty(notes = "停催原因")
    private String stopReason;
    @ApiModelProperty(notes = "电话号码")
    private String phone;
    @ApiModelProperty("停催开始")
    private Date stopDate;

    @ApiModelProperty("停催到期")
    private Date stopDueDate;

    @ApiModelProperty("停催解除")
    private Date removeTime;

    @ApiModelProperty("停催状态")
    private String stopStatus;

    @ApiModelProperty("到期天数")
    private Long dueDays;

}
