package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.domain.asset.AssetEvidenceSftpInfoBO;
import cn.caijiajia.themis.infrastructure.themis.mapper.AssetEvidenceInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetEvidenceInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 资产存证
 *
 * @author shijianpeng
 */
public interface AssetEvidenceInfoDAO extends AssetEvidenceInfoMapper {

    /**
     * 根据订单号查询
     *
     * @param orderNo  订单号
     * @param fileName 文件名称
     * @return Long id
     */
    Long selectIdByOrderNoAndFileName(@Param("orderNo") String orderNo, @Param("fileName") String fileName);

    /**
     * 批量插入
     *
     * @param insertList 插入数据
     */
    void batchInsertSelective(@Param("list") List<AssetEvidenceInfo> insertList);

    /**
     * 批量更新
     *
     * @param updateList 更新数据
     */
    void batchUpdateSelective(@Param("list") List<AssetEvidenceInfo> updateList);

    /**
     * 根据批次号、案件状态查询
     *
     * @param batchNo    批次号
     * @param caseStatus 案件状态
     * @param tagStatus  打标状态
     * @param sftpSend   推送标识
     * @return List<String>
     */
    List<String> selectUidByBatchNoAndCaseStatusAndTagStatus(@Param("batchNo") String batchNo,
                                                             @Param("caseStatus") String caseStatus,
                                                             @Param("tagStatus") String tagStatus,
                                                             @Param("sftpSend") String sftpSend);

    /**
     * 根据批次号、案件状态查询
     *
     * @param batchNo    批次号
     * @param uidList    uid
     * @param caseStatus 案件状态
     * @param tagStatus  打标状态
     * @param sftpSend   推送标识
     * @return List<AssetEvidenceSftpInfoBO>
     */
    List<AssetEvidenceSftpInfoBO> selectByBatchNoAndCaseStatusAndTagStatus(@Param("batchNo") String batchNo,
                                                                           @Param("uidList") List<String> uidList,
                                                                           @Param("caseStatus") String caseStatus,
                                                                           @Param("tagStatus") String tagStatus,
                                                                           @Param("sftpSend") String sftpSend);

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
     *
     * @param orderNo 订单号
     * @return List<AssetEvidenceInfo>
     */
    List<AssetEvidenceInfo> selectListByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据订单号查询
     *
     * @param orderNo  订单号
     * @param ossUrl oss地址
     * @return Long id
     */
    Long selectIdByOrderNoAndOssUrl(@Param("orderNo") String orderNo, @Param("ossUrl") String ossUrl);
}