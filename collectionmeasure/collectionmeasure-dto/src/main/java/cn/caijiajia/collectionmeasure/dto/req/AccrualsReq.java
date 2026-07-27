package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 批量生成对账单pojo
 * @author qiumingli
 */
@Data
public class AccrualsReq {

    @ApiModelProperty("对账单编号列表")
    @NotNull
    private List<AccrualReq> accruals;

    @ApiModelProperty("是否检查")
    @NotNull
    private Boolean check;
}
