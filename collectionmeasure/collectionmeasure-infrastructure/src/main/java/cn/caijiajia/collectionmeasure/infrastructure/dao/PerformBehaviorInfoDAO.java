package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformBehaviorInfoMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBehaviorInfo;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * PerformBehaviorInfoDAO
 *
 * @author shijianpeng
 */
public interface PerformBehaviorInfoDAO extends PerformBehaviorInfoMapper {

    /**
     * 批量插入
     *
     * @param performBehaviorInfos performBehaviorInfos
     * @return int
     */
    int batchInsert(List<PerformBehaviorInfo> performBehaviorInfos);

    /**
     * 根据出勤日期、员工工号查询
     *
     * @param attendanceDateStart 出勤起期
     * @param attendanceDateEnd   出勤止期
     * @param employeeNumberList  员工工号
     * @return List<PerformBehaviorInfo>
     */
    List<PerformBehaviorInfo> selectSimpleByParam(@Param("attendanceDateStart") Date attendanceDateStart,
                                                  @Param("attendanceDateEnd") Date attendanceDateEnd,
                                                  @Param("employeeNumberList") List<String> employeeNumberList);
}
