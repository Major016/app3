package cn.caijiajia.themis.controller.system;

import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeCheckReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeUrlGetReq;
import cn.caijiajia.aresplus.dto.req.login.LoginCheckReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.face.FaceAgreementGetResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeCheckResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeUrlGetResp;
import cn.caijiajia.aresplus.dto.resp.login.LoginCheckResp;
import cn.caijiajia.aresplus.dto.resp.valid.ValidCodeGenerateResp;
import cn.caijiajia.themis.application.service.system.SysLoginService;
import cn.caijiajia.themis.application.service.system.SysUserService;
import cn.caijiajia.themis.dto.req.system.SysLoginReq;
import cn.caijiajia.themis.dto.req.system.SysUserModifyReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.system.SysLoginResourceResp;
import cn.caijiajia.themis.dto.resp.system.SysLoginResp;
import cn.caijiajia.themis.dto.resp.system.SysUserResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * SysController
 *
 * @author shijianpeng
 */
@Api(value = "系统相关接口")
@Slf4j
@RestController
@RequestMapping("/system")
public class SysController {
    @Resource
    private SysLoginService sysLoginService;
    @Resource
    private SysUserService sysUserService;

    /**
     * 登录预校验
     *
     * @param req req
     * @return CommonResult<LoginCheckResp>
     */
    @ApiOperation(value = "登录预校验", notes = "登录预校验")
    @PostMapping("/login/check")
    public CommonResult<LoginCheckResp> loginCheck(@Valid @RequestBody LoginCheckReq req) {
        return sysLoginService.loginCheck(req);
    }

    /**
     * 人脸识别预校验
     *
     * @param req req
     * @return CommonResult<FaceRecognizeCheckResp>
     */
    @ApiOperation(value = "人脸识别预校验", notes = "人脸识别预校验")
    @PostMapping("/face/recognize/check")
    public CommonResult<FaceRecognizeCheckResp> faceRecognizeCheck(@Valid @RequestBody FaceRecognizeCheckReq req) {
        return sysLoginService.faceRecognizeCheck(req);
    }

    /**
     * 查询人脸授权协议
     *
     * @return CommonResp<FaceAgreementGetResp>
     */
    @ApiOperation(value = "查询人脸授权协议", notes = "查询人脸授权协议")
    @GetMapping("/face/recognize/agreement")
    public CommonResp<FaceAgreementGetResp> getFaceRecognizeAgreement() {
        return CommonResp.ok(sysLoginService.getFaceRecognizeAgreement());
    }

    /**
     * 获取人脸识别发起Url
     *
     * @param req req
     * @return CommonResp<FaceRecognizeUrlGetResp>
     */
    @ApiOperation(value = "获取人脸识别发起Url", notes = "获取人脸识别发起Url")
    @PostMapping("/face/recognize/url")
    public CommonResp<FaceRecognizeUrlGetResp> getFaceRecognizeUrl(@Valid @RequestBody FaceRecognizeUrlGetReq req) {
        return CommonResp.ok(sysLoginService.getFaceRecognizeUrl(req));
    }

    /**
     * 登录
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "登录", notes = "登录")
    @PostMapping("/login")
    public CommonResp<SysLoginResp> login(@Valid @RequestBody SysLoginReq req) {
        return sysLoginService.login(req);
    }

    /**
     * Logout common resp.
     *
     * @return the common resp
     */
    @ApiOperation(value = "登出", notes = "登出")
    @PostMapping("/logout")
    public CommonResp<?> logout() {
        return sysLoginService.logout();
    }

    /**
     * Generate valid code common resp.
     *
     * @return the common resp
     */
    @ApiOperation(value = "生成验证码", notes = "生成验证码")
    @GetMapping("/valid/code/generate")
    public CommonResp<ValidCodeGenerateResp> generateValidCode() {
        return CommonResp.ok(sysLoginService.generateValidCode());
    }

    /**
     * Gets resource by login user.
     *
     * @return the resource by login user
     */
    @ApiOperation(value = "获取当前用户的菜单资源", notes = "获取当前用户的菜单资源")
    @GetMapping("/resource/list")
    public CommonResp<SysLoginResourceResp> getResourceByLoginUser() {
        return sysLoginService.getResourceByLoginUser();
    }

    /**
     * Gets login user.
     *
     * @return the login user
     */
    @ApiOperation(value = "获取当前用户信息", notes = "获取当前用户信息")
    @GetMapping("/user/get")
    public CommonResp<SysUserResp> getLoginUser() {
        return sysLoginService.getLoginUser();
    }

    /**
     * Update user password common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "更改当前用户密码", notes = "更改当前用户密码")
    @PostMapping("/password/update")
    public CommonResp<?> updateUserPassword(@Valid @RequestBody SysUserModifyReq req) {
        return sysUserService.updateUserPassword(req);
    }

}
