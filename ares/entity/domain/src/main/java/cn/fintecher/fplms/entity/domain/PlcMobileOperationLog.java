package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/18 16:11
 */
@Data
@Entity
@Table(name = "plc_mobile_operation_log")
@org.hibernate.annotations.Table(appliesTo = "plc_mobile_operation_log", comment = "工作手机操作流水表")
public class PlcMobileOperationLog implements Serializable {
    private static final long serialVersionUID = -1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) comment '主键ID'", unique = true)
    private Long id;

    @ApiModelProperty("操作流水号")
    @Column(columnDefinition = "varchar(50)  COMMENT '操作流水号'")
    private String bizId;

    @ApiModelProperty("手机供应商")
    @Column(columnDefinition = "varchar(50)  COMMENT '手机供应商'")
    private String supplier;

    @ApiModelProperty("操作类型")
    @Column(columnDefinition = "varchar(50) NOT NULL DEFAULT '' COMMENT '操作类型'")
    private String type;

    @ApiModelProperty("发起渠道")
    @Column(columnDefinition = "varchar(64)  COMMENT '发起渠道'")
    private String channel;

    @ApiModelProperty("设备号")
    @Column(columnDefinition = "varchar(20) NOT NULL  COMMENT '设备号'")
    private String deviceId;

    @ApiModelProperty("工作手机号")
    @Column(columnDefinition = "varchar(20) NOT NULL  COMMENT '工作手机号'")
    private String mobileNumber;

    @ApiModelProperty("状态")
    @Column(columnDefinition = "varchar(50) DEFAULT NULL COMMENT '状态'")
    private String status;

    @ApiModelProperty("审批申请号")
    @Column(columnDefinition = "varchar(50) DEFAULT NULL COMMENT '审批申请号'")
    private String applyNo;

    @ApiModelProperty("原因")
    @Column(columnDefinition = "varchar(50) NOT NULL  COMMENT '原因'")
    private String reason;

    @ApiModelProperty("操作人id")
    @Column(columnDefinition = "bigint(10) NOT NULL  COMMENT '操作人id'")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    @Column(columnDefinition = "varchar(50) NOT NULL  COMMENT '操作人姓名'")
    private String operatorUserName;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'")
    private Date updatedAt;
}
