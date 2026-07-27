package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiTaskRecordLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;


/**
 * Title: AiTaskRecord
 * Description: AiTaskRecord
 * Copyright: 数禾科技 Copyright(c) 2025-10-29
 *
 * @author sukailiang
 */
@Component
public interface AiTaskRecordLogMapper extends BaseMapper<AiTaskRecordLog> {
    List<AiTaskRecordLog> queryLogByRecordNo(@Param("recordNo") String recordNo);

    /**
     * 统计指定记录在指定时间范围内的完成情况
     *
     * @param recordNo  记录编号
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 统计结果
     */
    RecordLogStatistics countByRecordNoAndTimeRange(@Param("recordNo") String recordNo,
                                                     @Param("startTime") Date startTime);

    /**
     * 获取指定记录的最高得分（不限时间范围）
     *
     * @param recordNo 记录编号
     * @return 最高得分，如果没有记录返回null
     */
    Integer getMaxScoreByRecordNo(@Param("recordNo") String recordNo);

    /**
     * 更新话务信息（只更新话务相关字段，避免覆盖其他字段）
     *
     * @param recordNo           记录编号
     * @param callRecordId       通话记录ID
     * @param startTime          开始时间
     * @param endTime            结束时间
     * @param duration           通话时长
     * @param callcenterCallUuid 呼叫中心UUID
     * @param status             状态
     * @return 更新的行数
     */
    int updateCallInfo(@Param("recordNo") String recordNo,
                       @Param("callRecordId") String callRecordId,
                       @Param("startTime") Date startTime,
                       @Param("endTime") Date endTime,
                       @Param("duration") Integer duration,
                       @Param("callcenterCallUuid") String callcenterCallUuid,
                       @Param("status") Integer status);

    /**
     * 更新录音信息（只更新录音相关字段，避免覆盖其他字段）
     *
     * @param recordNo           记录编号
     * @param callRecordId       通话记录ID
     * @param callRecordFileInfo 录音文件信息
     * @param callcenterCallUuid 呼叫中心UUID
     * @return 更新的行数
     */
    int updateAudioInfo(@Param("recordNo") String recordNo,
                        @Param("callRecordId") String callRecordId,
                        @Param("callRecordFileInfo") String callRecordFileInfo,
                        @Param("callcenterCallUuid") String callcenterCallUuid);

    /**
     * 更新评分信息（只更新评分字段，避免覆盖其他字段）
     *
     * @param recordNo     记录编号
     * @param callRecordId 通话记录ID
     * @param score        得分
     * @return 更新的行数
     */
    int updateScoreInfo(@Param("recordNo") String recordNo,
                        @Param("callRecordId") String callRecordId,
                        @Param("score") Integer score);

    /**
     * 统计结果对象
     */
    class RecordLogStatistics {
        private Integer totalCount;    // 总执行次数
        private Integer maxScore;      // 最高得分

        public Integer getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(Integer totalCount) {
            this.totalCount = totalCount;
        }

        public Integer getMaxScore() {
            return maxScore;
        }

        public void setMaxScore(Integer maxScore) {
            this.maxScore = maxScore;
        }
    }
}
