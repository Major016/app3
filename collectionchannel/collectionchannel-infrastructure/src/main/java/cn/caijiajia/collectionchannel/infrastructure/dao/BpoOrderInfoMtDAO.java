package cn.caijiajia.collectionchannel.infrastructure.dao;

import cn.caijiajia.collectionchannel.infrastructure.mapper.BpoOrderInfoMtMapper;
import cn.caijiajia.collectionchannel.infrastructure.po.BpoOrderInfoMt;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Set;

/**
 * The interface Bpo order info mt dao.
 */
@Repository
public interface BpoOrderInfoMtDAO extends BpoOrderInfoMtMapper {

    /**
     * 根据orderNoSet查询
     *
     * @param tenantCode tenantCode
     * @param batchNo    batchNo
     * @param orderNoSet orderNoSet
     * @return Set<String> set
     */
    Set<String> selectByOrderNoSet(@Param("tenantCode") String tenantCode,
                                   @Param("batchNo") String batchNo,
                                   @Param("orderNoSet") Set<String> orderNoSet);

    /**
     * 批量新增
     *
     * @param bpoOrderInfoMts bpoOrderInfoMts
     */
    void batchInsert(@Param("bpoOrderInfoMts") Collection<BpoOrderInfoMt> bpoOrderInfoMts);

    /**
     * 批量更新
     *
     * @param bpoOrderInfoMts bpoOrderInfoMts
     */
    void batchUpdateByOrderNo(@Param("bpoOrderInfoMts") Collection<BpoOrderInfoMt> bpoOrderInfoMts);
}
