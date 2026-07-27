package cn.fintecher.fplms.service.model;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.entity.managentment.Role;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Set;

/**
 * 用户操作excel模板
 *
 * @author lzw
 * @version 1.0
 * @date 2021-6-21
 **/

@Data
public class UserExcelModel implements IExcelDataModel, IExcelModel {
    /**
     * 行号
     */
    private Integer rowNum;

    /**
     * 错误消息
     */
    private String errorMsg;

    @ApiModelProperty(notes = "id")
    private Long id;

    @Excel(name="组织机构")
    @ApiModelProperty(notes = "组织机构")
    private String deptName;

    @ApiModelProperty(notes = "组织机构ID")
    private Long deptId;

    @ApiModelProperty("用户名—登录名(登录账号)")
    @Excel(name = "用户名")
    private String userName;

    @ApiModelProperty("姓名-展示")
    @Excel(name = "姓名")
    private String realName;

    @ApiModelProperty("员工工号")
    @Excel(name = "工号")
    private String employeeNumber;

    @ApiModelProperty("用户电话")
    @Excel(name = "手机号码")
    private String phone;

    @ApiModelProperty("用户状态")
    @Enumerated(EnumType.STRING)
    @Excel(name = "状态",replace ={"在职_ONTHEJOB","离职_DIMISSION"})
    private ProfessionalStatus userStatus;

    @ApiModelProperty("分案开关")
    @Enumerated(EnumType.STRING)
    @Excel(name = "分案开关",replace ={"开启_OPEN","关闭_CLOSE"})
    private SwitchState caseSwitch;

    @ApiModelProperty("人员类型")
    @Excel(name = "人员类型")
    private String userType;


    @ApiModelProperty("工作城市")
    @Excel(name = "工作城市")
    private String jobMarket;

    @ApiModelProperty("用户邮箱")
    @Excel(name = "邮箱")
    private String userEmail;

    @ApiModelProperty("入职时间")
    @Excel(name = "入职时间",importFormat = "yyyy/MM/dd")
    private String entryTime;

    @ApiModelProperty("是否管理员")
    @Excel(name = "是否管理员",replace ={"是_1","否_0"})
    private String isAdmin;

    @Excel(name = "分案系数")
    @ApiModelProperty("分案系数")
    private String proportion;


    @Excel(name = "汇报上级")
    @ApiModelProperty("汇报上级")
    private String superior;


    @Excel(name = "模块")
    @ApiModelProperty("模块")
    private String module;


    @Excel(name = "考核方式")
    @ApiModelProperty("考核方式")
    private String assessmentType;


    @Excel(name = "特殊假勤")
    @ApiModelProperty("特殊假勤")
    private String specialHoliday;


    @Excel(name = "招聘渠道")
    @ApiModelProperty("招聘渠道")
    private String recruitmentChannel;


    @ApiModelProperty("首次入组时间")
    @Excel(name = "首次入组时间",importFormat = "yyyy/MM/dd")
    private String firstEntry;


    @ApiModelProperty("权限关闭日期")
    @Excel(name = "权限关闭日期",importFormat = "yyyy/MM/dd")
    private String permissionClosingDate;


    @ApiModelProperty("预计离职日期")
    @Excel(name = "预计离职日期",importFormat = "yyyy/MM/dd")
    private String predictDepartureDate;


    @Excel(name = "离职分类")
    @ApiModelProperty("离职分类")
    private String departureClassification;


    @Excel(name = "离职类型")
    @ApiModelProperty("离职类型")
    private String departureType;


    @Excel(name = "在职周期")
    @ApiModelProperty("在职周期")
    private String workingCycle;


    @Excel(name = "PDP测评第一性格")
    @ApiModelProperty("PDP测评第一性格")
    private String pdpFirstDisposition;


    @Excel(name = "PDP测评第二性格")
    @ApiModelProperty("PDP测评第二性格")
    private String pdpSecondDisposition;


    @Excel(name = "PDP测评效率")
    @ApiModelProperty("PDP测评效率")
    private String pdpEfficiency;


    @ApiModelProperty("从事催收起始日期")
    @Excel(name = "从事催收起始日期",importFormat = "yyyy/MM/dd")
    private String collectionStartDate;


    @Excel(name = "是否有M1经验")
    @ApiModelProperty("是否有M1经验")
    private String m1Experience;


    @Excel(name = "是否有M2+经验")
    @ApiModelProperty("是否有M2+经验")
    private String m2Experience;


    @Excel(name = "部门")
    @ApiModelProperty("部门")
    private String dept;

    @Excel(name = "角色")
    @ApiModelProperty("角色")
    private String roleName;

    @ApiModelProperty(notes = "角色")
    private Set<Role> roles;

    @Excel(name = "工作时长")
    @ApiModelProperty("工作时长")
    private String workingTime;

    @Excel(name = "离职原因")
    @ApiModelProperty("离职原因")
    private String departureReason;

    @Excel(name = "辅助类型",replace ={"实时辅助_SYNC-ASSIST","离线辅助_OFFINE-ASSIST","不参与_NO-ASSIST"})
    @ApiModelProperty("辅助类型")
    private String callAssistTypeStr;

    private CallAssistType callAssistType;


    @Excel(name = "作业标签")
    @ApiModelProperty("作业标签")
    private String jobLabel;
    @Excel(name = "登录方式")
    private String loginWay;
}