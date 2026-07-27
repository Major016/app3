package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.LawCaseExtraInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseExtraInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * LawCaseExtraInfoDAO
 *
 * @author shijianpeng
 */
public interface LawCaseExtraInfoDAO extends LawCaseExtraInfoMapper {
    /**
     * 批量插入
     *
     * @param list list
     */
    void batchInsertSelective(@Param("list") List<LawCaseExtraInfo> list);

    /**
     * 批量更新
     *
     * @param list list
     * @return int
     */
    int batchUpdateSelective(@Param("list") List<LawCaseExtraInfo> list);

    /**
     * 根据订单号查询
     *
     * @param orderNo 订单号
     * @return Long id
     */
    Long selectIdByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据订单号查询
     *
     * @param orderNo 订单号
     * @return LawCaseExtraInfo
     */
    LawCaseExtraInfo selectByOrderNo(@Param("orderNo") String orderNo);
}