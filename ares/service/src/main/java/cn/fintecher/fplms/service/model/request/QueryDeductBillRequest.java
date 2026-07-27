package cn.fintecher.fplms.service.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
public class QueryDeductBillRequest {

    @ApiModelProperty("当前页码，从1开始")
    @NotNull(message = "pageNum 不能为空")
    private Integer pageNum;

    @ApiModelProperty("每页的记录数")
    @NotNull(message = "pageSize 不能为空")
    private Integer pageSize;

    @ApiModelProperty("查询时间范围起始")
    private Date timeStart;

    @ApiModelProperty("查询时间范围截止")
    private Date timeEnd;

    @ApiModelProperty("流水号「repayengine生成」")
    private String repayApplyNo;

    @ApiModelProperty("流水号list，repayApplyNo参数为空时有效，有效时分页相关参数无效")
    private List<String> repayApplyNoList;
}
