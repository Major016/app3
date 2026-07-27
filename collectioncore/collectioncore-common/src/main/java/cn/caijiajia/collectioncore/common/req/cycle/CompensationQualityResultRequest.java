package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "compensationQualityResultRequest", description = "质检结果补偿请求实体")
public class CompensationQualityResultRequest {

    @NotNull
    @ApiModelProperty("推送循环质检流水号")
    private String sourceIds;


}
