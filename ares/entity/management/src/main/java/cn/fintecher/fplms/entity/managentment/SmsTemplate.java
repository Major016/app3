package cn.fintecher.fplms.entity.managentment;


import cn.fintecher.fplms.common.enums.ContentTypeEnum;
import cn.fintecher.fplms.common.enums.SmsPrivatizationEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * @Author: maguoqiang
 * @Date: 2020-12-01 10:12
 * @Description: 短信模板
 */
@Data
@Entity
@Table(name = "plc_sms_template")
@org.hibernate.annotations.Table(appliesTo = "plc_sms_template", comment = "短信模板表")
public class SmsTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("模板代码")
    @Column(columnDefinition = "varchar(32) comment '模板代码'")
    private String templateCode;

    @ApiModelProperty("模板名称")
    @Column(columnDefinition = "varchar(128) comment '模板名称'")
    private String templateName;

    @ApiModelProperty("模板类型")
    @Column(columnDefinition = "varchar(64) comment '模板类型'")
    private String templateType;

    @ApiModelProperty("限发次数")
    @Column(columnDefinition = "int(6) comment '限发次数'")
    private Integer confinedNumber;

    @ApiModelProperty("逾期天数始")
    @Column(columnDefinition = "int(10) comment '逾期天数始'")
    private Integer startOverdue;

    @ApiModelProperty("逾期天数末")
    @Column(columnDefinition = "int(10) comment '逾期天数末'")
    private Integer endOverdue;

    @ApiModelProperty("模板状态0启用1停用")
    @Column(columnDefinition = "int(2) comment '模板状态'")
    private Integer archive;

    @ApiModelProperty("模板内容")
    @Column(columnDefinition = "varchar(300) comment '模板内容'")
    private String templateContent;

    @ApiModelProperty(value = "删除状态  0：未删除 1：已删除")
    @Column(columnDefinition = "int(3) comment '删除状态  0：未删除 1：已删除'")
    private Integer deleteStatus;

    @ApiModelProperty(value = "使用渠道  ORIGINAL-数禾短信固有渠道,AO_CHUANG=奥创工作手机短信，默认为ORIGINAL")
    @Column(columnDefinition = "varchar(32) comment '删除状态  0：未删除 1：已删除'")
    private String channel;

    @ApiModelProperty(value = "草稿模板的关联id,表内关联")
    @Column(columnDefinition = "bigint(20) comment '草稿模板的关联id,表内关联'")
    private Long draftRelationId;

    @ApiModelProperty(value = "plc_case_apply_record表的申请号apply_no")
    @Column(columnDefinition = "varchar(32) comment 'plc_case_apply_record表的申请号apply_no'")
    private String applyNo;

    @ApiModelProperty("创建人id")
    @Column(columnDefinition = "bigint(20) comment '创建人Id'")
    private Long operatorId;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(100) comment '创建人姓名'")
    private String  operatorRealName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty(value = "修改人ID")
    @Column(columnDefinition = "bigint(20) comment '修改人ID'")
    private Long updatedId;

    @ApiModelProperty(value = "修改人姓名")
    @Column(columnDefinition = "varchar(255) comment '修改人姓名'")
    private String updatedRealName;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

    @ApiModelProperty(value = "本人：1；三方：2；全部：3")
    private Integer sendType;

    @ApiModelProperty(value = "租户编码")
    @Column
    private String tenantCode;
    
    @ApiModelProperty("内容类型")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '内容类型'")
    private ContentTypeEnum contentType;

    @ApiModelProperty("公私属性")
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50) comment '公私属性'")
    private SmsPrivatizationEnum privatization;

}
