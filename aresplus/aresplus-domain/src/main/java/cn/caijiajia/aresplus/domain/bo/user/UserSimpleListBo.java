package cn.caijiajia.aresplus.domain.bo.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 获取用户简单信息列表响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "获取用户简单信息列表")
@Data
public class UserSimpleListBo implements Serializable {
    @ApiModelProperty(value = "状态:DIMISSION-离职，ONTHEJOB-在职")
    private String userStatus;
    @ApiModelProperty(value = "是否挂网：1-是，0-否")
    private String hangingNetFlag;
    @ApiModelProperty(value = "业务类型:MEDIATION-调解、COLLECTION-催收")
    private String businessType;

    @ApiModelProperty("租户代码")
    private String tenantCode;
}
