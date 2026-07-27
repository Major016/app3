package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.domain.PlcAgentResourcePool;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Map;

/**
 * @Author tzl
 * @Date 2021/6/17 19:44
 * @Desc
 */
public interface PlcAgentResourcePoolRepository extends JpaRepository<PlcAgentResourcePool, Long>, QuerydslPredicateExecutor<PlcAgentResourcePool> {
    /**
     * 未占用的坐席号
     *
     * @param isUse 是否使用
     * @return List<Map < String, String>>
     */
    @Query(value = " SELECT id, agent_id as agentId, agent_ext as agentExt, tel_service as telService FROM plc_agent_resource_pool WHERE is_use = ?1", nativeQuery = true)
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
    @Query(value = "update plc_agent_resource_pool set is_use = ?3 where id = ?1 and is_use = ?2", nativeQuery = true)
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
    @Query(value = "update plc_agent_resource_pool set is_use = ?3 where agent_Id = ?1 and agent_ext = ?2", nativeQuery = true)
    int updateUseByAgentIdAndAgentExt(String agentId, String agentExt, int isUse);
}
