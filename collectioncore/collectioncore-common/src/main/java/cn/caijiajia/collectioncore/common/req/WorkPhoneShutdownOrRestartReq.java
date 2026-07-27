package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "WorkPhoneShutdownOrRestartReq",description = "工作手机关机或重启请求实体")
public class WorkPhoneShutdownOrRestartReq {

    /**
     * 关机或重启流水
     */
    @ApiModelProperty("关机或重启流水")
    @NotBlank(message = "bizId is not blank")
    private String bizId;
    /**
     * 设备号
     */
    @ApiModelProperty("设备号")
    @NotBlank(message = "deviceId is not blank")
    private String deviceId;
    /**
     * 类型
     */
    @ApiModelProperty("类型 SHUTDOWN关机 RESTART重启")
    @NotBlank(message = "type is not blank")
    private String type;
}
