package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.domain.asset.AssetBatchCountBO;
import cn.caijiajia.themis.domain.asset.AssetCaseCountBo;
import cn.caijiajia.themis.infrastructure.themis.mapper.AssetCaseInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfoExample;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.cursor.Cursor;

import java.util.List;

/**
 * 资产案件
 */
public interface AssetCaseInfoDAO extends AssetCaseInfoMapper {

    /**
     * 根据订单号查询案件id和案件状态
     * @param orderNo orderNo
     * @return AssetCaseInfo
     */
    AssetCaseInfo selectIdAndCaseStatusByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 批量插入
     * @param list list
     */
    void batchInsertSelective(@Param("list")List<AssetCaseInfo> list);

    /**
     * 批量更新
     * @param list list
     */
    void batchUpdateSelective(@Param("list")List<AssetCaseInfo> list);

    /**
     * by订单号批量更新
     * @param list list
     * @return int
     */
    int batchUpdateSelectiveByOrderNo(@Param("list") List<AssetCaseInfo> list);

    /**
     * 查询批次
     *
     * @param caseStatus 案件状态
     * @param isHistoryFlag 是否历史数据
     * @return List<AssetCaseInfo>
     */
    List<AssetCaseInfo> selectBatchByCaseStatus(@Param("caseStatus") String caseStatus, @Param("isHistoryFlag") boolean isHistoryFlag);

    /**
     * 根据批次号和案件状态统计案件数量
     *
     * @param caseStatusList 案件状态
     * @param dpBatchNo      批次号
     * @return AssetBatchCountBO
     */
    AssetBatchCountBO countBatchByDpBatchNoAndCaseStatus(@Param("caseStatusList") List<String> caseStatusList, @Param("dpBatchNo") String dpBatchNo);

    /**
     * 根据批次号和案件状态统计案件数量
     *
     * @param orderNos 订单号
     * @return AssetBatchCountBO
     */
    AssetBatchCountBO countBatchByOrderNos(@Param("orderNos") List<String> orderNos);

    /**
     * 根据批次号和案件状态查询案件id
     *
     * @param caseStatusList 案件状态
     * @param dpBatchNo      批次号
     * @return List<Long>
     */
    List<AssetCaseInfo> selectIdByDpBatchNoAndCaseStatus(@Param("caseStatusList") List<String> caseStatusList, @Param("dpBatchNo")String dpBatchNo);

    /**
     * 根据订单号查询案件id
     *
     * @param orderNos 订单号
     * @return List<AssetCaseInfo>
     */
    List<AssetCaseInfo> selectIdByOrderNos(@Param("orderNos") List<String> orderNos);

    /**
     * 根据dp批次号查询一个案件
     *
     * @param dpBatchNo dp批次号
     * @param caseStatusList 案件状态
     * @return AssetCaseInfo
     */
    AssetCaseInfo selectOneDataByDpBatchNo(@Param("dpBatchNo") String dpBatchNo, @Param("caseStatusList") List<String> caseStatusList);

    /**
     * 根据批次号和案件状态查询订单号
     *
     * @param batchNo    批次号
     * @param caseStatus 案件状态
     * @return List<String>
     */
    List<String> selectOrderNoByBatchNoAndCaseStatus(@Param("batchNo") String batchNo, @Param("caseStatus") String caseStatus);

    /**
     * 根据批次号和案件状态查询Id
     *
     * @param batchNo        批次号
     * @param caseStatusList 案件状态
     * @return List<Long>
     */
    List<Long> selectIdByBatchNoAndCaseStatus(@Param("batchNo") String batchNo, @Param("caseStatusList") List<String> caseStatusList);

    /**
     * 根据订单号查询案件
     *
     * @param orderNoList 订单号
     * @return Cursor<AssetCaseInfo> cursor
     */
    Cursor<AssetCaseInfo> selectByOrderNos(@Param("orderNoList") List<String> orderNoList);

    /**
     * 根据id查询案件
     *
     * @param ids id
     * @return Cursor<AssetCaseInfo> cursor
     */
    Cursor<AssetCaseInfo> selectByIds(@Param("ids") List<Long> ids);

    /**
     * 根据id查询案件
     *
     * @param ids id
     * @return List<AssetCaseInfo>
     */
    List<AssetCaseInfo> selectById(@Param("ids") List<Long> ids);

    /**
     * 根据订单号，查询批次号
     *
     * @param orderNo 订单号
     * @return String 批次号
     */
    String selectBatchNoByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据订单号，查询
     *
     * @param orderNo 订单号
     * @return AssetCaseInfo
     */
    AssetCaseInfo selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据批次号、案件状态、标签状态查询案件
     *
     * @param batchNo    批次号
     * @param caseStatus 案件状态
     * @param tagStatus  打标状态
     * @return List<Long>
     */
    List<Long> selectIdByBatchNoAndCaseStatusAndTagStatus(@Param("batchNo") String batchNo,
                                                          @Param("caseStatus") String caseStatus,
                                                          @Param("tagStatus") String tagStatus);

    /**
     * 根据查询统计需要打标的案件数量
     *
     * @param assetCaseInfoExample 案件状态
     * @return List<AssetCaseCountBo>
     */
    List<AssetCaseCountBo> selectCaseTagCountByExample(AssetCaseInfoExample assetCaseInfoExample);

    /**
     * 根据查询统计需要剔除的案件数量
     *
     * @param assetCaseInfoExample 案件状态
     * @return List<AssetCaseCountBo>
     */
    List<AssetCaseCountBo> selectCaseEliminateCountByExample(AssetCaseInfoExample assetCaseInfoExample);

    /**
     * 根据查询条件获取订单号
     *
     * @param assetCaseInfoExample 查询条件
     * @return List<String>
     */
    List<AssetCaseInfo> getOrderNoBySelectParam(AssetCaseInfoExample assetCaseInfoExample);

    /**
     * 根据查询条件获取发送短信的案件数量
     * @param assetCaseInfoExample assetCaseInfoExample
     * @return List<AssetCaseCountBo>
     */
    List<AssetCaseCountBo> selectCaseSendSmsCountByExample(AssetCaseInfoExample assetCaseInfoExample);

    /**
     * 根据订单号、案件状态、标签状态查询案件
     *
     * @param orderNo    订单号
     * @param caseStatus 案件状态
     * @param tagStatus  打标状态
     * @return AssetCaseInfo
     */
    AssetCaseInfo selectByOrderNoAndCaseStatusAndTagStatus(@Param("orderNo") String orderNo,
                                                                   @Param("caseStatus") String caseStatus,
                                                                   @Param("tagStatus") String tagStatus);

    /**
     * 根据订单号、案件状态、标签状态批量更新案件
     *
     * @param assetCaseInfo 案件信息
     * @param orderNos      订单号
     * @param caseStatusList 案件状态
     * @return int
     */
    int updateAssetCaseForSquareOrEliminate(@Param("assetCaseInfo") AssetCaseInfo assetCaseInfo, @Param("orderNos")List<String> orderNos,@Param("caseStatusList") List<String> caseStatusList);

    /**
     * 根据案件状态和批次号统计案件数量
     * @param caseStatusList caseStatusList
     * @param batchNo batchNo
     * @return AssetBatchCountBO
     */
    AssetBatchCountBO countBatchByBatchNoAndCaseStatus(@Param("caseStatusList") List<String> caseStatusList, @Param("batchNo")String batchNo);

    /**
     * 根据案件查询条件获取打包的案件汇总数据
     * @param assetCaseInfoExample assetCaseInfoExample
     * @return List<AssetCaseCountBo>
     */
    List<AssetCaseCountBo> selectCasePacketByExample(AssetCaseInfoExample assetCaseInfoExample);

    /**
     * 修改案件成为已结清
     * @param assetCaseInfo assetCaseInfo
     * @param orderNo       orderNo
     * @param count         count
     * @param caseStatusList caseStatusList
     * @return int
     */
    int updateAssetCaseForSquare(@Param("assetCaseInfo")AssetCaseInfo assetCaseInfo, @Param("orderNo") String orderNo, @Param("count") Integer count, @Param("caseStatusList") List<String> caseStatusList);
}