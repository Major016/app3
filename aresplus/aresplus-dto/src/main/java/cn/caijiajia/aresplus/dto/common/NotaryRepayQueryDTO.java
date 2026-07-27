package cn.caijiajia.aresplus.dto.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotaryRepayQueryDTO{

    @ApiModelProperty("查询次数")
    private Integer queryCount = 5;

    @ApiModelProperty("每次查询数量")
    private Integer pageSize = 500;


}