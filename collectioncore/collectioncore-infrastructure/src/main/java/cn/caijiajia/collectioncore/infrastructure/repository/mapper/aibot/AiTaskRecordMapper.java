package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot;

import cn.caijiajia.collectioncore.common.req.deepspeaker.AiTaskDetailListReq;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiTaskDetailListResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiTaskRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;


/**
 * Title: AiTaskRecord
 * Description: AiTaskRecord
 * Copyright: 数禾科技 Copyright(c) 2025-10-29
 *
 * @author sukailiang
 */
@Component
public interface AiTaskRecordMapper extends BaseMapper<AiTaskRecord> {

    List<AiTaskDetailListResp> queryAiTaskRecordByCondition(@Param("queryCondition") AiTaskDetailListReq queryCondition);

    /**
     * 统计批次下各状态的记录数
     *
     * @param batchNo 批次编号
     * @return 返回包含总数、已完成数、运行中数、未完成数
     */
    RecordStatusCount countRecordStatusByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 查询所有运行中的任务记录（状态=1）
     *
     * @param offset 偏移量
     * @param limit  每页数量
     * @return 运行中的任务记录列表
     */
    List<AiTaskRecord> queryRunningRecords(@Param("offset") int offset,
                                            @Param("limit") int limit);

    /**
     * 批量更新任务记录状态
     *
     * @param recordIds   记录ID列表
     * @param status      目标状态
     * @param failReason  失败原因（可选）
     * @param isStandards 是否达标（可选）
     * @return 更新数量
     */
    int batchUpdateRecordStatus(@Param("recordIds") List<Long> recordIds,
                                 @Param("status") Integer status,
                                 @Param("failReason") String failReason,
                                 @Param("isStandards") Integer isStandards);

    /**
     * 分页查询需要刷新达标情况的任务记录（运行中或已完成，且未达标的记录）
     *
     * @param offset 偏移量
     * @param limit  每页数量
     * @return 需要刷新达标情况的任务记录列表
     */
    List<AiTaskRecord> queryRecordsNeedStandardsRefresh(@Param("offset") int offset,
                                                         @Param("limit") int limit);

    /**
     * 记录状态统计结果对象
     */
    class RecordStatusCount {
        private Integer totalCount;      // 总记录数
        private Integer finishCount;     // 已完成数（状态=2）
        private Integer runningCount;    // 运行中数（状态=1）
        private Integer noFinishCount;   // 未完成数（状态=3）

        public Integer getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(Integer totalCount) {
            this.totalCount = totalCount;
        }

        public Integer getFinishCount() {
            return finishCount;
        }

        public void setFinishCount(Integer finishCount) {
            this.finishCount = finishCount;
        }

        public Integer getRunningCount() {
            return runningCount;
        }

        public void setRunningCount(Integer runningCount) {
            this.runningCount = runningCount;
        }

        public Integer getNoFinishCount() {
            return noFinishCount;
        }

        public void setNoFinishCount(Integer noFinishCount) {
            this.noFinishCount = noFinishCount;
        }

        /**
         * 判断是否所有记录都已完成
         */
        public boolean isAllFinished() {
            return totalCount != null && finishCount != null && totalCount.equals(finishCount);
        }
    }

}
