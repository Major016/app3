package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * CloudMobileAccountRemoveRequest
 * @Author: wangtianqi
 * @Date: 2024/11/19 15:06
 * @Project: ares
 */
@Data
public class CloudMobileAccountRemoveRequest {

    @ApiModelProperty(value = "姓名")
    @NotNull(message = "账号不能为空")
    private String userName;

}
