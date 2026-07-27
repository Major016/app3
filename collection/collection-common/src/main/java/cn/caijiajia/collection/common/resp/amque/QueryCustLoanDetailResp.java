package cn.caijiajia.collection.common.resp.amque;

import cn.caijiajia.collection.common.bo.amque.QueryCustLoanDetailBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryCustLoanDetailResp {

    /**
     * 总记录数
     */
    @ApiModelProperty("总记录数")
    private Long recordTotalCount;

    @ApiModelProperty("每页条数")
    private Integer pageSize;

    @ApiModelProperty("订单数据")
    private List<QueryCustLoanDetailBo> infoList;

}
