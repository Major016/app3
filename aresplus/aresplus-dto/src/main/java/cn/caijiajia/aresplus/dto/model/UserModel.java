package cn.caijiajia.aresplus.dto.model;

import cn.caijiajia.aresplus.domain.vo.CallAssistInfo;
import cn.caijiajia.aresplus.dto.enums.CallAssistType;
import cn.caijiajia.aresplus.dto.enums.CommonState;
import cn.caijiajia.aresplus.dto.enums.SwitchState;
import cn.caijiajia.collectionbase.enums.DepartmentType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserModel {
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
    @ApiModelProperty(value = "禁止复制粘贴功能开关")
    private Integer isOpenPaste;

    @ApiModelProperty(value = "用户uid")
    private String uid;
    @ApiModelProperty("数据权限：当前所属机构下-机构及子机构")
    private List<Long> deptIds;
    @ApiModelProperty("数据权限：当前所属机构下(+机构负责人)-机构及子机构")
    private List<Long> dataAuthDeptIds;
    @ApiModelProperty(value = "数据权限：当前所属机构下-机构及子机构下面所有人")
    private List<Long> deptInAllUserId;
    @ApiModelProperty(value = "数据权限：当前所属机构下(+机构负责人)-机构及子机构下面所有人")
    private List<Long> deptAllUserId;

    @ApiModelProperty("是否为系统(例如job)")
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
}
