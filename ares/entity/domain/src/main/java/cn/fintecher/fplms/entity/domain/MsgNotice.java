package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.MsgNoticeType;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.NoticeMsgStatus;
import cn.fintecher.fplms.common.enums.NoticeMsgType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_msg_notice")
@org.hibernate.annotations.Table(appliesTo = "plc_msg_notice",comment = "消息通知表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class MsgNotice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("uid")
    @Column(columnDefinition = "varchar(350) COMMENT 'uid'")
    private String uid;

    @ApiModelProperty("通知类型")
    @Column(columnDefinition = "varchar(100) COMMENT '通知类型：TASK 任务流程通知,BUSINESS 业务跟进类通知'")
    @Enumerated(EnumType.STRING)
    private MsgNoticeType noticeType;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(100) COMMENT '客户号'")
    private String caseNumber;

    @ApiModelProperty("客户名称")
    @Column(columnDefinition = "varchar(350) COMMENT '客户名称'")
    private String customerName;

    @ApiModelProperty("消息类型")
    @Column(columnDefinition = "varchar(64) comment '消息类型: APPROVE 审批类,CASE_TURN 案件流出'")
    @Enumerated(EnumType.STRING)
    private NoticeMsgType msgType;

    @ApiModelProperty("消息名称")
    @Column(columnDefinition = "varchar(64) comment '消息名称: PAUSE_CASE 案件停催,PAUSE_CASE_ACTIVE 案件停催解除,CASE_TURN 案件流出," +
            "REPAY_APPOINTMENT 预约还款,NEXT_FOLLOW_UP 下次跟进,APP_LOGIN APP 登录,REAL_TIME_REPAYMENT 实时还款 " +
            "PRIVATE_SMS_TEMPLATE 私有短信模板审批'")
    @Enumerated(EnumType.STRING)
    private NoticeMsgName msgName;

    @ApiModelProperty("消息内容")
    @Column(columnDefinition = "varchar(512) comment '消息内容'")
    private String msgContent;

    @ApiModelProperty("发布时间")
    @Column(columnDefinition = "varchar(32) comment '消息状态: read 已读,unread 未读'")
    @Enumerated(EnumType.STRING)
    private NoticeMsgStatus msgStatus;

    @ApiModelProperty("通知对象")
    @Column(columnDefinition = "bigint(20) comment '通知对象'")
    private Long userId;

    @ApiModelProperty("通知时间")
    @Column(columnDefinition = "datetime comment '通知时间'")
    private Date noticeTime;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty("是否删除")
    @Column(columnDefinition = "int(1) comment '是否删除：0 未删除，1 已删除'")
    private Integer isDelete;
}
