package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCollectionAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @Author: chenxiang.xuan
 * @Date: 2021/3/22
 * @Version: 1.0
 */
public interface PlcCollectionAccountRepository extends JpaRepository<PlcCollectionAccount, Long>, QuerydslPredicateExecutor<PlcCollectionAccount> {

    PlcCollectionAccount findByPersonalNoAndIsDelete(String personalNo, String isDelete);

    PlcCollectionAccount findByAccountNumberAndIsDelete(String accountNumber, String isDelete);

}
