package cn.fintecher.fplms.service.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderReminderDTO {

    @ApiModelProperty("提醒间隔")
    private Integer interval;

    @ApiModelProperty("提醒时长")
    private Integer duration;

    @ApiModelProperty("状态列表")
    private List<Integer> status;

}
