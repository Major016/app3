package cn.caijiajia.aresplus.dto.req.user.manage;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 获取用户列表请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "获取用户列表请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class UserManageListReq extends PageRequest {
    private static final long serialVersionUID = -7358138031441532960L;
    @ApiModelProperty(value = "姓名【全模糊查询】")
    private String realName;
    @ApiModelProperty(value = "工号")
    private String employeeNumber;
    @ApiModelProperty(value = "用户名")
    private String userName;
    @ApiModelProperty(value = "分案开关:OPEN-开启，CLOSE-关闭")
    private List<String> caseSwitches;
    @ApiModelProperty(value = "状态:DIMISSION-离职，ONTHEJOB-在职")
    private List<String> userStatuses;
    @ApiModelProperty(value = "是否挂网：1-是，0-否")
    private List<String> hangingNetFlags;
    @ApiModelProperty(value = "入职日期开始【包含】：yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date entryTimeStart;
    @ApiModelProperty(value = "入职日期结束【包含】：yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date entryTimeEnd;
    @ApiModelProperty(value = "更新时间开始【包含】：yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAtStart;
    @ApiModelProperty(value = "更新时间结束【包含】：yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAtEnd;
    @ApiModelProperty(value = "业务类型:MEDIATION-调解、COLLECTION-催收")
    private String businessType;
    @ApiModelProperty(value = "分案系数")
    private Integer proportion;
    @ApiModelProperty(value = "userIds")
    private List<Long> userIds;
    @ApiModelProperty(value = "作业系统租户Code")
    private String tenantCode;
}
