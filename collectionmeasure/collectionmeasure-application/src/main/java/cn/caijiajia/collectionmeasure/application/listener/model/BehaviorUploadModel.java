package cn.caijiajia.collectionmeasure.application.listener.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BehaviorUploadModel {

    @ApiModelProperty("处理日期")
    private Date dealDate;

    @ApiModelProperty("员工号")
    private String employeeNo;

    @ApiModelProperty("处理类型")
    private String dealType;

    @ApiModelProperty("计算类型")
    private String countType;

    @ApiModelProperty("数值")
    private BigDecimal amount;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("业务线")
    private String tenantCode;

}
