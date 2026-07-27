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
 * @date 2021/11/16 17:12
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "InputItemRequest", description = "输入项请求实体")
public class InputItemRequest {

    @NotNull
    @ApiModelProperty("输入项uid")
    private String uid;

}
