package cn.fintecher.fplms.service.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.AssertTrue;
import java.util.Date;
import java.util.List;

/**
 * @Author tzl
 * @Date 2021/6/19 14:42
 * @Desc
 */
@Data
public class PlcUserAgentReSponse {

    @ApiModelProperty(value = "员工ID")
    private Long id;

    @ApiModelProperty(value = "员工工号")
    private String employeeNumber;

    @ApiModelProperty("员工姓名")
    private String realName;

    @ApiModelProperty(value = "机构ID")
    private Long deptId;

    @ApiModelProperty("机构名称")
    private String deptName;

    @ApiModelProperty(value = "员工坐席号")
    private String agentId;

    @ApiModelProperty(value = "员工分机号")
    private String agentExt;

    @ApiModelProperty(value = "话务商")
    private String telService;

    @ApiModelProperty(value = "删除状态  0：未删除 1：已删除")
    private String deleteStatus;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

}
