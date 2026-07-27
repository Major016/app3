package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.InnerssoUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;


public interface InnerssoUserRepository extends JpaRepository<InnerssoUser, Long>, QuerydslPredicateExecutor<InnerssoUser> {
    List<InnerssoUser> findByUserNameAndIsDeleted(String userName,Byte isDeleted);

    List<InnerssoUser> findByUserUidAndIsDeleted(String userUid,Byte isDeleted);

    List<InnerssoUser> findByUserUidAndIsDeletedAndActive(String userUid,Byte isDeleted,Byte isActive);

}
