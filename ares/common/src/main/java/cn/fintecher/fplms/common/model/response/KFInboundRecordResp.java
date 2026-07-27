package cn.fintecher.fplms.common.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KFInboundRecordResp {

    @ApiModelProperty("会话id")
    private String sessionId;

    @ApiModelProperty("沟通渠道")
    private String channel;

    @ApiModelProperty("来源")
    private String source;

    @ApiModelProperty("机器人类型")
    private String robotPartner;

    @ApiModelProperty("呼入呼出逻辑")
    private String direction;

    @ApiModelProperty("客户姓名")
    private String userName;

    @ApiModelProperty("来电号码")
    private String mobile;

    @ApiModelProperty("通话开始时间")
    private Date callStartTime;

    @ApiModelProperty("通话结束时间")
    private Date callEndTime;

    @ApiModelProperty("完成时间")
    private Date completeTime;

    @ApiModelProperty("是否接通")
    private Boolean isConnected;

    @ApiModelProperty("满意度")
    private Double satisfaction;

    @ApiModelProperty("服务类型")
    private String serviceType;

    @ApiModelProperty("小结详情")
    private String evaluation;

    @ApiModelProperty("创建者")
    private String creator;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("是否营销")
    private Boolean isMarketing;

    @ApiModelProperty("是否转接")
    private Boolean isTransfering;

    @ApiModelProperty("是否核身")
    private Boolean isVerification;

    @ApiModelProperty("是否疫情")
    private Boolean isEpidemic;

    @ApiModelProperty("是否抱怨升级")
    private Boolean isComplain;





}
