package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

/**
 * @author wdy
 * @date 2022-03-01
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "QualityOrderInfoReq", description = "质检单详情请求")
public class QualityOrderInfoReq {

    @ApiModelProperty(value = "质检单号",required = true)
    @NotEmpty(message = "质检单号不能为空")
    private String qualityOrderNo;

    @ApiModelProperty(value = "页码")
    private Integer pageNum=1;

    @ApiModelProperty(value = "页面大小")
    private Integer pageSize=10;

    @ApiModelProperty(value = "是否掩码true.是、false是")
    private Boolean isMask;
}
