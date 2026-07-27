package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.PhoneRank;
import cn.fintecher.fplms.common.enums.Priority;
import cn.fintecher.fplms.common.enums.SendChannel;
import cn.fintecher.fplms.common.enums.SendType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description 渠道催收(短信 Emial等)设置历史
 * @Date 2020/11/20 11:24
 **/
@Entity
@Data
@Table(name = "plc_channel_set_history")
@org.hibernate.annotations.Table(appliesTo = "plc_channel_set_history",comment = "渠道催收设置历史表")
public class ChannelSetHistory implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty(notes = "发送时间类别")
    @Column(columnDefinition = "varchar(32) comment '发送时间类别：PAYDAY_BEFORE表示还款日前；PAYDAY_AFTER表示还款日后；BILL_BEFORE表示账单日前；BILL_AFTER表示账单日后'")
    @Enumerated(EnumType.STRING)
    private SendType sendType;

    @ApiModelProperty("渠道Id")
    @Column(columnDefinition = "bigint(20) COMMENT '渠道Id'")
    private Long channelId;

    @ApiModelProperty("天数")
    @Column(columnDefinition = "int(4) COMMENT '天数'")
    private Integer days;

    @ApiModelProperty(notes = "电话等级")
    @Column(columnDefinition = "varchar(32) comment '电话等级'")
    private String priority;

    @ApiModelProperty(notes = "发送渠道")
    @Column(columnDefinition = "varchar(32) comment '发送渠道：SMS表示SMS；EMAIL表示EMAIL；APP表示APP；WE_CHAT表示微信'")
    @Enumerated(EnumType.STRING)
    private SendChannel sendChannel;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date timeCreated;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(64) comment '创建人姓名'")
    private String createName;

    @ApiModelProperty("修改人姓名")
    @Column(columnDefinition = "varchar(64) comment '修改人姓名'")
    private String updateName;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date timeModified;

    @ApiModelProperty("选择的短信模板")
    @Column(columnDefinition = "varchar(64) comment '选择的短信模板'")
    private String smsTemplateId;
}
