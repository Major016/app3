package cn.caijiajia.collectionengine.domain.ares;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name="plc_batch_job_status")
public class PlcBatchJobStatus {
    /**
     *主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String batchNo;

    private int completeCount;

    private Date day;

    private String jobType;

    private String status;

    private Date createdAt;

    private Date updatedAt;

}
