package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ComplainUserNameRequest {
    @ApiModelProperty("机构Code")
    private String deptCode;
    @ApiModelProperty("经办代号")
    private String handCode;
    @ApiModelProperty("姓名")
    private String userName;
    @ApiModelProperty("是否管理员")
    private Integer isAdmin;
}
