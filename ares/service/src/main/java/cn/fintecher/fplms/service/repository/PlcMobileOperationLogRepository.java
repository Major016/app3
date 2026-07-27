package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcMobileOperationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/5/12 15:41
 */
public interface PlcMobileOperationLogRepository  extends JpaRepository<PlcMobileOperationLog, Long>, QuerydslPredicateExecutor<PlcMobileOperationLog> {

    <S extends PlcMobileOperationLog> S save(S var1);

    @Transactional
    @Modifying
    @Query(value = "UPDATE plc_mobile_operation_log SET status = ?1 WHERE apply_no =?2", nativeQuery = true)
    void updateOperateStatusByApplyNo(String status,String applyNo);

    @Query(value = "select * from plc_mobile_operation_log  WHERE apply_no =?1", nativeQuery = true)
    PlcMobileOperationLog queryPlcMobileOperationLogByApplyNo(String applyNo);

    @Query(value = "select * from plc_mobile_operation_log  WHERE biz_id =?1", nativeQuery = true)
    PlcMobileOperationLog queryPlcMobileOperationLogByBizId(String bizId);
}
