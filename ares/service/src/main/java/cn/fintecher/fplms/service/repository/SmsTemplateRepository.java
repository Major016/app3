package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.SmsTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 10:59
 * @Description:
 */
public interface SmsTemplateRepository extends JpaRepository<SmsTemplate, Long>, QuerydslPredicateExecutor<SmsTemplate> {

    /**
     * 根据审批号查询
     *
     * @param applyNo 审批号
     * @return SmsTemplate
     */
    @Query(value = "select * from plc_sms_template where apply_no = ?1 limit 0,1" ,nativeQuery = true)
    SmsTemplate queryByApplyNo(String applyNo);
}
