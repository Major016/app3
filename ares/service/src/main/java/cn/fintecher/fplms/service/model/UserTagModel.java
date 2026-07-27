package cn.fintecher.fplms.service.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: xiaqun
 * @Description: 标签模型
 * @Date: 3:12 下午 2020/12/16
 */

@Data
public class UserTagModel {
    @ApiModelProperty(value = "标签code")
    private String code;

    @ApiModelProperty(value = "标签描述")
    private String description;

    @ApiModelProperty(value = "优先级")
    private Integer priority;
}
