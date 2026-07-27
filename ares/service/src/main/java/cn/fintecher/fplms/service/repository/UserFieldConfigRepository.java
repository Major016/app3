package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.UserFieldConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;


public interface UserFieldConfigRepository extends JpaRepository<UserFieldConfig, Long>, QuerydslPredicateExecutor<UserFieldConfig> {

    List<UserFieldConfig> findByPage(String page);

    List<UserFieldConfig> findByIsDeleted(Integer isDeleted);

}
