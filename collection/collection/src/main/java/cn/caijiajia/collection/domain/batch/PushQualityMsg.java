package cn.caijiajia.collection.domain.batch;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushQualityMsg {

    @ApiModelProperty("callid")
    private String callId;

    @ApiModelProperty("生产者应用")
    private String applicationName;

    @ApiModelProperty("录音来源")
    private String source;

    @ApiModelProperty("录音在厂商的存储地址")
    private String recordHttpUrl;

    @ApiModelProperty("oss录音地址")
    private String ossUrl;

    @ApiModelProperty("桶名称")
    private String bucketName;

    @ApiModelProperty("录音下载状态回调，不为空时回调告知消息发送方录音下载情况")
    private String callBackUrl;

    @ApiModelProperty("作业类型")
    private String jobType;

    @ApiModelProperty("呼叫类型")
    private String callType;

    @ApiModelProperty("tenant")
    private String tenant;

    @ApiModelProperty("更多信息")
    private MoreInformation moreInformation;




}
