package cn.fintecher.fplms.service.repository;


import cn.fintecher.fplms.entity.domain.OutAllotResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface OutAllotResultRepository extends JpaRepository<OutAllotResult, Long>, QuerydslPredicateExecutor<OutAllotResult> {

}
