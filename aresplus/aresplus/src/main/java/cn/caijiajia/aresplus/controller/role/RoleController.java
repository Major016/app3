package cn.caijiajia.aresplus.controller.role;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.role.RoleService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.resp.role.RoleModel;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.List;

@RestController
public class RoleController {

    @Resource
    private RoleService roleService;

    @ApiOperation(value = "查询所有的角色信息", notes = "查询所有的角色信息")
    @GetMapping(value = "/api/roleController/getAllRoles")
    public ResponseEntity<List<RoleModel>> getAllRoles(@ApiIgnore @CurrentOperator UserModel userModel){
        return ResponseEntity.ok().body(roleService.getAllRoles());
    }

    @ApiOperation(value = "查询所有可用的角色信息", notes = "查询所有的角色信息")
    @GetMapping(value = "/api/roleController/getAllRolesByEnabled")
    public ResponseEntity<List<RoleModel>> getAllRoles(){
        return ResponseEntity.ok().body(roleService.getAllRolesByEnabled());
    }
}
