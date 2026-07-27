package cn.caijiajia.aresplus.dto.resp.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 获取用户简单信息列表响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "获取用户简单信息列表响应")
@Data
public class UserSimpleListResp implements Serializable {
    private static final long serialVersionUID = 864905857950268547L;
    @ApiModelProperty(value = "id")
    private String id;
    @ApiModelProperty(value = "姓名")
    private String realName;
    @ApiModelProperty(value = "工号")
    private String employeeNumber;
    @ApiModelProperty(value = "证件照地址：临时")
    private String idPhotoIdUrl;
    @ApiModelProperty("擅长领域描述")
    private String expertiseAreasDesc;
}
