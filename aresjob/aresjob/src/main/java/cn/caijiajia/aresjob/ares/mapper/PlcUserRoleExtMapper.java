package cn.caijiajia.aresjob.ares.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * PlcUserRoleExtMapper
 *
 * @author shijianpeng
 */
public interface PlcUserRoleExtMapper extends PlcUserRoleMapper {

    /**
     * 根据角色Id查询
     *
     * @param roleIdList 角色Id
     * @return List<Long>
     */
    List<Long> selectUserIdByRoleIdList(@Param("roleIdList") List<Long> roleIdList);
}




