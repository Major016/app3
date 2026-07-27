package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author wdy
 * @date 2022-02-21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityOrderReq{

    @ApiModelProperty(value = "业务场景集合",required = true)
    @NotNull(message = "业务场景集合不能为空")
    List<String> bizSceneCode;
}
