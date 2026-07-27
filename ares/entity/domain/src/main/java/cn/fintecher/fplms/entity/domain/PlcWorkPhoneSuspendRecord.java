package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * Title: 工作手机封卡记录表
 * Description: 工作手机封卡记录表
 * Copyright: 数禾科技 Copyright(c) 2024-06-12
 *
 * @author firekylin
 */
@Data
@Entity
@Table(name = "plc_work_phone_suspend_record")
@org.hibernate.annotations.Table(appliesTo = "plc_work_phone_suspend_record",comment = "工作手机封卡记录表")
public class PlcWorkPhoneSuspendRecord {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;
    /**
     * 操作人ID
     */
    @ApiModelProperty(value = "操作人ID")
    @Column(columnDefinition = "bigint(20) comment '操作人ID'")
    private Long operatorId;
    /**
     * [SENSITIVE]主叫号码
     */
    @ApiModelProperty(value = "主叫号码")
    @Column(columnDefinition = "varchar(50) comment '主叫号码'")
    private String ani;
    /**
     * [SENSITIVE]被叫号码
     */
    @ApiModelProperty(value = "被叫号码")
    @Column(columnDefinition = "varchar(50) comment '被叫号码'")
    private String dnis;
    /**
     * 测试场景:SIM-封卡,TMPLT-模版
     */
    @ApiModelProperty(value = "测试场景:SIM-封卡,TMPLT-模版")
    @Column(columnDefinition = "varchar(50) comment '测试场景:SIM-封卡,TMPLT-模版'")
    private String testScene;
    /**
     * 测试类型:SMS-短信,CALL-话务
     */
    @ApiModelProperty(value = "测试类型:SMS-短信,CALL-话务")
    @Column(columnDefinition = "varchar(50) comment '测试类型:SMS-短信,CALL-话务'")
    private String testType;
    /**
     * 运营商:CMCC-中国移动,CT-中国电信,CU-中国联通
     */
    @ApiModelProperty(value = "运营商")
    @Column(columnDefinition = "varchar(50) comment '运营商'")
    private String tspType;
    /**
     * 发送时间
     */
    @ApiModelProperty(value = "发送时间")
    @Column(columnDefinition = "datetime comment '发送时间'")
    private Date sendTime;
    /**
     * 工作手机deviceId
     */
    @ApiModelProperty(value = "工作手机deviceId")
    @Column(columnDefinition = "varchar(100) comment '工作手机deviceId'")
    private String deviceId;
    /**
     * 工作手机账号
     */
    @ApiModelProperty(value = "工作手机账号")
    @Column(columnDefinition = "varchar(50) comment '工作手机账号'")
    private String mobileAccount;
    /**
     * 短信内容
     */
    @ApiModelProperty(value = "短信内容")
    @Column(columnDefinition = "varchar(500) comment '短信内容'")
    private String content;
    /**
     * 短信场景
     */
    @ApiModelProperty(value = "短信场景")
    @Column(columnDefinition = "varchar(50) comment '短信场景'")
    private String smsScene;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'", updatable = false,insertable = false)
    private Date createdAt;
    /**
     * 更新时间
     */
    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'", updatable = false,insertable = false)
    private Date updatedAt;

    /**
     * 供应商
     */
    @ApiModelProperty(value = "渠道")
    @Column(columnDefinition = "varchar(50) '渠道'")
    private String supplier;
}
