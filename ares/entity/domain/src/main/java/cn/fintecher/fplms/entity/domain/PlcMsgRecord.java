package cn.fintecher.fplms.entity.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_msg_record")
@org.hibernate.annotations.Table(appliesTo = "plc_msg_record",comment = "发送流水记录表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PlcMsgRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("用户ID")
    @Column(name = "uid", columnDefinition = "varchar(350) COMMENT '用户ID'")
    private String uid;

    @ApiModelProperty("发送时间")
    @Column(name = "send_time", columnDefinition = "datetime COMMENT '发送时间'")
    private Date sendTime;

    @ApiModelProperty("案件编号")
    @Column(name = "case_number", columnDefinition = "varchar(350) COMMENT '案件编号'")
    private String caseNumber;

    @ApiModelProperty("联系人姓名")
    @Column(name = "cont_name", columnDefinition = "varchar(350) COMMENT '联系人姓名'")
    private String contName;

    @ApiModelProperty("社会关系（亲属）")
    @Column(name = "social_relation", columnDefinition = "varchar(100) COMMENT '社会关系（亲属）'")
    private String socialRelation;

    @ApiModelProperty("手机号")
    @Column(name = "phone", columnDefinition = "varchar(120) COMMENT '手机号'")
    private String phone;

    @ApiModelProperty("模版号")
    @Column(name = "sms_template", columnDefinition = "varchar(50) COMMENT '模版号'")
    private String smsTemplate;

    @ApiModelProperty("模版标题")
    @Column(name = "sms_template_title", columnDefinition = "varchar(150) COMMENT '模版标题'")
    private String smsTemplateTitle;

    @ApiModelProperty("发送内容")
    @Column(name = "sms_content", columnDefinition = "varchar(512) COMMENT '发送内容'")
    private String smsContent;

    @ApiModelProperty("发送内容")
    @Column(name = "lawyer_letter_serial", columnDefinition = "varchar(512) COMMENT '律师函流水号'")
    private String lawyerLetterSerial;

    @ApiModelProperty("发送状态")
    @Column(name = "sms_status", columnDefinition = "int(2) COMMENT '发送状态'")
    private String smsStatus;

    @ApiModelProperty("请求流水号")
    @Column(name = "req_serial", columnDefinition = " varchar(512) COMMENT '请求流水号'")
    private String reqSerial;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
