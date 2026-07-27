package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class QueryAllUsersResponse {

    @ApiModelProperty("用户Id")
    private Long id;

    @ApiModelProperty("用户名—登录名")
    private String userName;

    @ApiModelProperty("姓名-展示")
    private String realName;

    @ApiModelProperty("机构名称")
    private String deptName;

    @ApiModelProperty("用户状态")
    private ProfessionalStatus userStatus;






}
