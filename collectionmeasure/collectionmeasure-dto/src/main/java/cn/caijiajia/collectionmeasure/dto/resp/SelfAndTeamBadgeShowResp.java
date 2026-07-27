package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * TeamBadgeShowResp
 */
@Data
public class SelfAndTeamBadgeShowResp {
    @ApiModelProperty("本人勋章展示列表")
    private List<BadgeShowResp> selfShowResp;

    @ApiModelProperty("团队勋章展示列表")
    private List<BadgeShowResp> teamShowResp;

    @ApiModelProperty("是否最大等于佩戴 true是等于大于，false是不于")
    private Boolean isMaxEqualWear;

    @ApiModelProperty("团队长查询错误")
    private String teamErrorMsg;
}
