package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.req.CloudMobileQueryPhoneReq;
import cn.caijiajia.collection.common.req.CloudMobileQueryUserNameReq;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import cn.caijiajia.collection.service.CloudMobileService;

/**
 * 云手机信息查询
 */
@RestController
public class CloudMobileController {

    @Autowired
    private CloudMobileService cloudMobileService;
    /**
     * 根据uid查询手机号码
     * @param cloudMobileQueryPhoneReq
     * @return
     */
    @PostMapping("/cloudMobile/getPhoneByUidSha256")
    public String getPhoneByUidSha256(@Validated @RequestBody CloudMobileQueryPhoneReq cloudMobileQueryPhoneReq){
        return cloudMobileService.getPhoneByUidSha256(cloudMobileQueryPhoneReq);
    }


    /**
     * 根据云账户信息获取用户名
     * 此方法主要用于通过云账户的详细信息来查询和获取对应的用户名
     * 它接收一个CloudMobileQueryUserNameReq对象作为请求参数，该对象包含了查询用户名所需的云账户信息
     * 返回值是一个字符串，表示查询到的用户名
     *
     * @param req 包含云账户信息的请求对象，用于查询用户名
     * @return 查询到的用户名
     */
    @PostMapping("/cloudMobile/getUserNameByCloudAccount")
    public String getUserNameByCloudAccount(@RequestBody CloudMobileQueryUserNameReq req){
        return cloudMobileService.getUserNameByCloudAccount(req.getCloudAccount(),req.getSessionTime());
    }
    /**
     * 根据uid查询手机号
     * @param cloudMobileQueryPhoneReq
     * @return
     */
    @PostMapping("/cloudMobile/getPhoneCodeByUidSha256")
    public String getPhoneCodeByUidSha256(@Validated @RequestBody CloudMobileQueryPhoneReq cloudMobileQueryPhoneReq){
        return cloudMobileService.getPhoneCodeByUidSha256(cloudMobileQueryPhoneReq);
    }
}
