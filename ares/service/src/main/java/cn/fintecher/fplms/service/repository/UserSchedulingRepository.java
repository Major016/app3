package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.UserScheduling;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public interface UserSchedulingRepository extends JpaRepository<UserScheduling, Long>, QuerydslPredicateExecutor<UserScheduling> {

    @Query(value = "select *  from plc_user_scheduling b where  user_id =?1 and  year(b.scheduling_date)= ?2 and month(b.scheduling_date)= ?3  order by b.scheduling_date desc  "
            ,nativeQuery = true)
    List<UserScheduling> findByUserId(Long id,String year, String month);


    @Query(value = "select id  from plc_user_scheduling b where   b.scheduling_date = ?1 and b.user_id = ?2    "
            ,nativeQuery = true)
    Long findBySchedulingDateAndUserId(Date beginDate, Long userId);

    /**
     * 删除排班
     * @param delId
     */
    @Transactional
    @Modifying
    @Query(value = "DELETE FROM plc_user_scheduling WHERE  id in (?1) ", nativeQuery = true)
    void deleteAllById(ArrayList<Long> delId);

}

