package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.BatchJobStatusMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.BatchJobStatus;
import org.apache.ibatis.annotations.Param;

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
}