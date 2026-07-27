package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcRole;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

/**
* @author swordkarel
* @description 针对表【plc_role(角色表)】的数据库操作Mapper
* @createDate 2023-05-16 11:52:45
* @Entity cn.caijiajia.aresplus.infrastructure.pojo.PlcRole
*/
@Mapper
@Component
public interface PlcRoleMapper extends BaseMapper<PlcRole> {
    List<String> queryRoleNameByRoleIds(@Param("roleIdList")List<Long> roleIdList);

    /**
     * 根据UserId查询角色
     *
     * @param userId userId
     * @return List<SysRole> list
     */
    List<PlcRole> selectSimpleByUserId(@Param("userId") Long userId);
}




