package cn.caijiajia.themis.infrastructure.themis.dao;

import cn.caijiajia.themis.dto.bo.allot.AllotCaseInfoBo;
import cn.caijiajia.themis.dto.bo.mediate.MedCaseInfoDataBo;
import cn.caijiajia.themis.dto.bo.mediate.MedSumDataBo;
import cn.caijiajia.themis.infrastructure.themis.mapper.MedCaseInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseInfoExample;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * MedCaseInfoDAO
 * @author qiumingli
 * @create 2024-07-31 16:04
 */
public interface MedCaseInfoDAO extends MedCaseInfoMapper {

    MedCaseInfo getMedCaseInfoByChannelAndCaseNo(@Param("channel") String channel, @Param("channelCustNo")  String channelCustNo);
    /**
     * 查询已立案的信息
     * @param batchNo
     * @param channel
     * @return
     */
    List<Long> querySuccessId(@Param("batchNo") String batchNo, @Param("channel") String channel);

    /**
     * 查询已立案信息-分片
     * @param batchNo
     * @param channel
     * @param shardingTotal
     * @param shardingItem
     * @return
     */
    List<Long> querySuccessIdBySharding(@Param("batchNo") String batchNo,
                                        @Param("channel") String channel,
                                        @Param("shardingTotal") int shardingTotal,
                                        @Param("shardingItem") int shardingItem);

    /**
     * 更新案件状态
     * @param idList
     * @param oldStatus
     * @param medCaseInfo
     * @return
     */
    int updateStatusByIds(@Param("idList")List<Long> idList,
                          @Param("oldStatus")List<String> oldStatus,
                          @Param("medCaseInfo")MedCaseInfo medCaseInfo);

    /**
     * 获取案件逾期列表
     * @param today      today
     * @return List<Long>
     */
    List<Long> getMedOverrdueId(@Param("today")Date today);

    /**
     * 分段获取案件逾期列表
     * @param today      today
     * @param shardingTotal     shardingTotal
     * @param shardingItem      shardingItem
     * @return List<Long>
     */
    List<Long> getMedOverrdueIdBySharding(@Param("today")Date today, @Param("shardingTotal")Integer shardingTotal, @Param("shardingItem")Integer shardingItem);

    /**
     * 获取查询条件下的汇总金额，案件总数，申请人姓名
     * @param example       MedCaseInfoExample
     * @return Integer
     */
    MedSumDataBo getSumByParam(MedCaseInfoExample example);

    /**
     * 获取查询条件下的案件列表
     * @param medCaseInfoExample       MedCaseInfoExample
     * @return List<MedCaseInfoDataBo>
     */
    List<MedCaseInfoDataBo> getCaseBoByParam(MedCaseInfoExample medCaseInfoExample);

    List<AllotCaseInfoBo> selectAllocatingForManual(@Param("caseNoList") List<String> caseNoList, @Param("channel")String tenantCode);

    List<AllotCaseInfoBo> selectAllocatingByRuleCode(@Param("batchNo")String batchNo, @Param("channel")String tenantCode, @Param("ruleCode") String ruleCode);

    int batchUpdateAllocatedInfo(@Param("caseInfoList")List<MedCaseInfo> caseInfoList);

    /**
     * 获取查询条件下的案件号
     * @param medCaseInfoExample       MedCaseInfoExample
     * @return List<MedCaseInfoDataBo>
     */
    List<String> getMedSerialsByParam(MedCaseInfoExample medCaseInfoExample);

    /**
     * 根据流水号查案件信息
     * @param medSerial
     * @return
     */
    MedCaseInfo getMedCaseInfoByMedSerial(@Param("medSerial") String medSerial);

    /**
     * Batch insert selective.
     *
     * @param list the list
     */
    void batchInsert(@Param("list") List<MedCaseInfo> list);


    /**
     * Batch update selective.
     *
     * @param list the list
     */
    void batchUpdateSelective(@Param("list") List<MedCaseInfo> list);

    /**
     * 更新案件信息
     *
     * @param list          调解案件
     * @param oldCaseStatus 案件状态
     */
    void batchUpdateSelectiveByIdAndStatus(@Param("list") List<MedCaseInfo> list,
                                           @Param("oldCaseStatus") String oldCaseStatus);

    /**
     * 更新自动结案信息
     * @param medCaseInfo medCaseInfo
     * @param caseStatus caseStatus
     */
    void updateAutoClose(@Param("medCaseInfo")MedCaseInfo medCaseInfo, @Param("oldCaseStatus")String caseStatus);

    /**
     * 查询规则列表
     * @param batchNo
     * @param channel
     * @return
     */
    List<String> queryMedRuleList(@Param("batchNo") String batchNo,@Param("channel") String channel);

    /**
     * 查询分配规则下的案件信息
     * @param batchNo
     * @param channel
     * @param ruleCode
     * @return
     */
    List<MedCaseInfo> selectFilingInfoByRuleCode(@Param("batchNo")String batchNo, @Param("channel")String channel, @Param("ruleCode") String ruleCode);

    /**
     * 根据idList查询medNo
     * @param pList
     * @return
     */
    List<String> selectMedNoByIdList(@Param("ids")List<Long> pList);

    /**
     * 根据medNoList查询id
     * @param medNoList medNoList
     * @return List<Long>
     */
    List<Long> selectIdsByMedNoList(@Param("medNoList") List<String> medNoList);

    /**
     * 根据idList和oldStatus查询新id
     * @param pList         pList
     * @param oldStatus     oldStatus
     * @return  List<Long>
     */
    List<Long> selectNewIdsByStatus(@Param("ids")List<Long> pList, @Param("oldStatus")List<String> oldStatus);

    /**
     * 查询指定案件状态的数据
     *
     * @param caseStatus    案件状态
     * @param endDate       截止日期
     * @return List<MedCaseInfo>
     */
    List<MedCaseInfo> selectSimpleByStatus(@Param("caseStatus") String caseStatus, @Param("endDate") Date endDate);

    /**
     * 根据调解流水号查询
     *
     * @param medSerialList 调解流水号
     * @return List<MedCaseInfo>
     */
    List<MedCaseInfo> selectSimpleByMedSerial(@Param("medSerialList") List<String> medSerialList);

    /**
     * 根据id查询
     *
     * @param idList id
     * @return List<MedCaseInfo>
     */
    List<MedCaseInfo> selectSimpleById(@Param("idList") List<Long> idList);

    /**
     * 根据调解案号、状态查询
     *
     * @param medNo      调解案号
     * @param caseStatus 状态
     * @return List<MedCaseInfo>
     */
    MedCaseInfo selectByMedNoAndStatus(@Param("medNo") String medNo, @Param("caseStatus") String caseStatus);
}