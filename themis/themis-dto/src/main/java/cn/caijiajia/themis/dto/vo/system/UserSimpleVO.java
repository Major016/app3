package cn.caijiajia.themis.dto.vo.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户简单信息
 *
 * @author shijianpeng
 */
@ApiModel(description = "用户简单信息")
@Data
public class UserSimpleVO implements Serializable {
    private static final long serialVersionUID = -8471827377915960917L;
    @ApiModelProperty(value = "idEn")
    private String idEn;
    @ApiModelProperty(value = "姓名")
    private String realName;
    @ApiModelProperty(value = "工号")
    private String employeeNumber;
    @ApiModelProperty(value = "组织机构")
    private String deptName;
    @ApiModelProperty(value = "证件照地址：临时")
    private String idPhotoIdUrl;
    @ApiModelProperty("擅长领域描述")
    private String expertiseAreasDesc;
}
