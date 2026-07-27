package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author lyf
 * @Date 2023/1/6 14:52
 * @Desc
 */
@Data
@Entity
@Table( name ="plc_ai_call_record")
@org.hibernate.annotations.Table(appliesTo = "plc_ai_call_record",comment = "ai电话流水表")
public class PlcAICallRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment 'null'")
    private Long id;

    @ApiModelProperty("ai唯一流水号")
    @Column(columnDefinition = "varchar(64) comment 'ai唯一流水号'")
    private String  aiCallSerial;

    @ApiModelProperty("供应商侧一通电话唯一流水号")
    @Column(columnDefinition = "varchar(64) comment '供应商侧一通电话唯一流水号'")
    private String  connId;

    @ApiModelProperty("客户编号")
    @Column(columnDefinition = "varchar(64) comment '客户编号'")
    private String  caseNumber;

    @ApiModelProperty("ai供应商:jietong:捷通")
    @Column(columnDefinition = "varchar(64) comment 'ai供应商:jietong:捷通'")
    private String  aiServiceType;

    @ApiModelProperty("话务供应商")
    @Column(columnDefinition = "varchar(64) comment '话务供应商'")
    private String  telService;

    @ApiModelProperty("呼入时间")
    @Column(columnDefinition = "datetime comment '呼入时间'")
    private Date  callinTime;

    @ApiModelProperty("应答状态:busy:忙，feed：接通")
    @Column(columnDefinition = "varchar(64) comment '应答状态:busy:忙，feed：接通'")
    private String  answerStatus;


    @ApiModelProperty("操作人")
    @Column(columnDefinition = "bigint(20) comment '操作人'")
    private Long  operatorId;

    @ApiModelProperty("主叫号码")
    @Column(columnDefinition = "varchar(64) comment '主叫号码'")
    private String  ani;

    @ApiModelProperty("路由编号")
    @Column(columnDefinition = "varchar(64) comment '路由编号'")
    private String  routeNo;



    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'" , updatable = false,insertable = false)
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'" , updatable = false,insertable = false)
    private Date updatedAt;

}
