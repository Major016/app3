package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcLostContactDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 失联修复明细表 Repository。
 *
 * <p>这里提供的查询同时服务于外呼链路、按钮态判断和失联辅助联系人回查，
 * 所以方法语义需要尽量直接，避免同一个状态口径在 service 层重复拼装。</p>
 *
 * @Author generated
 * @Date 2026/03/09
 */
@Repository
public interface PlcLostContactDetailRepository extends JpaRepository<PlcLostContactDetail, Long>, QuerydslPredicateExecutor<PlcLostContactDetail> {
    /**
     * 判断案件维度是否存在指定状态的失联修复记录。
     */
    boolean existsByCaseNumberAndStatus(String caseNumber, String status);

    /**
     * 判断 UID 维度是否存在指定状态的失联修复记录。
     */
    boolean existsByUidAndStatus(String uid, String status);

    /**
     * 根据案件号和联系人 ID 查询仍然有效的失联修复记录。
     *
     * <p>外呼链路需要用工作台传入的 contId 回查失联修复明细，
     * 这里只返回 SUCCESS 且未过期的记录，避免历史脏数据干扰。</p>
     */
    @Query("SELECT p FROM PlcLostContactDetail p WHERE p.caseNumber = :caseNumber AND p.contactId = :contactId AND p.status = 'SUCCESS' AND CURRENT_TIMESTAMP <= p.repairExpireTime")
    List<PlcLostContactDetail> findValidByCaseNumberAndContactId(@Param("caseNumber") String caseNumber, @Param("contactId") Long contactId);
}
