package cn.caijiajia.collection.common.resp.outsource;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OutsourceCustomerResp {

    @ApiModelProperty("总记录数")
    private Long recordTotalCount;

    @ApiModelProperty("每页条数")
    private Integer pages;

    @ApiModelProperty("批次数据")
    private List<OutsourceCustomerDetailResp> infoList;
}
