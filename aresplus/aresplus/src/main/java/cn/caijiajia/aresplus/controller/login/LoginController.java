package cn.caijiajia.aresplus.controller.login;

import cn.caijiajia.aresplus.application.service.login.LoginService;
import cn.caijiajia.aresplus.dto.req.login.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.login.LoginCheckResp;
import cn.caijiajia.aresplus.dto.resp.login.PasswordTemporaryGetResp;
import cn.caijiajia.aresplus.dto.resp.login.SysLoginValidResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * LoginController
 *
 * @author shijianpeng
 */
@RestController
public class LoginController {
    @Resource
    private LoginService loginService;

    /**
     * 登录预校验
     *
     * @param req req
     * @return SysFaceLoginCheckResp
     */
    @ApiOperation(value = "登录预校验", notes = "登录预校验")
    @PostMapping("/login/check")
    public CommonResult<LoginCheckResp> loginCheck(@Valid @RequestBody LoginCheckReq req) {
        return loginService.loginCheck(req);
    }

    /**
     * 获取账号密码临时登录机会次数
     *
     * @param req req
     * @return SysFaceLoginCheckResp
     */
    @ApiOperation(value = "获取账号密码临时登录机会次数", notes = "获取账号密码临时登录机会次数")
    @PostMapping("/login/password/temporary/times/get")
    public PasswordTemporaryGetResp getTodayPasswdLoginTemporaryTimes(@Valid @RequestBody PasswordTemporaryGetReq req) {
        return loginService.getTodayPasswdLoginTemporaryTimes(req);
    }

    /**
     * 账号密码临时登录机会新增
     *
     * @param req req
     */
    @ApiOperation(value = "账号密码临时登录机会新增", notes = "账号密码临时登录机会新增")
    @PostMapping("/login/password/temporary/add")
    public void addPasswdLoginTemporary(@Valid @RequestBody PasswordTemporaryAddReq req) {
        loginService.tryAddPasswdLoginTemporary(req);
    }

    /**
     * 账号密码临时登录机会更新
     *
     * @param req req
     */
    @ApiOperation(value = "账号密码临时登录机会更新", notes = "账号密码临时登录机会更新")
    @PostMapping("/login/password/temporary/update")
    public void updatePasswdLoginTemporary(@Valid @RequestBody PasswordTemporaryUpdateReq req) {
        loginService.updatePasswdLoginTemporary(req);
    }

    /**
     * 登录密码尝试次数验证
     *
     * @param req req
     */
    @ApiOperation(value = "登录密码尝试次数验证", notes = "登录密码尝试次数验证")
    @PostMapping("/login/passwd/attempt/valid")
    public SysLoginValidResp validPasswdAttemptCount(@RequestBody PasswdAttemptValidReq req) {
        return loginService.validPasswdAttemptCount(req);
    }

    /**
     * 累加登录密码尝试次数
     *
     * @param req req
     */
    @ApiOperation(value = "累加登录密码尝试次数", notes = "累加登录密码尝试次数")
    @PostMapping("/login/passwd/attempt/count")
    public CommonResult addAndGetPasswdAttemptCount(@RequestBody PasswdAttemptValidReq req) {
        return CommonResultUtil.success(loginService.addAndGetPasswdAttemptCount(req));
    }

    /**
     * 删除登录密码尝试次数
     *
     * @param req req
     */
    @ApiOperation(value = "删除登录密码尝试次数", notes = "删除登录密码尝试次数")
    @PostMapping("/login/passwd/attempt/delete")
    public CommonResult deletePasswdAttemptCount(@RequestBody PasswdAttemptValidReq req) {
        loginService.deletePasswdAttemptCount(req);
        return CommonResultUtil.success();
    }

}
