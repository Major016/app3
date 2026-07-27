package cn.fintecher.fplms.service.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
public class QueryRepayApplyRequest {

    @ApiModelProperty("当前页码，从1开始")
    @NotNull(message = "pageNum 不能为空")
    @Min(value = 1, message = "pageNum从1开始")
    private Integer pageNum;

    @ApiModelProperty("每页的记录数")
    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize从1开始")
    private Integer pageSize;

    @ApiModelProperty("查询时间范围起始")
    private Date timeStart;

    @ApiModelProperty("查询时间范围截止")
    private Date timeEnd;

    @ApiModelProperty("uid")
    @NotNull(message = "uid 不能为空")
    private String uid;

    @ApiModelProperty("还款状态list，repayStatus为空时此参数有效")
    private List<String> repayStatusList;

}
