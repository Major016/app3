package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcRedAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * @Author tzl
 * @Date 2021/6/23 14:22
 * @Desc
 */
public interface PlcRedAlertRepository extends JpaRepository<PlcRedAlert, Long>, QuerydslPredicateExecutor<PlcRedAlert> {

    PlcRedAlert findByContValueAndUnitNameAndDeleteStatus(String contValue, String unitName,String deleteStatus);

    List<PlcRedAlert> findByDeleteStatusAndContValueIn(String deleteStatus,List<String> contValueList);

}
