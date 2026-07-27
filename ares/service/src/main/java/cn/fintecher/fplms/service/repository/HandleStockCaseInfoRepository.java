package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.HandleStockCaseInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * @Author: chenyuhu
 * @Date: 2021/7/14 11:17
 * @Description:
 */
public interface HandleStockCaseInfoRepository extends JpaRepository<HandleStockCaseInfo,Long>, QuerydslPredicateExecutor<HandleStockCaseInfo> {
    /**
     * 清除经办名下存量案件信息
     */
    @Query(value = "DELETE FROM plc_handle_stock_case_info",nativeQuery = true)
    @Transactional(rollbackFor = Exception.class)
    @Modifying
    void trunCateHandleStockInfo();

    /**
     * 查找经办的存量案件金额
     * @param userId
     * @return
     */
    @Query(value = "SELECT IFNULL(stock_over_due_money,0) FROM  plc_handle_stock_case_info where user_id = :userId",nativeQuery = true)
    BigDecimal findByUserId(@Param("userId") Long userId);
}
