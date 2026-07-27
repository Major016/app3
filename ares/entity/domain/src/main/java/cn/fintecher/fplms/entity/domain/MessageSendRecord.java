package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.MessageStatus;
import cn.fintecher.fplms.common.enums.Relationship;
import cn.fintecher.fplms.common.enums.TemplateCategory;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;

/**
 * @author wxd
 * @Description 短信发送记录表
 * @Date 2018/12/18 10:39
 */

@Data
@Entity
@Table(name = "plc_message_send_record")
@org.hibernate.annotations.Table(appliesTo = "plc_message_send_record",comment = "短信发送记录表")
public class MessageSendRecord extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("案件id")
    @ManyToOne
    @JoinColumn(name = "case_id", columnDefinition = "bigint(20) comment '案件id'")
    private CaseInfo caseInfo;

    @ApiModelProperty(notes = "客户信息ID")
    @Column(columnDefinition = "bigint(20) COMMENT '客户信息ID'")
    private Long personalId;

    @ApiModelProperty(notes = "客户联系人ID")
    @Column(columnDefinition = "bigint(20) COMMENT '客户联系人ID'")
    private Long personalContactId;

    @ApiModelProperty(notes = "发送对象")
    @Column(columnDefinition = "varchar(32) COMMENT '发送对象'")
    private Relationship relationship;

    @ApiModelProperty(notes = "发送对象姓名")
    @Column(columnDefinition = "varchar(64) COMMENT '发送对象姓名'")
    private String targetName;

    @ApiModelProperty(notes = "发送电话号码")
    @Column(columnDefinition = "varchar(32) COMMENT '发送电话号码'")
    private String targetMobileNum;

    @ApiModelProperty("公司编码")
    @Column(columnDefinition = "varchar(64) COMMENT '公司编码'")
    private String companyCode;

    @Column(columnDefinition = "varchar(64) COMMENT '申请号'")
    @ApiModelProperty("申请号")
    private String caseNumber;

    @Column(columnDefinition = "varchar(64) COMMENT '客户姓名'")
    @ApiModelProperty("客户姓名")
    private String personalName;

    @Column(columnDefinition = "varchar(32) COMMENT ''")
    @ApiModelProperty("客户手机号")
    private String mobileNo;

    @Column(columnDefinition = "varchar(500) COMMENT '短信内容'")
    @ApiModelProperty("短信内容")
    private String messageContent;

    @ApiModelProperty(notes = "模版ID")
    @Column(columnDefinition = "bigint(20) COMMENT '模版ID'")
    private Long tempelateId;

    @ApiModelProperty(notes = "模版名称")
    @Column(columnDefinition = "varchar(32) COMMENT '模版名称'")
    private String tempelateName;

    @Column(columnDefinition = "varchar(32) COMMENT '发送状态'")
    @ApiModelProperty("发送状态")
    @Enumerated(EnumType.STRING)
    private MessageStatus messageStatus;

    @Column(columnDefinition = "varchar(50) COMMENT '发送类型'")
    @ApiModelProperty("发送类型")
    @Enumerated(EnumType.STRING)
    private TemplateCategory sendCategory;
}
