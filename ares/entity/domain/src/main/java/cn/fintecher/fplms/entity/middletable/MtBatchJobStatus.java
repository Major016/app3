package cn.fintecher.fplms.entity.middletable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@org.hibernate.annotations.Table(appliesTo = "mt_batch_job_status", comment = "同步数据结果中间表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "mt_batch_job_status", schema = "ares", catalog = "")
public class MtBatchJobStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "bigint(20) comment '主键'")
    private long id;

    @ApiModelProperty("job类型")
    @Column(columnDefinition = "varchar(64) comment 'job类型,CUSTOMER_INFO_JOB,ORDER_INFO_JOB,CONTACT_INFO_JOB,OUT_COLLECTION_JOB,CASE_DECISION_RESULT_JOB'")
    private String jobType;

    @ApiModelProperty("同步状态")
    @Column(columnDefinition = "varchar(50) comment '同步状态'")
    private String status;

    @ApiModelProperty("批次号")
    @Column(columnDefinition = "varchar(50) comment '批次号'")
    private String batchNo;

    @ApiModelProperty("完成时间")
    @Column(columnDefinition = "datetime comment '完成时间'")
    private Date day;

    @ApiModelProperty("创建时间")
    @Column(columnDefinition = "datetime comment '创建时间'")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @Column(columnDefinition = "datetime comment '更新时间'")
    private Date updatedAt;

}
