package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "PerformBaseInfoListReq", description = "绩效base列表查询")
public class PerformBaseInfoListReq extends PageRequest{

    private static final long serialVersionUID = 7870142395743284443L;

    @ApiModelProperty("难度系数")
    private Integer difficultyDegree;

    @ApiModelProperty("队列名称")
    private List<String> queueName;

    @ApiModelProperty("业务线")
    private String tenantCode;

}
