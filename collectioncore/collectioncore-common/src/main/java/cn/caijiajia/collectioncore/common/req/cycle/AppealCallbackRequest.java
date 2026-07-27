package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/05/05
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AppealCallbackRequest", description = "申诉回调结果实体")
public class AppealCallbackRequest {

    @NotNull(message = "回调类型不能为空")
    @ApiModelProperty("回调的类型")
    private String event_type;

    @NotNull(message = "回调发起时间不能为空")
    @ApiModelProperty("回调发起时间")
    private String create_time;

    @NotNull(message = "回调描述不能为空")
    @ApiModelProperty("回调的描述:申诉单状态更新")
    private String summary;

    @Valid
    @NotNull(message = "data不能为空")
    @ApiModelProperty("回调data实体")
    private AppealCallbackDataRequest data;

}
