package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCaseDaycall;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Date;
import java.util.List;

/**
 * @Author tzl
 * @Date 2021/6/24 20:14
 * @Desc
 */
public interface PlcCaseDaycallRepository extends JpaRepository<PlcCaseDaycall, Long>, QuerydslPredicateExecutor<PlcCaseDaycall> {

    List<PlcCaseDaycall> findByCaseNumberInAndTodayDateEquals(List<String> caseNumberList, String today);
    List<PlcCaseDaycall> findByCaseNumberAndPhoneAndTodayDateEquals(String caseNumber,String phone,String today);
}
