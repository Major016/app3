package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcPersonalTemp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;


/**
 * Created by liang on 2020/11/19.
 */
public interface PersonalTempRepository extends JpaRepository<PlcPersonalTemp, Long>, QuerydslPredicateExecutor<PlcPersonalTemp> {

}
