package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.DepartmentType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @Author: SunHao
 * @Date: 2018-09-04 17:34
 * @Description:
 */

@Data
public class CreateDepartmentRequest {

    @ApiModelProperty(value = "父机构ID")
    @NotNull(message = "{department.parent.id.is.required}")
    private Long parentId;

    @ApiModelProperty("机构名称")
    @NotBlank(message = "{department.name.is.required}")
    private String deptName;

    @ApiModelProperty("机构代号")
    private String deptNo;

    @ApiModelProperty("机构类型 电催 外访  委外 停催 欺诈")
    private DepartmentType deptType;

    @ApiModelProperty("机构等级")
    private Integer deptLevel;

    @ApiModelProperty("公司Code码")
    private String companyCode;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("备用字段")
    private String deptField;

    @ApiModelProperty(notes = "委托方id")
    private Long principalId;

    @ApiModelProperty("委托方")
    private String principalName;

    @ApiModelProperty("机构负责人")
    private String deptOwnerUserName;

}
