package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * PageRequest
 *
 * @author shijianpeng
 * @see com.github.pagehelper.Page
 */
@Data
public class PageRequest implements Serializable {
    private static final long serialVersionUID = 2051366182449751252L;
    @ApiModelProperty(value = "页码", required = true)
    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码至少从1开始")
    private int pageNum;
    @ApiModelProperty(value = "每页大小", required = true)
    @NotNull(message = "每页大小不能为空")
    @Min(value = 1, message = "每页大小至少从1开始")
    private int pageSize;
}
