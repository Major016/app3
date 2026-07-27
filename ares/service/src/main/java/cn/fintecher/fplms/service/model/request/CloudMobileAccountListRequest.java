package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * CloudMobileAccountListRequest
 * @Author: wangtianqi
 * @Date: 2024/11/19 15:06
 * @Project: ares
 */
@Data
public class CloudMobileAccountListRequest {

    @ApiModelProperty(value = "员工姓名")
    private String realName;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "用户名列表")
    private List<String> userNames;

    @ApiModelProperty(value = "手机账号")
    private String mobileAccount;

    @ApiModelProperty(value = "手机账号列表")
    private List<String> mobileAccounts;

}
