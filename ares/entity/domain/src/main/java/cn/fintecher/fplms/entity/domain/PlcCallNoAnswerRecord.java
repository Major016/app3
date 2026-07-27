package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author tzl
 * @Date 2021/6/4 20:36
 * @Desc
 */
@Data
@Entity
@Table(name = "plc_call_no_answer_record")
@org.hibernate.annotations.Table(appliesTo = "plc_call_no_answer_record", comment = "呼入未接听记录实体表")
public class PlcCallNoAnswerRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "通话ID")
    @Column(columnDefinition = "varchar(64) comment '通话ID'")
    private String callId;

    @ApiModelProperty(value = "客户号")
    @Column(columnDefinition = "varchar(64) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "uid")
    @Column(columnDefinition = "varchar(64) comment 'uid'")
    private String uid;

    @ApiModelProperty(value = "主叫号码")
    @Column(columnDefinition = "varchar(32) comment '主叫号码'")
    private String ani;

    @ApiModelProperty(value = "被叫号码")
    @Column(columnDefinition = "varchar(32) comment '被叫号码'")
    private String dnis;

    @ApiModelProperty(value = "易迅业务流水id")
    @Column(columnDefinition = "varchar(64) comment '易迅业务流水id'")
    private String connId;

    @ApiModelProperty(value = "客户联系人表id")
    @Column(columnDefinition = "bigint(20) comment '客户联系人表id'")
    private Long contactId;

    @ApiModelProperty(value = "联系人姓名")
    @Column(columnDefinition = "varchar(32) comment '联系人姓名'")
    private String contactName;

    @ApiModelProperty(value = "呼叫类型")
    @Column(columnDefinition = "int(10) comment '呼叫类型'")
    private Integer callType;

    @ApiModelProperty(value = "回拨状态")
    @Column(columnDefinition = "tinyint(3) comment '回拨状态'")
    private Byte recallStatus;

    @ApiModelProperty(value = "呼入时间YYYYMMDDHHMMSS")
    @Column(columnDefinition = "datetime comment '拨打时间YYYYMMDDHHMMSS'")
    private Date callTime;

    @ApiModelProperty(value = "回拨时间YYYYMMDDHHMMSS")
    @Column(columnDefinition = "datetime comment '回拨时间YYYYMMDDHHMMSS'")
    private Date recallTime;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;


    @ApiModelProperty(value = "应处理人")
    @Column(columnDefinition = "bigint(20) comment '应处理人'")
    private Long responsibleId;

    @ApiModelProperty(value = "业务场景编号")
    @Column(columnDefinition = "varchar(100) comment '业务场景编号'")
    private String businessCode;

    @ApiModelProperty(value = "坐席编号")
    @Column(columnDefinition = "varchar(50) comment '坐席编号'")
    private String agentId;
}


