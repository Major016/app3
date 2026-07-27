package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.StopCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;


/**
 * @author dfy
 * @time 2022年08月01日15:14:07
 */
@Repository
public interface StopCollectionRepository extends JpaRepository<StopCollection, Long>, QuerydslPredicateExecutor<StopCollection> {

    /**
     * countBySmsPhoneDateUid
     *
     * @param time       time
     * @param caseNumber caseNumber
     * @param contValue  contValue
     * @return int
     */
    @Query(value = "select IFNULL(count(s.id),0) " +
            "from plc_stop_collection s " +
            "where s.stop_start_time<?1 " +
            "and s.stop_end_date>?1 " +
            "and s.stop_status in('STOPPING')  " +
            "and s.cont_value=?3 " +
            "and s.stop_type in('PHONE','SMS') " +
            "and s.case_number=?2 ", nativeQuery = true)
    int countBySmsPhoneDateUid(Date time, String caseNumber, String contValue);

    /**
     * 根据ContId查询
     *
     * @param contIdList contIdList
     * @param stopType   stopType
     * @param stopStatus stopStatus
     * @return List<StopCollection>
     */
    @Query(value = "select * from plc_stop_collection where cont_id in ?1 and stop_type = ?2 and stop_status = ?3",
            nativeQuery = true)
    List<StopCollection> findByContId(List<Long> contIdList, String stopType, String stopStatus);

    /**
     * 更新停催状态
     *
     * @param stopCollectionId stopCollectionId
     * @param stopStatus       stopStatus
     * @return int
     */
    @Modifying
    @Query(value = "update plc_stop_collection set stop_status = ?2 where id = ?1", nativeQuery = true)
    @Transactional
    int updateStopStatusById(Long stopCollectionId, String stopStatus);
}
