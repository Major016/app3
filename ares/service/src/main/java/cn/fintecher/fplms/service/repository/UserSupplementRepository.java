package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcUserSupplement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;


public interface UserSupplementRepository extends JpaRepository<PlcUserSupplement, Long>, QuerydslPredicateExecutor<PlcUserSupplement> {


    PlcUserSupplement findByBizSerial(String bizSerial);
}
