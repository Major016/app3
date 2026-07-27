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
@Table(name = "plc_multi_call_status")
@org.hibernate.annotations.Table(appliesTo = "plc_multi_call_status",comment = "一键多呼任务结果状态表")
public class PlcMultiCallStatus implements Serializable {

    private static final long serialVersionUID = -5576851201959140955L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty(value = "创建人id")
    @Column(columnDefinition = "bigint(20) comment '创建人id'")
    private Long createdId;

    @ApiModelProperty(value = "客户号")
    @Column(columnDefinition = "varchar(20) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "电话号码")
    @Column(columnDefinition = "varchar(20) comment '电话号码'")
    private String contValue;

    @ApiModelProperty(value = "状态码 -1 等待呼叫 0 拨号中 1 接通等待中 2 通话中 3 挂断 4 手动结束")
    @Column(columnDefinition = "varchar(50) comment '状态码'")
    private String codeStatus;

    @ApiModelProperty(value = "通话时长")
    @Column(columnDefinition = "varchar(8) comment '通话时长'")
    private Long talkTime;

    @ApiModelProperty(value = "任务id")
    @Column(columnDefinition = "varchar(50) comment '任务id'")
    private String campaignId;

    @ApiModelProperty(value = "批次号")
    @Column(columnDefinition = "varchar(50) comment '批次号'")
    private String batchNum;

    @ApiModelProperty(value = "联系人id")
    @Column(columnDefinition = "bigint(20) comment '联系人id'")
    private Long contId;

    @ApiModelProperty(value = "话务流水id")
    @Column(columnDefinition = "varchar(64) comment '话务流水id'")
    private String callId;

    @ApiModelProperty(value = "通话状态")
    @Column(columnDefinition = "varchar(10) comment '通话状态'")
    private String callStatus;


    @ApiModelProperty(value = "业务场景编号")
    @Column(columnDefinition = "varchar(10) comment '通话状态'")
    private String circuitScene;

    @ApiModelProperty(value = "线路类型")
    @Column(columnDefinition = "varchar(10) comment '通话状态'")
    private String circuitType;

    @ApiModelProperty(value = "线路前缀")
    @Column(columnDefinition = "varchar(10) comment '通话状态'")
    private String circuitPrefix;

    @ApiModelProperty(value = "外显号码")
    @Column(columnDefinition = "varchar(10) comment '通话状态'")
    private String callingNumber;


}
