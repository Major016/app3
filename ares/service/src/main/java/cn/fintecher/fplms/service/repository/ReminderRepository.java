package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;

public interface ReminderRepository extends JpaRepository<Reminder, Long>, QuerydslPredicateExecutor<Reminder> {//包含数表映射实体类

    @Transactional
    @Modifying
    @Query(value = "delete from plc_reminder where phone_code_id=?1" ,nativeQuery = true)
    void deleteByPhoneCodeId(String phoneCodeId);


}
