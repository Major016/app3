package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.bo.colcrm.*;
import cn.caijiajia.collection.bo.creditcore.CreditCollectReq;
import cn.caijiajia.collection.bo.spiegel.SpiUserAudit;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.common.req.OutSourceRecordsCallBackReq;
import cn.caijiajia.collection.common.req.amque.BlackApplyReq;
import cn.caijiajia.collection.common.req.amque.QueryOutsourcingReq;
import cn.caijiajia.collection.common.resp.OutsourcingCallOutRecordsResp;
import cn.caijiajia.collection.common.resp.amque.OutsourcingRecordsResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.form.*;
import cn.caijiajia.collection.form.Record;
import cn.caijiajia.collection.form.resp.RepayTrialResp;
import cn.caijiajia.collection.service.ColCrmService;
import cn.caijiajia.collection.service.LoanService;
import cn.caijiajia.collection.service.TradeService;
import cn.caijiajia.collection.service.UserInfoService;
import cn.caijiajia.collection.service.avaya.OutsourcingRecordsService;
import cn.caijiajia.collection.service.avaya.RecordService;
import cn.caijiajia.customersystem.common.constant.Constants;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.resp.SignLogResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import io.swagger.annotations.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Created by xuhualong on 2017/2/11.
 */
@Api("提供给催收CRM接口")
@RestController
public class ColCrmController {
    @Autowired
    private RecordService recordService;
    @Autowired
    private Configs configs;
    @Autowired
    private LoanService loanService;
    @Autowired
    private OutsourcingRecordsService outsourcingRecordsService;
    @Autowired
    private ColCrmService colCrmService;
    @Resource
    private UserInfoService userInfoService;
    @Resource
    private TradeService tradeService;
    private Logger logger = LoggerFactory.getLogger(ColCrmController.class);


    @RequestMapping(value = "/record", method = RequestMethod.GET)
    @ApiOperation(value = "录音下载", notes = "列表信息", httpMethod = "GET")
    @ApiResponses(value = {@ApiResponse(code = 422, message = "输入错误"), @ApiResponse(code = 500, message = "服务器通讯异常"), @ApiResponse(code = 200, message = "成功", response = CommonResult.class)
    })
    public CommonResult getRecord(Record record, HttpServletResponse response) throws IOException {
        if (StringUtils.isEmpty(record.getCallId()) ||
                StringUtils.isEmpty(record.getCalled()) ||
                StringUtils.isEmpty(record.getDevice())) {
            throw new CjjClientException(ErrorResponseConstants.ERROR_RECORD_CODE, ErrorResponseConstants.ERROR_RECORD_MSG);
        }
        recordService.getRecord(record, response);
        return new CommonResult(true, 200, "");
    }

    @RequestMapping(value = "/manualDeduct", method = RequestMethod.POST)
    @ApiOperation(value = "人工扣款", notes = "列表信息", httpMethod = "GET")
    @ApiResponses(value = {@ApiResponse(code = 422, message = "输入错误"), @ApiResponse(code = 500, message = "服务器通讯异常"), @ApiResponse(code = 200, message = "成功", response = CommonResult.class)
    })
    public CommonResult manualDeduct(@RequestBody ManualDeductForm form) {
        form.validate();

        if (null != configs.getMockAmqueController() && 1 == configs.getMockAmqueController() && !EnvUtil.isProd()) {
            return new CommonResult(true);

        }

        return loanService.manualDeduct(form);


    }

    @RequestMapping(value = "/applyAdjustment", method = RequestMethod.POST)
    @ApiOperation(value = "人工扣款", notes = "列表信息", httpMethod = "GET")
    @ApiResponses(value = {@ApiResponse(code = 422, message = "输入错误"), @ApiResponse(code = 500, message = "服务器通讯异常"), @ApiResponse(code = 200, message = "成功", response = CommonResult.class)
    })
    public CommonResult applyAdjustment(@RequestBody ApplyAdjustmentAForm form) {

        form.validate();
        if (null != configs.getMockAmqueController() && 1 == configs.getMockAmqueController() && !EnvUtil.isProd()) {
            return new CommonResult(true);

        }
        return loanService.applyAdjustment(form);

    }


    @RequestMapping(value = "/repayTrial", method = RequestMethod.POST)
    @ApiOperation(value = "还款试算", notes = "列表信息", httpMethod = "GET")
    @ApiResponses(value = {@ApiResponse(code = 422, message = "输入错误"), @ApiResponse(code = 500, message = "服务器通讯异常"), @ApiResponse(code = 200, message = "成功", response = CommonResult.class)
    })
    public RepayTrialResp repayTrial(@RequestBody RepayTrialForm form) {
        form.validate();
        if (null != configs.getMockAmqueController() && 1 == configs.getMockAmqueController() && !EnvUtil.isProd()) {
            RepayTrialResp resp = new RepayTrialResp();
            resp.setSuccess(true);
            resp.setAmount(51000);
            resp.setFee(100);
            resp.setLateFee(0);
            resp.setPrincipal(50000);
            return resp;

        }
        return loanService.repayTrial(form);

    }

    @RequestMapping(value = "/outsourcing/collection/records", method = RequestMethod.POST)
    @ApiOperation(value = "获取催记信息", notes = "获取催记信息", httpMethod = "POST")
    public OutsourcingRecordsResp getOutsourcingRecords(@RequestBody QueryOutsourcingReq form) {
        return outsourcingRecordsService.listOutsourcingRecord(form);
    }

    @RequestMapping(value = "/outsourcing/collection/realTimeRecords", method = RequestMethod.POST)
    @ApiOperation(value = "获取催记信息", notes = "获取催记信息", httpMethod = "POST")
    public OutsourcingRecordsResp getOutsourcingRealTimeRecords(@RequestBody QueryOutsourcingReq form) {
        return outsourcingRecordsService.listOutsourcingRealTimeRecord(form);
    }

    @RequestMapping(value = "/outsourcing/collection/outSourceRecordsCallBack", method = RequestMethod.POST)
    @ApiOperation(value = "录音库回调", notes = "录音库回调", httpMethod = "POST")
    public CommonResult outSourceRecordsCallBack(@RequestBody OutSourceRecordsCallBackReq req) {
        outsourcingRecordsService.outSourceRecordsCallBack(req);
        return new CommonResult(true);
    }

    @RequestMapping(value = "/tencent/apply/black/list", method = RequestMethod.POST)
    @ApiOperation(value = "提交腾讯云黑名单", notes = "提交腾讯云黑名单", httpMethod = "POST")
    public CommonResult applyBlackList(@RequestBody List<BlackApplyReq> form) throws Exception {
        if (CollectionUtils.isEmpty(form)) {
            return new CommonResult("1", "请输入名单");
        }
        colCrmService.applyBlackList(form);
        return new CommonResult(true,0, "提交成功");
    }

    @RequestMapping(value = "/cust/prop/info", method = RequestMethod.POST)
    @ApiOperation(value = "通过魔方查询属性信息", notes = "通过魔方查询属性信息", httpMethod = "POST")
    public Map<String, String> getCustPropByKey(@RequestBody CustPropByKeyBo custPropByKeyBo) {
        return colCrmService.getCustPropByKey(custPropByKeyBo);
    }

    @RequestMapping(value = "/cust/land/info", method = RequestMethod.GET)
    @ApiOperation(value = "查询埋点信息", notes = "查询埋点信息", httpMethod = "GET")
    public Map<String, Object> getCustLandInfo(@RequestParam("uid") String uid,
                                                          @RequestParam("username") String username,
                                                          @RequestParam("clientip") String clientip,
                                                          @RequestParam(value = "pageNum", required = false) Integer pageNum,
                                                          @RequestParam(value = "pageSize", required = false) Integer pageSize,
                                                          @RequestParam(value = "orderByDat", required = false) String orderByDat) {
        return colCrmService.getCustLandInfo(uid, username, clientip, pageNum, pageSize, orderByDat);
    }

    @RequestMapping(value = "/cust/credit", method = RequestMethod.POST)
    public boolean creditCollect(@RequestBody @Valid CreditCollectReq creditCollectReq) {
        return colCrmService.creditCollect(creditCollectReq);
    }

    @RequestMapping(value = "/spi/record", method = RequestMethod.GET)
    public Object creditCollect(@RequestParam("uid") String uid,
                                                 @RequestParam(value = "pageNumber", required = false) Integer pageNumber,
                                                 @RequestParam(value = "pageSize", required = false) Integer pageSize) {
        return colCrmService.spiRecord(uid, pageNumber, pageSize);
    }

    @RequestMapping(value = "/spi/conclusion", method = RequestMethod.GET)
    public List<SpiUserAudit> creditCollect(@RequestParam(value = "uid") String uid) {
        return colCrmService.spiConclusion(uid);
    }

    @RequestMapping(value = "/outsourcing/collection/callOut", method = RequestMethod.POST)
    @ApiOperation(value = "获取人工外呼信息", notes = "获取人工外呼信息", httpMethod = "POST")
    public OutsourcingCallOutRecordsResp getOutsourcingCallOutRecords(@RequestBody QueryOutsourcingReq form) {
        return outsourcingRecordsService.getOutsourcingCallOutRecords(form);
    }

    @ApiOperation("获取用户信息")
    @RequestMapping("/getCustomInfo")
    public CustomResp getCustomInfo(@RequestBody CustomQueryForm customQueryForm) {
        return colCrmService.getCustomInfo(customQueryForm);
    }

    @ApiOperation("获取用户信息")
    @RequestMapping(value ="/baseInfo",method = RequestMethod.GET)
    public UserBaseInfoVo getUserBaseInfo(@ApiParam(name = "uid", value = "客户id") @RequestParam(value = "uid", required = false) String uid,
                                          @ApiParam(name = "mobile", value = "客户手机号") @RequestParam(value = "mobile", required = false) String mobile,
                                          @ApiParam(name = "idNum", value = "客户身份证号") @RequestParam(value = "idNum", required = false) String idNum,
                                          @ApiParam(name = "companyBody", value = "客户来源") @RequestParam(value = "companyBody", required = false) String companyBody) {
        return colCrmService.getUserBaseInfo(uid, mobile, idNum, companyBody);
    }

    @ApiOperation(value = "获得银行卡栏目验卡信息")
    @RequestMapping(value = "/card/card_validations", method = RequestMethod.GET)
    public List<CardVerifyVo> getCardValidationInfo(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid
    ) {
        if (StringUtils.isBlank(uid)) {
            return new ArrayList<>();
        }

        return colCrmService.getCardValidationInfo(uid);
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

    @ApiOperation(value = "获得协议支付和普通代扣信息")
    @RequestMapping(value = "/card/sign_log", method = RequestMethod.GET)
    public SignLogResp getSignLog(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid,
            @ApiParam(name = "type", value = "类型") @RequestParam("type") String type,
            @ApiParam(name = "pageSize", value = "每页个数") @RequestParam("pageSize") Integer pageSize,
            @ApiParam(name = "pageNum", value = "页数") @RequestParam("pageNum") Integer pageNum,
            @ApiParam(name = "startTime", value = "每页个数") @RequestParam(value = "startTime", required = false) Long timeStart,
            @ApiParam(name = "endTime", value = "页数") @RequestParam(value = "endTime", required = false) Long timeEnd
    ) throws Exception {
        return colCrmService.getSignLog(uid,type,pageSize,pageNum,timeStart,timeEnd);
    }

    @ApiOperation(value = "获得申请审核tab页数据")
    @RequestMapping(value = "/reviews", method = RequestMethod.GET)
    public ApplyAndReviewInfoVo getApplyAndReviewInfo(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid,
            @ApiParam(name = "companyBody", value = "所属平台") @RequestParam(value = "companyBody", required = false) String companyBody
    ){
        return colCrmService.getApplyAndReviewInfo(uid, companyBody);
    }


    @ApiOperation(value = "查询用户修改手机号记录")
    @GetMapping("/user/mobile_change_log")
    public Object getMobileChangeLog(
            @ApiParam(name = "uid", value = "客户id") @RequestParam(value = "uid", required = false) String uid
    ){
        return colCrmService.getMobileChangeLog(uid);
    }

    @ApiOperation(value = "MGM 申请人信息")
    @RequestMapping(value = "/applicant", method = RequestMethod.GET)
    public MgmResp getMgmInfo(
            @ApiParam(name = "uid", value = "客户uid") @RequestParam(value = "uid", required = true) String uid,
            @ApiParam(name = "startTime", value = "开始时间") @RequestParam(value = "startTime", required = false) Long startTime,
            @ApiParam(name = "endTime", value = "结束时间") @RequestParam(value = "endTime", required = false) Long endTime,
            @ApiParam(name = "pageNum", value = "页数") @RequestParam(value = "pageNum", defaultValue = "1", required = false) Integer pageNo,
            @ApiParam(name = "pageSize", value = "页面大小") @RequestParam(value = "pageSize", defaultValue = "10", required = false) Integer pageSize
    ){
        return colCrmService.getMgmInfo(uid, startTime, endTime, pageNo, pageSize);
    }

    @ApiOperation(value = "MGM 推荐人信息")
    @RequestMapping(value = "/referrer/{uid}", method = RequestMethod.GET)
    public JSONObject getMgmInfo(@PathVariable("uid") String m2Uid){
        return colCrmService.getMgmInfo(m2Uid);
    }

    @ApiOperation(value = "获得商城订单栏目分页数据")
    @RequestMapping(value = "/mall_orders", method = RequestMethod.GET)
    public Object getMallOrderInfo(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid,
            @ApiParam(name = "pageNum", value = "页数") @RequestParam(value = "pageNum", required = false) Integer pageNo,
            @ApiParam(name = "pageSize", value = "页面大小") @RequestParam(value = "pageSize", required = false) Integer pageSize
    ){
        return colCrmService.getMallOrderInfo(uid, pageNo, pageSize);
    }

    @ApiOperation(value = "查询还享花开户信息")
    @RequestMapping(value = "/account/enjoy_pay", method = RequestMethod.GET)
    public List<EnjoyPayAccountVo> getEnjoyPayAccountInfo(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid,
            @ApiParam(name = "companyBody", value = "所属平台") @RequestParam(value = "companyBody", required = false) String companyBody
    ) {
        if (StringUtils.isBlank(uid) || Constants.JXD.equals(companyBody)) {
            return Lists.newArrayList();
        }
        return colCrmService.getEnjoyPayAccounts(uid,companyBody);
    }

    //获取还款交易信息的接口
    @ApiOperation(value = "loanmgr迁移过来的还款交易信息V2，优化接口慢问题")
    @RequestMapping(value = "/repay/getRepaymentInfoLpV2", method = RequestMethod.GET)
    public Page<UserTradeInfo> repaymentInfoV2(
            @ApiParam(name = "uid", value = "客户id") @RequestParam("uid") String uid,
            @ApiParam(name = "repayStatus", value = "还款结果") @RequestParam(value = "repayStatus", required = false) String repayStatus,
            @ApiParam(name = "startTime", value = "起始时间") @RequestParam(value = "startTime", required = false) Long startTime,
            @ApiParam(name = "endTime", value = "结束时间") @RequestParam(value = "endTime", required = false) Long endTime,
            @ApiParam(name = "pageNo", value = "当前页") @RequestParam(value = "pageNo", required = false) Integer pageNo
    ) {
        return colCrmService.getRepaymentInfo(uid,repayStatus,startTime, endTime, pageNo);
    }
    @ApiOperation(value = "根据条件查询放款交易数据")
    @RequestMapping(value = "/lendings", method = RequestMethod.POST)
    public List<cn.caijiajia.collection.bo.LendOrderVo> getDataPage_LendingOrder(@RequestBody cn.caijiajia.collection.common.req.LendingsReq lendingsReq) {
        return tradeService.getDataPage_LendingOrder(lendingsReq);
    }

}


