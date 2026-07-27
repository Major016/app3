package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_stop_collection_record")
@org.hibernate.annotations.Table(appliesTo = "plc_stop_collection_record", comment = "停催流水记录表")
public class StopCollectionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty(value = "业务流水号")
    @Column(columnDefinition = "varchar(64) COMMENT '业务流水号'")
    private String bizNo;

    @ApiModelProperty(value = "客户号")
    @Column(columnDefinition = "varchar(64) COMMENT '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "联系人id")
    @Column(columnDefinition = "bigint(20) COMMENT '联系人id'")
    private Long contId;

    @ApiModelProperty(value = "联系人姓名")
    @Column(columnDefinition = "varchar(128) COMMENT '联系人姓名'")
    private String contName;

    @ApiModelProperty(value = "联系人值")
    @Column(columnDefinition = "varchar(128) COMMENT '联系人值'")
    private String contValue;

    @ApiModelProperty(value = "停催状态表id")
    @Column(columnDefinition = "bigint(20) COMMENT '停催状态表id'")
    private Long stopCollectionId;

    @ApiModelProperty(value = "停催类型")
    @Column(columnDefinition = "varchar(32) COMMENT '停催类型 CASE=案件停催 PHONE=电话号码停催 SMS=短信停催'")
    private String stopType;

    @ApiModelProperty(value = "停催动作")
    @Column(columnDefinition = "varchar(32) COMMENT 'STOP=停催\\nSTOP_EXTEND=更新停催到日\\nSTOP_REMOVE=人工解除\\nSTOP_REMOVE_AUTO=自动解除'")
    private String stopAction;

    @ApiModelProperty(value = "停催开始/解除日期")
    @Column(columnDefinition = "date COMMENT '停催开始/解除日期'")
    private Date stopBizDate;

    @ApiModelProperty(value = "停催到期日")
    @Column(columnDefinition = "date COMMENT '停催到期日'")
    private Date stopEndDate;

    @ApiModelProperty(value = "申请号")
    @Column(columnDefinition = "varchar(64) COMMENT '申请号'")
    private String applyNo;

    @ApiModelProperty(value = "申请状态")
    @Column(columnDefinition = "varchar(32) COMMENT '申请状态\\nAPPLYING=申请中\\nPASS=通过\\nREFUSE=拒绝'")
    private String applyStatus;

    @ApiModelProperty(value = "申请时间")
    @Column(columnDefinition = "datetime COMMENT '申请时间'")
    private Date applyTime;

    @ApiModelProperty(value = "申请人用户id")
    @Column(columnDefinition = "bigint(20) COMMENT '申请人用户id'")
    private Long applyUserId;

    @ApiModelProperty(value = "申请人用户名")
    @Column(columnDefinition = "varchar(128) COMMENT '申请人用户名'")
    private String applyUserName;

    @ApiModelProperty(value = "申请人姓名")
    @Column(columnDefinition = "varchar(32) COMMENT '申请人姓名'")
    private String applyRealName;

    @ApiModelProperty(value = "来源系统名")
    @Column(columnDefinition = "varchar(64) COMMENT '来源系统名'")
    private String fromSystem;

    @ApiModelProperty(value = "原因")
    @Column(columnDefinition = "varchar(256) COMMENT '原因'")
    private String reason;

    @ApiModelProperty(value = "备注")
    @Column(columnDefinition = "varchar(256) COMMENT '备注'")
    private String remark;

    @ApiModelProperty(value = "审批人id")
    @Column(columnDefinition = "bigint(20) COMMENT '审批人id'")
    private Long approveUserId;

    @ApiModelProperty(value = "审批人用户名")
    @Column(columnDefinition = "varchar(128) COMMENT '审批人用户名'")
    private String approveUserName;

    @ApiModelProperty(value = "审批人姓名")
    @Column(columnDefinition = "varchar(32) COMMENT '审批人姓名'")
    private String approveRealName;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime COMMENT '创建时间'")
    private Date createdAt;

    @ApiModelProperty(value = "更新时间")
    @Column(columnDefinition = "datetime COMMENT '更新时间'")
    private Date updatedAt;

}
