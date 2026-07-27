package cn.caijiajia.collectionmeasure.dto.req;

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
@ApiModel(value = "PerformBaseInfoDetailsReq", description = "绩效base详情查询")
public class PerformBaseInfoDetailsReq {

    private static final long serialVersionUID = 7870142395743284443L;

    @ApiModelProperty("难度系数")
    @NotNull(message = "id不能为空")
    private Long id;

}
