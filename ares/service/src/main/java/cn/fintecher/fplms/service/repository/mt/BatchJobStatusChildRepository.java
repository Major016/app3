package cn.fintecher.fplms.service.repository.mt;

import cn.fintecher.fplms.entity.domain.BatchJobStatusChild;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;

/**
 * @Author: hankins
 * @Date: 2021-05-26 11:51
 * @Description:
 */
public interface BatchJobStatusChildRepository extends JpaRepository<BatchJobStatusChild, Long>, QuerydslPredicateExecutor<BatchJobStatusChild> {
    /**
     * @Description 根据批次号查询订单任务完成状态
     * @Date 2020/12/4 10:07
     * SELECT * from plc_batch_job_status WHERE batch_no ='20210526001' and job_type ='LONE_INFO_JOB'
     **/
    @Query(value = "select status from plc_batch_job_status_child where batch_no = ?1 and job_type =?2 and  sharding_item =?3", nativeQuery = true)
    String findStatus(String batchNo, String jobType,String shardingItem);

    /**
     * @Description 根据任务查询完成数据量
     * @Date 2020/12/4 10:07
     * SELECT * from plc_batch_job_status WHERE batch_no ='20210526001' and job_type ='LONE_INFO_JOB'
     **/
    @Query(value = "select count(1) from plc_batch_job_status_child where batch_no = ?1 and job_type =?2 and status=?3", nativeQuery = true)
    Long findDoneStatusByType(String batchNo, String jobType,String status);

    /**
     * 更新状态为完成
     */
    @Transactional
    @Modifying
    @Query(value = "UPDATE plc_batch_job_status_child set complete_count =?1,status ='DONE',updated_at =now() where batch_no =?2 and job_type =?3 and sharding_item=?4 ", nativeQuery = true)
    void updateDoneAndCount(Long count,String batchNo, String jobType,String shardingItem);

    /**
     * 删除批次记录
     */
    @Transactional
    @Modifying
    @Query(value = "delete from plc_batch_job_status_child   where batch_no=?1 ", nativeQuery = true)
    void deleteByBatchNo( String batchNo);

    /**
     * 根据批次号、Job类型、分片、租户，更新Job至目标Job类型
     *
     * @param batchNo       批次号
     * @param jobType       Job类型
     * @param shardingItem  分片
     * @param tenantCode    租户
     * @param targetJobType 目标Job类型
     * @return int
     */
    @Transactional
    @Modifying
    @Query(value = "UPDATE plc_batch_job_status_child " +
            "set job_type = ?5 " +
            "where batch_no = ?1 and job_type = ?2 and sharding_item = ?3 and tenant_code = ?4 ", nativeQuery = true)
    int updateByParam(String batchNo, String jobType, String shardingItem, String tenantCode, String targetJobType);
}
