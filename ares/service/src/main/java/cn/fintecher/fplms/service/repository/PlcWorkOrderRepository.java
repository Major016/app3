package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcWorkOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;


public interface PlcWorkOrderRepository extends JpaRepository<PlcWorkOrder, Long>, QuerydslPredicateExecutor<PlcWorkOrder> {

    @Query(value = "select  *  from plc_work_order  s " +
            "where TO_DAYS(NOW()) - TO_DAYS(s.created_at) >= ?1 " +
            "and s.order_status in (0,1,2)", nativeQuery = true)
    List<PlcWorkOrder> findExpireOrders(int day);

    /**
     * 根据BpmNo查询
     *
     * @param bpmNo bpmNo
     * @return PlcWorkOrder
     */
    @Query(value = "select * from plc_work_order where bpm_no = ?1 limit 0,1", nativeQuery = true)
    PlcWorkOrder queryByBpmNo(String bpmNo);


    @Query(value = "select * from plc_work_order w " +
            "where order_type = ?1 and order_status in ?4 and w.reminder_time between DATE_SUB(NOW(), INTERVAL ?2 MINUTE)  and now() " +
            "and DATE_ADD(created_at, INTERVAL ?3 MINUTE) >= now() ",
            nativeQuery = true)
    List<PlcWorkOrder> findWorkOrderByReminderTime(String orderType, Integer minutes, Integer intervals, List<Integer> status);

    @Transactional
    @Modifying
    @Query(value = "update plc_work_order w set w.reminder_time = DATE_ADD(w.reminder_time, INTERVAL ?2 MINUTE), updated_at = updated_at where id in ?1 ", nativeQuery = true)
    void updateReminderTimeByIds(List<Long> ids, Integer minutes);

    /**
     * 根据天数和工单类型查询工单
     * @param day 天数
     * @param orderTypes orderTypes
     * @return
     */
    @Query(value = "select  *  from plc_work_order  s " +
            "where TO_DAYS(NOW()) - TO_DAYS(s.created_at) >= ?1 " +
            "and s.order_status in (0,1,2) and s.order_type in ?2", nativeQuery = true)
    List<PlcWorkOrder> findExpireOrdersByOrderType(int day, List<String> orderTypes);

    /**
     * 根据工单号、状态查询
     *
     * @param bpmNos 工单号
     * @param status 状态
     * @return List<String>
     */
    @Query(value = "select bpm_no from plc_work_order where bpm_no in ?1 and order_status = ?2", nativeQuery = true)
    List<String> findByBpmNoAndStatus(List<String> bpmNos, Integer status);
}
