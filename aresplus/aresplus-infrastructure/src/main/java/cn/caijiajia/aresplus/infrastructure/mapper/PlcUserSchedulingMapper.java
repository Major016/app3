package cn.caijiajia.aresplus.infrastructure.mapper;


import cn.caijiajia.aresplus.domain.bo.personmgm.PlcUserSchedulingWithUserName;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserScheduling;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

/**
* @author swordkarel
* @description 针对表【plc_user_scheduling(人员排班表)】的数据库操作Mapper
* @createDate 2023-05-19 10:07:54
* @Entity cn.caijiajia.aresplus.infrastructure.mapper.PlcUserScheduling
*/
public interface PlcUserSchedulingMapper extends BaseMapper<PlcUserScheduling> {

    @Select(value = "select id  from plc_user_scheduling b where   b.scheduling_date = #{beginDate} and b.user_id =  #{userId}")
    Long findBySchedulingDateAndUserId(@Param("beginDate") Date beginDate, @Param("userId") Long userId);

    List<PlcUserSchedulingWithUserName> findSchedulingByUserNameList(@Param("userNameList") List<String> userNameList,
                                                                     @Param("startDate") Date startDate,
                                                                     @Param("endDate")Date endDate);

    List<PlcUserSchedulingWithUserName> findSchedulingByNameInRange(@Param("userName") String userName,
                                                                    @Param("startDate") Date startDate,
                                                                    @Param("endDate")Date endDate);


    List<PlcUserSchedulingWithUserName> findSchedulingByNameAndDate(@Param("userName") String userName,
                                                             @Param("startDate") Date startDate,
                                                                    @Param("endDate")Date endDate);

    PlcUserSchedulingWithUserName findSchedulingByNameWithSingleDate(@Param("userName") String userName,
                                                                    @Param("date") Date date);

    List<PlcUserScheduling> findSchedulingByUserIdInRange(@Param("userId") Long userId,
                                                                    @Param("startDate") Date startDate,
                                                                    @Param("endDate")Date endDate);

    PlcUserScheduling findSchedulingByUserIdAndDate(@Param("userId") Long userId,
                                                          @Param("date") Date date);


    //查询某人某段时间的加班天数
    Long findOverDaysByUserIdInRange(@Param("userId") Long userId,
                                                          @Param("startDate") String startDate,
                                                          @Param("endDate")String endDate);

    Long getScheduleCountWithExePre(@Param("executeIds")  List<Long> executeIds,
                                    @Param("userIds") List<Long> userIds,
                                    @Param("schedulingDate") Date schedulingDate);

    Long findOverDaysByUserIdInRangeWithExePre(@Param("executeId") Long executeId,
                                               @Param("userId") Long userId,
                                               @Param("startDate") String startDate,
                                               @Param("endDate")String endDate);

    /**
     * 查询指定日期工作的userId
     *
     * @param userIds        用户Id
     * @param schedulingDate 排班日期
     * @return List<Long>
     */
    List<Long> selectWorkUserIdByUserId(@Param("userIds") List<Long> userIds,
                                        @Param("schedulingDate") Date schedulingDate);
}




