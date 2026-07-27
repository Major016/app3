package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "PerformBaseInfoBatchDeleteReq", description = "绩效base批量删除")
public class PerformBaseInfoBatchDeleteReq {

    @ApiModelProperty("id")
    @NotNull(message = "id不能为空")
    private List<Long> ids;

}
