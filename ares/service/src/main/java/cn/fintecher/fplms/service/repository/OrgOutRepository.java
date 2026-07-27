package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.OrgOut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 10:59
 * @Description:
 */
public interface OrgOutRepository extends JpaRepository<OrgOut, Long>, QuerydslPredicateExecutor<OrgOut> {

}
