package cn.caijiajia.aresplus.application.repository.role;

import cn.caijiajia.aresplus.dto.resp.role.RoleModel;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcRoleMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcRole;
import cn.caijiajia.collectionbase.enums.CommonState;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.List;

/**
 * RoleRepository
 */
@Repository
public class RoleRepository {

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private PlcRoleMapper plcRoleMapper;

    /**
     * 查询所有角色的信息
     *
     * @return List<RoleModel> 返回角色模型的列表，每个角色模型包含角色的详细信息
     */
    public List<RoleModel> queryAllRoles(){
        List<PlcRole> plcRoles = plcRoleMapper.findAll();

        Type type = new TypeToken<List<RoleModel>>() {
        }.getType();
        List<RoleModel> roleModelList = modelMapper.map(plcRoles, type);
        return roleModelList;
    }

    /**
     * 根据角色状态查询角色信息
     * @return List<RoleModel>
     */
    public List<RoleModel> getAllRolesByEnabled(){
        Condition<PlcRole> graphCondition = new Condition<>(PlcRole.class);
        graphCondition.and().andEqual(PlcRole::getRoleStatus, CommonState.ENABLED);
        List<PlcRole> plcRoles = plcRoleMapper.findAllByCondition(graphCondition);

        Type type = new TypeToken<List<RoleModel>>() {
        }.getType();
        List<RoleModel> roleModelList = modelMapper.map(plcRoles, type);
        return roleModelList;
    }

    /**
     * 根据角色ID列表查询对应的PlcRole对象列表。
     *
     * @param roleIds 角色ID的列表，类型为List<Long>。这是要查询的角色的ID集合。
     * @return 返回一个PlcRole对象的列表，列表中的对象与输入的角色ID列表对应。
     */
    public List<PlcRole> findByRoleIds(List<Long> roleIds){
        Condition<PlcRole> graphCondition = new Condition<>(PlcRole.class);
        graphCondition.and().andIn(PlcRole::getId, roleIds);
        return plcRoleMapper.findAllByCondition(graphCondition);
    }
    /**
     * 根据角色ID列表查询对应的角色名称列表。
     *
     * @param roleIdList 角色ID的列表，类型为List<Long>。这是要查询的角色的ID集合。
     * @return 返回一个List<String>类型的结果，包含了对应角色ID的角色名称。
     */
    public List<String> queryRoleNameByRoleIds(List<Long> roleIdList) {
        return plcRoleMapper.queryRoleNameByRoleIds(roleIdList);
    }

    /**
     * 根据UserId，查询角色
     *
     * @param userId 用户Id
     * @return List<PlcRole>
     */
    public List<PlcRole> selectSimpleByUserId(Long userId) {
        return plcRoleMapper.selectSimpleByUserId(userId);
    }
}
