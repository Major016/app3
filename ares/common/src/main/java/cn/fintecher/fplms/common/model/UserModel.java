package cn.fintecher.fplms.common.model;

import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 16:24
 * @Description:
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
    @ApiModelProperty(value = "禁止复制粘贴功能开关")
    private Integer isOpenPaste;
    @ApiModelProperty(value = "用户uid")
    private String uid;
    @ApiModelProperty("数据权限：当前所属机构下-机构及子机构")
    private List<Long> deptIds;
    @ApiModelProperty("数据权限：当前所属机构下(+机构负责人)-机构及子机构")
    private List<Long> dataAuthDeptIds;
    @ApiModelProperty(value = "数据权限：当前所属机构下-机构下面所有人")
    private List<Long> deptInAllUserId;
    @ApiModelProperty(value = "数据权限：当前所属机构下(+机构负责人)-机构及子机构下面所有人")
    private List<Long> deptAllUserId;
    /**
     * 是否为系统(例如job)
     */
    private Boolean isSystem = Boolean.FALSE;

    @ApiModelProperty("坐席辅助信息")
    private CallAssistInfo callAssistInfo;

    @ApiModelProperty("坐席辅助")
    private CallAssistType callAssistType;

    @ApiModelProperty(value = "默认租户编号")
    private String selectTenantCode;

    @ApiModelProperty(value = "拥有租户列表")
    private List<Map<String,String>> ownTenants;
    @ApiModelProperty(value = "数据权限类型")
    private String dataAuth;
    @ApiModelProperty(value = "工作手机号")
    private String workPhoneNumber;
    @ApiModelProperty(value = "当前卡槽(1/2)")
    private Integer currentSimSlot;
    @ApiModelProperty(value = "卡槽1手机号")
    private String sim1Phone;
    @ApiModelProperty(value = "卡槽2手机号")
    private String sim2Phone;
    @ApiModelProperty(value = "当前卡槽手机号")
    private String currentSimPhone;

    @ApiModelProperty(value = "话务供应上")
    private String agentType;

    @ApiModelProperty(value = "话务供应上")
    private AgentInfo agentInfo;
}
