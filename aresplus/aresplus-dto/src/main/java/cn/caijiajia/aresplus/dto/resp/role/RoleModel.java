package cn.caijiajia.aresplus.dto.resp.role;

import cn.caijiajia.aresplus.dto.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.util.Date;

@Data
public class RoleModel {
    @ApiModelProperty("角色id")
    private Long id;

    @ApiModelProperty("角色名称")
    private String roleName;

    @ApiModelProperty("角色状态")
    private CommonState roleStatus;

    @ApiModelProperty("公司Code码")
    private String companyCode;

    @ApiModelProperty("描述")
    @Length(max = 500, message = "{description.is.to.long}")
    private String description;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("操作人")
    private String operatorRealName;

    @ApiModelProperty("更新人")
    private String updateRealName;

    @ApiModelProperty("更新时间")
    private Date updateTime;
}
