package cn.fintecher.fplms.entity.managentment;

import cn.fintecher.fplms.common.enums.OperateType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/21 23:14
 */
@Data
@Entity
@Table(name = "plc_mobile_account_log")
@org.hibernate.annotations.Table(appliesTo = "plc_mobile_account_log", comment = "工作手机账号变更流水表")
public class MobileAccountLog implements Serializable {
    private static final long serialVersionUID = -1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("变更的plc_mobile_account 主键ID")
    @Column(columnDefinition = "bigint(20) NOT NULL COMMENT '变更的plc_mobile_account 中的主键id'")
    private Long mobileAccountId;

    @ApiModelProperty("员工用户名")
    @Column(columnDefinition = "varchar(50) NOT NULL DEFAULT '' COMMENT '员工用户名'")
    private String staffUserName;

    @ApiModelProperty("手机供应商")
    @Column(columnDefinition = "varchar(50) NOT NULL DEFAULT '' COMMENT '手机供应商'")
    private String mobileSupplier;

    @ApiModelProperty("手机账号")
    @Column(columnDefinition = "varchar(50) NOT NULL DEFAULT '' COMMENT '手机账号'")
    private String mobileAccount;

    @ApiModelProperty("设备号")
    @Column(columnDefinition = "varchar(64) NOT NULL COMMENT '设备号'")
    private String deviceId;

    @ApiModelProperty("卡槽1手机号")
    @Column(columnDefinition = "varchar(20) NOT NULL DEFAULT '' COMMENT '卡槽1手机号'")
    private String mobileNumber;

    @ApiModelProperty("当前卡槽(1/2)")
    @Column(columnDefinition = "tinyint(1) NOT NULL DEFAULT '1' COMMENT '当前卡槽(1/2)'")
    private Integer currentSimSlot;

    @ApiModelProperty("卡槽2手机号")
    @Column(name = "mobile_number_2", columnDefinition = "varchar(20) NOT NULL DEFAULT '' COMMENT '卡槽2手机号'")
    private String mobileNumber2;

    @ApiModelProperty("创建人")
    @Column(columnDefinition = "varchar(50) DEFAULT NULL COMMENT '创建人'")
    private String createdBy;

    @ApiModelProperty("更新人")
    @Column(columnDefinition = "varchar(50) DEFAULT NULL COMMENT '更新人'")
    private String updatedBy;

    @ApiModelProperty("是否删除")
    @Column(columnDefinition = "tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除'")
    private Boolean isDeleted;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'")
    private Date updatedAt;

    @ApiModelProperty("变更类型")
    @Column(columnDefinition = "varchar(64) comment '变更类型'")
    @Enumerated(EnumType.STRING)
    private OperateType changeType;

    @ApiModelProperty("失效时间")
    @Column(columnDefinition = "datetime COMMENT '失效时间'")
    private Date invalidDate;
}
