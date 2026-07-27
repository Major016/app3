package cn.fintecher.fplms.entity.managentment;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: qijigui
 * @Date: 2018-09-07 16:04
 * @Description: 系统日志实体
 */

@Data
@Entity
@Table(name = "plc_system_login_log")
@org.hibernate.annotations.Table(appliesTo = "plc_system_login_log",comment = "系统稽核日志表")
public class SystemLoginLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(notes = "客户端IP")
    @Column(columnDefinition = "varchar(100) comment '客户端IP'")
    private String clientIp;

    @ApiModelProperty(notes = "登录状态 0成功，1失败")
    @Column(columnDefinition = "varchar(100) comment '登录状态 0成功，1失败'")
    private String loginStatus;

    @ApiModelProperty(notes = "失败原因（帐号不存在/帐号或密码错误)")
    @Column(columnDefinition = "varchar(100) comment '失败原因（帐号不存在/帐号或密码错误)'")
    private String failureReason;

    @ApiModelProperty(notes = "业务唯一Id")
    @Column(columnDefinition = "varchar(200) comment '业务唯一Id'")
    private String field;

    @ApiModelProperty(notes = "操作时间")
    @Column(columnDefinition = "datetime comment '操作时间'")
    private Date operateTime;

    @ApiModelProperty(notes = "描述")
    @Column(columnDefinition = "varchar(500) comment '描述'")
    private String remark;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty(notes = "操作人")
    @Column(columnDefinition = "varchar(100) comment '操作人'")
    private String operator;

    @ApiModelProperty(notes = "案件号")
    @Column(columnDefinition = "varchar(64) comment '案件号'")
    private String caseNumber;

}
