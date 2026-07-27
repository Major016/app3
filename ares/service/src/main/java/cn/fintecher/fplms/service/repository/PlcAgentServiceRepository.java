package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.entity.domain.PlcAgentService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;


public interface PlcAgentServiceRepository extends JpaRepository<PlcAgentService, Long>, QuerydslPredicateExecutor<PlcAgentService> {


    List<PlcAgentService> findByCallServiceAndIsUse(CallServiceType callServiceType, int isUser);


    List<PlcAgentService> findByAccountIdIn(List<String> accountIds);


    PlcAgentService findByAccountId(String accountIds);

}
