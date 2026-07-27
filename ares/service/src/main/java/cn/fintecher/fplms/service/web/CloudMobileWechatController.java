package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.CloudMobileWechatRequest;
import cn.fintecher.fplms.service.model.response.CloudMobileWechatAddFriendResponse;
import cn.fintecher.fplms.service.model.response.CloudMobileWechatOpenFriendResponse;
import cn.fintecher.fplms.service.service.CloudMobileWechatService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 * The type Cloud mobile wechat controller.
 */
@RestController
@RequestMapping("/api/cloudMobileWechat")
@Api(value = "云手机微信管理")
@Slf4j
public class CloudMobileWechatController {



    @Autowired
    private CloudMobileWechatService cloudMobileWechatService;

    /**
     * Gets token.
     *
     * @param userModel the user model
     * @return the token
     */
    @GetMapping("/getToken")
    @ApiOperation(value = "云微信token获取", notes = "云微信token获取")
    public ResponseEntity<String> getToken(@ApiIgnore @CurrentOperator UserModel userModel) {

        return cloudMobileWechatService.getToken(userModel.getUserName());
    }

    /**
     * Gets add firend info.
     *
     * @param cloudMobileWechatRequest the cloud mobile wechat request
     * @param userModel                the user model
     * @return the add friend info
     */
    @PostMapping("/getAddFriendInfo")
    @ApiOperation(value = "云微信添加好友", notes = "云微信添加好友")
    public ResponseEntity<CloudMobileWechatAddFriendResponse> getAddFriendInfo(@RequestBody CloudMobileWechatRequest cloudMobileWechatRequest, @ApiIgnore @CurrentOperator UserModel userModel) {

        return cloudMobileWechatService.getAddFriendInfo(cloudMobileWechatRequest, userModel);
    }

    /**
     * Gets open firend session info.
     *
     * @param cloudMobileWechatRequest the cloud mobile wechat request
     * @param userModel                the user model
     * @return the open friend session info
     */
    @PostMapping("/getOpenFriendSessionInfo")
    @ApiOperation(value = "云微信好友信息打招呼", notes = "云微信添加好友")
    public ResponseEntity<CloudMobileWechatOpenFriendResponse> getOpenFriendSessionInfo(@RequestBody CloudMobileWechatRequest cloudMobileWechatRequest , @ApiIgnore @CurrentOperator UserModel userModel) {

        return cloudMobileWechatService.getOpenFriendSessionInfo(cloudMobileWechatRequest, userModel);
    }
}
