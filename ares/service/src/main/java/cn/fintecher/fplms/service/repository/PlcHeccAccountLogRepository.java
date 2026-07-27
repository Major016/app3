package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcHeccAccount;
import cn.fintecher.fplms.entity.domain.PlcHeccAccountLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * The interface Plc hecc account log repository.
 *
 * @Author wangtianqi
 * @Date 2021 /7/7 19:44
 * @Desc
 */
public interface PlcHeccAccountLogRepository extends JpaRepository<PlcHeccAccountLog, Long>, QuerydslPredicateExecutor<PlcHeccAccountLog> {

    /**
     * Find agent batch page.
     *
     * @param employeeNumbers the employee numbers
     * @param agentIds        the agent ids
     * @param realName        the real name
     * @param pageable        the pageable
     * @return the page
     */
    @Query(value = "SELECT us.id, us.employee_number employeeNumber,us.real_name realName,us.dept_id deptId,rd.agent_id agentId, " +
            "rd.agent_ext agentExt,rd.tel_service telService,rd.delete_status deleteStatus,rd.created_at createdAt " +
            " FROM (SELECT user_id,agent_id,agent_ext,tel_service,delete_status,created_at,employee_number from plc_hecc_account_log where delete_status=0) rd RIGHT JOIN  (SELECT id,employee_number,real_name ,dept_id from plc_user where user_status='ONTHEJOB') us on rd.user_id=us.id " +
            "where 1=1 " +
            "and  if(coalesce(?1, null) is null,1=1,us.employee_number in (?1)) " +
            "and if(?3 is not null,us.real_name LIKE CONCAT((?3),'%'),1=1) " +
            "and  if(coalesce(?2, null) is null,1=1,rd.agent_id in (?2)) ",
            countQuery = "SELECT count(0) " +
                    " FROM (SELECT user_id,agent_id,agent_ext,tel_service,delete_status,created_at,employee_number from plc_hecc_account_log where delete_status=0) rd RIGHT JOIN  (SELECT id,employee_number,real_name ,dept_id from plc_user where user_status='ONTHEJOB') us  on rd.user_id=us.id " +
                    "where 1=1 " +
                    "and  if(coalesce(?1, null) is null,1=1, us.employee_number in (?1)) " +
                    "and if(?3 is not null,us.real_name LIKE CONCAT((?3),'%'),1=1) " +
                    "and  if(coalesce(?2, null) is null,1=1,rd.agent_id in (?2)) ",nativeQuery = true)
    Page<Map<String,Object>> findAgentBatch(@Param(("employeeNumbers")) List<String> employeeNumbers, @Param(("agentIds"))List<String> agentIds , @Param("realName")String realName, Pageable pageable);


    /**
     * Findcallrecord page.
     *
     * @param employeeNumber the employee number
     * @param agentId        the agent id
     * @param realName       the real name
     * @param pageable       the pageable
     * @return the page
     */
    @Query(value = "SELECT us.id, us.employee_number employeeNumber,us.real_name realName,us.dept_id deptId,rd.agent_id agentId," +
            "rd.agent_ext agentExt,rd.tel_service telService,rd.delete_status deleteStatus,rd.created_at createdAt" +
            " FROM (SELECT user_id,agent_id,agent_ext,tel_service,delete_status,created_at,employee_number from plc_hecc_account_log where delete_status=0) rd RIGHT JOIN  (SELECT id,employee_number,real_name ,dept_id from plc_user where user_status='ONTHEJOB') us on rd.user_id=us.id " +
            "where if(:employee_number!='',us.employee_number LIKE CONCAT(:employee_number,'%'),1=1) and " +
            "if(:real_name!='',us.real_name LIKE CONCAT(:real_name,'%'),1=1) and if(:agent_id!='',rd.agent_id LIKE CONCAT(:agent_id,'%'),1=1)",
            countQuery = "SELECT count(0) " +
                    " FROM (SELECT user_id,agent_id,agent_ext,tel_service,delete_status,created_at,employee_number from plc_hecc_account_log where delete_status=0) rd RIGHT JOIN  (SELECT id,employee_number,real_name ,dept_id from plc_user where user_status='ONTHEJOB') us  on rd.user_id=us.id " +
                    "where if(:employee_number!='',us.employee_number LIKE CONCAT(:employee_number,'%'),1=1) and if(:real_name!='',us.real_name LIKE CONCAT(:real_name,'%'),1=1) and  if(:agent_id!='',rd.agent_id LIKE CONCAT(:agent_id,'%'),1=1)",nativeQuery = true)
    Page<Map<String,Object>> findcallrecord(@Param("employee_number") String employeeNumber, @Param("agent_id") String agentId , @Param("real_name")String realName, Pageable pageable);


    /**
     * Find agent batch with no page list.
     *
     * @param employeeNumbers the employee numbers
     * @param agentIds        the agent ids
     * @param realName        the real name
     * @return the list
     */
    @Query(value = "SELECT us.id, us.employee_number employeeNumber,us.real_name realName,us.dept_id deptId,rd.agent_id agentId, " +
            "rd.agent_ext agentExt,rd.tel_service telService,rd.delete_status deleteStatus,rd.created_at createdAt " +
            " FROM (SELECT user_id,agent_id,agent_ext,tel_service,delete_status,created_at,employee_number from plc_hecc_account_log where delete_status=0) rd RIGHT JOIN  (SELECT id,employee_number,real_name ,dept_id from plc_user where user_status='ONTHEJOB') us on rd.user_id=us.id " +
            "where 1=1 " +
            "and  if(coalesce(?1, null) is null,1=1,us.employee_number in (?1)) " +
            "and if(?3 is not null,us.real_name LIKE CONCAT((?3),'%'),1=1) " +
            "and  if(coalesce(?2, null) is null,1=1,rd.agent_id in (?2)) ",
            countQuery = "SELECT count(0) " +
                    " FROM (SELECT user_id,agent_id,agent_ext,tel_service,delete_status,created_at,employee_number from plc_hecc_account_log where delete_status=0) rd RIGHT JOIN  (SELECT id,employee_number,real_name ,dept_id from plc_user where user_status='ONTHEJOB') us  on rd.user_id=us.id " +
                    "where 1=1 " +
                    "and  if(coalesce(?1, null) is null,1=1, us.employee_number in (?1)) " +
                    "and if(?3 is not null,us.real_name LIKE CONCAT((?3),'%'),1=1) " +
                    "and  if(coalesce(?2, null) is null,1=1,rd.agent_id in (?2)) ",nativeQuery = true)
    List<Map<String,Object>> findAgentBatchWithNoPage( @Param(("employeeNumbers")) List<String> employeeNumbers,  @Param(("agentIds"))List<String> agentIds , @Param("realName")String realName);


    /**
     * 更新话务账号使用状态
     *
     * @param idList          idList
     * @param deleteStatus    deleteStatus
     * @param updatedId       updatedId
     * @param updatedRealName updatedRealName
     * @return int int
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_hecc_account_log set delete_status = ?2, updated_id = ?3, updated_real_name = ?4 where id in ?1", nativeQuery = true)
    int updateDeleteStatusById(List<Long> idList, String deleteStatus, Long updatedId, String updatedRealName);

    /**
     * 根据分机号查询话务账号
     *
     * @param agentExt agentExt
     * @return PlcHeccAccountLog plc hecc account log
     */
    @Query(value = " SELECT * FROM plc_hecc_account_log WHERE agent_ext = ?1 and delete_status=0 order by id desc limit 1", nativeQuery = true)
    PlcHeccAccountLog findByAgentExt(String agentExt);

    /**
     * Find qi info by call id map.
     *
     * @param callId      the call id
     * @param createdTime the created time
     * @return the map
     */
    @Query(value = "select c.real_name as agentName,c.user_name as userName,c.employee_number as employeeNumber FROM plc_call_record a left join plc_hecc_account_log b on a.agent_id = b.agent_id left join plc_user c on b.user_id = c.id where a.call_id = ?1 and b.created_at <?2 ORDER BY b.created_at DESC LIMIT 1", nativeQuery = true)
    Map<String,String> findQiInfoByCallId(String callId, Date createdTime);

    @Query(value = " SELECT * FROM plc_hecc_account_log WHERE user_id = ?1 and delete_status=0 order by id desc limit 1", nativeQuery = true)
    PlcHeccAccountLog findByUserId(Long userId);
}
