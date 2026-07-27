package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.DepartmentType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 11:27
 * @Description:
 */
@Data
public class DepartmentResponse implements Serializable {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("机构名称")
    private String deptName;
    @ApiModelProperty("机构类型 电催 外访  委外 停催 欺诈 ")
    private DepartmentType deptType;
    @ApiModelProperty("机构code码 用于数据权限访问")
    private String deptCode;

}
