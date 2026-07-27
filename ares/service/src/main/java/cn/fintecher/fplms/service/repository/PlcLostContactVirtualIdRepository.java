package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcLostContactVirtualId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 失联修复虚拟Id表 Repository。
 *
 * <p>负责在明细表和虚拟号结果表之间做映射查询，
 * 供外呼、最近联系时间更新和结果展示复用。</p>
 *
 * @Author generated
 * @Date 2026/03/09
 */
@Repository
public interface PlcLostContactVirtualIdRepository extends JpaRepository<PlcLostContactVirtualId, Long>, QuerydslPredicateExecutor<PlcLostContactVirtualId> {

    /**
     * 根据虚拟 Id 查询结果记录。
     */
    @Query(value = "SELECT * FROM plc_lost_contact_virtual_id WHERE virtual_id = :virtualId ORDER BY id DESC LIMIT 1", nativeQuery = true)
    Optional<PlcLostContactVirtualId> findByVirtualId(@Param("virtualId") String virtualId);

    /**
     * 根据失联修复明细 ID 查询结果记录。
     */
    Optional<PlcLostContactVirtualId> findByDetailId(Long detailId);

    /**
     * 根据失联修复明细 ID 查询所有结果记录，按 ID 倒序。
     */
    @Query("SELECT v FROM PlcLostContactVirtualId v WHERE v.detailId = :detailId ORDER BY v.id DESC")
    List<PlcLostContactVirtualId> findAllByDetailId(@Param("detailId") Long detailId);

    /**
     * 根据虚拟 Id 列表批量查询结果记录。
     */
    List<PlcLostContactVirtualId> findByVirtualIdIn(List<String> virtualIds);

    /**
     * 查询有最近接通记录的虚拟号
     */
    @Query(value = "SELECT * FROM plc_lost_contact_virtual_id WHERE lately_answer_time IS NOT NULL ORDER BY lately_answer_time DESC", nativeQuery = true)
    List<PlcLostContactVirtualId> findWithAnswerTimeRecords();

    /**
     * 查询没有电话码的虚拟号（需要更新的）
     */
    @Query(value = "SELECT * FROM plc_lost_contact_virtual_id WHERE lately_phone_code IS NULL", nativeQuery = true)
    List<PlcLostContactVirtualId> findWithoutPhoneCode();

}
