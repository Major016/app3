package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/15 11:44
 * @Description:
 */
@Data
@Entity
@Table(name = "plc_out_source_batch_record_temp")
@org.hibernate.annotations.Table(appliesTo = "plc_out_source_batch_record_temp",comment = "委外批次列表临时表")
public class OutSourceBatchRecordTemp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id",nullable = false,columnDefinition = "bigint(20) comment 主键ID ",unique = true)
    private Long id;

    @ApiModelProperty("批次号")
    @Column(nullable = false,columnDefinition = "varchar(100) comment '批次号'")
    private String batchNo;

    @ApiModelProperty("申请号")
    @Column(name="apply_no",nullable = false,columnDefinition = "varchar(100) comment '申请号'")
    private String applyNo;

    @ApiModelProperty("委外公司ID")
    @Column(nullable = false,columnDefinition = "bigint(20) comment '委外公司ID'")
    private Long companyId;

    @ApiModelProperty(" 委外公司名称")
    @Column(nullable = false,columnDefinition = "varchar(150) comment '委外公司名称'")
    private String companyName;

    @ApiModelProperty("委外公司code")
    @Column(nullable = false,columnDefinition = "varchar(150) comment '委外公司code'")
    private String companyCode;

    @ApiModelProperty("批次状态")
    @Column(nullable = false,columnDefinition = "varchar(64) comment '批次状态'")
    @Enumerated(value = EnumType.STRING)
    private ApplyStatus status;

    @ApiModelProperty("批次手别")
    @Column(columnDefinition = "varchar(64) comment '批次手别'")
    private String handLevel;

    @ApiModelProperty("案件数量")
    @Column(columnDefinition = "bigint(20) comment '案件数量'")
    private Integer caseAmount;

    @ApiModelProperty("逾期总金额")
    @Column(columnDefinition = "decimal(18,6)comment '逾期总金额'")
    private BigDecimal totalOverdueAmount;

    @ApiModelProperty("欠款总金额")
    @Column(columnDefinition = "decimal(18,6) comment '欠款总金额'")
    private BigDecimal totalUnpaidAmount;

    @ApiModelProperty("委外到期日期")
    @Column(columnDefinition = "date comment '委外到期日期'")
    private Date entrustEndDate;

    @ApiModelProperty("人工标识")
    @Column(columnDefinition = "varchar(150) comment '人工标识'")
    private String manualFlag;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("创建人ID")
    @Column(columnDefinition = "bigint(20) comment '创建人ID'")
    private Long createdId;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(150) comment '创建人姓名'")
    private String createdRealName;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '更新时间'")
    private Date updatedAt;

    @ApiModelProperty("机构id")
    @Column(columnDefinition = "bigint comment '机构id'")
    private Long deptId;

    @ApiModelProperty("机构渠道")
    @Column(columnDefinition = "varchar(50) comment '机构渠道'")
    private String tenantCode;

}
