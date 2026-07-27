package cn.caijiajia.aresplus.controller.user;

import cn.caijiajia.aresplus.application.service.TenantGenerateUidService;
import cn.caijiajia.aresplus.application.service.user.UserManageService;
import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.FileCategoryEnum;
import cn.caijiajia.aresplus.dto.req.TenantMqUidReq;
import cn.caijiajia.aresplus.dto.req.user.manage.*;
import cn.caijiajia.aresplus.dto.resp.userManage.MedUserManageListResp;
import cn.caijiajia.aresplus.dto.resp.userManage.UnlockUserResp;
import cn.caijiajia.aresplus.dto.resp.userManage.UserManageInfoResp;
import cn.caijiajia.aresplus.dto.resp.userManage.UserManageListResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * UserManageController
 *
 * @author shijianpeng
 */
@Api("用户")
@RestController
@RequestMapping("/user/manage")
public class UserManageController {
    @Resource
    private UserManageService userManageService;

    @Resource
    private TenantGenerateUidService tenantGenerateUidService;
    /**
     * 获取用户管理列表
     *
     * @param req the req
     * @return PageResponse<UserManageListResp>
     */
    @ApiOperation(value = "获取用户管理列表", notes = "获取用户管理列表")
    @PostMapping("/list")
    public PageResponse<UserManageListResp> getUserManageList(@Valid @RequestBody UserManageListReq req) {
        return userManageService.getUserManageList(req);
    }

    /**
     * 获取用户管理详情
     *
     * @param req the req
     * @return UserManageInfoResp
     */
    @ApiOperation(value = "获取用户管理详情", notes = "获取用户管理详情")
    @PostMapping("/get")
    public UserManageInfoResp getUserManageInfo(@Valid @RequestBody UserManageInfoReq req) {
        return userManageService.getUserManageInfo(req);
    }

    /**
     * 用户证件照保存【新增or更新】
     *
     * @param req the req
     */
    @ApiOperation(value = "调解员证件照保存【新增or更新】", notes = "调解员证件照保存【新增or更新】")
    @PostMapping("/id/photo/save")
    public void uploadUserIdPhoto(@Valid @RequestBody UserIdPhotoUploadReq req) {
        userManageService.uploadUserIdPhoto(req);
    }

    /**
     * 获取调解员证件照
     *
     * @param req the req
     * @return FileInfo
     */
    @ApiOperation(value = "获取调解员证件照", notes = "获取调解员证件照")
    @PostMapping("/id/photo/get")
    public FileInfo getUserIdPhoto(@Valid @RequestBody UserIdPhotoReq req) {
        return userManageService.getUserIdPhoto(req.getId(), FileCategoryEnum.USER_ID_PHOTO.getCode());
    }

    /**
     * 获取调解用户列表
     *
     * @param req req
     * @return PageResponse<MedUserManageListResp>
     */
    @ApiOperation(value = "获取调解用户列表", notes = "获取调解用户列表")
    @PostMapping("/getMediationUserList")
    public PageResponse<MedUserManageListResp> getMediationUserList(@Valid @RequestBody UserManageListReq req) {
        return userManageService.getMediationUserList(req);
    }

    /**
     * 生成租户的唯一UID
     *
     * @param tenantMqUidReq 请求体，包含生成UID所需的参数
     *                       (验证注解@Valid表明该参数需要进行绑定和验证)
     */
    @ApiOperation(value = "生成客户uid", notes = "生成客户uid")
    @PostMapping("/generateUid")
    public void generateUid(@Valid @RequestBody TenantMqUidReq tenantMqUidReq) {
        tenantGenerateUidService.generateUid(tenantMqUidReq);
    }

    /**
     * 解锁用户
     *
     * @param req req
     * @return UnlockUserResp
     */
    @ApiOperation(value = "解锁用户", notes = "解锁用户")
    @PostMapping(value = "/unlock")
    public UnlockUserResp unlockUser(@RequestBody UnlockUserReq req) {
        return userManageService.unlockUser(req.getUserId(), req.getCancelExam());
    }

}
