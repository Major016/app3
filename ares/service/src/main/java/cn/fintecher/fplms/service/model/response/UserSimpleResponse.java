package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.dto.RoleDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 用户信息
 *
 * @author shijianpeng
 */
@Data
public class UserSimpleResponse implements Serializable {
    private static final long serialVersionUID = -5249107943308941234L;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("用户名—登录名")
    private String userName;
    @ApiModelProperty("姓名-展示")
    private String realName;
    @ApiModelProperty("职场")
    private String jobMarket;
    @ApiModelProperty("所有的角色")
    private List<RoleDTO> roles;
    @ApiModelProperty(value = "机构ID")
    private Long deptId;
    @ApiModelProperty(value = "机构名称")
    private String deptName;
    @ApiModelProperty("员工工号")
    private String employeeNumber;
}
