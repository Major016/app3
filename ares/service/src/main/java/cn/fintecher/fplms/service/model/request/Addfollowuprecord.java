package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @Author tzl
 * @Date 2021/6/16 14:22
 * @Desc
 */
@Data
public class Addfollowuprecord {

    @ApiModelProperty(value = "电话流水ID，内部业务主键")
    private String callId;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "社会关系")
    private String socialRelation;

    @ApiModelProperty(value = "联系人姓名")
    private String contName;

    @ApiModelProperty(value = "联系人号码")
    private String contPhone;

    @ApiModelProperty(value = "电话码")
    private String phoneCode;

    @ApiModelProperty(value = "承诺金额")
    private double followAmount;

    @ApiModelProperty(value = "下次跟进时间")
    private Date checkTime;

    @ApiModelProperty(value = "催记描述")
    private String followContent;

    @ApiModelProperty(value = "复核时间")
    private Date checkAt;

    @ApiModelProperty(value = "联系人表唯一主键")
    private Long contId;

    @ApiModelProperty(value="0:呼出1:呼入")
    private Integer callType;

    @ApiModelProperty(value="inbound场景id")
    private String inboundCallId;

    //新增"催记内容"
    @ApiModelProperty(value="催记内容")
    private String reminderContent;

    @ApiModelProperty(value="进线原因代码")
    private String inboundReasonId;

    @ApiModelProperty(value="进线原因")
    private String inboundReason;

    @ApiModelProperty(value="客户借款属性")
    private List<FollowupAttributeDTO> attributeList;

    @ApiModelProperty(value="补充催记流水号")
    private String flowId;

    @ApiModelProperty(value="手工输入caseNumber标识")
    private String handInputCaseNumber;

}
