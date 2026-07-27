package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * StopUpdateResponse
 *
 * @author shijianpeng
 */
@Data
public class StopUpdateResponse implements Serializable {
    private static final long serialVersionUID = 3391592117207242123L;
    @ApiModelProperty(notes = "结果")
    private Integer result;
    @ApiModelProperty(notes = "描述")
    private String description;
}
