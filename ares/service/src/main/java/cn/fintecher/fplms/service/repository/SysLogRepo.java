package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.SysLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SysLogRepo extends JpaRepository<SysLog,Long> {
}