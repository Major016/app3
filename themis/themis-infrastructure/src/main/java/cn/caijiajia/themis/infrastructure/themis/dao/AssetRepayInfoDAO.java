package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.infrastructure.themis.mapper.AssetRepayInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetRepayInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 资产还款信息
 *
 * @author shijianpeng
 */
public interface AssetRepayInfoDAO extends AssetRepayInfoMapper {
    /**
     * 根据订单号查询
     *
     * @param orderNo  订单号
     * @param stgPlnNo 分期计划号
     * @return Long id
     */
    Long selectIdByOrderNoAndStgPlnNo(@Param("orderNo") String orderNo, @Param("stgPlnNo") String stgPlnNo);

    /**
     * 批量插入
     *
     * @param insertList 插入数据
     */
    void batchInsertSelective(@Param("list") List<AssetRepayInfo> insertList);

    /**
     * 批量更新
     *
     * @param updateList 更新数据
     */
    void batchUpdateSelective(@Param("list") List<AssetRepayInfo> updateList);

    /**
     * 根据批次号、案件状态查询
     *
     * @param batchNo    批次号
     * @param uidList    uid
     * @param caseStatus 案件状态
     * @param tagStatus  打标状态
     * @return List<AssetRepayInfo>
     */
    List<AssetRepayInfo> selectByBatchNoAndCaseStatusAndTagStatus(@Param("batchNo") String batchNo,
                                                                  @Param("uidList") List<String> uidList,
                                                                  @Param("caseStatus") String caseStatus,
                                                                  @Param("tagStatus") String tagStatus);

    /**
     * 根据批次号更新公司Code
     *
     * @param companyCode 公司Code
     * @param updatedBy   更新人
     * @param batchNo     批次号
     * @param caseStatus  案件状态
     * @return int
     */
    int updateCompanyCodeByBatchNo(@Param("companyCode") String companyCode, @Param("updatedBy") String updatedBy,
                                   @Param("batchNo") String batchNo, @Param("caseStatus") String caseStatus);

    /**
     * 根据订单号查询
     * @param orderNo orderNo
     * @return List<AssetRepayInfo>
     */
    List<AssetRepayInfo> selectListByOrderNo(@Param("orderNo") String orderNo);
}