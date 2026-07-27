package cn.caijiajia.aresplus.dto.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * PageRequest
 *
 * @author shijianpeng
 */
@Data
public class PageRequest implements Serializable {
    private static final long serialVersionUID = 2051366182449751252L;
    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码只能从1开始")
    @ApiModelProperty("页码")
    private Integer page;
    @NotNull(message = "每页大小不能为空")
    @Min(value = 1, message = "每页大小只能从1开始")
    @ApiModelProperty("每页大小")
    private Integer size;
}
