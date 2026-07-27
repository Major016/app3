package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.TurnRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;

/**
 * @author xixi.wang
 */
public interface TurnRecordRepository extends JpaRepository<TurnRecord, Long>, QuerydslPredicateExecutor<TurnRecord> {

    @Override
    <S extends TurnRecord> List<S> saveAll(Iterable<S> iterable);

    @Override
    <S extends TurnRecord> S saveAndFlush(S s);

    @Override
    <S extends TurnRecord> S save(S s);
}
