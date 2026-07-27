package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.OutSourceCustomerTemp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/16 13:53
 * @Description:
 */
public interface OutSourceCustomerTempRepository extends JpaRepository<OutSourceCustomerTemp,Long>, QuerydslPredicateExecutor<OutSourceCustomerTemp> {
    /**
     * 委外审批成功后，删除委外客户的临时数据
     * @param batchNoList
     */
    @Modifying
    @Transactional(rollbackFor = Exception.class)
    @Query(value = "DELETE FROM plc_out_source_customer_temp where batch_no in(?1)",nativeQuery = true)
    void deleteTemDataAfterPass(List<String> batchNoList);
}
