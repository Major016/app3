package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/22 14:09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ModifyMobileAccountRequest {

    @ApiModelProperty("主键Id")
    @NotNull(message = "主键Id不为空")
    private Long id;

    @ApiModelProperty("手机供应商")
    @NotBlank(message = "手机供应商不能为空")
    private String mobileSupplier;

    @ApiModelProperty("手机账号")
    @NotBlank(message = "手机账号不为空")
    private String mobileAccount;

    @ApiModelProperty("设备号")
    @NotBlank(message = "设备号不为空")
    private String deviceId;

    @ApiModelProperty("卡槽1手机号")
    @Pattern(regexp = "1\\d{10}", message = "卡槽1手机号格式不正确")
    private String mobileNumber;

    @ApiModelProperty("卡槽2手机号")
    @Pattern(regexp = "1\\d{10}", message = "卡槽2手机号格式不正确")
    private String mobileNumber2;
}
