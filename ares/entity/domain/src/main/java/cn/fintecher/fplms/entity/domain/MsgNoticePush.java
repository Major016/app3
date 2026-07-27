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
@Table(name = "plc_msg_notice_push")
@org.hibernate.annotations.Table(appliesTo = "plc_msg_notice_push",comment = "消息推送表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class MsgNoticePush {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(100) COMMENT '客户号'")
    private String caseNumber;


    @ApiModelProperty("消息名字")
    @Column(columnDefinition = "varchar(100) COMMENT '消息名字'")
    private String msgName;

    @ApiModelProperty("推送状态")
    @Column(columnDefinition = "varchar(100) COMMENT '推送状态'")
    private String pushStatus;

    @ApiModelProperty("通知对象")
    @Column(columnDefinition = "bigint(20) comment '通知对象'")
    private Long userId;


    @ApiModelProperty("原消息ID")
    @Column(columnDefinition = "bigint(20) comment '原消息ID'")
    private Long msgId;



    @ApiModelProperty("通知时间")
    @Column(columnDefinition = "datetime comment '通知时间'")
    private Date noticeTime;


    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'", updatable = false,insertable = false)
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'", updatable = false,insertable = false)
    private Date updatedAt;


}
