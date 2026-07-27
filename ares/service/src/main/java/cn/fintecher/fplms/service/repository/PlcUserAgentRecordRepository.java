package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcUserAgentRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Map;

/**
 * @Author tzl
 * @Date 2021/6/17 16:22
 * @Desc
 */
public interface PlcUserAgentRecordRepository extends JpaRepository<PlcUserAgentRecord, Long>, QuerydslPredicateExecutor<PlcUserAgentRecord> {


    @Query(value = "SELECT us.id, us.employee_number employeeNumber,us.real_name realName,us.dept_id deptId,rd.agent_id agentId," +
            "rd.agent_ext agentExt,rd.tel_service telService,rd.delete_status deleteStatus,rd.created_at createdAt" +
            " FROM (SELECT user_id,agent_id,agent_ext,tel_service,delete_status,created_at,employee_number from plc_user_agent_record where delete_status=0) rd RIGHT JOIN  (SELECT id,employee_number,real_name ,dept_id from plc_user where user_status='ONTHEJOB') us on rd.user_id=us.id " +
            "where if(:employee_number!='',us.employee_number LIKE CONCAT(:employee_number,'%'),1=1) and " +
            "if(:real_name!='',us.real_name LIKE CONCAT(:real_name,'%'),1=1) and if(:agent_id!='',rd.agent_id LIKE CONCAT(:agent_id,'%'),1=1)",
            countQuery = "SELECT count(0) " +
                    " FROM (SELECT user_id,agent_id,agent_ext,tel_service,delete_status,created_at,employee_number from plc_user_agent_record where delete_status=0) rd RIGHT JOIN  (SELECT id,employee_number,real_name ,dept_id from plc_user where user_status='ONTHEJOB') us  on rd.user_id=us.id " +
                    "where if(:employee_number!='',us.employee_number LIKE CONCAT(:employee_number,'%'),1=1) and if(:real_name!='',us.real_name LIKE CONCAT(:real_name,'%'),1=1) and  if(:agent_id!='',rd.agent_id LIKE CONCAT(:agent_id,'%'),1=1)",nativeQuery = true)
    Page<Map<String,Object>> findcallrecord(@Param("employee_number") String employeeNumber, @Param("agent_id") String agentId , @Param("real_name")String realName, Pageable pageable);



    @Query(value = "SELECT us.id, us.employee_number employeeNumber,us.real_name realName,us.dept_id deptId,rd.agent_id agentId, " +
            "rd.agent_ext agentExt,rd.tel_service telService,rd.delete_status deleteStatus,rd.created_at createdAt " +
            " FROM (SELECT user_id,agent_id,agent_ext,tel_service,delete_status,created_at,employee_number from plc_user_agent_record where delete_status=0) rd RIGHT JOIN  (SELECT id,employee_number,real_name ,dept_id from plc_user where user_status='ONTHEJOB') us on rd.user_id=us.id " +
            "where 1=1 " +
            "and  if(coalesce(?1, null) is null,1=1,us.employee_number in (?1)) " +
            "and if(?3 is not null,us.real_name LIKE CONCAT((?3),'%'),1=1) " +
            "and  if(coalesce(?2, null) is null,1=1,rd.agent_id in (?2)) ",
            countQuery = "SELECT count(0) " +
                    " FROM (SELECT user_id,agent_id,agent_ext,tel_service,delete_status,created_at,employee_number from plc_user_agent_record where delete_status=0) rd RIGHT JOIN  (SELECT id,employee_number,real_name ,dept_id from plc_user where user_status='ONTHEJOB') us  on rd.user_id=us.id " +
                    "where 1=1 " +
                    "and  if(coalesce(?1, null) is null,1=1, us.employee_number in (?1)) " +
                    "and if(?3 is not null,us.real_name LIKE CONCAT((?3),'%'),1=1) " +
                    "and  if(coalesce(?2, null) is null,1=1,rd.agent_id in (?2)) ",nativeQuery = true)
    Page<Map<String,Object>> findAgentBatch( @Param(("employeeNumbers")) List<String> employeeNumbers,  @Param(("agentIds"))List<String> agentIds , @Param("realName")String realName, Pageable pageable);



    @Query(value = "SELECT us.id, us.employee_number employeeNumber,us.real_name realName,us.dept_id deptId,rd.agent_id agentId, " +
            "rd.agent_ext agentExt,rd.tel_service telService,rd.delete_status deleteStatus,rd.created_at createdAt " +
            " FROM (SELECT user_id,agent_id,agent_ext,tel_service,delete_status,created_at,employee_number from plc_user_agent_record where delete_status=0) rd RIGHT JOIN  (SELECT id,employee_number,real_name ,dept_id from plc_user where user_status='ONTHEJOB') us on rd.user_id=us.id " +
            "where 1=1 " +
            "and  if(coalesce(?1, null) is null,1=1,us.employee_number in (?1)) " +
            "and if(?3 is not null,us.real_name LIKE CONCAT((?3),'%'),1=1) " +
            "and  if(coalesce(?2, null) is null,1=1,rd.agent_id in (?2)) ",
            countQuery = "SELECT count(0) " +
                    " FROM (SELECT user_id,agent_id,agent_ext,tel_service,delete_status,created_at,employee_number from plc_user_agent_record where delete_status=0) rd RIGHT JOIN  (SELECT id,employee_number,real_name ,dept_id from plc_user where user_status='ONTHEJOB') us  on rd.user_id=us.id " +
                    "where 1=1 " +
                    "and  if(coalesce(?1, null) is null,1=1, us.employee_number in (?1)) " +
                    "and if(?3 is not null,us.real_name LIKE CONCAT((?3),'%'),1=1) " +
                    "and  if(coalesce(?2, null) is null,1=1,rd.agent_id in (?2)) ",nativeQuery = true)
    List<Map<String,Object>> findAgentBatchWithNoPage( @Param(("employeeNumbers")) List<String> employeeNumbers,  @Param(("agentIds"))List<String> agentIds , @Param("realName")String realName);

    @Query(value = " SELECT * FROM plc_user_agent_record WHERE agent_ext = ?1 and delete_status=0 order by id desc limit 1", nativeQuery = true)
    PlcUserAgentRecord findByAgentExt(String agentExt);

    @Query(value = " SELECT * FROM plc_user_agent_record WHERE agent_id = ?1 and delete_status=0 order by id desc limit 1", nativeQuery = true)
    PlcUserAgentRecord findByAgentId(String agentId);

    @Query(value = " SELECT * FROM plc_user_agent_record WHERE user_id = ?1 and delete_status=0 order by id desc limit 1", nativeQuery = true)
    PlcUserAgentRecord findByUserId(Long userId);

    /**
     * 更新话务账号使用状态
     *
     * @param idList          idList
     * @param deleteStatus    deleteStatus
     * @param updatedId       updatedId
     * @param updatedRealName updatedRealName
     * @return int
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_user_agent_record set delete_status = ?2, updated_id = ?3, updated_real_name = ?4 where id in ?1", nativeQuery = true)
    int updateDeleteStatusById(List<Long> idList, String deleteStatus, Long updatedId, String updatedRealName);
}
