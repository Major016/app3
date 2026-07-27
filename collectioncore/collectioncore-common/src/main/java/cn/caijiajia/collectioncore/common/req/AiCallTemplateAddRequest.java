package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/9 10:04
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiCallTemplateAddRequest", description = "外呼模板添加请求实体")
public class AiCallTemplateAddRequest {

    @NotNull
    @ApiModelProperty("模板code")
    private String templateCode;

    @NotNull
    @ApiModelProperty("模板名称")
    private String templateName;

    @NotNull
    @ApiModelProperty("渠道code")
    private String channelCode;

    @NotNull
    @ApiModelProperty("渠道名称")
    private String channelName;

    @NotNull
    @ApiModelProperty("渠道模板code")
    private String channelTemplateCode;

    @NotNull
    @ApiModelProperty("渠道账号")
    private String channelAccount;

    @NotNull
    @ApiModelProperty("外呼对象 SELF:本人   CLOSE：紧急联系人   COMMON：一般联系人")
    private String outbondTarget;

    @ApiModelProperty("场景")
    private String bizScene;

    @ApiModelProperty("租户")
    @NotBlank
    private String tenant;

    @ApiModelProperty("模板状态   0：禁用   1：启用")
    private String status;

    @ApiModelProperty("模板参数")
    private String paramList;

    @ApiModelProperty("备注")
    private String memo;

    @NotNull
    @ApiModelProperty("动作模式 OUTBOUNDCALL_SEND:外呼发送 LIST_SEND：名单推送")
    private String actionMode;

}
