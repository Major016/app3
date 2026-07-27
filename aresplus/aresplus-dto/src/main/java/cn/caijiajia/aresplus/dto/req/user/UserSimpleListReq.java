package cn.caijiajia.aresplus.dto.req.user;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 获取调解用户列表请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "获取调解用户列表请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class UserSimpleListReq extends PageRequest {
    private static final long serialVersionUID = 4029903431646972955L;
    @ApiModelProperty(value = "状态:DIMISSION-离职，ONTHEJOB-在职")
    private String userStatus;
    @ApiModelProperty(value = "是否挂网：1-是，0-否")
    private String hangingNetFlag;
    @ApiModelProperty(value = "业务类型:MEDIATION-调解、COLLECTION-催收")
    private String businessType;

    @ApiModelProperty("租户代码")
    private String tenantCode;
}
