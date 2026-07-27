package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.model.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 *  @author guoqiang.ma
 */
@Data
@Entity
@Table(name = "plc_sms_record")
@org.hibernate.annotations.Table(appliesTo = "plc_sms_record",comment = "短信发送记录表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SmsRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "与客户关系")
    @Column(columnDefinition = "varchar(32) COMMENT '与客户关系'")
    private String customerRelationship;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(100) COMMENT '客户号'")
    private String caseNumber;

    @ApiModelProperty("客户姓名")
    @Column(columnDefinition = "varchar(32) comment '客户姓名'")
    private String customerName;

    @ApiModelProperty("手机号")
    @Column(columnDefinition = "varchar(32) comment '手机号'")
    private String phone;

    @ApiModelProperty("模板名称")
    @Column(columnDefinition = "varchar(128) comment '模板名称'")
    private String templateName;

    @ApiModelProperty("短信内容")
    @Column(columnDefinition = "varchar(512) comment '短信内容'")
    private String smsContent;

    @ApiModelProperty("发送状态")
    @Column(columnDefinition = "int(2) comment '发送状态'")
    private Integer smsStatus;

    @ApiModelProperty("失败原因")
    @Column(columnDefinition = "varchar(500) comment '经办账号'")
    private String errorContent;
    @ApiModelProperty("模板代码")
    @Column(columnDefinition = "varchar(32) comment '模板代码'")
    private String templateCode;
    @ApiModelProperty("可调整金额")
    @Column(columnDefinition = "decimal(18,6) comment '可调整金额'")
    private BigDecimal adjustableAmount;

    @ApiModelProperty("渠道")
    @Column(columnDefinition = "varchar(32) comment 'ORIGINAL-数禾短信固有渠道,AO_CHUANG=奥创工作手机短信，默认为ORIGINAL'")
    private String channel;

    @ApiModelProperty("业务流水号")
    @Column(columnDefinition = "varchar(64) comment '业务流水号'")
    private String bizNo;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;
    @ApiModelProperty("操作人Id")
    @Column(columnDefinition = "bigint(20) comment '操作人Id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(30) comment '操作人姓名'")
    private String operatorRealName;

    @ApiModelProperty("短信类型")
    @Column(columnDefinition = "varchar(30) comment '短信类型：SEND 发送 RECEIVE 接收'")
    private String smsType;

    @ApiModelProperty("sim卡手机号")
    @Column(columnDefinition = "varchar(30) comment 'sim卡手机号'")
    private String simPhone;
}
