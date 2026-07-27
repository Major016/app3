package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 批量生成结算单
 * @author qiumingli
 */
@Data
public class FinalStatementInfoReq {

    @ApiModelProperty("结算单列表")
    @NotNull
    private List<SettleAccountReq> settleAccountReqList;

    @ApiModelProperty("检验")
    @NotNull
    private Boolean check;

}
