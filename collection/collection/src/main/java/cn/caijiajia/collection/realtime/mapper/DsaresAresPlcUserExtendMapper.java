package cn.caijiajia.collection.realtime.mapper;


import cn.caijiajia.collection.dto.UserMonitorResponse;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DsaresAresPlcUserExtendMapper extends DsaresAresPlcUserMapper {

    //根据条件查询所有的经办id
    List<UserMonitorResponse> queryByConditions(@Param("jobMarkets") List<String> jobMarkets, @Param("departments") List<Long> departments, @Param("realName") String realName);

    List<UserMonitorResponse> queryDate1ByUserIds(@Param("userIds") List<Long> userIds);

    List<UserMonitorResponse> queryDate2ByUserIds(@Param("userIds") List<Long> userIds);

    List<UserMonitorResponse> queryInitDate();
}