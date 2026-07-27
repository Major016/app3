package cn.caijiajia.collection.bo.colcrm;
import cn.caijiajia.payment.common.resp.paging.BasePagingResultResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;

@ApiModel("签约记录响应")
public class SignLogResp extends BasePagingResultResp {
    @ApiModelProperty("签约记录列表")
    private List<SignLogBo> records;
}

