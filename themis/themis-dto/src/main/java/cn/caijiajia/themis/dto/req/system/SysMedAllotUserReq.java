package cn.caijiajia.themis.dto.req.system;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 分案用户列表查询参数
 *
 * @author shijianpeng
 */
@Data
public class SysMedAllotUserReq {
    @ApiModelProperty(value = "姓名【全模糊查询】")
    private String realName;
    @ApiModelProperty(value = "工号")
    private String employeeNumber;
    @ApiModelProperty("调解中心")
    private String medCenterCode;
    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码只能从1开始")
    @ApiModelProperty("页码")
    private Integer page;
    @NotNull(message = "每页大小不能为空")
    @Min(value = 1, message = "每页大小只能从1开始")
    @ApiModelProperty("每页大小")
    private Integer size;
}
