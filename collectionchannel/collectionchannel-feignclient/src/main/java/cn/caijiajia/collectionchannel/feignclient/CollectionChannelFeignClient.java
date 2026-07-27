package cn.caijiajia.collectionchannel.feignclient;

import cn.caijiajia.collectionchannel.dto.ServiceConstant;
import cn.caijiajia.collectionchannel.dto.req.card.CardPageReq;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseInfoReq;
import cn.caijiajia.collectionchannel.dto.req.caseInfo.CaseLabelInfoReq;
import cn.caijiajia.collectionchannel.dto.req.deduct.*;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileCheckReq;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileListReq;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileUploadReq;
import cn.caijiajia.collectionchannel.dto.req.loan.*;
import cn.caijiajia.collectionchannel.dto.req.person.PersonReq;
import cn.caijiajia.collectionchannel.dto.req.repair.RepairLosserReq;
import cn.caijiajia.collectionchannel.dto.req.repair.RepairResultQueryReq;
import cn.caijiajia.collectionchannel.dto.req.repay.DeductBillReq;
import cn.caijiajia.collectionchannel.dto.req.repay.RepayPageReq;
import cn.caijiajia.collectionchannel.dto.resp.card.CardPageResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.CaseLabelInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.PlcOutsourceCustomerInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.deduct.*;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileCheckResp;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileListResp;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileUploadResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanPageResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanResp;
import cn.caijiajia.collectionchannel.dto.resp.loan.LoanStageResp;
import cn.caijiajia.collectionchannel.dto.resp.log.LoginLogPageResp;
import cn.caijiajia.collectionchannel.dto.resp.person.PersonResp;
import cn.caijiajia.collectionchannel.dto.req.lostcontactrepair.QueryVirtualNumberReq;
import cn.caijiajia.collectionchannel.dto.resp.lostcontactrepair.QueryVirtualNumberResp;
import cn.caijiajia.collectionchannel.dto.resp.pressingkey.PressingKeyResp;
import cn.caijiajia.collectionchannel.dto.resp.repair.RepairLosserResp;
import cn.caijiajia.collectionchannel.dto.resp.repair.RepairResultQueryResp;
import cn.caijiajia.collectionchannel.dto.resp.repay.DeductBillResp;
import cn.caijiajia.collectionchannel.dto.resp.repay.RepayPageResp;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

/**
 * CollectionChannel
 *
 * @author shijianpeng
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface CollectionChannelFeignClient {

    /**
     * 获取银行卡list
     *
     * @param uid        uid
     * @param pageNum    pageNum
     * @param pageSize   pageSize
     * @param tenantCode tenantCode
     * @return CardPageResp resp
     */
    @GetMapping("/card/list")
    CardPageResp getCardList(@RequestParam(value = "uid") String uid,
                             @RequestParam(value = "pageNum") Integer pageNum,
                             @RequestParam(value = "pageSize") Integer pageSize,
                             @RequestParam(value = "tenantCode") String tenantCode);

    /**
     * 银行卡查询
     *
     * @param cardPageReq req
     * @return CardPageResp resp
     */
    @PostMapping("/card/list")
    CardPageResp getCardList(@Valid @RequestBody CardPageReq cardPageReq);

    /**
     * 获取订单List
     *
     * @param loanReq loanReq
     * @return LoanResp resp
     */
    @PostMapping("/loan/list")
    LoanResp getLoanList(@RequestBody LoanReq loanReq);

    /**
     * 获取订单List
     *
     * @param req req
     * @return LoanPageResp resp
     */
    @PostMapping("/loan/page/list")
    LoanPageResp getLoanListPage(@Valid @RequestBody LoanPageReq req);

    /**
     * 获取订单明细List
     *
     * @param req req
     * @return LoanResp resp
     */
    @PostMapping("/loan/detail/list")
    LoanResp getLoanDetailList(@RequestBody LoanDetailReq req);

    /**
     * 获取订单分期
     *
     * @param uid        uid
     * @param loanNo     loanNo
     * @param tenantCode tenantCode
     * @return LoanStageResp loan stage
     */
    @GetMapping("/loan/stage/get")
    LoanStageResp getLoanStage(@RequestParam(value = "uid") String uid,
                               @RequestParam(value = "loanNo") String loanNo,
                               @RequestParam(value = "tenantCode") String tenantCode);

    /**
     * 获取订单分期
     *
     * @param loanStageReq req
     * @return LoanStageResp resp
     */
    @PostMapping("/loan/stage/get")
    LoanStageResp getLoanStage(@Valid @RequestBody LoanStageReq loanStageReq);

    /**
     * 登陆日志查询
     *
     * @param uid        uid
     * @param userName   userName
     * @param clientIp   clientIp
     * @param pageNum    pageNum
     * @param pageSize   pageSize
     * @param sortOrder  sortOrder
     * @param tenantCode tenantCode
     * @return LoginLogPageResp resp
     */
    @GetMapping("/log/login/list")
    LoginLogPageResp getLoginLogList(@RequestParam(value = "uid") String uid,
                                     @RequestParam(value = "userName") String userName,
                                     @RequestParam(value = "clientIp") String clientIp,
                                     @RequestParam(value = "pageNum") Integer pageNum,
                                     @RequestParam(value = "pageSize") Integer pageSize,
                                     @RequestParam(value = "sortOrder") String sortOrder,
                                     @RequestParam(value = "tenantCode") String tenantCode);

    /**
     * 客户信息查询
     *
     * @param uid        uid
     * @param tenantCode tenantCode
     * @return PersonResp resp
     */
    @GetMapping("/person/get")
    PersonResp getPerson(@RequestParam(value = "uid") String uid,
                         @RequestParam(value = "tenantCode") String tenantCode);

    /**
     * 客户信息查询
     *
     * @param personReq req
     * @return PersonResp resp
     */
    @PostMapping("/person/get")
    PersonResp getPerson(@Valid @RequestBody PersonReq personReq);

    /**
     * 还款交易查询
     *
     * @param uid             uid
     * @param repayStatusList 还款状态
     * @param repayStartTime  还款时间-开始时间
     * @param repayEndTime    还款时间-结束时间
     * @param pageNum         pageNum
     * @param pageSize        pageSize
     * @param tenantCode      tenantCode
     * @return RepayPageResp repay list
     */
    @GetMapping("/repay/list")
    @Deprecated
    RepayPageResp getRepayList(@RequestParam(value = "uid") String uid,
                               @RequestParam(value = "repayStatusList", required = false) List<String> repayStatusList,
                               @RequestParam(value = "repayStartTime", required = false) String repayStartTime,
                               @RequestParam(value = "repayEndTime", required = false) String repayEndTime,
                               @RequestParam(value = "pageNum") Integer pageNum,
                               @RequestParam(value = "pageSize") Integer pageSize,
                               @RequestParam(value = "tenantCode") String tenantCode);

    /**
     * Gets repay list.
     *
     * @param uid             the uid
     * @param orderNo         the order no
     * @param repayStatusList the repay status list
     * @param repayStartTime  the repay start time
     * @param repayEndTime    the repay end time
     * @param pageNum         the page num
     * @param pageSize        the page size
     * @param tenantCode      the tenant code
     * @return the repay list
     */
    @GetMapping("/repay/list")
    RepayPageResp getRepayList(@RequestParam(value = "uid") String uid,
                               @RequestParam(value = "orderNo") String orderNo,
                               @RequestParam(value = "repayStatusList", required = false) List<String> repayStatusList,
                               @RequestParam(value = "repayStartTime", required = false) String repayStartTime,
                               @RequestParam(value = "repayEndTime", required = false) String repayEndTime,
                               @RequestParam(value = "pageNum") Integer pageNum,
                               @RequestParam(value = "pageSize") Integer pageSize,
                               @RequestParam(value = "tenantCode") String tenantCode);

    /**
     * 还款交易
     *
     * @param req req
     * @return the repay list
     */
    @PostMapping("/repay/list")
    RepayPageResp getRepayList(@Valid @RequestBody RepayPageReq req);

    /**
     * 还款交易明细
     *
     * @param req req
     * @return the deduct bill list
     */
    @PostMapping("/repay/deductBill")
    DeductBillResp getDeductBill(@Valid @RequestBody DeductBillReq req);

    /**
     * 获取案件信息
     *
     * @param caseInfoReq caseInfoReq
     * @return CaseInfoResp resp
     */
    @PostMapping("/caseInfo/get")
    CaseInfoResp getCaseInfo(@RequestBody CaseInfoReq caseInfoReq);

    /**
     * 获取委外案件信息
     *
     * @param uid        uid
     * @param tenantCode tenantCode
     * @return CaseInfoResp resp
     */
    @GetMapping("/caseInfo/getForOutsource")
    PlcOutsourceCustomerInfoResp getCaseInfoForOutsource(@RequestParam(value = "uid") String uid,
                                                         @RequestParam(value = "tenantCode") String tenantCode);

    /**
     * 文件校验接口
     *
     * @param req req
     * @return BpoFileCheckResp resp
     */
    @PostMapping(value = "/bpo/file/check")
    BpoFileCheckResp checkBpoFile(@RequestBody BpoFileCheckReq req);

    /**
     * 文件上传及跑批确认接口
     *
     * @param req req
     * @return BpoFileUploadResp resp
     */
    @PostMapping(value = "/bpo/file/upload")
    BpoFileUploadResp uploadBpoFile(@RequestBody BpoFileUploadReq req);

    /**
     * 文件列表查询接口
     *
     * @param req req
     * @return BpoFileListResp resp
     */
    @PostMapping("/bpo/file")
    BpoFileListResp getBpoFileList(@RequestBody BpoFileListReq req);

    /**
     * 人工单个用户扣款-前置数据查询
     *
     * @param req req
     * @return DeductSingleManualFrontDataResp resp
     */
    @PostMapping(value = "/deduct/manual/single/front/data")
    DeductSingleManualFrontDataResp getDeductManualSingleFrontData(@RequestBody DeductSingleManualFrontDataReq req);

    /**
     * 人工单个用户扣款-扣款试算
     *
     * @param req req
     * @return DeductSingleManualTrialResp resp
     */
    @PostMapping(value = "/deduct/manual/single/trial")
    DeductSingleManualTrialResp deductTrialBySingleManual(DeductSingleManualTrialReq req);

    /**
     * 人工单个用户扣款-扣款提交
     *
     * @param req req
     * @return DeductSingleManualResp resp
     */
    @PostMapping(value = "/deduct/manual/single")
    DeductSingleManualResp deductBySingleManual(@RequestBody DeductSingleManualReq req);

    /**
     * 扣款查询列表
     *
     * @param req req
     * @return DeductRecordListResp resp
     */
    @PostMapping("/deduct/record/list")
    DeductRecordListResp getDeductRecordList(@RequestBody DeductRecordListReq req);

    /**
     * 扣款结果查询
     *
     * @param req req
     * @return DeductResultResp resp
     */
    @PostMapping("/deduct/result")
    DeductResultResp getDeductResult(@RequestBody DeductResultReq req);

    /**
     * 施压点月度统计信息查询
     *
     * @param type the type
     * @param uid  the uid
     * @return PressingKeyResp pressing key resp
     */
    @GetMapping("/pressingKeyByMonth")
    PressingKeyResp queryPressingKeyMonthSummary(@RequestParam(value = "type") String type,
                                                 @RequestParam(value = "uid") String uid);

    /**
     * 施压点月度统计信息查询
     *
     * @param type          the type
     * @param uid           the uid
     * @param session_year  the session year
     * @param session_month the session month
     * @param pressing_tool the pressing tool
     * @return PressingKeyResp pressing key resp
     */
    @GetMapping("/pressingKeyByDay")
    PressingKeyResp queryPressingKeyDaySummary(@RequestParam(value = "type") String type,
                                                    @RequestParam(value = "uid") String uid,
                                                    @RequestParam(value = "session_year") String session_year,
                                                    @RequestParam(value = "session_month") String session_month,
                                                    @RequestParam(value = "pressing_tool") String pressing_tool);

    /**
     * 获取案件标签信息
     *
     * @param req req
     * @return resp case label
     */
    @GetMapping("/caseInfo/label/get")
    CaseLabelInfoResp getCaseLabel(@SpringQueryMap CaseLabelInfoReq req);

    /**
     * 查询订单
     *
     * @param billInfoReq the bill info req
     * @return bill info
     */
    @PostMapping("/loan/stage/getBillInfo")
    public TnqBillRespFeignV2 getBillInfo(@RequestBody @Valid BillInfoReq billInfoReq);

    /**
     * 查询订单
     *
     * @param billInfoByConditionReq the bill info by condition req
     * @return bill info by condition
     */
    @PostMapping("/loan/getBillInfoByCondition")
    public TnqBillRespFeignV2 getBillInfoByCondition(@RequestBody BillInfoByConditionReq billInfoByConditionReq);

    /**
     * 修复失联接口
     *
     * @param request 修复失联请求
     * @return 修复失联响应
     */
    @PostMapping("/repair/losser")
    public RepairLosserResp repairLosser(@Valid @RequestBody RepairLosserReq request) ;

    /**
     * 获取补全数据接口 - 查询修复结果
     *
     * @param request 查询请求
     * @return 补全数据响应
     */
    @PostMapping("/more/repairResult")
    public RepairResultQueryResp queryRepairResult(@Valid @RequestBody RepairResultQueryReq request);

    /**
     * 失联修复 - 查询虚拟号
     * Step 17-22: 调用平安金服获取中间号接口
     *
     * @param request 包含虚拟Id、外显号码等信息
     * @return 虚拟号响应
     */
    @PostMapping("/lostContactRepair/queryVirtualNumber")
    QueryVirtualNumberResp queryVirtualNumber(@RequestBody QueryVirtualNumberReq request);

}

