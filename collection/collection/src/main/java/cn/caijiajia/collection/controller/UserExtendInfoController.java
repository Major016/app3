package cn.caijiajia.collection.controller;

import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.collection.service.UserExtendInfoService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author xiongzixuan
 * @date 2021/6/23 10:20 AM
 */
@RestController
public class UserExtendInfoController {


    @Autowired
    private UserExtendInfoService userExtendInfoService;


    /**
     * 用户扩展信息-提供给ares查询
     * @param uid
     * @return
     */
    @ApiOperation("用户扩展信息-提供给ares查询")
    @GetMapping("/user/extend/info")
    public Map<String,String> getUserExtendInfo(@RequestParam(value = "uid")String uid,
                                                @RequestParam(value = "systemNo")SystemNoCode systemNo,
                                                @RequestParam(value = "businessType") String businessType){
        return userExtendInfoService.getUserExtendInfo(uid,systemNo,businessType);
    }

    /**
     * 用户获取管制码
     *
     * @param uid uid
     * @return Map<String, String>
     */
    @ApiOperation("用户获取管制码")
    @GetMapping("/user/block/code")
    public Map<String, String> getBlockCode(@RequestParam(value = "uid") String uid) {
        return userExtendInfoService.getBlockCode(uid);
    }

}
