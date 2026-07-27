package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCaseDaycall;
import cn.fintecher.fplms.entity.domain.PlcCollectionAchievementInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * PlcCollectionAchievementInfoRepository
 * @Author qiumingli
 */
public interface PlcCollectionAchievementInfoRepository extends JpaRepository<PlcCollectionAchievementInfo, Long>, QuerydslPredicateExecutor<PlcCollectionAchievementInfo> {

    @Transactional
    @Modifying
    @Query(value = "DELETE FROM plc_collection_achievement_info where created_at < ?1", nativeQuery = true)
    void deleteAllByTime(Date date);

}
