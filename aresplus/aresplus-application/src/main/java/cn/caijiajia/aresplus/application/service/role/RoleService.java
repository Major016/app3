package cn.caijiajia.aresplus.application.service.role;

import cn.caijiajia.aresplus.application.repository.role.RoleRepository;
import cn.caijiajia.aresplus.dto.resp.role.RoleModel;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class RoleService {

    @Resource
    private RoleRepository roleRepository;

    public List<RoleModel> getAllRoles(){
        List<RoleModel> roleModelList = roleRepository.queryAllRoles();
        return roleModelList;
    }

    /**
     * 查询所有可用角色信息
     * @return List<RoleModel>
     */
    public List<RoleModel> getAllRolesByEnabled(){
        List<RoleModel> roleModelList = roleRepository.getAllRolesByEnabled();
        return roleModelList;
    }
}
