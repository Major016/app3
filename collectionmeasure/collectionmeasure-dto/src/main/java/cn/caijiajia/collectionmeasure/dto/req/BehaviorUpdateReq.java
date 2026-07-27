package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BehaviorUpdateReq {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("处理日期")
    @NotNull
    private Date dealDate;

    @ApiModelProperty("员工号")
    @NotNull
    private String employeeNo;

    @ApiModelProperty("处理类型")
    @NotNull
    private String dealType;

    @ApiModelProperty("计算类型")
    @NotNull
    private String countType;

    @ApiModelProperty("数值")
    @NotNull
    private BigDecimal amount;

    @ApiModelProperty("备注")
    @NotNull
    private String remark;

    @ApiModelProperty("业务线")
    @NotNull(message = "业务线不能为空")
    private String tenantCode;

}
