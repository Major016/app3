package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.CaseAssist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.List;


/**
 * @Author: lss
 * @Date: 2018-09-25
 * @Description:
 */
public interface CaseAssistRepository extends JpaRepository<CaseAssist, Long>, QuerydslPredicateExecutor<CaseAssist> {
    /**
     * 批量保存方法
     * @param iterable
     * @param <S>
     * @return
     */
    @Override
    <S extends CaseAssist> List<S> saveAll(Iterable<S> iterable);

    /**
     * 批量保存刷新
     * @param s
     * @param <S>
     * @return
     */
    @Override
    <S extends CaseAssist> S saveAndFlush(S s);

    /**
     * 保存
     * @param s
     * @param <S>
     * @return
     */
    @Override
    <S extends CaseAssist> S save(S s);
}
