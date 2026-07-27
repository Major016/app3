package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.bo.colcrm.*;
import cn.caijiajia.customersystem.common.resp.MessageRecordVo;
import cn.caijiajia.payment.common.resp.SignLogResp;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Auther: roman.xu
 * @Date: 2019-06-20 20:03
 * @Description:
 */
@FeignClient(value = "customersystem",path="/customersystem")
public interface CustomerFeignDelegator {

    @GetMapping(value = "/baseInfo")
    UserBaseInfoVo getUserBaseInfo(@ApiParam(name = "uid", value = "客户id") @RequestParam(value = "uid", required = false) String uid,
                                   @ApiParam(name = "mobile", value = "客户手机号") @RequestParam(value = "mobile", required = false) String mobile,
                                   @ApiParam(name = "idNum", value = "客户身份证号") @RequestParam(value = "idNum", required = false) String idNum,
                                   @ApiParam(name = "companyBody", value = "客户来源") @RequestParam(value = "companyBody", required = false) String companyBody
    );

    @ApiOperation(value = "获得银行卡栏目验卡信息")
    @RequestMapping(value = "/card/card_validations", method = RequestMethod.GET)
    public List<CardVerifyVo> getCardValidationInfo(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid
    );

    @ApiOperation(value = "获得协议支付和普通代扣信息")
    @RequestMapping(value = "/card/sign_log", method = RequestMethod.GET)
    public SignLogResp getSignLog(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid,
            @ApiParam(name = "type", value = "类型") @RequestParam("type") String type,
            @ApiParam(name = "pageSize", value = "每页个数") @RequestParam("pageSize") Integer pageSize,
            @ApiParam(name = "pageNum", value = "页数") @RequestParam("pageNum") Integer pageNum,
            @ApiParam(name = "startTime", value = "每页个数") @RequestParam(value = "startTime", required = false) Long timeStart,
            @ApiParam(name = "endTime", value = "页数") @RequestParam(value = "endTime", required = false) Long timeEnd
    );

    @ApiOperation(value = "获得申请审核tab页数据")
    @RequestMapping(value = "/reviews", method = RequestMethod.GET)
    public ApplyAndReviewInfoVo getApplyAndReviewInfo(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid,
            @ApiParam(name = "companyBody", value = "所属平台") @RequestParam(value = "companyBody", required = false) String companyBody
    );

    @ApiOperation(value = "查询用户修改手机号记录")
    @GetMapping("/user/mobile_change_log")
    public Object getMobileChangeLog(
            @ApiParam(name = "uid", value = "客户id") @RequestParam(value = "uid", required = false) String uid
    );

    @ApiOperation(value = "MGM 申请人信息")
    @RequestMapping(value = "/applicant", method = RequestMethod.GET)
    public Object getMgmInfo(
            @ApiParam(name = "uid", value = "客户uid") @RequestParam(value = "uid", required = true) String uid,
            @ApiParam(name = "startTime", value = "开始时间") @RequestParam(value = "startTime", required = false) Long startTime,
            @ApiParam(name = "endTime", value = "结束时间") @RequestParam(value = "endTime", required = false) Long endTime,
            @ApiParam(name = "pageNum", value = "页数") @RequestParam(value = "pageNum", defaultValue = "1", required = false) Integer pageNo,
            @ApiParam(name = "pageSize", value = "页面大小") @RequestParam(value = "pageSize", defaultValue = "10", required = false) Integer pageSize
    );

    @ApiOperation(value = "MGM 推荐人信息")
    @RequestMapping(value = "/referrer/{uid}", method = RequestMethod.GET)
    public Object getMgmInfo(@PathVariable("uid") String m2Uid);

    @ApiOperation(value = "获得商城订单栏目分页数据")
    @RequestMapping(value = "/mall_orders", method = RequestMethod.GET)
    public Object getMallOrderInfo(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid,
            @ApiParam(name = "pageNum", value = "页数") @RequestParam(value = "pageNum", required = false) Integer pageNo,
            @ApiParam(name = "pageSize", value = "页面大小") @RequestParam(value = "pageSize", required = false) Integer pageSize
    );

    @ApiOperation(value = "查询还享花开户信息")
    @RequestMapping(value = "/account/enjoy_pay", method = RequestMethod.GET)
    public List<EnjoyPayAccountVo> getEnjoyPayAccountInfo(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid,
            @ApiParam(name = "companyBody", value = "所属平台") @RequestParam(value = "companyBody", required = false) String companyBody
    );
    @ApiOperation(value = "loanmgr迁移过来的还款交易信息V2，优化接口慢问题")
    @RequestMapping(value = "/repay/getRepaymentInfoLpV2", method = RequestMethod.GET)
    public cn.caijiajia.collection.bo.colcrm.Page<UserTradeInfo> repaymentInfoV2(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid,
            @ApiParam(name = "repayStatus", value = "还款结果") @RequestParam(value = "repayStatus", required = false) String repayStatus,
            @ApiParam(name = "startTime", value = "起始时间") @RequestParam(value = "startTime", required = false) Long startTime,
            @ApiParam(name = "endTime", value = "结束时间") @RequestParam(value = "endTime", required = false) Long endTime,
            @ApiParam(name = "pageNo", value = "当前页") @RequestParam(value = "pageNo", required = false) Integer pageNo
    );


    /**
     * 分页获取短信记录
     * 通过此接口，用户可以按照指定的条件分页查询其短信记录。
     * 参数:
     * uid - 用户标识，用于确定查询的用户。
     * startTime - 查询的开始时间，用于限定查询范围。
     * endTime - 查询的结束时间，用于限定查询范围。
     * pageNum - 页码，指定要查询的页。
     * pageSize - 页面大小，指定每页包含的记录数。
     * 返回值: 返回分页查询结果，包含指定条件下的短信记录列表。
     */
    @ApiOperation(value = "获取短信信息")
    @RequestMapping(value = "/noteMessages", method = RequestMethod.GET)
    Page<MessageRecordVo> getSmsRecordPaging(
            @ApiParam(name = "uid", value = "客户uid") @RequestParam(value = "uid", required = true) String uid,
            @ApiParam(name = "startTime", value = "开始时间") @RequestParam(value = "startTime", required = false) Long startTime,
            @ApiParam(name = "endTime", value = "结束时间") @RequestParam(value = "endTime", required = false) Long endTime,
            @ApiParam(name = "pageNum", value = "页数") @RequestParam(value = "pageNum", defaultValue = "1", required = false) Integer pageNo,
            @ApiParam(name = "pageSize", value = "页面大小") @RequestParam(value = "pageSize", defaultValue = "10", required = false) Integer pageSize
    );

}
