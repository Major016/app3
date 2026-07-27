package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CallType;
import cn.fintecher.fplms.common.enums.PhoneStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 电话录音查询列表Response
 * @Date 2018/9/29
 */
@Data
public class CaseTelRecordResponse {

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty("催收对象")
    private String relationship;

    @ApiModelProperty(value = "姓名")
    private String targetName;

    @ApiModelProperty(value = "联系电话")
    private String targetPhone;

    @ApiModelProperty(value = "电话状态/电话码")
    private PhoneStatus phoneStatus;

    @ApiModelProperty(value = "行动备注")
    private String remark;

    @ApiModelProperty(value = "电话录音外部ID")
    private String recordOutId;

    @ApiModelProperty(value = "电话录音外部URL")
    private String recordOutUrl;

    @ApiModelProperty(value = "录音开始时间/通话时间")
    private Date recordStartTime;

    @ApiModelProperty(value = "通话时长，单位：秒")
    private Integer callDuration;

    @ApiModelProperty(value = "呼叫类型")
    private CallType callType;

    @ApiModelProperty("操作时间")
    private Date createTime;
}
