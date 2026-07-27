package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.domain.PlcNumberStrategyResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * PlcNumberStrategyResult表持久层
 */
public interface PlcNumberStrategyResultRepository extends JpaRepository<PlcNumberStrategyResult, Long>, QuerydslPredicateExecutor<PlcNumberStrategyResult> {
    /**
     * 批量保存
     * @param iterable iterable
     * @param <S> S
     * @return List
     */
    @Override
    <S extends PlcNumberStrategyResult> List<S> saveAll(Iterable<S> iterable);

    /**
     * 保存1
     * @param s s
     * @param <S> S
     * @return S
     */
    @Override
    <S extends PlcNumberStrategyResult> S save(S s);

}
