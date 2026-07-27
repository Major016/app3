package cn.caijiajia.aresplus.dto.req.person;

import cn.caijiajia.collectionbase.enums.DepartmentType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

/**
 * GetPersonalContactsReq
 */
@Data
public class GetPersonalContactsReq {
    private String caseNumber;

    private Boolean needSort;

    private Set<Long> roleIds;

    @ApiModelProperty(value = "默认租户编号")
    private String selectTenantCode;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("用户名—登录名")
    private String userName;

    @ApiModelProperty(value = "部门类型")
    private String departmentType;
}
