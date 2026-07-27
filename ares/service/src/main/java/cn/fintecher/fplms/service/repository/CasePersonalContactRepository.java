package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PersonalContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

/**
 * @author: cowboy
 * @Date: 2019/6/6 16:46
 * @Description:
 */
public interface CasePersonalContactRepository extends JpaRepository<PersonalContact, Long>,
        QuerydslPredicateExecutor<PersonalContact> {
    /**
     * 查询电话停催到期
     * @return
     */
    @Query(value = "SELECT id FROM plc_personal_contact s WHERE TO_DAYS(NOW()) - TO_DAYS(s.pause_phone_due_date) >= 1 and pause_phone ='YES'",nativeQuery = true)
    List<Long> findPhoneExpireDateIsOver();

    /**
     * 查询短信停催到期
     * @return
     */
    @Query(value = "SELECT id FROM plc_personal_contact s WHERE s.pause_sms_due_date <= ?1 and pause_sms ='YES'",nativeQuery = true)
    List<Long> findSmsExpireDateIsOver(String startTime);

    /**
     * 根据案件号清空停催标识
     * @param custNos
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_personal_contact  s set s.pause_phone='NO',s.pause_phone_due_date=null,s.pause_phone_date =null WHERE id in (?1) and s.pause_phone='YES'  ", nativeQuery = true)
    void updatePhoneStopCaseInfoByCase(List<Long> custNos);


    /**
     * 根据案件号清空停催标识
     * @param custNos
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_personal_contact  s set s.pause_sms='NO',s.pause_sms_due_date=null,s.pause_sms_date =null WHERE id in  (?1) and s.pause_sms='YES'  ", nativeQuery = true)
    void updateSmsStopCaseInfoByCase(List<Long> custNos);

}
