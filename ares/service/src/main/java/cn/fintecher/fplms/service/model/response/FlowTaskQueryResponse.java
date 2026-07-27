package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 审批流查询结果Response
 * @Date 2018/10/18
 */
@Data
public class FlowTaskQueryResponse {

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "任务名称")
    private String taskName;

    @ApiModelProperty(value = "任务类型")
    private ApplyCategory applyCategory;

    @ApiModelProperty(value = "状态")
    private CommonState commonState;

    @ApiModelProperty(value = "操作时间")
    private Date updatedAt;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorRealName;
}
