package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 我的已佩戴的勋章
 */
@Data
public class MyAdornBadgeResp {


    @ApiModelProperty("勋章码")
    private String badgeKey;

    @ApiModelProperty("勋章展示名称")
    private String badgeShowName;

    @ApiModelProperty("勋章图标")
    private String badgeIconUrl;
}
