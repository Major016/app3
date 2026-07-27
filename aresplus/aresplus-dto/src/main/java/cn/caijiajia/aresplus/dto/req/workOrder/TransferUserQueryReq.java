package cn.caijiajia.aresplus.dto.req.workOrder;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工单转派用户名单请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单转派用户名单请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class TransferUserQueryReq extends PageRequest {
    private static final long serialVersionUID = 944244120740430004L;
    @ApiModelProperty("用户名")
    private String userName;
    @ApiModelProperty("姓名")
    private String name;
    @ApiModelProperty("角色名称")
    private String roleName;
    @ApiModelProperty("工号")
    private String employeeNumber;
    @ApiModelProperty("人员类型")
    private String userType;
    @ApiModelProperty("组织结构")
    private Long deptId;
    @ApiModelProperty("工单类型")
    private String workOrderType;
    @ApiModelProperty("角色名称")
    private Long roleId;
}