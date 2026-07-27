package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotEmpty;

/**
 * @author wdy
 * @date 2022-03-17
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityFinalPageReq {

    @ApiModelProperty(value = "质检单号",required = true)
    @NotEmpty(message = "质检单号不能为空")
    private String qualityOrderNo;

    @ApiModelProperty(value = "页码",required = true)
    @NotNull(message = "pageNum not null")
    private Integer pageNum=1;

    @ApiModelProperty(value = "页面大小",required = true)
    @NotNull(message = "pageSize not null")
    private Integer pageSize=10;
}
