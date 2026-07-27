package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/9 12:20
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiCallTemplateQueryRequest", description = "外呼模板查询请求实体")
public class AiCallTemplateQueryRequest {

    @ApiModelProperty("模板code")
    private String templateCode;

    @ApiModelProperty("模板名称")
    private String templateName;

    @ApiModelProperty("渠道code")
    private String channelCode;

    @ApiModelProperty("渠道账号")
    private String channelAccount;

    @ApiModelProperty("模板状态   0：禁用   1：启用")
    private String status;

    @ApiModelProperty("查询页数")
    private Integer pageNo;

    @Range(min = 1, max = 30)
    @ApiModelProperty("查询数量")
    private Integer pageSize;

    @ApiModelProperty("动作模式 OUTBOUNDCALL_SEND:外呼发送 LIST_SEND：名单推送")
    private String actionMode;

    @ApiModelProperty("租户")
    @NotBlank
    private String tenant;
}
