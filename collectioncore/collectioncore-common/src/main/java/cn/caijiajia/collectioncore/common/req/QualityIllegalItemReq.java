package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wdy
 * @date 2022-06-24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityIllegalItemReq {

    @ApiModelProperty("违规项代码")
    private String illegalItemCode;
}
