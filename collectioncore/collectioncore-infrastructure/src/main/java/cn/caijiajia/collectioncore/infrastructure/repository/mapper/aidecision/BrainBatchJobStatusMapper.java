package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.BrainBatchJobStatus;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 大脑批次 Job 执行状态 Mapper
 *
 * @author claude
 * @date 2026/05/24
 */
public interface BrainBatchJobStatusMapper extends BaseMapper<BrainBatchJobStatus> {

    BrainBatchJobStatus selectByJobTypeAndBatchNoAndJobDate(@Param("jobType") String jobType,
                                                            @Param("batchNo") String batchNo,
                                                            @Param("jobDate") Date jobDate);

    List<BrainBatchJobStatus> selectParentsByJobTypeAndBatchNoAndJobDate(@Param("jobType") String jobType,
                                                                          @Param("batchNo") String batchNo,
                                                                          @Param("jobDate") Date jobDate);

    BrainBatchJobStatus selectByJobTypeAndBatchNoAndJobDateAndShard(@Param("jobType") String jobType,
                                                                    @Param("batchNo") String batchNo,
                                                                    @Param("jobDate") Date jobDate,
                                                                    @Param("shardingTotal") Integer shardingTotal,
                                                                    @Param("shardingItem") Integer shardingItem);

    List<BrainBatchJobStatus> selectChildrenByJobTypeAndBatchNoAndJobDate(@Param("jobType") String jobType,
                                                                          @Param("batchNo") String batchNo,
                                                                          @Param("jobDate") Date jobDate,
                                                                          @Param("shardingTotal") Integer shardingTotal,
                                                                          @Param("nodeType") String nodeType);

    int insertJobStatus(BrainBatchJobStatus pojo);

    int updateStatusById(@Param("id") Long id,
                         @Param("status") String status);

    int updateStatisticsById(@Param("id") Long id,
                             @Param("total") Integer total,
                             @Param("succTotal") Integer succTotal,
                             @Param("failedTotal") Integer failedTotal,
                             @Param("status") String status);
}
