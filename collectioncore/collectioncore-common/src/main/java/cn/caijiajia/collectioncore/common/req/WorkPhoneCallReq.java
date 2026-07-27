package cn.caijiajia.collectioncore.common.req;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "WorkPhoneCallReq",description = "工作手机拨打电话请求实体")
public class WorkPhoneCallReq {

    /**
     * 电话流水
     */
    @ApiModelProperty("电话流水")
    @NotBlank(message = "callId is not blank")
    private String callId;

    /**
     * 被叫号码
     */
    @ApiModelProperty("被叫号码")
    @NotBlank(message = "phone is not blank")
    private String phone;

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
     * 供应商
     */
    @ApiModelProperty("供应商")
    @NotBlank(message = "channel is not blank")
    private String channel;

    /**
     * 租户（不传默认贷后）
     */
    @ApiModelProperty("租户")
    private String tenant;

    /**
     * 密钥（不传默认使用网关配置密钥）
     */
    @ApiModelProperty("密钥")
    private String appSecret;

    /**
     * 用户名（不传默认使用网关配置用户名）
     */
    @ApiModelProperty("用户名")
    private String accountName;

    /**
     * 卡槽 (1/2)
     */
    @ApiModelProperty("卡槽")
    private Integer simSlot;
}
