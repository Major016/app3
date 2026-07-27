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
@ApiModel(value = "PerformBaseInfoBatchUpdateReq", description = "绩效base批量修改")
public class PerformBaseInfoBatchUpdateReq {

    @ApiModelProperty("id")
    @NotNull(message = "id不能为空")
    private List<Long> ids;

    @ApiModelProperty("难度系数")
    private Integer difficultyDegree;

    @ApiModelProperty("城市基数")
    private List<CityBaseReq> cityBases;

}
