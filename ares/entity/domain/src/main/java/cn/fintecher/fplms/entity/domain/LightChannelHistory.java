package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.Set;

@Data
@Entity
@Table(name = "plc_light_channel_history")
@org.hibernate.annotations.Table(appliesTo = "plc_light_channel_history",comment = "轻渠道实体历史表")
public class LightChannelHistory implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("队列代码")
    @Column(columnDefinition = "varchar(128) comment '队列代码'")
    private String queueCode;

    @ApiModelProperty("队列名称")
    @Column(columnDefinition = "varchar(64) comment '队列名称'")
    private String queueName;

    @ApiModelProperty(notes = "申请人代号")
    private String agentCode;

    @ApiModelProperty(notes = "渠道类型")
    @Column(columnDefinition = "varchar(32) comment '渠道类型:LIGHT_CHANNEL表示轻渠道'")
    @Enumerated(EnumType.STRING)
    private ChannelCategory channelCategory;

    @ApiModelProperty(notes = "渠道状态")
    @Column(columnDefinition = "varchar(32) comment '渠道状态:PENDING表示待审批；REJECT表示审批拒绝；ON表示已生效；OFF表示已停用'")
    @Enumerated(EnumType.STRING)
    private ApplyStatus channelStatus;

    @ApiModelProperty(notes = "启用状态")
    @Column(columnDefinition = "varchar(32) comment '启用标识:ENABLED表是开启；DISABLED表示停用'")
    @Enumerated(EnumType.STRING)
    private CommonState status;

    @ApiModelProperty(notes = "发送对象")
    @Column(columnDefinition = "varchar(32) comment '发送对象'")
    @Enumerated(EnumType.STRING)
    private Relationship relationship;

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

    @ApiModelProperty(notes = "注记")
    @Column(columnDefinition = "varchar(500) comment '注记'")
    private String remark;

    @ApiModelProperty("复核人")
    @Column(columnDefinition = "varchar(64) comment '复核人'")
    private  String reviewer;

    @ApiModelProperty("复合时间")
    @Column(columnDefinition = "datetime comment '复合时间'")
    private  Date reviewerDate;

    @ApiModelProperty("发送渠道设置")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "channelId")
    private Set<ChannelSetHistory> channelSetHistory;
}
