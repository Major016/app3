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
@ApiModel(value = "PerformBaseInfoBatchAddReq", description = "绩效base批量新增")
public class PerformBaseInfoBatchAddReq {

    @ApiModelProperty("队列名称")
    @NotNull(message = "队列名称不能为空")
    private List<String> queueNames;

    @ApiModelProperty("难度系数")
    @NotNull(message = "难度系数不能位空")
    private Integer difficultyDegree;

    @ApiModelProperty("城市基数")
    @NotNull(message = "城市基数不能为空")
    private List<CityBaseReq> cityBases;

    @ApiModelProperty("业务线")
    @NotNull(message = "业务线不能为空")
    private String tenantCode;

}
