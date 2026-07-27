package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcUserAgentInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Date;
import java.util.List;
import java.util.Map;


public interface PlcUserAgentInfoRepository extends JpaRepository<PlcUserAgentInfo, Long>, QuerydslPredicateExecutor<PlcUserAgentInfo> {

    PlcUserAgentInfo findByDeleteStatusAndUserId(int deleteStatus, Long userIds);
    @Query(value = " SELECT * FROM plc_user_agent_info WHERE account_id = ?1 and created_at <?2 order by id desc limit 1", nativeQuery = true)
    PlcUserAgentInfo findByAccountId(String accountId,Date createdTime);

    @Query(value = "select c.real_name as agentName,c.user_name as userName,c.employee_number as employeeNumber FROM plc_call_record a left join plc_user_agent_info b on a.agent_id = b.account_id left join plc_user c on b.user_id = c.id where a.call_id = ?1 and b.created_at <?2 ORDER BY b.created_at DESC LIMIT 1", nativeQuery = true)
    Map<String,String> findQiInfoByCallId(String callId, Date createdTime);



}
