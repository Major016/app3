package cn.caijiajia.aresplus.application.repository.user;

import cn.caijiajia.aresplus.domain.bo.personmgm.PlcUserSchedulingWithUserName;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserSchedulingMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserScheduling;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * UserSchedulingRepository
 */
@Service
public class UserSchedulingRepository {

    @Resource
    private PlcUserSchedulingMapper plcUserSchedulingMapper;
    /**
     * 根据排期日期和用户ID查找相关记录。
     *
     * @param beginDate 指定的排期开始日期，用于查询条件筛选。
     * @param userId 用户的唯一标识ID，用于查询条件筛选。
     * @return 返回符合条件的记录的ID，如果不存在则返回null。
     */
    public Long findBySchedulingDateAndUserId(@Param("beginDate") Date beginDate, @Param("userId") Long userId){
        Long bySchedulingDateAndUserId = plcUserSchedulingMapper.findBySchedulingDateAndUserId(beginDate, userId);
        return bySchedulingDateAndUserId;
    }
    /**
     * 保存所有用户调度信息
     *
     * @param userSchedulingList 包含PlcUserScheduling对象的列表，每个对象代表一个用户调度信息。
     *                           该方法将遍历此列表，并为列表中的每个用户调度信息执行保存操作。
     * @return 无返回值
     */
    public void saveAll(List<PlcUserScheduling> userSchedulingList){
        plcUserSchedulingMapper.saveAllByHints(userSchedulingList,new Hints().ignoreNullValue(false));
    }

    /**
     * 根据用户姓名列表和日期范围查找调度信息。
     *
     * @param userNames 用户名列表，用于筛选指定用户的调度信息。
     * @param startDate 开始日期，用于筛选在指定日期范围内的调度信息。
     * @param endDate 结束日期，用于筛选在指定日期范围内的调度信息。
     * @return 返回一个映射，其中键是用户姓名，值是该用户在指定日期范围内的一系列调度信息，每个调度信息包括用户姓名。
     */
    public Map<String, List<PlcUserSchedulingWithUserName>> findSchedulingByNamesInRange(List<String> userNames, Date startDate, Date endDate){
        List<PlcUserSchedulingWithUserName> schedulingByUserName
                = plcUserSchedulingMapper.findSchedulingByUserNameList(userNames, startDate, endDate);

        Map<String, List<PlcUserSchedulingWithUserName>> collect = schedulingByUserName
                .stream().collect(Collectors.groupingBy(PlcUserSchedulingWithUserName::getUserName));

        return collect;
    }

    /**
     * 根据用户名和时间范围查找用户调度信息。
     *
     * @param userName 用户名，用于查找对应的用户调度信息。
     * @param startDate 查询的开始日期，用于限定查询调度信息的起始时间。
     * @param endDate 查询的结束日期，用于限定查询调度信息的结束时间。
     * @return 返回一个PlcUserSchedulingWithUserName对象的列表，包含在指定时间范围内的用户调度信息。
     */
    public List<PlcUserSchedulingWithUserName> findSchedulingByNameInRange(String userName, Date startDate, Date endDate){
        List<PlcUserSchedulingWithUserName> schedulingByUserName
                = plcUserSchedulingMapper.findSchedulingByNameInRange(userName, startDate, endDate);

        return schedulingByUserName;
    }

    /**
     * 根据用户姓名和日期范围查找用户调度信息。
     *
     * @param userName 要查询的用户姓名，不能为空。
     * @param startDate 查询的开始日期，不能为空。
     * @param endDate 查询的结束日期，不能为空。
     * @return 返回一个包含在指定日期范围内与给定用户名匹配的用户调度信息的列表，如果找不到匹配项，则返回空列表。
     */
    public List<PlcUserSchedulingWithUserName> findSchedulingByNameAndDate(String userName, Date startDate, Date endDate){
        List<PlcUserSchedulingWithUserName> schedulingByUserName
                = plcUserSchedulingMapper.findSchedulingByNameAndDate(userName, startDate, endDate);

        return schedulingByUserName;
    }

    /**
     * 根据用户姓名和日期查找排班信息。
     *
     * @param userName 用户的姓名，用于查找对应的排班信息。
     * @param date 指定的日期，用于查找该日期内的排班信息。
     * @return 返回匹配给定用户名和日期的排班信息对象PlcUserSchedulingWithUserName。
     */
    public PlcUserSchedulingWithUserName findSchedulingByNameAndDate(String userName, Date date){
        PlcUserSchedulingWithUserName schedulingByUserName
                = plcUserSchedulingMapper.findSchedulingByNameWithSingleDate(userName, date);

        return schedulingByUserName;
    }
    /**
     * 根据用户ID和时间范围查找用户调度信息。
     *
     * @param userId 用户的唯一标识符。
     * @param startDate 查询的开始日期，包含此日期。
     * @param endDate 查询的结束日期，包含此日期。
     * @return 返回一个PlcUserScheduling对象的列表，这些对象代表了在指定时间范围内的用户调度信息。
     */
    public List<PlcUserScheduling> findSchedulingByUserIdInRange(Long userId, Date startDate, Date endDate){
       return plcUserSchedulingMapper.findSchedulingByUserIdInRange(userId, startDate, endDate);
    }
    /**
     * 根据用户ID和日期查找用户排班信息。
     *
     * @param userId 用户的唯一标识符。
     * @param date 指定的日期。
     * @return 返回与给定用户ID和日期匹配的排班信息对象。如果没有找到匹配的信息，则返回null。
     */
    public PlcUserScheduling findSchedulingByUserIdAndDate(Long userId, Date date){
        return plcUserSchedulingMapper.findSchedulingByUserIdAndDate(userId, date);
    }
    /**
     * 根据用户ID和日期范围查找超过的天数。
     *
     * @param userId 用户的唯一标识符。
     * @param startDate 查询范围的开始日期，格式为String。
     * @param endDate 查询范围的结束日期，格式为String。
     * @return 返回从开始日期到结束日期范围内用户超过的天数。
     */
   public Long findOverDaysByUserIdInRange(Long userId, String startDate, String endDate){
        return plcUserSchedulingMapper.findOverDaysByUserIdInRange(userId,startDate,endDate);
   }
    /**
     * 获取指定执行ID、用户ID和调度日期的计划数量。
     *
     * @param executeIds 执行ID的列表，用于筛选特定的执行记录。
     * @param userIds 用户ID的列表，用于筛选特定用户的计划。
     * @param schedulingDate 指定的调度日期，用于筛选特定日期的计划。
     * @return 返回满足条件的计划数量，返回类型为Long。
     */
    public Long getScheduleCountWithExePre( List<Long> executeIds, List<Long> userIds, Date schedulingDate){
        return plcUserSchedulingMapper.getScheduleCountWithExePre(executeIds, userIds, schedulingDate);
    }
    /**
     * 根据用户ID和时间范围，以及排除特定执行ID，在指定的开始日期和结束日期之间查找超过天数的数据。
     *
     * @param executeId 需要排除的执行ID，用于筛选结果中不包括特定的执行记录。
     * @param userId 用户ID，用于按用户查找相关记录。
     * @param startDate 查询范围的开始日期，格式通常为yyyy-MM-dd。
     * @param endDate 查询范围的结束日期，格式同样为yyyy-MM-dd。
     * @return 返回一个长整型（Long）值，表示查询结果中超过指定天数的记录数量。
     */
    public Long findOverDaysByUserIdInRangeWithExePre( Long executeId,Long userId,String startDate, String endDate){
        return plcUserSchedulingMapper.findOverDaysByUserIdInRangeWithExePre(executeId,userId,startDate,endDate);
    }

}
