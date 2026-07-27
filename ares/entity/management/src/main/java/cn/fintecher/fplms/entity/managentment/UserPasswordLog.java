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
@Table(name = "plc_user_password_log")
@org.hibernate.annotations.Table(appliesTo = "plc_user_password_log",comment = "用户密码修改记录表")
public class UserPasswordLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(notes = "用户id")
    @Column(columnDefinition = "bigint(20) comment '用户id'")
    private Long userId;

    @ApiModelProperty(notes = "最近修改时间")
    @Column(columnDefinition = "datetime comment '最近修改时间'")
    private Date lastUpdateTime;

    @ApiModelProperty(notes = "旧密码")
    @Column(columnDefinition = "varchar(200) comment '旧密码'")
    private String oldPassword;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
