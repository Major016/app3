package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcOutsourceFtpCustomerInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/16 13:53
 * @Description:
 */
public interface PlcOutSourceFtpCustomerInfoRepository extends JpaRepository<PlcOutsourceFtpCustomerInfo,Long>, QuerydslPredicateExecutor<PlcOutsourceFtpCustomerInfo> {


    @Query(value = "select * from plc_out_source_ftp_customer_info where batch_no = ?1 and id > ?2 order by id asc  limit 500", nativeQuery = true)
    List<PlcOutsourceFtpCustomerInfo> queryOutSourceCustomer(String batchNo, Long id);

}
