package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcHeccAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Map;

/**
 * @Author wangtianqi
 * @Date 2021/7/7 19:44
 * @Desc
 */
public interface PlcHeccAccountRepository extends JpaRepository<PlcHeccAccount, Long>, QuerydslPredicateExecutor<PlcHeccAccount> {
    /**
     * 未占用的坐席号
     *
     * @param isUse 是否使用
     * @return List<Map < String, String>>
     */
    @Query(value = " SELECT id, agent_id as agentId, agent_ext as agentExt, tel_service as telService FROM plc_hecc_account WHERE is_use = ?1", nativeQuery = true)
    List<Map<String, String>> findByIsUse(int isUse);

    /**
     * 更新坐席号使用状态
     *
     * @param id          id
     * @param sourceIsUse 是否使用
     * @param targetIsUse 是否使用
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_hecc_account set is_use = ?3 where id = ?1 and is_use = ?2", nativeQuery = true)
    int updateUseById(Long id, int sourceIsUse, int targetIsUse);

    /**
     * 更新坐席号使用状态
     *
     * @param agentId  agentId
     * @param agentExt agentExt
     * @param isUse    是否使用
     */
    @Transactional
    @Modifying
    @Query(value = "update plc_hecc_account set is_use = ?3 where agent_Id = ?1 and agent_ext = ?2", nativeQuery = true)
    int updateUseByAgentIdAndAgentExt(String agentId, String agentExt, int isUse);


}
