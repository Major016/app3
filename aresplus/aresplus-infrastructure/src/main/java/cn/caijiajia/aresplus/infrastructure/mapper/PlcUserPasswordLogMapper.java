package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserPasswordLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * PlcUserPasswordLogMapper
 *
 * @author atsjp
 */
@Component
@Mapper
public interface PlcUserPasswordLogMapper extends BaseMapper<PlcUserPasswordLog> {
    /**
     * 根据userId查询最近一次密码修改时间
     *
     * @param userId userId
     * @return Date
     */
    Date findLastUpdateTime(@Param("userId") Long userId);

    /**
     * 根据用户Id、老密码统计最近3次
     *
     * @param userId userId
     * @return List<String>
     */
    List<String> selectLastPasswordByUserId(@Param("userId") Long userId);
}