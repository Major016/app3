package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.Set;

/**
 * @Description 轻渠道实体类
 * @Date 2020/11/20 11:11
 **/
@Entity
@Table(name = "plc_light_channel")
@org.hibernate.annotations.Table(appliesTo = "plc_light_channel",comment = "轻渠道实体表")
@Data
public class LightChannel implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("队列代码")
    @Column(columnDefinition = "varchar(128) comment '队列代码'")
    private String queueCode;

    @ApiModelProperty(notes = "流程申请id")
    private Long queueApplyId;

    @ApiModelProperty(notes = "短信模板id(plc_sms_template表Id)")
    @Column(columnDefinition = "bigint(20) comment '短信模板id(plc_sms_template表Id)'")
    private Long smsTemplateId;

    @ApiModelProperty("队列名称")
    @Column(columnDefinition = "varchar(64) comment '队列名称'")
    private String queueName;

    @ApiModelProperty(notes = "申请人代号")
    private String agentCode;

    @ApiModelProperty(notes = "渠道类型")
    @Column(columnDefinition = "varchar(32) comment '渠道类型：LIGHT_CHANNEL表示轻渠道'")
    @Enumerated(EnumType.STRING)
    private ChannelCategory channelCategory;

    @ApiModelProperty(notes = "审批状态")
    @Column(columnDefinition = "varchar(32) comment '审批状态:PENDING表示待审批；REJECT表示审批拒绝；PASS；审批通过'")
    @Enumerated(EnumType.STRING)
    private ApplyStatus channelStatus;

    @ApiModelProperty(notes = "启用状态")
    @Column(columnDefinition = "varchar(32) comment '启用标识:ENABLED表是开启；DISABLED表示停用'")
    @Enumerated(EnumType.STRING)
    private CommonState status;

    @ApiModelProperty(notes = "发送对象")
    @Column(columnDefinition = "varchar(32) comment '发送对象：SELF表示本人；PARENT表示父母；SPOUSE表示配偶；CHILDREN表示子女；KINSMAN表示其他联系人；" +
            "CLASSMATE表示同学；COLLEAGUE表示同事；FRIEND表示朋友；BROTHER表示兄弟姐妹；RELATIVES表示亲戚；OFFICE表示单位'")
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
    private Set<ChannelSetting> channelSettingSet;
}
