package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.domain.asset.AssetSmsContractBO;
import cn.caijiajia.themis.infrastructure.themis.mapper.SmsRecordMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.SmsRecord;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * The interface Sms record dao.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
public interface SmsRecordDAO extends SmsRecordMapper {

    /**
     * 获取指定状态的发送记录
     *
     * @param shardingTotal shardingTotal
     * @param shardingItem  shardingItem
     * @param status        status
     * @param limit         limit
     * @return List<SmsRecord> simple sms record sharding
     */
    List<SmsRecord> getSimpleSmsRecordSharding(@Param("shardingTotal") Integer shardingTotal,
                                               @Param("shardingItem") Integer shardingItem,
                                               @Param("status") String status,
                                               @Param("limit") Integer limit);

    /**
     * 获取指定的发送状态
     *
     * @param batchNo 批次号
     * @param orderNo 订单号
     * @param smsType 短信类型
     * @return List<String> list
     */
    List<String> selectBatchStatus(@Param("batchNo") String batchNo,
                                   @Param("orderNo") String orderNo,
                                   @Param("smsType") String smsType);

    /**
     * 根据状态、创建时间查询
     *
     * @param status    状态
     * @param createdAt 创建时间
     * @return List<String>
     */
    List<String> selectOrderNoByStatusAndCreatedAt(@Param("status") String status, @Param("createdAt") Date createdAt);

    /**
     * 根据批次号、状态、类型查询
     *
     * @param batchNo 批次号
     * @param status  状态
     * @param type    类型
     * @return List<Long>
     */
    List<Long> selectIdByStatusAndType(@Param("batchNo") String batchNo, @Param("status") String status, @Param("type") String type);

    /**
     * 根据Id查询
     *
     * @param idList id
     * @return List<AssetSmsContractBO>
     */
    List<AssetSmsContractBO> selectSimpleById(@Param("idList") List<Long> idList);
}
