package cn.fintecher.fplms.entity.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "plc_batch_job_status_child")
@org.hibernate.annotations.Table(appliesTo = "plc_batch_job_status_child",comment = "子任务实体表")
public class BatchJobStatusChild {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键'")
    private long id;

    @ApiModelProperty("job类型")
    @Column(columnDefinition = "varchar(64) comment 'job类型,CUSTOMER_INFO_JOB,ORDER_INFO_JOB,CONTACT_INFO_JOB,OUT_COLLECTION_JOB,CASE_DECISION_RESULT_JOB'")
    private String jobType;

    @ApiModelProperty("当前分片")
    @Column(columnDefinition = "varchar(50) comment '当前分片'")
    private String shardingItem;

    @ApiModelProperty("运行状态")
    @Column(columnDefinition = "varchar(50) comment '运行状态'")
    private String status;

    @ApiModelProperty("批次号")
    @Column(columnDefinition = "varchar(50) comment '批次号'")
    private String batchNo;

    @ApiModelProperty("完成时间")
    @Column(columnDefinition = "datetime comment '完成时间'")
    private Date day;
    @ApiModelProperty("完成数量")
    @Column(columnDefinition = "bigint(20) comment '完成数量'")
    private long completeCount;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '更新时间'")
    private Date updatedAt;

    @ApiModelProperty("渠道code")
    @Column(columnDefinition = "varchar(50) comment '渠道code'")
    private String tenantCode;
}
