package cn.caijiajia.aresplus.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * CollectionAchieveListReq
 */
@Data
public class CollectionAchieveListReq {
    private static final long serialVersionUID = 4612850187458145070L;

    @ApiModelProperty("caseNumber集合")
    @NotEmpty(message = "caseNumber集合不能为空")
    private List<String> caseNumbers;
}
