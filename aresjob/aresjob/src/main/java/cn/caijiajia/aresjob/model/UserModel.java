package cn.caijiajia.aresjob.model;

import cn.caijiajia.aresjob.enums.CommonState;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.aresjob.enums.SwitchState;
import cn.caijiajia.collectionbase.enums.DepartmentType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

@Data
public class UserModel implements Serializable {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("用户名—登录名")
    private String userName;
    @ApiModelProperty("姓名-展示")
    private String realName;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("token")
    private String token;
    @ApiModelProperty("companyCode")
    private String companyCode;
    @ApiModelProperty("所有的roleIds")
    private Set<Long> roleIds;
    @ApiModelProperty(value = "机构ID")
    private Long deptId;
    @ApiModelProperty(value = "机构名称")
    private String deptName;
    @ApiModelProperty("机构名称")
    private String deptCode;
    @ApiModelProperty("hashCode")
    private Integer hashCode;
    @ApiModelProperty(value = "头像")
    private String avatar;
    @ApiModelProperty(value = "部门类型")
    private DepartmentType departmentType;
    @ApiModelProperty("委托方名称")
    private String principalName;
    @ApiModelProperty(notes = "委托方id")
    private Long principalId;
    @ApiModelProperty(value = "机构代号")
    private String deptNo;
    @ApiModelProperty(value = "经办代号（同handCode）")
    private String userCode;
    @ApiModelProperty(value = "经办代号")
    private String handCode;
    @ApiModelProperty("是否管理员")
    private Integer isAdmin;
    @ApiModelProperty("用户状态")
    private CommonState userStatus;
    @ApiModelProperty("UAS用户票据")
    private String ticket;
    @ApiModelProperty(value = "坐席工号")
    private String agentId;
    @ApiModelProperty(value = "坐席分机")
    private String agentExt;
    @ApiModelProperty("分案开关")
    private SwitchState caseSwitch;
    @ApiModelProperty("是否删除")
    private Integer isDel;
    @ApiModelProperty(value = "密码过期剩余天数")
    private String passwordOverdueDay;

    @ApiModelProperty(value = "当前机构下面所有人")
    private List<Long> deptInAllUserId;

    @ApiModelProperty(value = "禁止复制粘贴功能开关")
    private Integer isOpenPaste;

    @ApiModelProperty(value = "用户uid")
    private String uid;

    @ApiModelProperty("所有下级部门id")
    private List<Long> deptIds;

    @ApiModelProperty(value = "机构下面所有人")
    private List<Long> deptAllUserId;

    /**
     * 是否为系统(例如job)
     */
    private Boolean isSystem = Boolean.FALSE;

    public static UserModel getSystemUser(){
        UserModel userModel = new UserModel();
        userModel.setUserId(Constants.SYSTEM_ID);
        userModel.setUserName(Constants.SYSTEM_STR);
        userModel.setRealName(Constants.SYSTEM_STR);
        return userModel;
    }
}
