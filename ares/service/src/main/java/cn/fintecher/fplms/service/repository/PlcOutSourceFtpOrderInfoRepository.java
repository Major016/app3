package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcOutsourceFtpOrderInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

public interface PlcOutSourceFtpOrderInfoRepository extends JpaRepository<PlcOutsourceFtpOrderInfo,Long>, QuerydslPredicateExecutor<PlcOutsourceFtpOrderInfo> {

    @Query(value = "select * from plc_out_source_ftp_order_info where batch_no = ?1 and customer_no= ?2 order by id desc", nativeQuery = true)
    List<PlcOutsourceFtpOrderInfo> queryOrderByCusNo(String batchCode, String customerNo);
}
