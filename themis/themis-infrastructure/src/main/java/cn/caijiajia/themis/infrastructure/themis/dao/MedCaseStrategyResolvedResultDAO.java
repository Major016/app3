package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.MedCaseStrategyResolvedResultMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseStrategyResolvedResult;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MedCaseStrategyResolvedResultDAO
 *
 * @author shijianpeng
 */
public interface MedCaseStrategyResolvedResultDAO extends MedCaseStrategyResolvedResultMapper {

    /**
     * 批量插入
     *
     * @param list 数据
     * @return int
     */
    int batchInsert(@Param("list") List<MedCaseStrategyResolvedResult> list);

    /**
     * 批量更新
     *
     * @param list 数据
     * @return int
     */
    int batchUpdateSelective(@Param("list") List<MedCaseStrategyResolvedResult> list);

    /**
     * 根据参数获取
     *
     * @param batchNo 批次号
     * @param channel 渠道
     * @return List<MedCaseStrategyResolvedResult>
     */
    List<MedCaseStrategyResolvedResult> selectNeedResolvedByParam(@Param("batchNo") String batchNo, @Param("channel") String channel);

    /**
     * 根据参数获取
     *
     * @param batchNo       批次号
     * @param channel       渠道
     * @param shardingTotal 分片总数
     * @param shardingItem  分片号
     * @return List<MedCaseStrategyResolvedResult>
     */
    List<MedCaseStrategyResolvedResult> selectNeedResolvedByParamSharding(@Param("batchNo") String batchNo, @Param("channel") String channel,
                                                                          @Param("shardingTotal") Integer shardingTotal, @Param("shardingItem") Integer shardingItem);
}
