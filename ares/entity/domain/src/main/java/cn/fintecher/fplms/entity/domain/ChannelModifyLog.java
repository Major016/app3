package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.Operation;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_channel_modify_log")
@org.hibernate.annotations.Table(appliesTo = "plc_channel_modify_log",comment = "队列修改日志表")
public class ChannelModifyLog implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键ID'")
    private Long id;

    @ApiModelProperty(notes = "队列ID")
    @Column(columnDefinition = "bigint(20) comment '队列ID'")
    private Long queueId;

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

    @ApiModelProperty(notes = "流程申请id")
    @Column(columnDefinition = "bigint(20) comment '流程申请id'")
    private Long applyId;

    @ApiModelProperty(notes = "操作类型")
    @Column(columnDefinition = "varchar(32) comment '操作类型:ADD表示新增；UPDATE表示修改'")
    @Enumerated(EnumType.STRING)
    private Operation operation;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "history_id", columnDefinition = "bigint(20) comment '修改ID'")
    @ApiModelProperty(notes = "操作历史")
    private LightChannelHistory lightChannelHistory;
}
