package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PersonalAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: qijigui
 * @Date: 2018-09-13 20:20
 * @Description:
 */
public interface PersonalAddressRepository extends JpaRepository<PersonalAddress, Long>, QuerydslPredicateExecutor<PersonalAddress> {

}
