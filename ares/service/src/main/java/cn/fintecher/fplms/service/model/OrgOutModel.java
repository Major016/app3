package cn.fintecher.fplms.service.model;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OrgOutModel {

    private Long id;

    @ApiModelProperty("分案状态 0:开启  1：关闭")
    private Integer divisionStatus;

    @ApiModelProperty("外包机构名称")
    private String outOrgName;

    @ApiModelProperty("分案代码")
    private String divisionCode;

    @ApiModelProperty("状态0：启用 1：停用")
    private Integer status;

}
