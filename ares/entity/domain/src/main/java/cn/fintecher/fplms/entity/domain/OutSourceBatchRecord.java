package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Set;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/15 11:44
 * @Description:
 */
@Data
@Entity
@Table(name = "plc_out_source_batch_record")
@org.hibernate.annotations.Table(appliesTo = "plc_out_source_batch_record",comment = "委外批次列表")
public class OutSourceBatchRecord implements Serializable {

    private static final long serialVersionUID = 3793319057764637664L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id",nullable = false,columnDefinition = "bigint(20) comment 主键ID ",unique = true)
    private Long id;

    @ApiModelProperty("批次号")
    @Column(name="batch_no",nullable = false,columnDefinition = "varchar(100) comment '批次号'")
    private String batchNo;

    @ApiModelProperty("委外客户")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_no")
    private Set<OutSourceCustomer> outSourceCustomer;

    @ApiModelProperty("申请号")
    @Column(name="apply_no",nullable = false,columnDefinition = "varchar(100) comment '申请号'")
    private String applyNo;

    @ApiModelProperty("公司ID")
    @Column(nullable = false,columnDefinition = "bigint(20) comment '公司ID'")
    private Long companyId;

    @ApiModelProperty("公司名称")
    @Column(nullable = false,columnDefinition = "varchar(150) comment '公司名称'")
    private String companyName;

    @ApiModelProperty("公司Code")
    @Column(nullable = false,columnDefinition = "varchar(150) comment '公司Code'")
    private String companyCode;

    @ApiModelProperty("批次状态")
    @Column(nullable = false,columnDefinition = "varchar(64) comment '批次状态'")
    @Enumerated(value = EnumType.STRING)
    private ApplyStatus status;

    @ApiModelProperty("批次手别")
    @Column(columnDefinition = "varchar(64) comment '批次手别'")
    private String handLevel;

    @ApiModelProperty("案件数量")
    @Column(columnDefinition = "int(20) comment '案件数量'")
    private Integer caseAmount;

    @ApiModelProperty("逾期总金额")
    @Column(columnDefinition = "decimal(18,6)comment '逾期总金额'")
    private BigDecimal totalOverdueAmount;

    @ApiModelProperty("欠款总金额")
    @Column(columnDefinition = "decimal(18,6) comment '欠款总金额'")
    private BigDecimal totalUnpaidAmount;

    @ApiModelProperty("委外开始时间")
    @Column(columnDefinition = "date comment '委外开始时间'")
    @JSONField(format = "yyyy-MM-dd")
    private Date entrustStartDate;

    @ApiModelProperty("委外到期日期")
    @Column(columnDefinition = "date comment '委外到期日期'")
    @JSONField(format = "yyyy-MM-dd")
    private Date entrustEndDate;

    @ApiModelProperty("人工标识")
    @Column(columnDefinition = "varchar(150) comment '人工标识'")
    private String manualFlag;

    @ApiModelProperty("审批时间")
    @Column(columnDefinition = "date comment '审批时间'")
    @JSONField(format = "yyyy-MM-dd")
    private Date approvalAt;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("创建人ID")
    @Column(columnDefinition = "bigint(20) comment '创建人ID'")
    private Long createdId;

    @ApiModelProperty("创建人姓名")
    @Column(columnDefinition = "varchar(150) comment '创建人姓名'")
    private String createdRealName;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '更新时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("修改人ID")
    @Column(columnDefinition = "bigint(20) comment '修改人ID'")
    private Long updatedId;

    @ApiModelProperty("修改人姓名")
    @Column(columnDefinition = "varchar(150) comment '修改人姓名'")
    private String updatedRealName;

    @ApiModelProperty("生成委外文件状态")
    @Column(name ="file_status",nullable = false,columnDefinition = "varchar(64) comment '生成委外文件状态'")
    private String fileStatus;

    @ApiModelProperty("生成委外文件失败原因")
    @Column(name ="fail_reason",nullable = false,columnDefinition = "varchar(200) comment '生成委外文件失败原因'")
    private String failReason;

    @ApiModelProperty("委外文件生成时间")
    @Column(name ="file_created_at",columnDefinition = "datetime comment '委外文件生成时间'")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date fileCreatedAt;

    @ApiModelProperty("机构id")
    @Column(columnDefinition = "bigint comment '机构id'")
    private Long deptId;

    @ApiModelProperty("机构渠道")
    @Column(columnDefinition = "varchar(50) comment '机构渠道'")
    private String tenantCode;


}
