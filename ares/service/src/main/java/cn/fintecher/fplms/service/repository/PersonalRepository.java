package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.Personal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * @Author: qijigui
 * @Date: 2018-09-13 20:18
 * @Description:
 */
public interface PersonalRepository extends JpaRepository<Personal, Long>, QuerydslPredicateExecutor<Personal> {

    List<Personal> findByPersonalNoIn(List<String> personalNos);

    Personal findByPersonalNo(String personalNo);
}
