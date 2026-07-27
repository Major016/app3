package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.domain.law.LawBatchCountBO;
import cn.caijiajia.themis.domain.law.LawOperatorUidCountBO;
import cn.caijiajia.themis.domain.law.LawUidCountBO;
import cn.caijiajia.themis.infrastructure.themis.mapper.LawCaseInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfoExample;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseProgressInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.cursor.Cursor;

import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * LawCaseInfoDAO
 *
 * @author shijianpeng
 */
public interface LawCaseInfoDAO extends LawCaseInfoMapper {
    /**
     * 批量插入
     *
     * @param list list
     */
    void batchInsertSelective(@Param("list") List<LawCaseInfo> list);

    /**
     * 批量更新
     *
     * @param list list
     * @return int int
     */
    int batchUpdateSelective(@Param("list") List<LawCaseInfo> list);

    /**
     * 批量更新
     *
     * @param list list
     * @return int int
     */
    int batchUpdateSelectiveByOrderNo(@Param("list") List<LawCaseInfo> list);

    /**
     * 根据订单号查询Id
     *
     * @param orderNo 订单号
     * @return Long id
     */
    Long selectIdByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据订单号查询公司Code
     *
     * @param orderNo 订单号
     * @return String companyCode
     */
    String selectCompanyCodeByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据订单号查询案件状态
     *
     * @param orderNo 订单号
     * @return String 案件状态
     */
    String selectCaseStatusByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据订单号查询
     *
     * @param orderNo 订单号
     * @return LawCaseInfo law case info
     */
    LawCaseInfo selectIdAndCaseStatusByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据订单号查询
     *
     * @param orderNo 订单号
     * @return LawCaseInfo law case info
     */
    LawCaseInfo selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 查询批次
     *
     * @param caseStatus 案件状态
     * @param isHistoryFlag 是否历史数据
     * @return List<LawCaseInfo>
     */
    List<LawCaseInfo> selectBatchByCaseStatus(@Param("caseStatus") String caseStatus, @Param("isHistoryFlag") boolean isHistoryFlag);

    /**
     * 统计案件数据
     *
     * @param companyCode 公司Code
     * @param subMai      债权主体
     * @param caseStatus  案件状态
     * @param dpBatchNo   批次号
     * @return LawBatchCountBO
     */
    LawBatchCountBO countBatchByCompanyCodeAndSubMai(@Param("companyCode") String companyCode, @Param("subMai") String subMai, @Param("caseStatus") String caseStatus, @Param("dpBatchNo") String dpBatchNo);

    /**
     * 根据批次号统计
     *
     * @param batchNo 批次号
     * @return LawCaseCountBO law batch count bo
     */
    LawBatchCountBO countBatchByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 根据批次号、案件状态统计
     *
     * @param batchNo    批次号
     * @param caseStatus 案件状态
     * @return LawBatchCountBO law batch count bo
     */
    LawBatchCountBO countBatchByBatchNoAndCaseStatus(@Param("batchNo") String batchNo, @Param("caseStatus") String caseStatus);

    /**
     * 根据uid、案件状态统计
     *
     * @param uidList    uidList
     * @param caseStatus 案件状态
     * @return List<LawUidCountBO> list
     */
    List<LawUidCountBO> countByUidAndCaseStatus(@Param("uidList") Collection<String> uidList, @Param("caseStatus") String caseStatus);

    /**
     * 根据uid、案件状态统计
     *
     * @param batchNo    batchNo
     * @param uidList    uidList
     * @param caseStatus 案件状态
     * @return List<LawUidCountBO> list
     */
    List<LawUidCountBO> countByBatchNoUidAndCaseStatus(@Param("batchNo") String batchNo, @Param("uidList") Collection<String> uidList, @Param("caseStatus") String caseStatus);

    /**
     * 根据公司Code、债权主体查询案件
     *
     * @param companyCode 公司Code
     * @param subMai      债权主体
     * @param caseStatus  案件状态
     * @return List<Long> list
     */
    List<Long> selectIdByCompanyCodeAndSubMai(@Param("companyCode") String companyCode, @Param("subMai") String subMai, @Param("caseStatus") String caseStatus, @Param("dpBatchNo") String dpBatchNo);

    /**
     * 根据批次号查询
     *
     * @param batchNo the batch no
     * @return List<LawCaseInfo> list
     */
    List<LawCaseInfo> selectByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 查询需要做回收的订单号
     *
     * @param caseStatus    案件状态
     * @param shardingTotal 分片总数
     * @param shardingItem  当前分片
     * @return List<String> list
     */
    List<String> selectNeedRecycleOrderNo(@Param("caseStatus") String caseStatus,
                                          @Param("shardingTotal") Integer shardingTotal,
                                          @Param("shardingItem") Integer shardingItem);

    /**
     * 根据批次号、案件状态查询案件
     *
     * @param batchNo    批次号
     * @param caseStatus 案件状态
     * @return Cursor<LawCaseInfo> cursor
     */
    Cursor<LawCaseInfo> selectByBatchNoAndCaseStatus(@Param("batchNo") String batchNo,
                                                     @Param("caseStatus") String caseStatus);

    /**
     * 根据批次号、案件状态、委案到期日查询案件
     *
     * @param batchNo        批次号
     * @param caseStatus     案件状态
     * @param entrustEndDate 委案到期日
     * @return Cursor<LawCaseInfo> cursor
     */
    Cursor<LawCaseInfo> selectByBatchNoAndCaseStatusAndEntrustEndDate(@Param("batchNo") String batchNo,
                                                                      @Param("caseStatus") String caseStatus,
                                                                      @Param("entrustEndDate") Date entrustEndDate);

    /**
     * 根据订单号、案件状态查询案件
     *
     * @param orderNoList    订单号
     * @param caseStatusList 案件状态
     * @return Cursor<LawCaseInfo> cursor
     */
    Cursor<LawCaseInfo> selectByOrderNoAndCaseStatus(@Param("orderNoList") List<String> orderNoList,
                                                     @Param("caseStatusList") List<String> caseStatusList);

    /**
     * 根据订单号查询案件
     *
     * @param orderNoList 订单号
     * @return Cursor<LawCaseInfo> cursor
     */
    Cursor<LawCaseInfo> selectByOrderNos(@Param("orderNoList") List<String> orderNoList);

    /**
     * 根据订单号、案件状态查询案件债权主体
     *
     * @param orderNoList    订单号
     * @param caseStatusList 案件状态
     * @return List<String> list
     */
    List<String> selectSubMaiByOrderNoAndCaseStatus(@Param("orderNoList") List<String> orderNoList,
                                                    @Param("caseStatusList") List<String> caseStatusList);


    /**
     * 根据批次号、案件状态查询订单号
     *
     * @param batchNo    批次号
     * @param caseStatus 案件状态
     * @return List<String> list
     */
    List<String> selectOrderNoByBatchNoAndCaseStatus(@Param("batchNo") String batchNo,
                                                     @Param("caseStatus") String caseStatus);

    /**
     * 根据批次号、案件状态查询订单号
     *
     * @param batchNo        批次号
     * @param caseStatus     案件状态
     * @param entrustEndDate 委案到期日
     * @return List<String> list
     */
    List<String> selectOrderNoByParam(@Param("batchNo") String batchNo,
                                      @Param("caseStatus") String caseStatus,
                                      @Param("entrustEndDate") Date entrustEndDate);

    /**
     * 批量更新案件的进展
     *
     * @param partitionList the partition list
     * @return int
     */
    int batchUpdateCaseProgress(@Param("list") List<LawCaseProgressInfo> partitionList);

    /**
     * 查询案件
     *
     * @param lawCaseInfoExample lawCaseInfoExample
     * @return List<String>
     */
    List<String> selectUidByExample(LawCaseInfoExample lawCaseInfoExample);

    /**
     * 通过示例计数数据
     *
     * @param lawCaseInfoExample 法律案件信息示例
     * @return {@link LawBatchCountBO }
     */
    LawBatchCountBO countDataByExample(LawCaseInfoExample lawCaseInfoExample);

    /**
     * 根据操作人ID列表统计每个操作人的存量案件数量(按uid去重计数)
     * 用于户数注水随机分配算法,查询每个跟进人当前的存量案件数
     *
     * @param operatorIds 操作人ID列表
     * @param caseStatus  案件状态(如:跟进中)
     * @return 操作人uid统计列表
     */
    List<LawOperatorUidCountBO> countUidByOperatorIds(@Param("operatorIds") Collection<Long> operatorIds,
                                                      @Param("caseStatus") String caseStatus);
}