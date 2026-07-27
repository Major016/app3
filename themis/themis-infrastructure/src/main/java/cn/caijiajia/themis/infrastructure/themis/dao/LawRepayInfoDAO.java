package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.LawRepayInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawRepayInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * LawRepayInfoDAO
 *
 * @author shijianpeng
 */
public interface LawRepayInfoDAO extends LawRepayInfoMapper {
    /**
     * 批量插入
     *
     * @param list list
     */
    void batchInsertSelective(@Param("list") List<LawRepayInfo> list);

    /**
     * 批量更新
     *
     * @param list list
     * @return int
     */
    int batchUpdateSelective(@Param("list") List<LawRepayInfo> list);

    /**
     * 根据订单号查询
     *
     * @param orderNo  订单号
     * @param stgPlnNo 分期计划号
     * @return Long id
     */
    Long selectIdByOrderNoAndStgPlnNo(@Param("orderNo") String orderNo, @Param("stgPlnNo") String stgPlnNo);

    /**
     * 根据订单号查询
     *
     * @param orderNo 订单号
     * @return LawRepayInfo
     */
    List<LawRepayInfo> selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据批次号、案件状态查询
     *
     * @param batchNo        批次号
     * @param caseStatusList 案件状态
     * @param tagStatus      打标状态
     * @return LawRepayInfo
     */
    List<LawRepayInfo> selectByBatchNoAndCaseStatusAndTagStatus(@Param("batchNo") String batchNo,
                                                                @Param("caseStatusList") List<String> caseStatusList,
                                                                @Param("tagStatus") String tagStatus);
}