package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "StaffRequest", description = "坐席对象请求实体")
public class Staff {

    @NotNull
    @ApiModelProperty("坐席名称")
    private String name;

    @NotNull
    @ApiModelProperty("员工编号")
    private String id;
}
