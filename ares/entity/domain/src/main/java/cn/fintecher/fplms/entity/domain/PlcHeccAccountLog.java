package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * PlcHeccAccountLog
 * @Author wangtianqi
 * @Date 2025/7/7 13:29
 * @Desc
 */
@Data
@Entity
@Table(name ="plc_hecc_account_log")
@org.hibernate.annotations.Table(appliesTo = "plc_hecc_account_log",comment = "hecc账号记录表")
public class PlcHeccAccountLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "员工ID")
    @Column(columnDefinition = "bigint(20) comment '员工ID'")
    private Long userId;

    @ApiModelProperty(value = "员工工号")
    @Column(columnDefinition = "varchar(32)  comment '员工工号'")
    private String employeeNumber;

    @ApiModelProperty(value = "所属机构ID")
    @Column(columnDefinition = "bigint(20) comment '所属机构ID'")
    private Long deptId;

    @ApiModelProperty(value = "坐席号")
    @Column(columnDefinition = "varchar(64) comment '坐席号'")
    private String agentId;

    @ApiModelProperty(value = "分机号")
    @Column(columnDefinition = "varchar(64) comment '分机号'")
    private String agentExt;

    @ApiModelProperty(value = "话务商")
    @Column(columnDefinition = "varchar(32) comment '话务商'")
    private String telService;

    @ApiModelProperty(value = "删除状态 0：未删除；1：已删除")
    @Column(columnDefinition = "varchar(3) comment '删除状态 0：未删除；1：已删除'")
    private String deleteStatus;

    @ApiModelProperty(value = "创建人ID")
    @Column(columnDefinition = "bigint(20) comment '创建人ID'")
    private Long cperatorId;

    @ApiModelProperty(value = "创建人姓名")
    @Column(columnDefinition = "varchar(255) comment '创建人姓名'")
    private String createdRealName;

    @ApiModelProperty(value = "修改人ID")
    @Column(columnDefinition = "bigint(20) comment '修改人ID'")
    private Long updatedId;

    @ApiModelProperty(value = "修改人姓名")
    @Column(columnDefinition = "varchar(255) comment '修改人姓名'")
    private String updatedRealName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
}


