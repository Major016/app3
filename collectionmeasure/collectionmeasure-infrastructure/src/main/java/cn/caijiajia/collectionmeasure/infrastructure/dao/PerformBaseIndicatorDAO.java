package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.PerformBaseIndicatorMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBaseIndicator;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.cursor.Cursor;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * PerformBaseIndicatorDAO
 *
 * @author shijianpeng
 */
public interface PerformBaseIndicatorDAO extends PerformBaseIndicatorMapper {
    /**
     * 批量插入
     *
     * @param performBaseIndicatorList performBaseIndicatorList
     */
    void batchInsertSelective(@Param("performBaseIndicatorList") List<PerformBaseIndicator> performBaseIndicatorList);

    /**
     * 批量更新
     *
     * @param performBaseIndicatorList performBaseIndicatorList
     * @return int
     */
    int batchUpdateSelective(@Param("performBaseIndicatorList") List<PerformBaseIndicator> performBaseIndicatorList);

    /**
     * 根据参数查询
     *
     * @param attendanceDate attendanceDate
     * @param employeeNumber employeeNumber
     * @param queueName      queueName
     * @param scene          scene
     * @param fieldKeys      fieldKeys
     * @return List<PerformBaseIndicator>
     */
    List<PerformBaseIndicator> selectSimpleByParam(@Param("attendanceDate") Date attendanceDate,
                                                   @Param("employeeNumber") String employeeNumber,
                                                   @Param("queueName") String queueName,
                                                   @Param("scene") String scene,
                                                   @Param("fieldKeys") Set<String> fieldKeys);

    /**
     * 根据限制，查询指标值
     *
     * @param attendanceDateStart attendanceDateStart
     * @param attendanceDateEnd   attendanceDateEnd
     * @param employeeNumbers     employeeNumbers
     * @param queueNamesLimit     queueNamesLimit
     * @param fieldKey            fieldKey
     * @return List<MeasureIndexValue>
     */
    List<MeasureIndexValue> selectSimpleByLimitRange(@Param("attendanceDateStart") Date attendanceDateStart,
                                                     @Param("attendanceDateEnd") Date attendanceDateEnd,
                                                     @Param("employeeNumbers") List<String> employeeNumbers,
                                                     @Param("queueNamesLimit") Set<String> queueNamesLimit,
                                                     @Param("fieldKey") String fieldKey);

    /**
     * 根据限制，查询员工工号
     *
     * @param attendanceDate  attendanceDate
     * @param queueNamesLimit queueNamesLimit
     * @param fieldKey        fieldKey
     * @param fieldValues     fieldValues
     * @return List<String>
     */
    List<String> selectEmployeeNumberByLimitRange(@Param("attendanceDate") Date attendanceDate, @Param("queueNamesLimit") Set<String> queueNamesLimit,
                                                  @Param("fieldKey") String fieldKey, @Param("fieldValues") Set<String> fieldValues);

    /**
     * 游标方式流式查询
     *
     * @param attendanceDate attendanceDate
     * @param fieldKeys      fieldKeys
     * @param employeeNoList employeeNoList
     * @return Cursor<PerformBaseIndicator>
     */
    Cursor<PerformBaseIndicator> selectFlatRecordForCursor(@Param("attendanceDate") Date attendanceDate,
                                                           @Param("employeeNoList") List<String> employeeNoList,
                                                           @Param("fieldKeys") List<String> fieldKeys);

    /**
     * 根据出勤日期查询
     *
     * @param attendanceDate 出勤日期
     * @param tenantCode     租户
     * @return List<String>
     */
    List<String> selectByAttendanceDate(@Param("attendanceDate") Date attendanceDate, @Param("tenantCode") String tenantCode);

    /**
     * 根据出勤日期、队列、用户名查询
     *
     * @param attendanceDate   出勤日期
     * @param queueNames       队列
     * @param userNameFieldKey 用户名FieldKey
     * @param userNames        用户名
     * @param tenantCode
     * @return List<String>
     */
    List<String> selectByAttendanceDateAndUserNames(@Param("attendanceDate") Date attendanceDate,
                                                    @Param("queueNames") List<String> queueNames,
                                                    @Param("userNameFieldKey") String userNameFieldKey,
                                                    @Param("userNames") List<String> userNames,
                                                    @Param("tenantCode") String tenantCode);

    /**
     * 根据出勤日期、队列、作业标签查询
     *
     * @param attendanceDate   出勤日期
     * @param queueNames       队列
     * @param jobLabelFieldKey 作业标签FieldKey
     * @param jobLabels        作业标签
     * @param tenantCode
     * @return List<String>
     */
    List<String> selectByAttendanceDateAndJobLabels(@Param("attendanceDate") Date attendanceDate,
                                                    @Param("queueNames") List<String> queueNames,
                                                    @Param("jobLabelFieldKey") String jobLabelFieldKey,
                                                    @Param("jobLabels") List<String> jobLabels,
                                                    @Param("tenantCode") String tenantCode);

    /**
     * 根据出勤日期、队列、职场查询
     *
     * @param attendanceDate   出勤日期
     * @param queueNames       队列
     * @param jobLabelFieldKey 职场FieldKey
     * @param jobMarkets       职场
     * @param tenantCode
     * @return List<String>
     */
    List<String> selectByAttendanceDateAndJobMarkets(@Param("attendanceDate") Date attendanceDate,
                                                     @Param("queueNames") List<String> queueNames,
                                                     @Param("jobMarketFieldKey") String jobLabelFieldKey,
                                                     @Param("jobMarkets") List<String> jobMarkets,
                                                     @Param("tenantCode") String tenantCode);

    /**
     * 根据开启、结束时间，查询最新的出勤日期
     *
     * @param start 开始
     * @param end   结束
     * @return List<String>
     */
    Date selectLatestAttendanceDate(@Param("start") LocalDate start, @Param("end") LocalDate end);
}