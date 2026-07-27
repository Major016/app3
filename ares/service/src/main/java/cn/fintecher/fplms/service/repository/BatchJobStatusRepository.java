package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.BatchJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;

/**
 * @Author: hankins
 * @Date: 2021-05-26 11:51
 * @Description:
 */
public interface BatchJobStatusRepository extends JpaRepository<BatchJobStatus, Long>, QuerydslPredicateExecutor<BatchJobStatus> {
    /**
     * @Description 根据批次号查询订单任务完成状态
     * @Date 2020/12/4 10:07
     * SELECT * from plc_batch_job_status WHERE batch_no ='20210526001' and job_type ='LONE_INFO_JOB'
     **/
    @Query(value = "select status from plc_batch_job_status where batch_no = ?1 and job_type =?2 ", nativeQuery = true)
    String findStatus(String batchNo, String jobType);

    /**
     * 更新状态为完成
     */
    @Transactional
    @Modifying
    @Query(value = "UPDATE plc_batch_job_status set complete_count =?1,status ='DONE',updated_at =now() where batch_no =?2 and job_type =?3 ", nativeQuery = true)
    void updateDoneAndCount(Long count,String batchNo, String jobType);

    /**
     * 删除日切记录
     */
    @Transactional
    @Modifying
    @Query(value = "delete from plc_batch_job_status   where job_type=?1 ", nativeQuery = true)
    void deleteDayClear( String jobType);

    /**
     * 查找目前日批任务状态
     * @return
     */
    @Query(value = "SELECT count( id ) FROM plc_batch_job_status WHERE job_type in (?1) AND status = 'DONE' \n" +
            "\tAND date( created_at ) = date( now( ) ) \n" +
            "\tAND batch_no = ?2 ",nativeQuery = true)
    Integer findJobStatus(List<String> jobList,String batchNo);

    @Query(value = "SELECT batch_no FROM plc_batch_job_status WHERE job_type != 'DAY_CLEAR_JOB' \n" +
            "AND status = 'DONE' \n" +
            "ORDER BY created_at DESC LIMIT 1",nativeQuery = true)
    String findBatchJobStatus();

    @Query(value = "select status from plc_batch_job_status where batch_no = ?1 and job_type =?2 and date(created_at) = date(now()) ", nativeQuery = true)
    String findStatusByCaseAllot(String batchNo, String jobType);


    @Query(value = "SELECT count(1) FROM plc_batch_job_status s WHERE s.job_type = ?1 and s.status =  ?2", nativeQuery = true)
    Integer findCountByTypeAndStatus( String jobType,String status);

    @Query(value = "select day from plc_batch_job_status where batch_no = ?1 and job_type =?2  ", nativeQuery = true)
    Date findBeginDateByType(String batchNo, String caseResultInfoJob);

    @Query(value = "select  count(1) from plc_batch_job_status where status = ?1  ", nativeQuery = true)
    Long findRuningStatus(String running);

    @Query(value = "select * from plc_batch_job_status where  batch_no =?1  and job_type in('LONE_INFO_JOB','OUT_COLLECTION_JOB','CASE_INFO_JOB','PERSONAL_CONTACT_INFO_JOB','CASE_RESULT_INFO_JOB') ", nativeQuery = true)
    List<BatchJobStatus> findByBatchNo(String running);

    @Query(value = "select max(batch_no) as batchNo from plc_batch_job_status where   job_type in('LONE_INFO_JOB','OUT_COLLECTION_JOB','CASE_INFO_JOB','PERSONAL_CONTACT_INFO_JOB','CASE_RESULT_INFO_JOB')", nativeQuery = true)
    Object findMaxBatchNo();

    @Transactional
    @Modifying
    @Query(value = "delete from plc_batch_job_status  where job_type=?1 and batch_no =?2 ", nativeQuery = true)
    void deleteJobByBatchNo(String jobType,String batchNo);

    @Query(value = "select status from plc_batch_job_status where batch_no = ?1  and  tenant_code = ?2 and job_type =?3 ", nativeQuery = true)
    List<String> findStatusByBatchNoWithTenantCode(String batchNo,String tenantCode,String jobType);

    @Query(value = "select complete_count from plc_batch_job_status where batch_no = ?1  and  tenant_code = ?2 and job_type =?3 ", nativeQuery = true)
    List<Integer> findCompleteCount(String batchNo,String tenantCode,String jobType);

    List<BatchJobStatus> findByBatchNoAndStatusAndTenantCodeAndJobTypeIn(String batchNo, String status, String TenantCode, List<String> jobTypes);

    /**
     * 根据参数更新目标状态
     *
     * @param batchNo      批次号
     * @param jobType      Job类型
     * @param tenantCode   租户Code
     * @param targetStatus 目标状态
     * @return int
     */
    @Transactional
    @Modifying
    @Query(value = "UPDATE plc_batch_job_status " +
            "set status = ?4 " +
            "where batch_no = ?1 and job_type = ?2 and tenant_code = ?3", nativeQuery = true)
    int updateByParam(String batchNo, String jobType, String tenantCode, String targetStatus);


    /**
     * 更新状态为暂停
     */
    @Transactional
    @Modifying
    @Query(value = "UPDATE plc_batch_job_status set complete_count =?1,status =?4,updated_at =now() where batch_no =?2 and job_type =?3 ", nativeQuery = true)
    void updateStatusAndCount(Long count,String batchNo, String jobType,String status);
}
