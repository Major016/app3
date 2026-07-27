package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class QueryHistoryResponse {

    @ApiModelProperty("查询分页条数")
    private Integer pages;

    @ApiModelProperty("查询分页页数")
    private Integer pageNo;

    @ApiModelProperty("返回数据")
    private List<CollectionHistory> data;

    @ApiModelProperty("总数据条数")
    private Integer totalPageSizes;
}
