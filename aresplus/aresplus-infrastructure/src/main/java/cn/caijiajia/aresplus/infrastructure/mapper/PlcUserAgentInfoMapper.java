package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.domain.vo.UserAgentInfoVo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserAgentInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PlcUserAgentInfoMapper extends BaseMapper<PlcUserAgentInfo> {

    List<UserAgentInfoVo> getAllUserList(@Param("realName") String realName, @Param("userName") String userName, @Param("accountId") String accountId,
                                         @Param("userNames") List<String> userNames, @Param("accountIds") List<String> accountIds);

    /**
     * 根据用户Id、删除状态查询
     *
     * @param userId userId
     * @param deleteStatus deleteStatus
     * @return PlcUserAgentInfo
     */
    PlcUserAgentInfo getByUserIdAndDeleteStatus(@Param("userId") Long userId, @Param("deleteStatus") Integer deleteStatus);
}