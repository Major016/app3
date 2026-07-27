package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 勋章试跑结果查询参数
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/24 15:34
 */
@Data
public class BadgeTrialResultQueryReq extends PageRequest {

    private static final long serialVersionUID = -997600836188337032L;

    @ApiModelProperty("勋章code")
    @NotNull(message = "勋章code不能为空")
    private String badgeKey;

    @ApiModelProperty("试跑任务编号")
    private String taskId;

    @ApiModelProperty("用户名")
    private String userName;
}
