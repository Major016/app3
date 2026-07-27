package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.MedContractInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedContractInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MedContractInfoDAO extends MedContractInfoMapper {

    /**
     * 批量插入
     *
     * @param list the list
     */
    void batchInsert(@Param("list") List<MedContractInfo> list);

    /**
     * 查所有的
     * @param channel
     * @return
     */
    List<Long> queryAllId(@Param("channel") String channel);

    /**
     * 分配查询
     * @param channel
     * @param shardingTotal
     * @param shardingItem
     * @return
     */
    List<Long> queryAllIdBySharding(@Param("channel") String channel,
                         @Param("shardingTotal") int shardingTotal,
                         @Param("shardingItem") int shardingItem);


    /**
     * 获取协议信息
     * @param contractSerial
     * @return
     */
    MedContractInfo queryByContractSerial(@Param("contractSerial") String contractSerial);
}
