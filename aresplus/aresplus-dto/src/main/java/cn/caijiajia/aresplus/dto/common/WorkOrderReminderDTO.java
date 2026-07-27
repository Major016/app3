package cn.caijiajia.aresplus.dto.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * WorkOrderReminderDTO
 *
 * @author shijianpeng
 */
@Data
public class WorkOrderReminderDTO implements Serializable {
    private static final long serialVersionUID = 8610554457019436613L;
    @ApiModelProperty("提醒间隔")
    private Integer interval;
    @ApiModelProperty("提醒时长")
    private Integer duration;
}
