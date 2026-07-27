package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PersonalContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2021/12/27
 */
@Repository
public interface ContactInfoRepository extends JpaRepository<PersonalContact,Long> {
    List<PersonalContact> findByCaseNumberIn(List<String> caseNumber);


    @Query(value = " SELECT * FROM plc_personal_contact WHERE cont_value = ?1 and social_relation ='本人' and case_number=?2 ", nativeQuery = true)
    List<PersonalContact> queryCreditPhone(String mobile,String caseNumber);
}
