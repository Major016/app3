package cn.caijiajia.collectioncore.domain.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI陪练机器人录音回调实体
 *
 * @author sukailiang
 * @date 2025/11/04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiCallAudioCallbackBo {

    @ApiModelProperty(value = "通话流水号")
    private String callNo;

    @ApiModelProperty(value = "任务记录编号")
    private String taskRecordNo;

    @ApiModelProperty(value = "用户ID")
    private String uid;

    @ApiModelProperty(value = "OSS账号")
    private String ossAccount;

    @ApiModelProperty(value = "录音OSS桶")
    private String callRecordOssBucket;

    @ApiModelProperty(value = "录音文件")
    private String callRecordFile;

    @ApiModelProperty(value = "呼叫中心callUUid")
    private String callcenterCallUuid;
}
