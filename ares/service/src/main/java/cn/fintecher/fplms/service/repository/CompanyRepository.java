package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

/**
 * @Author: qijigui
 * @Date: 2018-09-03 11:10
 * @Description:
 */
@Repository
public interface CompanyRepository extends JpaRepository<Company, Long>, QuerydslPredicateExecutor<Company> {

}
