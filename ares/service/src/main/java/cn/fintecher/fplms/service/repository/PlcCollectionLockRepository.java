package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCollectionLock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface PlcCollectionLockRepository extends JpaRepository<PlcCollectionLock, Long>, QuerydslPredicateExecutor<PlcCollectionLock> {


    PlcCollectionLock findFirstByCaseNumberAndStatusOrderByExpireDateDesc(String CaseNumber, String status);


}
