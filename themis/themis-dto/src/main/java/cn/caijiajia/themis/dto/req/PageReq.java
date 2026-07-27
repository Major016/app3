package cn.caijiajia.themis.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.io.Serializable;

/**
 * PageReq
 *
 * @author shijianpeng
 * @see com.github.pagehelper.Page
 */
@Data
public class PageReq implements Serializable {
    private static final long serialVersionUID = 2051366182449751252L;
    @ApiModelProperty(value = "页码", required = true)
    @Min(value = 1, message = "页码至少从1开始")
    private int pageNum = 1;
    @ApiModelProperty(value = "每页大小", required = true)
    @Min(value = 1, message = "每页大小至少从1开始")
    @Max(value = 100000, message = "每页大小最多100000")
    private int pageSize = 20;
}
