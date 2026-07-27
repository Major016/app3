package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.bo.colcrm.BindingCardVo;
import cn.caijiajia.collection.bo.colcrm.Page;
import cn.caijiajia.collection.common.vo.AccountDetailInfoVo;
import cn.caijiajia.collection.common.vo.CustomerInfoVo;
import cn.caijiajia.collection.service.UserInfoService;
import cn.caijiajia.customersystem.common.resp.MessageRecordVo;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 从riskoperation迁移
 *
 * @author shijianpeng
 */
@Api(tags = "信息分类-用户信息")
@RestController
@RequestMapping(value = "/user")
public class UserInfoController {

    @Autowired
    private UserInfoService userInfoService;

    @ApiOperation(value = "获得账户信息栏目客户信息")
    @RequestMapping(value = "/account/customer", method = RequestMethod.GET)
    public CustomerInfoVo getCustomerInfo(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid
    ) {
        if (StringUtils.isBlank(uid)) {
            return new CustomerInfoVo();
        }

        return userInfoService.getCustomerInfo(uid);
    }

    @ApiOperation(value = "获得账户信息栏目客户信息")
    @RequestMapping(value = "/account/accounts", method = RequestMethod.GET)
    public List<AccountDetailInfoVo> getAccountInfo(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid
    ) {
        if (StringUtils.isBlank(uid)) {
            return Lists.newArrayList();
        }

        return userInfoService.getAccountDetailInfo(uid);
    }

    @ApiOperation(value = "获得银行卡栏目绑卡信息")
    @RequestMapping(value = "/card/bind_cards", method = RequestMethod.GET)
    public List<BindingCardVo> getBankCardInfo(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid,
            @ApiParam(name = "companyBody", value = "所属平台") @RequestParam(value = "companyBody", required = false) String companyBody
    ) {
        if (StringUtils.isBlank(uid)) {
            return Lists.newArrayList();
        }

        return userInfoService.getBindingCardInfo(uid, companyBody);
    }

    /**
     * 获取短信信息
     *
     * @param uid       用户标识，用于确定查询的用户。
     * @param startTime 查询的开始时间，用于限定查询范围。
     * @param endTime   查询的结束时间，用于限定查询范围。
     * @param pageNo    页码，指定要查询的页。
     * @param pageSize  页面大小，指定每页包含的记录数。
     * @return Page<MessageRecordVo>
     */
    @ApiOperation(value = "获取短信信息")
    @RequestMapping(value = "/noteMessages", method = RequestMethod.GET)
    public Page<MessageRecordVo> getSmsRecordPaging(
            @ApiParam(name = "uid", value = "客户uid") @RequestParam(value = "uid", required = true) String uid,
            @ApiParam(name = "startTime", value = "开始时间") @RequestParam(value = "startTime", required = false) Long startTime,
            @ApiParam(name = "endTime", value = "结束时间") @RequestParam(value = "endTime", required = false) Long endTime,
            @ApiParam(name = "pageNum", value = "页数") @RequestParam(value = "pageNum", defaultValue = "1", required = false) Integer pageNo,
            @ApiParam(name = "pageSize", value = "页面大小") @RequestParam(value = "pageSize", defaultValue = "10", required = false) Integer pageSize) {
        return userInfoService.getSmsRecordPaging(uid, startTime, endTime, pageNo, pageSize);
    }

}
