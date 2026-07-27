package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.MonthAllocatedRecordBackUp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Author: chenyuhu
 * @Date: 2021/7/14 11:17
 * @Description:
 */
public interface MonthAllotRecBackUpRepository extends JpaRepository<MonthAllocatedRecordBackUp,Long>, QuerydslPredicateExecutor<MonthAllocatedRecordBackUp> {

    /**
     * 清除经办名下存量案件信息
     */
    @Query(value = "TRUNCATE TABLE plc_month_allocated_rec_back_up",nativeQuery = true)
    @Transactional(rollbackFor = Exception.class)
    void truncateMonthAllotRecBackUp();
}
