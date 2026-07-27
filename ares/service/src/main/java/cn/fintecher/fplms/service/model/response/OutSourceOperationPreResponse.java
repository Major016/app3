package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2022/3/30 23:40
 */
@Data
public class OutSourceOperationPreResponse {

    @ApiModelProperty("被操作的案件数")
    private Integer count;

    @ApiModelProperty("全量留案的最小操作时间")
    private String leaveDueDate;

    @ApiModelProperty("预操作提醒")
    private String msg;
}
