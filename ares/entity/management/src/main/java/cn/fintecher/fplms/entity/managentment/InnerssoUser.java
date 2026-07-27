package cn.fintecher.fplms.entity.managentment;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.persistence.*;
import java.util.Date;

/**
 * innersso用户信息表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@ToString
@Table(name = "plc_innersso_user")
@org.hibernate.annotations.Table(appliesTo = "plc_innersso_user", comment = "innersso用户信息表")
public class InnerssoUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键id'")
    private Long id;

    @ApiModelProperty("innersso主键id")
    @Column(columnDefinition = "varchar(50) comment 'innersso主键id'")
    private String userUid;

    @ApiModelProperty("用户名")
    @Column(columnDefinition = "varchar(50) comment '用户名'")
    private String userName;

    @ApiModelProperty("姓名")
    @Column(columnDefinition = "varchar(100) comment '姓名'")
    private String fullName;

    @ApiModelProperty("性别")
    @Column(columnDefinition = "varchar(2) comment '性别'")
    private String sex;

    @ApiModelProperty("工号")
    @Column(columnDefinition = "varchar(50) comment '工号'")
    private String empNo;

    @ApiModelProperty("邮箱")
    @Column(columnDefinition = "varchar(50) comment '邮箱'")
    private String email;

    @ApiModelProperty("城市")
    @Column(columnDefinition = "varchar(100) comment '城市'")
    private String city;

    @ApiModelProperty("状态")
    @Column(columnDefinition = "tinyint(3) comment '状态'")
    private Byte active;

    @ApiModelProperty("入职时间")
    @Column(columnDefinition = "datetime comment '入职时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date entryTime;

    @ApiModelProperty("部门id")
    @Column(columnDefinition = "bigint(20) comment '部门id'")
    private String deptId;

    @ApiModelProperty("部门")
    @Column(columnDefinition = "varchar(100) comment '部门'")
    private String dept;

    @ApiModelProperty("离职时间")
    @Column(columnDefinition = "varchar(100) comment '离职时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date resignationTime;

    @ApiModelProperty("是否二次入职")
    @Column(columnDefinition = "int(1) comment '是否二次入职'")
    private Integer secondEntry;

    @ApiModelProperty("同步日期")
    @Column(columnDefinition = "date comment '同步日期'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date syncDate;

    @ApiModelProperty("1-删除 0-未删除")
    @Column(columnDefinition = "tinyint(3) comment '1-删除 0-未删除'")
    private Byte isDeleted;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("修改人id")
    @Column(columnDefinition = "bigint(20) comment '修改人id'")
    private Long operatorId;

    @ApiModelProperty("修改人")
    @Column(columnDefinition = "varchar(100) comment '修改人'")
    private String operatorRealName;

}
