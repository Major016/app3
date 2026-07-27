package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: OutAllotResult
 *
 * @author: feiyang.duan
 * @date: 2022/9/13 1:58 PM
 * @description: 委外算法分配结果
 */
@Data
@Entity
@Table(name = "plc_out_allot_result")
@org.hibernate.annotations.Table(appliesTo = "plc_out_allot_result", comment = "自动委外公司案件分配结果表")
public class OutAllotResult implements Serializable {

    private static final long serialVersionUID = -1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ApiModelProperty("规则码")
    @Column(columnDefinition = "varchar(128) comment '规则码'")
    private String ruleCode;

    @ApiModelProperty("批次号")
    @Column(columnDefinition = "varchar(128) comment '批次号'")
    private String batchNo;

    @ApiModelProperty("客户号")
    @Column(columnDefinition = "varchar(64) comment '客户号'")
    private String caseNumber;

    @ApiModelProperty("案件金额")
    @Column(columnDefinition = "decimal(20,4) comment '案件金额'")
    private BigDecimal amount;

    @ApiModelProperty("委外公司id")
    @Column(columnDefinition = "bigint(20) comment '委外公司id'")
    private Long companyId;

    @ApiModelProperty("分配状态")
    @Column(columnDefinition = "bigint(20) comment 'SUCCESS=成功 FAILED=失败'")
    private String distributeStatus;

    @ApiModelProperty("失败说明")
    @Column(columnDefinition = "varchar(512) comment '失败说明'")
    private String failedContent;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    @Column(columnDefinition = "datetime comment '修改时间'")
    private Date updatedAt;

}
