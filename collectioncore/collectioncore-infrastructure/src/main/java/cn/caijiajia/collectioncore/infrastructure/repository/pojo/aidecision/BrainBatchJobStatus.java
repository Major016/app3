package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 大脑批次 Job 执行状态
 *
 * @author claude
 * @date 2026/05/24
 */
@Getter
@Setter
@Builder
@Table(name = "brain_batch_job_status")
@NoArgsConstructor
@AllArgsConstructor
public class BrainBatchJobStatus {

    @Id
    @GeneratedValue
    private Long id;

    private String jobType;

    private String status;

    private String batchNo;

    private Date jobDate;

    private String nodeType;

    private Integer shardingTotal;

    private Integer shardingItem;

    private Integer total;

    private Integer succTotal;

    private Integer failedTotal;

    private Date createdAt;

    private Date updatedAt;
}
