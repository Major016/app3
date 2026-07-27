package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

/**
 * 失联修复明细实体，承载工作台按钮状态和失联辅助联系人展示所依赖的修复结果数据。
 *
 * @Author generated
 * @Date 2026/03/09
 * @Desc 失联修复明细表
 */
@Data
@Entity
@Table(name = "plc_lost_contact_detail")
@org.hibernate.annotations.Table(appliesTo = "plc_lost_contact_detail", comment = "失联修复明细表")
public class PlcLostContactDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, columnDefinition = "bigint(20) unsigned comment '主键'", unique = true)
    private Long id;

    @ApiModelProperty(value = "批次号")
    @Column(columnDefinition = "varchar(32) NOT NULL comment '批次号'")
    private String batchNo;

    @ApiModelProperty(value = "客户UID")
    @Column(columnDefinition = "varchar(100) NOT NULL comment '客户UID'")
    private String uid;

    @ApiModelProperty(value = "客户号")
    @Column(columnDefinition = "varchar(100) NOT NULL comment '客户号'")
    private String caseNumber;

    @ApiModelProperty(value = "送修号码对应的联系人ID")
    @Column(columnDefinition = "bigint(20) comment '送修号码对应的联系人ID'")
    private Long contactId;

    @ApiModelProperty(value = "送修时间")
    @Column(columnDefinition = "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP comment '送修时间'")
    private Date submitTime;

    @ApiModelProperty(value = "状态：PROCESSING-报送中，SUCCESS-修复成功，FAILED-修复失败")
    @Column(columnDefinition = "varchar(20) NOT NULL comment '状态'")
    private String status;

    @ApiModelProperty(value = "修复标示")
    @Column(columnDefinition = "varchar(100) comment '修复标示'")
    private String repairType;

    @ApiModelProperty(value = "修复成功时间")
    @Column(columnDefinition = "datetime comment '修复成功时间'")
    private Date repairSuccessTime;

    @ApiModelProperty(value = "修复到期时间")
    @Column(columnDefinition = "datetime comment '修复到期时间'")
    private Date repairExpireTime;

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
