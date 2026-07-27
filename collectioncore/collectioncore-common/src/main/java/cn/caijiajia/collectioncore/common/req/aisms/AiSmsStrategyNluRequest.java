package cn.caijiajia.collectioncore.common.req.aisms;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 交互式短信Nlu查询请求类
 * @author pengfeng
 * @version 1.0
 * @date 2024/5/20 15:47
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiSmsStrategyNluRequest", description = "交互式短信Nlu查询请求类")
public class AiSmsStrategyNluRequest {

    @NotEmpty(message = "租户列表不能为空")
    @ApiModelProperty("租户列表")
    private List<String> tenentList;

}
