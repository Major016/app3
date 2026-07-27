package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcCustSnapshotTags;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Date;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/16 13:53
 * @Description:
 */
public interface PlcCustSnapshotTagsRepository extends JpaRepository<PlcCustSnapshotTags,Long>, QuerydslPredicateExecutor<PlcCustSnapshotTags> {

    @Query(value = "SELECT * FROM `plc_cust_snapshot_tags` where uid=?1 and created_at >= ?2 ORDER BY created_at DESC LIMIT 1", nativeQuery = true)
    PlcCustSnapshotTags findByUidAndTime(String uid, Date createdTime);


}
