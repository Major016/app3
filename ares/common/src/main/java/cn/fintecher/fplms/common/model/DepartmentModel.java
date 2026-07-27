package cn.fintecher.fplms.common.model;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.io.Serializable;
import java.util.Set;

/**
 * @Author: jian.li
 * @Description: 部门MODEL
 * @Date 2018/10/16
 */
@Data
public class DepartmentModel implements Serializable {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(value = "主键ID")
    private Long id;
    @ApiModelProperty("机构名称")
    private String deptName;
    @ApiModelProperty("机构类型 电催 外访  委外 停催 欺诈 ")
    @Enumerated(EnumType.STRING)
    private DepartmentType deptType;
    @ApiModelProperty("机构code码 用于数据权限访问")
    private String deptCode;
    @ApiModelProperty("机构状态")
    @Enumerated(EnumType.STRING)
    private CommonState deptStatus;
    @ApiModelProperty("描述")
    private String description;
    @ApiModelProperty("备用字段")
    private String deptField;
    @ApiModelProperty("公司Code码")
    private String companyCode;
    @ApiModelProperty(notes = "机构等级")
    private Integer deptLevel;
}
