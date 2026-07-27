package cn.caijiajia.collectionengine.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 工作手机短信动作
 * @create 2020-04-08 16:03
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SendWorkPhoneSmsActionReq {

    @ApiModelProperty("taskId")
    private String taskId;

    @ApiModelProperty("业务流流水号")
    private String bizSerial;

    @ApiModelProperty("动作执行流水号")
    private String actionSerial;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("设备id")
    private String deviceId;

    @ApiModelProperty("模版code")
    private String templateCode;

    @ApiModelProperty("卡槽，1或2")
    private Integer simSlot;

}
