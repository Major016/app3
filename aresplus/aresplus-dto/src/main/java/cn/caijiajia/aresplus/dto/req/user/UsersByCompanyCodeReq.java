package cn.caijiajia.aresplus.dto.req.user;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * 根据公司code分页查询用户请求
 *
 * @author zengfan
 */
@ApiModel(description = "根据公司code分页查询用户请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class UsersByCompanyCodeReq extends PageRequest {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "公司编码", required = true)
    @NotBlank(message = "公司编码不能为空")
    private String companyCode;

    @ApiModelProperty(value = "用户真实姓名(模糊查询)")
    private String realName;

    @ApiModelProperty(value = "工号(精准查询)")
    private String employeeNumber;
}
