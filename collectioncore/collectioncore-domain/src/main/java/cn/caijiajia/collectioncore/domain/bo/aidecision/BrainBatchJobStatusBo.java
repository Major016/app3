package cn.caijiajia.collectioncore.domain.bo.aidecision;

import lombok.Data;

import java.util.Date;

/**
 * 大脑批次 Job 执行状态 BO
 *
 * @author claude
 * @date 2026/05/24
 */
@Data
public class BrainBatchJobStatusBo {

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
