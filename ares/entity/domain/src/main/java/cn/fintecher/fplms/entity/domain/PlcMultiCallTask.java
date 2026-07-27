package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author kounn
 * @date 2021/9/27
 * @Description
 */
@Data
@Entity
@Table(name = "plc_multi_call_task")
@org.hibernate.annotations.Table(appliesTo = "plc_multi_call_task",comment = "一键外呼任务表")
public class PlcMultiCallTask implements Serializable {

    private static final long serialVersionUID = -5576851201959140955L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "业务流水号")
    @Column(columnDefinition = "varchar(50) comment '业务流水号'")
    private String businessNo;

    @ApiModelProperty(value = "任务id")
    @Column(columnDefinition = "varchar(50) comment '任务id'")
    private String campaignId;



    @ApiModelProperty(value = "话务供应商")
    @Column(columnDefinition = "varchar(50) comment '话务供应商'")
    private String telService;


    @ApiModelProperty(value = "操作人id")
    @Column(columnDefinition = "bigint(20) comment '操作人id'")
    private Long operatorId;



    @ApiModelProperty(value = "并发数")
    @Column(columnDefinition = "int(11) comment '并发数'")
    private Integer concurrent;

    @ApiModelProperty(value = "通话状态")
    @Column(columnDefinition = "varchar(50) comment '通话状态'")
    private String status;


    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'", updatable = false,insertable = false)
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'", updatable = false,insertable = false)
    private Date updatedAt;

    @ApiModelProperty(value = "线路类型")
    @Column(columnDefinition = "varchar(50) comment '通话状态'")
    private String circuitType;



}
