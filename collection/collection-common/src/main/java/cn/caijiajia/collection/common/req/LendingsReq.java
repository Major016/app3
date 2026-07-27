package cn.caijiajia.collection.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * CreateBy: Liurenquan
 * CreateDate: 2018/11/28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(
        description = "派件请求参数"
)
public class LendingsReq {

    @ApiParam(name = "uid", value = "客户uid")
    private String uid;
    @ApiParam(name = "orderStatus", value = "订单状态")
    private List<String> orderStatus;
    @ApiParam(name = "productType", value = "产品类型")
    private String productType;
    @ApiParam(name = "assetType", value = "资产类型")
    private String assetType;
    @ApiParam(name = "bank", value = "放款机构")
    private String bank;
    @ApiParam(name = "bankList", value = "放款机构-多条件查询")
    private List<String> bankList;
    @ApiParam(name = "beginTimestamp", value = "起始日期(毫秒)")
    private Long beginTimestamp;
    @ApiParam(name = "endTimestamp", value = "截止日期(毫秒)")
    private Long endTimestamp;

}
