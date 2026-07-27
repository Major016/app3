package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.entity.managentment.User;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: jian.li
 * @Description: 获取本部门以及子部门
 * @Date 2018/9/6
 */
@Data
@JsonIgnoreProperties(value = { "hibernateLazyInitializer"})
public class SubDepartmentResponse implements Serializable {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("机构的id")
    private Long id;
    @ApiModelProperty("机构名称")
    private String deptName;
    @ApiModelProperty("机构编号（数据权限使用）")
    private String deptCode;
    @ApiModelProperty("机构类型 电催 外访  委外 停催 欺诈 ")
    @Enumerated(EnumType.STRING)
    private DepartmentType deptType;
    @ApiModelProperty("机构代号")
    private String deptNo;
    @ApiModelProperty("机构状态")
    @Enumerated(EnumType.STRING)
    private CommonState deptStatus;
    @ApiModelProperty("描述")
    private String description;
    @ApiModelProperty("备用字段")
    private String deptField;
    @ApiModelProperty("公司Code吗")
    private String companyCode;
    @ApiModelProperty("父机构的id")
    private Long parentId;
    @ApiModelProperty("父机构的code")
    private String parentCode;
    @ApiModelProperty("用户列表")
    private List<User> userList = new ArrayList<>();
    @ApiModelProperty("机构负责人")
    private String deptOwnerUserName;
    @ApiModelProperty("父级机构名称")
    private String parentDeptName;
}
