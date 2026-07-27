package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.LightChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface LightChannelRepository extends JpaRepository<LightChannel,Long>,QuerydslPredicateExecutor<LightChannel> {

    LightChannel findByQueueApplyId(Long applyId);

    boolean existsByQueueCode(String queueCode);

    boolean existsByQueueName(String queueName);

    @Query(value="select count(id) from plc_light_channel where queue_code=?1 and id <> ?2",nativeQuery = true)
    int countByQueueCode(String queueCode,Long id);
}
