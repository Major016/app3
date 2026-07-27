package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * SelfBadgeShowResp
 */
@Data
public class SelfBadgeShowResp {
    @ApiModelProperty("本人勋章展示列表")
    private List<BadgeShowResp> selfShowResp;

    @ApiModelProperty("是否大于等于最大佩戴 true是大于等于，false是小于")
    private Boolean isMaxEqualWear;

}
