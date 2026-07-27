package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * CloudMobileWechatRequest
 * @Author: wangtianqi
 * @Date: 2024/11/19 15:06
 * @Project: ares
 */
@Data
public class CloudMobileWechatRequest {

    @ApiModelProperty(value = "客户号")
    @NotNull(message = "客户号不能为空")
    private String caseNumber;

    @ApiModelProperty(value = "联系人ID")
    @NotNull(message = "联系人Id不能为空")
    private Long contId;

}
