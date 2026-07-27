package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.user.manage.UnlockUserReq;
import cn.caijiajia.aresplus.dto.resp.userManage.UnlockUserResp;
import cn.caijiajia.aresplus.feignclient.AresUserFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.CreateUserRequestBase;
import cn.fintecher.fplms.service.model.response.UserResponse;
import cn.fintecher.fplms.service.model.response.UserSimpleResponse;
import cn.fintecher.fplms.service.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * User
 *
 * @author shijianpeng
 */
@RestController
@RequestMapping("/api/user")
@Api(value = "用户信息管理")
public class UserRestController {
    @Resource
    private UserService userService;
    @Resource
    private AresUserFeignClient aresUserFeignClient;

    @ApiOperation(value = "根据查询所有用户", notes = "根据查询所有用户")
    @PostMapping(value = "/getAllUsers")
    public Page<UserResponse> getAllUsers(@RequestBody CreateUserRequestBase createUserRequest,
                                          @ApiIgnore @CurrentOperator UserModel userModel,
                                          Pageable pageable) {
        return userService.getAllUsers(createUserRequest, userModel, pageable);
    }

    @ApiOperation(value = "获取当前登陆用户信息", notes = "获取当前登陆用户信息")
    @GetMapping(value = "/simple/get")
    public UserSimpleResponse getCurrentLoginUserInfo(@ApiIgnore @CurrentOperator UserModel userModel) {
        return userService.getCurrentLoginUserInfo(userModel);
    }

    /**
     * 解锁用户
     *
     * @param req req
     * @return UnlockUserResp
     */
    @ApiOperation(value = "解锁用户", notes = "解锁用户")
    @PostMapping(value = "/unlock")
    public UnlockUserResp unlockUser(@Valid @RequestBody UnlockUserReq req) {
        return aresUserFeignClient.unlockUser(req);
    }
}
