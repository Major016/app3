package cn.caijiajia.collectioncore.domain.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 工作手机录音消息实体
 * @author sukailiang
 * @date 2025/06/18
 * description: 工作手机录音消息实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkPhoneAudioResultMsg {

    @ApiModelProperty(value = "话务唯一流水")
    private String callId;

    @ApiModelProperty(value = "奥创唯一流水")
    private String taskId;

    @ApiModelProperty(value = "桶名称")
    private String bucketName;

    @ApiModelProperty(value = "桶地址")
    private String ossUrl;

    @ApiModelProperty(value = "用户uid")
    private String uid;

    @ApiModelProperty(value = "呼叫类型")
    private Integer callType;
}
