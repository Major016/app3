package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformQueueTargetMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformQueueTarget;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * PerformQueueTargetDAO
 *
 * @author shijianpeng
 */
public interface PerformQueueTargetDAO extends PerformQueueTargetMapper {
    /**
     * 批量插入
     *
     * @param performQueueTargetList performQueueTargetList
     */
    void batchInsertSelective(@Param("performQueueTargetList") List<PerformQueueTarget> performQueueTargetList);

    /**
     * 批量更新
     *
     * @param performQueueTargetList performQueueTargetList
     * @return int
     */
    int batchUpdateSelective(@Param("performQueueTargetList") List<PerformQueueTarget> performQueueTargetList);

    /**
     * 根据出勤日期、队列查询
     *
     * @param attendanceDate attendanceDate
     * @param queueName      queueName
     * @return Long
     */
    Long selectIdByAttendanceDateAndQueueName(@Param("attendanceDate") Date attendanceDate, @Param("queueName") String queueName);

    /**
     * 根据出勤日期、队列查询
     *
     * @param attendanceDate attendanceDate
     * @param queueNames     queueNames
     * @return List<PerformQueueTarget>
     */
    List<PerformQueueTarget> selectByAttendanceDateAndQueueNames(@Param("attendanceDate") Date attendanceDate, @Param("queueNames") List<String> queueNames);
}
