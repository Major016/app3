package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 人工发放徽章
 * @author sukailiang
 * @date 2023/09/08
 * description: SupplierAddReq
 */
@Getter
@Setter
public class ManualGrantReq implements Serializable {

    private static final long serialVersionUID = -997601836181337032L;

    @ApiModelProperty("徽章代码")
    private String badgeKey;

    @ApiModelProperty("业务线(租户)")
    private String tenantCode;

    @ApiModelProperty("员工名称")
    private List<String> userNames;

}
