package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "WorkPhoneCallReq",description = "工作手机拨打电话请求实体")
public class WorkPhoneMsgReq {

    /**
     * 短信流水
     */
    @ApiModelProperty("电话流水")
    @NotBlank(message = "callId is not blank")
    private String msgId;

    /**
     * 短信内容
     */
    @ApiModelProperty("短信内容")
    @NotBlank(message = "msgContent is not blank")
    private String msgContent;

    /**
     * 发送号码
     */
    @ApiModelProperty("发送号码")
    private List<String> phones;

    /**
     * 用户uid
     */
    @ApiModelProperty("用户uid")
    @NotBlank(message = "uid is not blank")
    private String uid;

    /**
     * 设备id
     */
    @ApiModelProperty("设备id")
    @NotBlank(message = "deviceId is not blank")
    private String deviceId;

    /**
     * SIM卡槽:1-卡槽1,2-卡槽2
     */
    @ApiModelProperty("SIM卡槽")
    private Integer simSlot;
}
