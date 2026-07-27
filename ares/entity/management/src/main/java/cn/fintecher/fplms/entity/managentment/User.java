package cn.fintecher.fplms.entity.managentment;

import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Set;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 09:21
 * @Description: 用户实体
 */
@Data
@Entity
@Table(name = "plc_user")
@org.hibernate.annotations.Table(appliesTo = "plc_user",comment = "用户表")
public class User  implements Serializable {
    private static final long serialVersionUID = -1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(30) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;


    @ApiModelProperty("用户名—登录名(登录账号)")
    @Column(columnDefinition = "varchar(100) comment '用户名'")
    private String userName;

    @ApiModelProperty("姓名-展示")
    @Column(columnDefinition = "varchar(100) comment '姓名'")
    private String realName;

    @ApiModelProperty("员工工号")
    @Column(columnDefinition = "varchar(100) comment '员工工号'")
    private String employeeNumber;

    @ApiModelProperty("密码")
    @Column(columnDefinition = "varchar(100) comment '密码'")
    private String password;

    @ApiModelProperty("用户电话")
    @Column(columnDefinition = "varchar(50) comment '用户电话'")
    private String phone;

    @ApiModelProperty("用户状态")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '用户状态'")
    private ProfessionalStatus userStatus;

    @ApiModelProperty("分案开关")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '分案开关'")
    private SwitchState caseSwitch;

    @ApiModelProperty("人员类型")
    @Column(columnDefinition = "varchar(50) comment '人员类型'")
    private String userType;

    @ApiModelProperty("职场")
    @Column(columnDefinition = "varchar(50) comment '职场'")
    private String jobMarket;

    @ApiModelProperty("用户邮箱")
    @Column(columnDefinition = "varchar(50) comment '用户邮箱'")
    private String userEmail;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "dept_id")
    @ApiModelProperty(notes = "用户所在部门的id")
    private Department department;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "plc_user_role", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    @ApiModelProperty(notes = "用户所拥有的角色")
    private Set<Role> roles;


    @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @ApiModelProperty(notes = "用户属性集合")
    private Set<UserField> field;

    @ApiModelProperty("入职时间")
    @Column(columnDefinition = "datetime(255) comment '入职时间'")
    private Date entryTime;

    @ApiModelProperty("是否管理员")
    @Column(columnDefinition = "smallint(2) comment '是否管理员'")
    private Integer isAdmin;

    @Column(columnDefinition = "decimal(19,2) comment '分案系数'")
    @ApiModelProperty("分案系数")
    private BigDecimal proportion;

    /**
     *  是否删除（1:正常 2:已删除)
     */
    @ApiModelProperty("是否删除")
    @Column(columnDefinition = "smallint(2) comment '是否删除'")
    private Integer isDel;

    /**
     *  是否删除（1:正常 2:已删除)
     */
    @ApiModelProperty("机构变更时间")
    @Column(columnDefinition = "timestamp comment '机构变更时间'")
    private Date deptChangeDate;


    @ApiModelProperty("分案情况")
    @Column(columnDefinition = "varchar(50) comment '分案情况'")
    private String caseDiscount;


    @ApiModelProperty("innersso主键id")
    @Column(columnDefinition = "varchar(50) comment 'innersso主键id'")
    private String userUid;

    @ApiModelProperty("部门")
    @Column(columnDefinition = "varchar(50) comment '部门'")
    private String dept;

    @ApiModelProperty("坐席辅助")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '坐席辅助'")
    private CallAssistType callAssistType;

    @ApiModelProperty("作业标签")
    @Column(columnDefinition = "varchar(100) comment '作业标签'")
    private String jobLabel;

    @ApiModelProperty("是否挂网：1-是、0-否")
    @Column(columnDefinition = "varchar(2) comment '是否挂网：1-是、0-否'")
    private String hangingNetFlag;

    @ApiModelProperty("证件照Id")
    @Column(columnDefinition = "bigint(20) DEFAULT NULL COMMENT '证件照文件Id'")
    private Long idPhotoId;

    @ApiModelProperty("业务类型:MEDIATION-调解、COLLECTION-催收")
    @Column(columnDefinition = "varchar(100) comment '业务类型:MEDIATION-调解、COLLECTION-催收'")
    private String businessType;

    @ApiModelProperty("擅长领域:选项来自于常量expertiseAreas")
    @Column(columnDefinition = "varchar(100) comment '擅长领域:选项来自于常量expertiseAreas'")
    private String expertiseAreas;

    @ApiModelProperty("登录方式:FACE-人脸、FACE_OR_PASSWORD-人脸及密码")
    @Column(columnDefinition = "varchar(100) NOT NULL DEFAULT 'FACE_OR_PASSWORD' COMMENT '登录方式:FACE-人脸、FACE_OR_PASSWORD-人脸及密码'")
    private String loginWay;

    @ApiModelProperty("累计违规次数")
    @Column(columnDefinition = "int(10) NOT NULL DEFAULT 0 COMMENT '累计违规次数'")
    private Integer violationTimes;

    @ApiModelProperty("账号状态：WAIT_LOCK-待锁止，LOCKED-锁止，NORMAL-正常")
    @Column(columnDefinition = "varchar(20) NOT NULL DEFAULT '' COMMENT 'WAIT_LOCK-待锁止，LOCKED-锁止，NORMAL-正常'")
    private String accountStatus;

}
