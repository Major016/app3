package cn.caijiajia.collection.common.resp.record;

import cn.caijiajia.collection.common.serialzer.MobileSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecordInfoResp {

    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("callId")
    private String callId;

    @ApiModelProperty("被叫号码")
    @JSONField(serializeUsing = MobileSerializer.class)
    private String called;

    @ApiModelProperty("设备信息")
    private String device;

    @ApiModelProperty("音频avaya地址信息")
    private String recordUrl;

    @ApiModelProperty("音频s3存储信息")
    private String s3Url;

    @ApiModelProperty("录音时间")
    private Date recordTime;

    @ApiModelProperty("坐席id")
    private String agentId;

    @ApiModelProperty("工号")
    private String userId;

    @ApiModelProperty("call_flag")
    private String callFlag;

    @ApiModelProperty("通话时长")
    private Long duration;

    @ApiModelProperty("音频原始数据id")
    private Integer avayaRecordId;

    @ApiModelProperty("拉取文件时间")
    private Date recordCreatedAt;
}
