package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/8/10 17:36
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "CancelRequest", description = "智催外呼取消请求实体")
public class AiCallCancelRequest {

    @NotNull
    @ApiModelProperty("外呼流水，全局唯一")
    private String actionSerial;

    @NotNull
    @ApiModelProperty("用户id")
    private String uid;
}
