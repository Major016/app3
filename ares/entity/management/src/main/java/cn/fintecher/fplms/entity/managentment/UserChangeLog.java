package cn.fintecher.fplms.entity.managentment;

import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


@Data
@Entity
@Table(name = "plc_user_change_log")
@org.hibernate.annotations.Table(appliesTo = "plc_user_change_log",comment = "用户变更历史记录日志")
public class UserChangeLog implements Serializable {
    private static final long serialVersionUID = -1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("用户id")
    @Column(columnDefinition = "varchar(100) comment '用户id'")
    private Long userId;

    @ApiModelProperty("姓名-展示")
    @Column(columnDefinition = "varchar(100) comment '姓名'")
    private String realName;

    @ApiModelProperty("用户名—登录名(登录账号)")
    @Column(columnDefinition = "varchar(100) comment '用户名'")
    private String userName;

    @ApiModelProperty("员工工号")
    @Column(columnDefinition = "varchar(100) comment '员工工号'")
    private String employeeNumber;

    @ApiModelProperty("分案开关")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '分案开关'")
    private SwitchState caseSwitch;

    @Column(columnDefinition = "decimal(19,2) comment '分案系数'")
    @ApiModelProperty("分案系数")
    private BigDecimal proportion;

    @ApiModelProperty("用户电话")
    @Column(columnDefinition = "varchar(50) comment '用户电话'")
    private String phone;

    @ApiModelProperty("用户邮箱")
    @Column(columnDefinition = "varchar(50) comment '用户邮箱'")
    private String userEmail;

    @ApiModelProperty("用户状态")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '用户状态'")
    private ProfessionalStatus userStatus;

    @ApiModelProperty("是否管理员")
    @Column(columnDefinition = "int(1) comment '是否管理员'")
    private Integer isAdmin;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "dept_id")
    @ApiModelProperty(notes = "用户所在部门的id")
    @NotFound(action= NotFoundAction.IGNORE)
    private Department department;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(100) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("入职时间")
    @Column(columnDefinition = "datetime comment '入职时间'")
    private Date entryTime;

    @ApiModelProperty("人员类型")
    @Column(columnDefinition = "varchar(50) comment '人员类型'")
    private String userType;

    @ApiModelProperty("职场")
    @Column(columnDefinition = "varchar(50) comment '职场'")
    private String jobMarket;

    @ApiModelProperty("是否删除 1:正常 2:已删除")
    @Column(columnDefinition = "int(1) comment '是否删除'")
    private Integer isDelete;

    @ApiModelProperty("机构变更时间")
    @Column(columnDefinition = "timestamp comment '机构变更时间'")
    private Date deptChangeDate;

    @ApiModelProperty("机构变更前id")
    @Column(columnDefinition = "bigint(20) comment '机构变更前id'")
    private Long preDeptId;

    @ApiModelProperty("机构变更前调整时间")
    @Column(columnDefinition = "timestamp comment '机构变更前调整时间'")
    private Date preDeptChangeDate;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty("生命周期+特征信息")
    @Column(columnDefinition = "json comment '生命周期+特征信息'")
    private String dataInfo;

    @ApiModelProperty("坐席辅助")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '坐席辅助'")
    private CallAssistType callAssistType;

    @ApiModelProperty("登录方式:FACE-人脸、FACE_OR_PASSWORD-人脸及密码")
    @Column(columnDefinition = "varchar(100) DEFAULT '' COMMENT '登录方式:FACE-人脸、FACE_OR_PASSWORD-人脸及密码'")
    private String loginWay;

}
