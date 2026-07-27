package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * 失联修复虚拟Id表
 *
 * @Author generated
 * @Date 2026/03/09
 * @Desc 失联修复虚拟Id表
 */
@Data
@Entity
@Table(name = "plc_lost_contact_virtual_id")
@org.hibernate.annotations.Table(appliesTo = "plc_lost_contact_virtual_id", comment = "失联修复虚拟Id表")
public class PlcLostContactVirtualId {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) unsigned comment '主键'", unique = true)
    private Long id;

    @ApiModelProperty(value = "明细表ID")
    @Column(columnDefinition = "bigint(20) NOT NULL comment '明细表ID'")
    private Long detailId;

    @ApiModelProperty(value = "虚拟Id")
    @Column(columnDefinition = "varchar(50) NOT NULL comment '虚拟Id'")
    private String virtualId;

    @ApiModelProperty(value = "最近联系日期")
    @Column(columnDefinition = "datetime comment '最近联系日期'")
    private Date latelyContactTime;

    @ApiModelProperty(value = "最近接通时间")
    @Column(columnDefinition = "datetime comment '最近接通时间'")
    private Date latelyAnswerTime;

    @ApiModelProperty(value = "最近电话码")
    @Column(columnDefinition = "varchar(64) comment '最近电话码'")
    private String latelyPhoneCode;

    @ApiModelProperty(value = "创建人")
    @Column(columnDefinition = "varchar(150) NOT NULL comment '创建人'")
    private String createdBy;

    @ApiModelProperty(value = "更新人")
    @Column(columnDefinition = "varchar(150) NOT NULL comment '更新人'")
    private String updatedBy;

    @ApiModelProperty(value = "创建时间")
    @Column(columnDefinition = "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP comment '创建时间'", updatable = false, insertable = false)
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    @Column(columnDefinition = "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP comment '更新时间'", updatable = false, insertable = false)
    private Date updatedAt;

}
