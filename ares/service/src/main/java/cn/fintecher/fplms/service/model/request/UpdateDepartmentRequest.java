package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @Author: jian.li
 * @Description:
 * @Date 2018/9/5
 */
@Data
public class UpdateDepartmentRequest {

    @ApiModelProperty(value = "机构ID")
    @NotNull(message = "{department.is.required}")
    private Long id;

    @ApiModelProperty(value = "父机构ID")
    private Long parentId;

    @ApiModelProperty("机构名称")
    @NotBlank(message = "{department.name.is.required}")
    private String deptName;

    @ApiModelProperty("机构状态")
    @Enumerated(EnumType.STRING)
    private CommonState deptStatus;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("备用字段")
    private String deptField;

    @ApiModelProperty("机构负责人")
    private String deptOwnerUserName;

}
