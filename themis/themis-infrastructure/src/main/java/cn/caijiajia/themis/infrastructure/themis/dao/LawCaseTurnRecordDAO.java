package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.LawCaseTurnRecordMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseTurnRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * The interface Law case turn record dao.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
public interface LawCaseTurnRecordDAO extends LawCaseTurnRecordMapper {

    /**
     * 根据订单号查找
     *
     * @param orderNo the order no
     * @return List<LawCaseTurnRecord> list
     */
    List<LawCaseTurnRecord>  selectLawCaseTurnRecordByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 批量插入
     *
     * @param list the list
     */
    void batchInsert(@Param("list") List<LawCaseTurnRecord> list);

    /**
     * 根据订单号、流转动作查询最新的一条数据
     *
     * @param orderNo 订单号
     * @param actions 流转动作
     * @return LawCaseTurnRecord
     */
    LawCaseTurnRecord selectByOrderNoAndCaseTurnAction(@Param("orderNo") String orderNo, @Param("actions") List<String> actions);
}
