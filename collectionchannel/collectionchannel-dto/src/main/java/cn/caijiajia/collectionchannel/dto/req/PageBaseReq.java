package cn.caijiajia.collectionchannel.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 分页请求
 *
 * @author shijianpeng
 */
@ApiModel("分页请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class PageBaseReq extends BaseReq {
    private static final long serialVersionUID = -8167079499083210406L;
    @ApiModelProperty("页码, 从1开始")
    @NotNull
    @Min(value = 1)
    private Integer pageNum;
    @ApiModelProperty("每页大小")
    @NotNull
    @Min(value = 1)
    private Integer pageSize;
    @ApiModelProperty("排序字段")
    private String sortField;
    @ApiModelProperty("排序顺序")
    private String sortOrder;
}
