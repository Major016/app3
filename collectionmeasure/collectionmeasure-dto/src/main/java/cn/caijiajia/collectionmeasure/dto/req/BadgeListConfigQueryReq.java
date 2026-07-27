package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 勋章新增或者修改req
 * @author sukailiang
 * @date 2023/09/08
 * description: SupplierAddReq
 */
@Getter
@Setter
public class BadgeListConfigQueryReq extends PageRequest{

    private static final long serialVersionUID = -997600836188337042L;

    @ApiModelProperty("徽章代码")
    private String badgeKey;

    @ApiModelProperty("徽章名称")
    private String badgeName;

    @ApiModelProperty("徽章展示名称")
    private String badgeShowName;

    @ApiModelProperty("徽章类型")
    private Integer badgeType;

    @ApiModelProperty("发放方式")
    private Integer issueType;

    @ApiModelProperty("状态")
    private List<Integer> statuses;

    @ApiModelProperty("业务线(租户)")
    private List<String> tenantCodes;
}
