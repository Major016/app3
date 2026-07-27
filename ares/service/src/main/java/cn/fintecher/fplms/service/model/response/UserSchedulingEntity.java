package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
@Data
public class UserSchedulingEntity {

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("排班日期")
    private String schedulingDate ;

    @ApiModelProperty("是否参与分案")
    private String partScheduling;

    @ApiModelProperty("排班")
    private String scheduling;

    @ApiModelProperty("排休")
    private String schedulingRest;

    @ApiModelProperty("年假")
    private String annualLeave;

    @ApiModelProperty("事假")
    private String compassionateLeave;

    @ApiModelProperty("病假")
    private String sickLeave;

    @ApiModelProperty("其他")
    private String schedulingOther;

    @ApiModelProperty("备注")
    private String remake;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    private Date updatedAt;
}
