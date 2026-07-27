package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.MedCaseResultInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseResultInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * The interface Med case result info dao.
 */
public interface MedCaseResultInfoDAO extends MedCaseResultInfoMapper {

    /**
     * Batch insert selective.
     *
     * @param list the list
     */
    void batchInsert(@Param("list") List<MedCaseResultInfo> list);

    /**
     * 查询待分配的信息
     * @param batchNo
     * @param channel
     * @return
     */
    List<MedCaseResultInfo> queryAllIdAllot(@Param("batchNo") String batchNo, @Param("channel") String channel);

    /**
     * 查询待分配信息-分片
     * @param batchNo
     * @param channel
     * @param shardingTotal
     * @param shardingItem
     * @return
     */
    List<MedCaseResultInfo> queryAllIdAllotBySharding(@Param("batchNo") String batchNo,
                                    @Param("channel") String channel,
                                    @Param("shardingTotal") int shardingTotal,
                                    @Param("shardingItem") int shardingItem);


    /**
     * 查询已分配的信息
     * @param batchNo
     * @param channel
     * @return
     */
    List<Long> querySuccessId(@Param("batchNo") String batchNo, @Param("channel") String channel);

    /**
     * 查询已分配信息-分片
     * @param batchNo
     * @param channel
     * @param shardingTotal
     * @param shardingItem
     * @return
     */
    List<Long> querySuccessIdBySharding(@Param("batchNo") String batchNo,
                                         @Param("channel") String channel,
                                         @Param("shardingTotal") int shardingTotal,
                                         @Param("shardingItem") int shardingItem);

    /**
     * 批量选择性更新医案结果信息
     * 该方法主要用于更新医案结果信息表中的数据，通过传入一个医案结果信息列表，
     * 实现对数据库中对应记录的部分字段更新。这里的选择性更新意味着只会更新列表中
     * 非空且非默认值的字段。
     *
     * @param list 待更新的医案结果信息列表，列表中的每个元素代表一条医案结果记录，
     *             且该记录仅会更新被指定（非空且非默认值）的字段
     */
    void batchUpdateSelective(@Param("list") List<MedCaseResultInfo> list);

}
