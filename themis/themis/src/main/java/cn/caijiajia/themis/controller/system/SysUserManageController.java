package cn.caijiajia.themis.controller.system;

import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import cn.caijiajia.aresplus.dto.req.user.manage.UserIdPhotoReq;
import cn.caijiajia.aresplus.dto.req.user.manage.UserIdPhotoUploadReq;
import cn.caijiajia.aresplus.dto.req.user.manage.UserManageInfoReq;
import cn.caijiajia.aresplus.dto.resp.role.RoleModel;
import cn.caijiajia.aresplus.dto.resp.userManage.UserManageInfoResp;
import cn.caijiajia.aresplus.dto.resp.userManage.UserManageListResp;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.system.SysUserManageService;
import cn.caijiajia.themis.dto.req.system.MedUserMangeListReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 用户管理相关接口
 *
 * @author shijianpeng
 */
@Api(value = "用户管理相关接口")
@Slf4j
@RestController
@RequestMapping("/user/manage")
public class SysUserManageController {
    @Resource
    private SysUserManageService sysUserManageService;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;

    /**
     * 获取调解用户管理列表
     *
     * @param req the req
     * @return CommonResp<PageResp < UserManageListResp> >
     */
    @ApiOperation(value = "获取调解用户管理列表", notes = "获取调解用户管理列表")
    @ResourceAuth(resourceId = 903)
    @PostMapping("/med/list")
    public CommonResp<PageResp<UserManageListResp>> getMedUserManageList(@Valid @RequestBody MedUserMangeListReq req) {
        return CommonResp.ok(sysUserManageService.getMedUserManageList(req));
    }

    /**
     * 获取调解用户管理详情
     *
     * @param req the req
     * @return CommonResp<UserManageInfoResp>
     */
    @ApiOperation(value = "获取用户管理详情", notes = "获取用户管理详情")
    @ResourceAuth(resourceId = 905)
    @GetMapping("/med/get")
    public CommonResp<UserManageInfoResp> getMedUserManageInfo(@Valid UserManageInfoReq req) {
        return CommonResp.ok(sysUserManageService.getMedUserManageInfo(req));
    }

    /**
     * 调解员证件照保存【新增or更新】
     *
     * @param req the req
     * @return CommonResp<?>
     */
    @ApiOperation(value = "调解员证件照保存【新增or更新】", notes = "调解员证件照保存【新增or更新】")
    @ResourceAuth(resourceId = 904)
    @PostMapping("/med/id/photo/save")
    public CommonResp<?> uploadMedUserIdPhoto(@Valid @RequestBody UserIdPhotoUploadReq req) {
        sysUserManageService.uploadMedUserIdPhoto(req);
        return CommonResp.ok();
    }

    /**
     * 获取调解员证件照
     *
     * @param req the req
     * @return CommonResp<FileInfo>
     */
    @ApiOperation(value = "获取调解员证件照", notes = "获取调解员证件照")
    @ResourceAuth(resourceId = 904)
    @GetMapping("/med/id/photo/get")
    public CommonResp<FileInfo> getMedUserIdPhoto(@Valid UserIdPhotoReq req) {
        return CommonResp.ok(sysUserManageService.getMedUserIdPhoto(req));
    }

    @ApiOperation(value = "查询所有的角色信息不分页", notes = "查询所有的角色信息不分页")
    @GetMapping(value = "/getAllRolesList")
    public CommonResp<List<RoleModel>> getAllRolesList() {
        ResponseEntity<List<RoleModel>> allRoles = systemBasisFeignClient.getAllRoles();
        if(Objects.nonNull(allRoles)){
            List<RoleModel> body = allRoles.getBody();
            return CommonResp.ok(body);
        } else {
            return CommonResp.ok(new ArrayList<>());
        }
    }

}
