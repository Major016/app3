package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.User;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@JsonIgnoreProperties(value = { "hibernateLazyInitializer"})
public class QueryUserOrDeptResponse implements Serializable {
    private static final long serialVersionUID = -1L;

    @ApiModelProperty("用户列表")
    private List<User> userList = new ArrayList<>();

    @ApiModelProperty("机构列表")
    private List<Department> deptList = new ArrayList<>();

    @ApiModelProperty("返回消息")
    private  String message;

    @ApiModelProperty("委外机构下是否有案件")
    private  int caseCount;
    
}
