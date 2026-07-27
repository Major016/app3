package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.domain.law.LawEvidenceSftpInfoBO;
import cn.caijiajia.themis.infrastructure.themis.mapper.LawEvidenceInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawEvidenceInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * LawEvidenceInfoDAO
 *
 * @author shijianpeng
 */
public interface LawEvidenceInfoDAO extends LawEvidenceInfoMapper {
    /**
     * 批量插入
     *
     * @param list list
     */
    void batchInsertSelective(@Param("list") List<LawEvidenceInfo> list);

    /**
     * 批量更新
     *
     * @param list list
     * @return int
     */
    int batchUpdateSelective(@Param("list") List<LawEvidenceInfo> list);

    /**
     * 根据订单号查询
     *
     * @param orderNo  订单号
     * @param fileName 文件名称
     * @return Long id
     */
    Long selectIdByOrderNoAndFileName(@Param("orderNo") String orderNo, @Param("fileName") String fileName);

    /**
     * 根据订单号查询
     *
     * @param orderNo 订单号
     * @return LawEvidenceInfo
     */
    List<LawEvidenceInfo> selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据批次号、案件状态查询
     *
     * @param batchNo        批次号
     * @param caseStatusList 案件状态
     * @param tagStatus      打标状态
     * @return LawEvidenceInfo
     */
    List<LawEvidenceSftpInfoBO> selectByBatchNoAndCaseStatusAndTagStatus(@Param("batchNo") String batchNo,
                                                                         @Param("caseStatusList") List<String> caseStatusList,
                                                                         @Param("tagStatus") String tagStatus);

    /**
     * 根据uid查询
     *
     * @param uidList uidList
     * @return List<LawEvidenceSftpInfoBO>
     */
    List<LawEvidenceSftpInfoBO> selectByUid(@Param("uidList") List<String> uidList);

    /**
     * 根据订单号查询
     *
     * @param orderNo  订单号
     * @param ossUrl ossUrl
     * @return Long id
     */
    Long selectIdByOrderNoAndOssUrl(@Param("orderNo") String orderNo, @Param("ossUrl") String ossUrl);

}