package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "PushQualityOrderRequest", description = "经营计划推送录音质检请求实体")
public class PushQualityOrderRequest {

    @NotNull
    @ApiModelProperty("经营计划的动作流水号")
    private String actionSerial;

    @NotNull
    @ApiModelProperty("经营计划的业务流流水号")
    private String bizSerial;

    @NotNull
    @ApiModelProperty("经营计划的taskId")
    private Integer taskId;

    @NotNull
    @ApiModelProperty("call_id或者奥创通话id")
    private String callId;

    @NotNull
    @ApiModelProperty("genesys或workPhone")
    private String source;

    @NotNull
    @ApiModelProperty("推送循环的会话类型")
    private String sessionType;

    @NotNull
    @ApiModelProperty("录音优先级，[4,9]，默认为6")
    private Integer priority;

    @ApiModelProperty("接口供应商")
    private String bizChannel;

    @ApiModelProperty("自定义参数，key+value")
    private Map<String, String> userDefinedValues = new HashMap<>();
}
