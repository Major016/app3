package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryUserInfoResp {


    @ApiModelProperty("员工工号：老，前端还在用")
    private String employeeNo;

    @ApiModelProperty("员工工号：保持和绩效宽表命名一致，用于反射获取")
    private String employeeNumber;

    @ApiModelProperty("员工队列")
    private String queueName;

    @ApiModelProperty("员工姓名")
    private String realName;

    @ApiModelProperty("用户账号")
    private String userName;

    @ApiModelProperty("主任所在机构名称")
    private String directorDeptName;

    @ApiModelProperty("作业标签")
    private String jobLabel;

    @ApiModelProperty("职场")
    private String jobMarket;

    @ApiModelProperty("主任")
    private String director;

    @ApiModelProperty("主管")
    private String supervisor;

    @ApiModelProperty("城市负责人")
    private String headOfTheCity;

    @ApiModelProperty("模块")
    private String module;

    @ApiModelProperty("人员类型")
    private String userType;

    @ApiModelProperty("绩效标识")
    private String specialTag;

    @ApiModelProperty("人员状态")
    private String userStatus;

}
