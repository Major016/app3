package cn.caijiajia.aresplus.dto.vo.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户
 *
 * @author shijianpeng
 */
@ApiModel(description = "用户")
@Data
public class UserVO implements Serializable {
    private static final long serialVersionUID = 4574259898962702112L;
    @ApiModelProperty(value = "id")
    private Long id;
    @ApiModelProperty(value = "姓名")
    private String realName;
    @ApiModelProperty(value = "用户名")
    private String userName;
    @ApiModelProperty(value = "工号")
    private String employeeNumber;
    @ApiModelProperty(value = "分案开关")
    private String caseSwitch;
    @ApiModelProperty(value = "分案系数")
    private BigDecimal proportion;
    @ApiModelProperty(value = "密码")
    private String password;
    @ApiModelProperty(value = "号码")
    private String phone;
    @ApiModelProperty(value = "邮件")
    private String userEmail;
    @ApiModelProperty(value = "用户状态")
    private String userStatus;
    @ApiModelProperty(value = "是否是管理员")
    private String isAdmin;
    @ApiModelProperty(value = "机构Id")
    private Long deptId;
    @ApiModelProperty(value = "入职时间")
    private Date entryTime;
    @ApiModelProperty(value = "用户类型")
    private String userType;
    @ApiModelProperty(value = "职场")
    private String jobMarket;
    @ApiModelProperty(value = "机构变更时间")
    private Date deptChangeDate;
    @ApiModelProperty(value = "分案情况")
    private String caseDiscount;
    @ApiModelProperty(value = "userUid")
    private String userUid;
    @ApiModelProperty(value = "部门")
    private String dept;
    @ApiModelProperty(value = "坐席辅助类型")
    private String callAssistType;
    @ApiModelProperty(value = "作业标签")
    private String jobLabel;
    @ApiModelProperty(value = "职场")
    private String hangingNetFlag;
    @ApiModelProperty(value = "职场")
    private Long idPhotoId;
    @ApiModelProperty(value = "职场")
    private String businessType;
    @ApiModelProperty(value = "擅长领域")
    private String expertiseAreas;
    @ApiModelProperty(value = "登录方式")
    private String loginWay;
}
