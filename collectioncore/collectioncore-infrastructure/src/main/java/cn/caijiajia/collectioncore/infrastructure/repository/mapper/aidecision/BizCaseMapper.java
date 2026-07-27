package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.BizCase;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * AI策略引擎案件表 Mapper 接口
 * <p>
 * 提供基于 BaseMapper 的通用 CRUD 能力，以及业务所需的复杂查询方法。
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
public interface BizCaseMapper extends BaseMapper<BizCase> {

    /**
     * 根据案件号查询
     *
     * @param caseId 案件号
     * @return 案件记录，不存在返回 null
     */
    BizCase selectByCaseId(@Param("caseId") String caseId);

    /**
     * 根据案件号、uid、批次号统计案件。
     *
     * @param caseId  案件号
     * @param uid     用户 ID
     * @param batchNo 批次号
     * @return 案件数
     */
    Long countByCaseIdAndUidAndBatchNo(@Param("caseId") String caseId,
                                       @Param("uid") String uid,
                                       @Param("batchNo") String batchNo);

    /**
     * 查询指定日期待初始化的案件（按分片）
     *
     * @param initStatus   初始化状态
     * @param scheduleDate 所属日期（基于 updated_at 判断当日数据）
     * @param shardingItem 分片序号
     * @param shardingTotal 分片总数
     * @param limit        批量查询上限
     * @return 待初始化案件列表
     */
    List<BizCase> selectPendingByShard(@Param("initStatus") String initStatus,
                                       @Param("scheduleDate") Date scheduleDate,
                                       @Param("shardingItem") int shardingItem,
                                       @Param("shardingTotal") int shardingTotal,
                                       @Param("limit") int limit);

    /**
     * 根据案件号更新初始化状态
     *
     * @param caseId     案件号
     * @param initStatus 目标状态
     * @return 影响行数
     */
    int updateInitStatusByCaseId(@Param("caseId") String caseId,
                                 @Param("initStatus") String initStatus);

    /**
     * 批量重置当日案件的初始化状态为 PENDING_INIT（每日 Job 启动时调用）
     *
     * @param initStatus    当前状态
     * @param targetStatus  目标状态
     * @param scheduleDate  所属日期
     * @return 影响行数
     */
    int batchResetInitStatus(@Param("initStatus") String initStatus,
                             @Param("targetStatus") String targetStatus,
                             @Param("scheduleDate") Date scheduleDate);

    /**
     * 统计指定初始化状态的案件数
     *
     * @param initStatus  初始化状态
     * @param scheduleDate 所属日期
     * @return 案件数
     */
    Long countByInitStatus(@Param("initStatus") String initStatus,
                           @Param("scheduleDate") Date scheduleDate);

    /**
     * 幂等写入案件（INSERT ON DUPLICATE KEY UPDATE）
     * <p>
     * 基于 uk_case_id 唯一索引，已存在的 case_id 执行更新而非报错。
     * 当 batch_no 变更时，重置 init_status 为新值（支持跨日重新初始化）。
     * </p>
     *
     * @param pojo 案件 POJO
     * @return 影响行数（1=新插入，2=更新）
     */
    int insertOrUpdate(BizCase pojo);

    /**
     * 批量幂等写入案件（INSERT ON DUPLICATE KEY UPDATE）
     *
     * @param list 案件 POJO 列表
     * @return 影响行数总和
     */
    int batchInsertOrUpdate(@Param("list") List<BizCase> list);
}
