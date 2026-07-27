package cn.caijiajia.aresjob.collectionchannel.dao;

import cn.caijiajia.aresjob.collectionchannel.domain.TenantDeductApply;
import cn.caijiajia.aresjob.collectionchannel.mapper.TenantDeductApplyMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * @author shijianpeng
 */
public interface TenantDeductApplyDAO extends TenantDeductApplyMapper {

    /**
     * 根据deductNo查询
     *
     * @param deductNo deductNo
     * @return TenantDeductApply
     */
    TenantDeductApply selectByDeductNo(@Param("deductNo") String deductNo);

    /**
     * 更新查询统计次数
     *
     * @param id id
     * @return int
     */
    int updateQueryCount(@Param("id") Long id);

    /***
     * 查询需要扣款补偿结果的流水号
     *
     * @param deductDateStart deductDateStart
     * @param deductDateEnd deductDateEnd
     * @param shardingTotal shardingTotal
     * @param shardingItem shardingItem
     * @return List<String>
     */
    List<String> selectNeedDealDeductNo(@Param("deductDateStart") Date deductDateStart,
                                        @Param("deductDateEnd") Date deductDateEnd,
                                        @Param("total") Integer shardingTotal,
                                        @Param("item") Integer shardingItem);
}
