package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.BatchJobStatusMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BatchJobStatus;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * BatchJobStatusDAO
 *
 * @author shijianpeng
 */
public interface BatchJobStatusDAO extends BatchJobStatusMapper {
    /**
     * 根据批次号、Job类型查询
     *
     * @param batchNo 批次号
     * @param jobType Job类型
     * @return BatchJobStatus
     */
    BatchJobStatus selectByBatchNoAndJobType(@Param("batchNo") String batchNo, @Param("jobType") String jobType);

    /**
     * 根据批次号、Job类型、状态查询
     *
     * @param batchNo 批次号
     * @param jobType Job类型
     * @param status  Job状态
     * @return List<BatchJobStatus>
     */
    List<BatchJobStatus> selectListByParam(@Param("batchNo") String batchNo, @Param("jobType") String jobType, @Param("status") String status);

    /**
     *  获取jobType下当天最新的一个batchNo是否为Done状态
     * @param jobType Job类型
     * @param today    当天
     * @return BatchJobStatus
     */
    List<BatchJobStatus> selectListBatchNoByToday(@Param("jobType") String jobType, @Param("today") Date today);
}
