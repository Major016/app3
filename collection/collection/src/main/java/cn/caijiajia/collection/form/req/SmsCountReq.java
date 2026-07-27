package cn.caijiajia.collection.form.req;

import cn.caijiajia.collection.common.constant.TimeRange;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.temporal.ChronoUnit;

/**
 * 短信统计请求
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "SmsCountReq", description = "短信统计请求")
public class SmsCountReq implements Serializable {
    private static final long serialVersionUID = -8439512884307996698L;
    @ApiModelProperty("用户Id")
    @NotNull(message = "userId不为空")
    private Long userId;
    @ApiModelProperty("短信通道")
    @NotBlank(message = "channel不为空")
    private String channel;
    @ApiModelProperty("时间范围")
    @NotNull(message = "时间范围不为空")
    private TimeRange timeRange;
    @ApiModelProperty("时间单位")
    private ChronoUnit timeUnit;
    @ApiModelProperty("时间单位值")
    private Integer time;
}
