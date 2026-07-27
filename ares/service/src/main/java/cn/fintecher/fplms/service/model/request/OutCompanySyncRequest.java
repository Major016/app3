package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OutCompanySyncRequest {
    @ApiModelProperty(value = "外包机构名称")
    private String outOrgName;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "分案代码")
    private String divisionCode;
    @ApiModelProperty(value = "姓名-展示")
    private String realName;
    @ApiModelProperty(value = "用户ID")
    private Long userId;

}
