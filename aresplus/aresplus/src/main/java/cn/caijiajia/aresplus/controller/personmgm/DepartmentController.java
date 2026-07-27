package cn.caijiajia.aresplus.controller.personmgm;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.DepartmentService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.DepartmentReq;
import cn.caijiajia.aresplus.dto.resp.userManage.SubDepartmentResponse;
import cn.caijiajia.collectionbase.resp.DepartmentTreeVo;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/departmentController")
@Api(value = "机构信息管理")
@Slf4j
public class DepartmentController {

    @Resource
    private DepartmentService departmentService;

    @ApiOperation(value = "获取所有所属机构", notes = "获取所有所属机构")
    @GetMapping(value = "/queryAllDepartments")
    public ResponseEntity<List<SubDepartmentResponse>> queryAllDepartments() {
        List<SubDepartmentResponse> subDepartmentResponses = departmentService.queryAllDepartments();
        return ResponseEntity.ok().body(subDepartmentResponses);
    }


    @ApiOperation(value = "获取所有所属机构-缓存", notes = "获取所有所属机构-缓存")
    @GetMapping(value = "/queryAllDepartmentVos")
    public ResponseEntity<List<DepartmentVo>> queryAllDepartmentVos() {
        List<DepartmentVo> subDepartmentResponses = departmentService.queryAllDepartmentVos();
        return ResponseEntity.ok().body(subDepartmentResponses);
    }

    @ApiOperation(value = "根据机构Id获取机构-缓存", notes = "根据机构Id获取机构-缓存")
    @GetMapping(value = "/department/get")
    public DepartmentVo getDepartmentVoById(@RequestParam("deptId") Long deptId) {
        return departmentService.getDepartmentVoById(deptId);
    }

    @ApiOperation(value = "获取数据权限下的机构", notes = "获取数据权限下的机构")
    @PostMapping(value = "/dataAuth/tree")
    public List<DepartmentTreeVo> queryDepartmentTree(@Valid @RequestBody DepartmentReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return departmentService.queryDepartmentTree(req, userModel);
    }

    @ApiOperation(value = "根据机构名模糊查询机构-返回前20条", notes = "根据机构名模糊查询机构-返回前20条")
    @GetMapping(value = "/queryDepartment")
    public ResponseEntity<List<SubDepartmentResponse>> queryDepartment(@RequestParam(value = "deptName") String deptName) {
        List<SubDepartmentResponse> SubDepartmentResponse = departmentService.queryDepartmentLikeName(deptName);
        return ResponseEntity.ok().body(SubDepartmentResponse);
    }

}
