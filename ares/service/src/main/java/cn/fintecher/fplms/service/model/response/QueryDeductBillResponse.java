package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class QueryDeductBillResponse {

    @ApiModelProperty("当前页码，从1开始")
    private Integer page = 1;

    @ApiModelProperty("分页大小，0表示不分页")
    private Integer pageSize = 20;

    @ApiModelProperty("页码总数")
    private Integer pageCount = 0;

    @ApiModelProperty("记录总数")
    private Long recordCount;

    @ApiModelProperty("是否还有下一页")
    private Boolean hasMore;

    private List<DeductBillInfoResponse> repayApplyVoList;

}
