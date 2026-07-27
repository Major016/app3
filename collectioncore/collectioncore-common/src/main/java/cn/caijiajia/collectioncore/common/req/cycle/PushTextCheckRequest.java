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
 * @date 2022/04/13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "PushTextCheckRequest", description = "经营计划推送文本质检请求实体")
public class PushTextCheckRequest {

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
    @ApiModelProperty("文本会话id")
    private Integer textId;

    @NotNull
    @ApiModelProperty("文本类型")
    private String textType;

    @NotNull
    @ApiModelProperty("推送循环的会话类型")
    private String sessionType;

    @ApiModelProperty("接口供应商")
    private String bizChannel;

    @ApiModelProperty("自定义参数，key+value")
    private Map<String, String> userDefinedValues = new HashMap<>();
}
