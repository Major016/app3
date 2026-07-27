package cn.caijiajia.collectioncore.domain.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * AI陪练机器人话务回调实体
 *
 * @author sukailiang
 * @date 2025/11/04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallRecordCallBackBo {

    @ApiModelProperty(value = "通话流水号")
    private String callNo;

    @ApiModelProperty(value = "租户")
    private String tenant;

    @ApiModelProperty(value = "呼叫状态")
    private String callStatus;

    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    @ApiModelProperty(value = "录音OSS桶")
    private String callRecordOssBucket;

    @ApiModelProperty(value = "录音文件")
    private String callRecordFile;

    @ApiModelProperty(value = "呼叫中心callUUid")
    private String callcenterCallUuid;

    @ApiModelProperty(value = "呼叫号码")
    private String callNumber;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorName;

    @ApiModelProperty(value = "通话时长")
    private Integer duration;

    @ApiModelProperty(value = "AI会话ID")
    private Long aiSessionId;

    @ApiModelProperty(value = "陪练员工姓名")
    private String trainPartnerName;

    @ApiModelProperty(value = "陪练员工编号")
    private String trainPartnerCode;

    @ApiModelProperty(value = "OSS账号")
    private String ossAccount;

    @ApiModelProperty(value = "焦点信息")
    private String focusInfo;

    @ApiModelProperty(value = "任务记录编号")
    private String taskRecordNo;

    @ApiModelProperty(value = "业务线")
    private String businessLine;

    @ApiModelProperty(value = "业务类型")
    private String businessType;

    @ApiModelProperty(value = "用户ID")
    private String uid;

    @ApiModelProperty(value = "测试标识")
    private Integer test;
}
