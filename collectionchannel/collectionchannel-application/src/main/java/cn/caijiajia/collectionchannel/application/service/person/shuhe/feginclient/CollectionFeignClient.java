package cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient;

import cn.caijiajia.collectionchannel.application.service.loan.shuhe.feginclient.vo.LendStagePlanVO;
import cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.resp.LoginLogInfoResp;
import cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.resp.UserExtendInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Collection
 *
 * @author shijianpeng
 */
@FeignClient(value = "collection", path = "/collection")
public interface CollectionFeignClient {

    /**
     * 用户扩展信息
     *
     * @param uid          客户uid
     * @param systemNo     systemNo
     * @param businessType businessType
     * @return UserExtendInfoResp
     */
    @GetMapping(value = {"/user/extend/info"})
    UserExtendInfoResp getUserExtendInfo(@RequestParam(value = "uid") String uid,
                                         @RequestParam(value = "systemNo") String systemNo,
                                         @RequestParam(value = "businessType") String businessType);

    /**
     * 用户获取管制码
     *
     * @param uid 客户uid
     * @return UserExtendInfoResp
     */
    @GetMapping(value = "/user/block/code")
    UserExtendInfoResp getBlockCode(@RequestParam(value = "uid") String uid);

    /**
     * 登陆日志
     *
     * @param uid        uid
     * @param username   username
     * @param clientip   clientip
     * @param pageNum    pageNum
     * @param pageSize   pageSize
     * @param orderByDat orderByDat
     * @return LoginLogInfoResp
     */
    @GetMapping(value = {"/cust/land/info"})
    LoginLogInfoResp getLoginLogList(@RequestParam(value = "uid") String uid,
                                     @RequestParam(value = "username") String username,
                                     @RequestParam(value = "clientip") String clientip,
                                     @RequestParam(value = "pageNum") Integer pageNum,
                                     @RequestParam(value = "pageSize") Integer pageSize,
                                     @RequestParam(value = "orderByDat") String orderByDat);

    /**
     * 查询指定订单的分期交易信息
     *
     * @param uid     客户uid
     * @param orderNo 放款订单号
     * @param bank    放款机构
     * @return List<LendStagePlanVO>
     */
    @GetMapping(value = "/trade/lendings/{orderNo}/stagePlans")
    List<LendStagePlanVO> getStagePlanLending(@RequestParam(value = "uid", required = false) String uid,
                                              @PathVariable("orderNo") String orderNo,
                                              @RequestParam(value = "bank", required = false) String bank);
}
