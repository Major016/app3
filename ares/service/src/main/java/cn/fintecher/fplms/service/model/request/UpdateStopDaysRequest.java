package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.Date;
import java.util.List;

@Data
public class UpdateStopDaysRequest {

    @ApiModelProperty("主键列表")
    @NotEmpty(message = "id不能为空")
    private List<Long> idList;

    @ApiModelProperty("停催类型")
    @NotBlank(message = "停催类型不能为空")
    private String applyCategory;

    @ApiModelProperty("停催原因")
    @NotBlank(message = "停催原因不能为空")
    private String applyReason;

    @ApiModelProperty("停催天数")
    @Max(value = 365,message = "停催天数最大值为365")
    private Integer stopCollectionDays;

    @ApiModelProperty("永久停催")
    private Boolean forever;

    @ApiModelProperty("备注")
    private String remark;

    private Date stopEndDate;
}
