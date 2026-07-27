package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.PhoneCode;
import cn.fintecher.fplms.entity.managentment.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

public interface PhoneCodeRepository extends JpaRepository<PhoneCode, Long>, QuerydslPredicateExecutor<PhoneCode> {
    boolean existsByPriority(String priority);

    PhoneCode findFirstByTelephoneCode(String phoneCode);

    @Query(value = "select priority from plc_phone_code where id =(?1) ",nativeQuery = true)
    String findPriorityById(Long id);

    @Query(value = "select telephone_code from plc_phone_code where is_can_contact_person =(?1) ",nativeQuery = true)
    List<String> queryTelephoneCode(String isCanContactPerson);

    List<PhoneCode> findByTelephoneCodeIn(List<String> telephoneCodes);
    @Query(value = "select * from plc_phone_code where telephone_code =?1 and enabled_status='ENABLED' limit 1  ",nativeQuery = true)
    PhoneCode queryPhoneCodeByStatus(String phoneCode);

}
