package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GradeResponse {

    @ApiModelProperty(value = "优先级")
    private String priority;

    @ApiModelProperty(value = "等级姓名")
    private String gradeName;

}
