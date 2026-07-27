package cn.fintecher.fplms.entity.domain;


import cn.fintecher.fplms.common.enums.Relationship;
import cn.fintecher.fplms.common.enums.SendResult;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_email_record")
@org.hibernate.annotations.Table(appliesTo = "plc_email_record",comment = "邮件发送记录表")
public class EmailRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "case_number",columnDefinition = "varchar(100) COMMENT '账户号'")
    @ApiModelProperty(notes = "账户号")
    private String caseNumber;

    @Column(columnDefinition = "varchar(20) comment '联系人类型'")
    @ApiModelProperty(value = "联系人类型")
    @Enumerated(EnumType.STRING)
    private Relationship relation;

    @Column(columnDefinition = "varchar(20) comment '发送状态'")
    @ApiModelProperty(value = "发送状态")
    @Enumerated(EnumType.STRING)
    private SendResult sendResult;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(40) comment '客户号'")
    private String personalNo;

    @ApiModelProperty("客户姓名")
    @Column(columnDefinition = "varchar(100) comment '客户姓名'")
    private String personalName;

    @Column(columnDefinition = "varchar(100) comment '证件号码'")
    private String idCard;

    @Column(columnDefinition = "varchar(30) COMMENT '手机号'")
    @ApiModelProperty(value = "手机号")
    private String  mobileNo;

    @Column(columnDefinition = "varchar(100) COMMENT '邮箱地址'")
    @ApiModelProperty(value = "邮箱地址")
    private String  email;

    @Column(columnDefinition = "varchar(100) COMMENT '所属队列'")
    @ApiModelProperty(value = "所属队列")
    private String  queueCode;

    @Column(columnDefinition = "varchar(100) COMMENT '模板名称'")
    @ApiModelProperty(value = "模板名称")
    private String  templateName;

    @Column(columnDefinition = "varchar(128) COMMENT '邮件主题'")
    @ApiModelProperty(value = "邮件主题")
    private String  topic;

    @Column(columnDefinition = "varchar(500) COMMENT '邮件内容'")
    @ApiModelProperty(value = "邮件内容")
    private String  content;

    @Column(columnDefinition = "varchar(64) COMMENT '经办代号'")
    @ApiModelProperty(value = "经办代号")
    private String  agentCode;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdTime;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(64) comment '创建人姓名'")
    private String createName;

    @ApiModelProperty("修改人姓名")
    @Column(columnDefinition = "varchar(64) comment '修改人姓名'")
    private String updateName;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "timestamp comment '修改时间'")
    private Date modifiedTime;

}
