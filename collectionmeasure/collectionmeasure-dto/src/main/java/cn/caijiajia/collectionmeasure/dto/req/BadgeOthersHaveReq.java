package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * 未获得徽章墙展示
 */
@Getter
@Setter
public class BadgeOthersHaveReq {

    private static final long serialVersionUID = -997601836188337032L;

    @ApiModelProperty("用户名称")
    private String userName;
    @ApiModelProperty("租户编码")
    private String tenantCode;
    @ApiModelProperty("下级名称")
    private List<String> underlingNames;
    @ApiModelProperty("数量")
    private Integer count;
    @ApiModelProperty("佩戴类型")
    private List<Integer> wearTypes;
}
