package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseEntity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author tzl
 * @Date 2021/6/17 14:41
 * @Desc
 */
@Data
@Entity
@Table(name = "plc_user_agent_record")
@org.hibernate.annotations.Table(appliesTo = "plc_user_agent_record",comment = "员工坐席表")
public class PlcUserAgentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "员工ID")
    @Column(columnDefinition = "bigint(20) comment '员工ID'")
    private Long userId;

    @ApiModelProperty(value = "员工工号")
    @Column(columnDefinition = "varchar(32) comment '员工工号'")
    private String employeeNumber;

    @ApiModelProperty(value = "所属机构ID")
    @Column(columnDefinition = "bigint(20) comment '所属机构ID'")
    private Long deptId;

    @ApiModelProperty(value = "员工坐席号")
    @JoinColumn(columnDefinition = "varchar(64) comment '员工坐席号'")
    private String agentId;

    @ApiModelProperty(value = "员工分机号")
    @Column(columnDefinition = "varchar(64) comment '员工分机号'")
    private String agentExt;

    @ApiModelProperty(value = "话务商")
    @Column(columnDefinition = "varchar(32) comment '话务商'")
    private String telService;

    @ApiModelProperty(value = "删除状态  0：未删除 1：已删除")
    @Column(columnDefinition = "varchar(3) comment '删除状态  0：未删除 1：已删除'")
    private String deleteStatus;

    @ApiModelProperty("创建人id")
    @Column(columnDefinition = "bigint(20) comment '创建人Id'")
    private Long cperatorId;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(100) comment '创建人姓名'")
    private String  createdRealName;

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
