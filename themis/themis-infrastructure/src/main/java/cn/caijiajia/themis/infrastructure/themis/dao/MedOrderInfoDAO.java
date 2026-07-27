package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.MedOrderInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedOrderInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MedOrderInfoDAO
 *
 * @author shijianpeng
 */
public interface MedOrderInfoDAO extends MedOrderInfoMapper {
    /**
     * Batch insert.
     *
     * @param list the list
     */
    void batchInsert(@Param("list") List<MedOrderInfo> list);

    /**
     * Batch update selective.
     *
     * @param list the list
     */
    void batchUpdateSelective(@Param("list") List<MedOrderInfo> list);

    /**
     * Select oss info by rule code list.
     *
     * @param batchNo  the batch no
     * @param channel  the channel
     * @param ruleCode the rule code
     * @return the list
     */
    List<MedOrderInfo> selectOssInfoByRuleCode(@Param("batchNo")String batchNo, @Param("channel")String channel, @Param("ruleCode") String ruleCode);

}
