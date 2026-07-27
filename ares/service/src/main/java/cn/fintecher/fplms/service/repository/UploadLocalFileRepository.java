package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.common.UploadLocalFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

/**
 * @author
 */
public interface UploadLocalFileRepository extends QuerydslPredicateExecutor<UploadLocalFile>, JpaRepository<UploadLocalFile, Long> {

}
