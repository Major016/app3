package cn.caijiajia.aresplus.dto.resp.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * ViolationResultResponse
 */
@Data
public class ViolationResultResponse {

    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("等级")
    private String level;

    @ApiModelProperty("次数")
    private String maxCnt;

    @ApiModelProperty("违规项")
    private String finalWgxName;

    @ApiModelProperty("等级描述")
    private String levelDesc;
}
