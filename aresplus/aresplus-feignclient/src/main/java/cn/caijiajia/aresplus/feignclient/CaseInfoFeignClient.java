package cn.caijiajia.aresplus.feignclient;

import cn.caijiajia.aresplus.domain.vo.QueueNameRuleCodeVo;
import cn.caijiajia.aresplus.domain.vo.QueueRuleCodeVo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.AsyncDataReq;
import cn.caijiajia.aresplus.dto.req.CollectionAchieveListReq;
import cn.caijiajia.aresplus.dto.req.LostContactSubmitRequest;
import cn.caijiajia.aresplus.dto.req.caseinfo.*;
import cn.caijiajia.aresplus.dto.req.deduct.DeductBatchManualFrontDataReq;
import cn.caijiajia.aresplus.dto.req.deduct.DeductBatchManualReq;
import cn.caijiajia.aresplus.dto.req.loan.LoanRequest;
import cn.caijiajia.aresplus.dto.req.med.HistoryMedCaseInfoReq;
import cn.caijiajia.aresplus.dto.req.med.MedCaseInfoCloseReq;
import cn.caijiajia.aresplus.dto.req.med.MedCaseLeaveUpdateReq;
import cn.caijiajia.aresplus.dto.req.med.MedCaseUpdateStatusReq;
import cn.caijiajia.aresplus.dto.req.person.GetPersonalContactsReq;
import cn.caijiajia.aresplus.dto.req.person.PersonalContactRequest;
import cn.caijiajia.aresplus.dto.req.repay.*;
import cn.caijiajia.aresplus.dto.req.synthesize.SynthesizeQueryReq;
import cn.caijiajia.aresplus.dto.resp.*;
import cn.caijiajia.aresplus.dto.resp.caseinfo.*;
import cn.caijiajia.aresplus.dto.resp.deduct.DeductBatchManualFrontDataResp;
import cn.caijiajia.aresplus.dto.resp.deduct.DeductBatchManualResp;
import cn.caijiajia.aresplus.dto.resp.med.HistoryMedCaseInfoResp;
import cn.caijiajia.aresplus.dto.resp.person.AddPersonUploadResp;
import cn.caijiajia.aresplus.dto.resp.repay.*;
import cn.caijiajia.aresplus.dto.resp.synthesize.SynthesizeQueryResp;
import cn.caijiajia.aresplus.dto.vo.loan.LoanVO;
import cn.caijiajia.collectionbase.req.ManualAllotRequest;
import cn.caijiajia.collectionbase.resp.MultiCallPersonalResp;
import cn.caijiajia.collectionbase.resp.PersonalContactsResponse;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * CaseInfoFeignClient
 *
 * @author shijianpeng
 */
@FeignClient(name = "aresplus", path = "/aresplus/case")
public interface CaseInfoFeignClient {

    /**
     * 查询调解个人案件池
     *
     * @param req   req
     * @param token token
     * @return PageResponse<MedPersonalCasePoolResp>
     */
    @ApiOperation(value = "查询调解个人案件池", notes = "查询调解个人案件池")
    @PostMapping(value = "/med/personalCasePool")
    PageResponse<MedPersonalCasePoolResp> queryMedPersonalCasePool(@RequestBody MedPersonalCasePoolReq req,
                                                                   @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 查询调解团队案件池
     *
     * @param req   req
     * @param token token
     * @return PageResponse<MedTeamCasePoolResp>
     */
    @ApiOperation(value = "查询调解团队案件池", notes = "查询调解团队案件池")
    @PostMapping(value = "/med/teamCasePool")
    PageResponse<MedTeamCasePoolResp> queryMedTeamCasePool(@RequestBody MedTeamCasePoolReq req,
                                                           @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 查询调解所有案件池
     *
     * @param req   req
     * @param token token
     * @return PageResponse<MedAllCasePoolResp>
     */
    @ApiOperation(value = "查询调解所有案件池", notes = "查询调解所有案件池")
    @PostMapping(value = "/med/allCasePool")
    PageResponse<MedAllCasePoolResp> queryMedAllCasePool(@RequestBody MedAllCasePoolReq req,
                                                         @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 综合查询
     *
     * @param req req
     * @return PageResponse<SynthesizeQueryResp>
     */
    @ApiModelProperty("综合查询")
    @PostMapping("/synthesize/casePool")
    PageResponse<SynthesizeQueryResp> synthesizeCasePool(@Valid @RequestBody SynthesizeQueryReq req);

    /**
     * 查询调解案件池上一个/下一个客户号
     *
     * @param req   req
     * @param token token
     * @return MedCasePoolNextResp
     */
    @ApiOperation(value = "查询调解案件池上一个/下一个客户号", notes = "查询调解案件池上一个/下一个客户号")
    @PostMapping(value = "/med/pool/next")
    MedCasePoolNextResp queryMedCasePoolNext(@RequestBody MedNextCasePoolReq req,
                                             @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * Calculate real time total overdue amount common result.
     *
     * @param req the req
     * @return the common result
     */
    @ApiOperation(value = "计算实时逾期金额", notes = "计算实时逾期金额")
    @PostMapping(value = "/calculate/realtime/overdueAmount")
    CommonResult<?> calculateRealTimeTotalOverdueAmount(@Valid @RequestBody CaseInfoReq req);

    /**
     * Gets case info record simple.
     *
     * @param req   the req
     * @param token the token
     * @return the case info record simple
     */
    @ApiOperation(value = "获取简单的分案信息", notes = "获取简单的分案信息")
    @PostMapping(value = "/info/record/simple/get")
    Map<String, Object> getCaseInfoRecordSimple(@RequestBody CaseInfoReq req,
                                                @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * Gets in loan list.
     *
     * @param req   the req
     * @param token the token
     * @return the in loan list
     */
    @ApiOperation(value = "订单-入催", notes = "订单-入催")
    @PostMapping(value = "/loan/in/list")
    CommonResult<PageResponse<LoanVO>> getInLoanList(@Valid @RequestBody LoanRequest req,
                                                     @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * Gets all loan list.
     *
     * @param req   the req
     * @param token the token
     * @return the all loan list
     */
    @ApiOperation(value = "订单-全部", notes = "订单-全部")
    @PostMapping(value = "/loan/all/list")
    CommonResult<PageResponse<LoanVO>> getAllLoanList(@Valid @RequestBody LoanRequest req,
                                                      @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * Gets queue name rule code list.
     *
     * @return the queue name rule code list
     */
    @ApiOperation(value = "获取队列名称-规则码映射关系", notes = "获取队列名称-规则码映射关系")
    @PostMapping(value = "/queue/queueName/ruleCode/list")
    CommonResult<List<QueueNameRuleCodeVo>> getQueueNameRuleCodeList();

    /**
     * Gets queue rule code by rule code.
     *
     * @param ruleCode the rule code
     * @return the queue rule code by rule code
     */
    @ApiOperation(value = "根据规则码获取队列信息", notes = "根据规则码获取队列信息")
    @GetMapping(value = "/queue/get")
    QueueRuleCodeVo getQueueRuleCodeByRuleCode(@RequestParam(value = "ruleCode") String ruleCode);

    /**
     * Gets effective name list.
     *
     * @param token the token
     * @return the effective name list
     */
    @ApiOperation(value = "获取有效的客户标签", notes = "获取有效的客户标签")
    @PostMapping(value = "/tag/effective/name/list")
    CommonResult<List<String>> getEffectiveNameList(@RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * Gets personal contacts.
     *
     * @param caseNumber the case number
     * @param needSort   the need sort
     * @param token      the token
     * @return the personal contacts
     */
    @ApiOperation(value = "客户联系人信息查询", notes = "客户联系人信息查询")
    @GetMapping(value = "/personContact/personalContacts")
    public List<PersonalContactsResponse> getPersonalContacts(@RequestParam("caseNumber") String caseNumber,
                                                              @RequestParam(value = "needSort", required = false, defaultValue = "true") Boolean needSort,
                                                              @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 新客户联系人信息查询(策略版)
     * @param req req
     * @return List<PersonalContactsResponse>
     */
    @ApiOperation(value = "新客户联系人信息查询(策略版)", notes = "新客户联系人信息查询(策略版)")
    @PostMapping(value = "/personContact/personalContactsByNumberStrategy")
    public List<PersonalContactsResponse> getPersonalContactsByNumberStrategy(@RequestBody GetPersonalContactsReq req);

    /**
     * 根据caseNumber获取客户联系人信息
     * @param caseNumbers caseNumbers
     * @param roleIds roleIds
     * @param strategy strategy
     * @return List<MultiCallPersonalResp>
     */
    @ApiOperation(value = "根据caseNumber获取客户联系人信息", notes = "根据caseNumber获取客户联系人信息")
    @GetMapping(value = "/personContact/getPersonalList")
    public List<MultiCallPersonalResp> getPersonalList(@RequestParam("caseNumbers") List<String> caseNumbers,
                                                       @RequestParam("roleIds") Set<Long> roleIds,
                                                        @RequestParam("strategy") boolean strategy);
    /**
     * Gets deduct manual batch front data.
     *
     * @param req   the req
     * @param token the token
     * @return the deduct manual batch front data
     */
    @ApiOperation(value = "全量扣款-前置数据查询", notes = "全量扣款-前置数据查询")
    @PostMapping(value = "/deduct/manual/batch/front/data")
    CommonResult<DeductBatchManualFrontDataResp> getDeductManualBatchFrontData(@Valid @RequestBody DeductBatchManualFrontDataReq req,
                                                                               @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * Deduct by batch manual common result.
     *
     * @param req   the req
     * @param token the token
     * @return the common result
     */
    @ApiOperation(value = "全量扣款-全量扣款提交", notes = "全量扣款-全量扣款提交")
    @PostMapping(value = "/deduct/manual/batch")
    CommonResult<DeductBatchManualResp> deductByBatchManual(@Valid @RequestBody DeductBatchManualReq req,
                                                            @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 线下还款预约-银行卡流水查询
     *
     * @param req req
     * @return CommonResult<PageResponse<OfflineRepayChargeListResp>>
     */
    @ApiOperation(value = "线下还款预约-银行卡流水查询", notes = "线下还款预约-银行卡流水查询")
    @PostMapping(value = "/repay/offline/charge/list")
    CommonResult<PageResponse<OfflineRepayChargeListResp>> listOfflineRepayCharge(@Valid @RequestBody OfflineRepayChargeListReq req);

    /**
     * 线下还款预约-预约列表
     *
     * @param req req
     * @return CommonResult<PageResponse<OfflineRepayListResp>>
     */
    @ApiOperation(value = "线下还款预约-预约列表", notes = "线下还款预约-预约列表")
    @PostMapping(value = "/repay/offline/list")
    CommonResult<PageResponse<OfflineRepayListResp>> listOfflineRepay(@Valid @RequestBody OfflineRepayListReq req);

    /**
     * 线下还款预约-明细
     *
     * @param req req
     * @return CommonResult<OfflineRepayGetResp>
     */
    @ApiOperation(value = "线下还款预约-明细", notes = "线下还款预约-明细")
    @PostMapping(value = "/repay/offline/get")
    CommonResult<OfflineRepayGetResp> getOfflineRepay(@Valid @RequestBody OfflineRepayGetReq req);

    /**
     * 线下还款预约-客户信息
     *
     * @param req req
     * @return CommonResult<OfflineRepayOrderGetResp>
     */
    @ApiOperation(value = "线下还款预约-客户信息", notes = "线下还款预约-客户信息")
    @PostMapping(value = "/repay/offline/case/get")
    CommonResult<OfflineRepayCaseGetResp> getOfflineRepayCaseInfo(@Valid @RequestBody OfflineRepayCaseGetReq req);

    /**
     * 线下还款预约-全部待还计划查询接口-订单类
     *
     * @param req req
     * @return CommonResult<OfflineRepayOrderGetResp>
     */
    @ApiOperation(value = "线下还款预约-全部待还计划查询接口-订单类", notes = "线下还款预约-全部待还计划查询接口-订单类")
    @PostMapping(value = "/repay/offline/order/get")
    CommonResult<OfflineRepayOrderGetResp> getOfflineRepayOrder(@Valid @RequestBody OfflineRepayOrderGetReq req);

    /**
     * 线下还款预约-全部待还计划查询接口-账单类
     *
     * @param req req
     * @return CommonResult<OfflineRepayEnjoyGetResp>
     */
    @ApiOperation(value = "线下还款预约-全部待还计划查询接口-账单类", notes = "线下还款预约-全部待还计划查询接口-账单类")
    @PostMapping(value = "/repay/offline/enjoy/get")
    CommonResult<OfflineRepayEnjoyGetResp> getOfflineRepayEnjoy(@Valid @RequestBody OfflineRepayEnjoyGetReq req);

    /**
     * 线下还款预约-全部待还计划查询接口-订单类-试算
     *
     * @param req req
     * @return CommonResult<OfflineRepayOrderTrialResp>
     */
    @ApiOperation(value = "线下还款预约-全部待还计划查询接口-订单类-试算", notes = "线下还款预约-全部待还计划查询接口-订单类-试算")
    @PostMapping(value = "/repay/offline/order/trail")
    CommonResult<OfflineRepayOrderTrialResp> trialOfflineRepayOrder(@Valid @RequestBody OfflineRepayOrderTrialReq req);

    /**
     * 线下还款预约-全部待还计划查询接口-账单类-试算
     *
     * @param req req
     * @return CommonResult<OfflineRepayEnjoyTrialResp>
     */
    @ApiOperation(value = "线下还款预约-全部待还计划查询接口-账单类-试算", notes = "线下还款预约-全部待还计划查询接口-账单类-试算")
    @PostMapping(value = "/repay/offline/enjoy/trail")
    CommonResult<OfflineRepayEnjoyTrialResp> trialOfflineRepayEnjoy(@Valid @RequestBody OfflineRepayEnjoyTrialReq req);

    /**
     * 线下还款预约-订单类-提交[异步]
     *
     * @param req req
     * @return CommonResult<AsyncDataResp>
     */
    @ApiOperation(value = "线下还款预约-订单类-提交[异步]", notes = "线下还款预约-订单类-提交[异步]")
    @PostMapping(value = "/repay/offline/order/apply")
    CommonResult<AsyncDataResp> applyOfflineRepayOrder(@Valid @RequestBody OfflineRepayApplyOrderReq req);

    /**
     * 线下还款预约-账单类-提交[异步]
     *
     * @param req req
     * @return CommonResult<AsyncDataResp>
     */
    @ApiOperation(value = "线下还款预约-账单类-提交[异步]", notes = "线下还款预约-账单类-提交[异步]")
    @PostMapping(value = "/repay/offline/enjoy/apply")
    CommonResult<AsyncDataResp> applyOfflineRepayEnjoy(@Valid @RequestBody OfflineRepayApplyEnjoyReq req);

    /**
     * 线下还款预约-订单类-提交-结果
     *
     * @param req req
     * @return CommonResult<OfflineRepayApplyResultResp>
     */
    @ApiOperation(value = "线下还款预约-订单类-提交-结果", notes = "线下还款预约-订单类-提交-结果")
    @PostMapping(value = "/repay/offline/order/apply/result")
    CommonResult<OfflineRepayApplyResultResp> getOfflineRepayApplyOrderResult(@Valid @RequestBody AsyncDataReq req);

    /**
     * 线下还款预约-账单类-提交-结果
     *
     * @param req req
     * @return CommonResult<OfflineRepayApplyResultResp>
     */
    @ApiOperation(value = "线下还款预约-账单类-提交-结果", notes = "线下还款预约-账单类-提交-结果")
    @PostMapping(value = "/repay/offline/enjoy/apply/result")
    CommonResult<OfflineRepayApplyResultResp> getOfflineRepayApplyEnjoyResult(@Valid @RequestBody AsyncDataReq req);

    /**
     * 线下还款预约-置为失效
     *
     * @param req req
     * @return CommonResult<OfflineRepayCancelResp>
     */
    @ApiOperation(value = "线下还款预约-置为失效", notes = "线下还款预约-置为失效")
    @PostMapping(value = "/repay/offline/cancel")
    CommonResult<OfflineRepayCancelResp> cancelOfflineRepay(@Valid @RequestBody OfflineRepayCancelReq req);

    /**
     * Tel and Med manual allot.
     *
     * @param request the request
     * @param token   the token
     */
    @ApiOperation(value = "电催或调解作业分案", notes = "电催的主催和协催分案/调解作业协催分案")
    @PostMapping("/tel/manualAllot")
    void telManualAllot(@RequestBody @Valid ManualAllotRequest request, @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 新增联系人-申请文件上传
     * @param file MultipartFile
     * @param category category
     * @param token token
     * @return AddPersonUploadResp
     */
    @ApiOperation("新增联系人-申请文件上传")
    @PostMapping(value = "/personContact/uploadFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    AddPersonUploadResp uploadAddPersonContact(@RequestPart("file") MultipartFile file,
                                                 @RequestParam("category") String category,
                                                 @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 新增联系人申请
     * @param req PersonalContactRequest
     * @param token token
     * @return Map<String, Object>
     */
    @ApiOperation("新增联系人申请")
    @PostMapping("/personContact/addPersonalContact")
    Map<String, Object> addPersonalContact(@RequestBody PersonalContactRequest req,
                                                                  @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 关联案件列表
     * @param req HistoryMedCaseInfoReq
     * @return PageResponse<HistoryMedCaseInfoResp>
     */
    @ApiOperation(value = "关联案件列表", notes = "关联案件列表")
    @PostMapping("med/relationCaseList")
    PageResponse<HistoryMedCaseInfoResp> relationCaseList(@RequestBody @Valid HistoryMedCaseInfoReq req);

    /**
     *调解案件结案
     * @param req MedCaseInfoCloseReq
     * @param token token
     */
    @ApiOperation(value = "调解案件结案", notes = "调解案件结案")
    @PostMapping("/med/caseClose")
    void medCaseClose(@RequestBody @Valid MedCaseInfoCloseReq req, @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     *调解案件更新状态
     * @param req MedCaseUpdateStatusReq
     * @return Boolean
     */
    @ApiOperation(value = "调解案件更新状态", notes = "调解案件更新状态")
    @PostMapping("/med/caseUpDateStatus")
    Boolean medCaseUpDateStatus(@RequestBody @Valid MedCaseUpdateStatusReq req);

    /**
     * 调解案件留案更新
     *
     * @param req req
     */
    @ApiOperation(value = "调解案件留案更新", notes = "调解案件留案更新")
    @PostMapping("/med/leave/update")
    void medCaseLeaveUpdate(@RequestBody @Valid MedCaseLeaveUpdateReq req);

    /**
     * 同屏辅助权限校验
     *
     * @param req req
     * @return CaseScreenAssistAuthResp
     */
    @ApiOperation(value = "同屏辅助权限校验", notes = "同屏辅助权限校验")
    @PostMapping(value = "/screen/assist/auth")
    CaseScreenAssistAuthResp authScreenAssist(@Valid @RequestBody CaseScreenAssistAuthReq req);

    /**
     * 记录同屏辅助流水
     *
     * @param req req
     * @return CaseScreenAssistCreateResp
     */
    @ApiOperation(value = "记录同屏辅助流水", notes = "记录同屏辅助流水")
    @PostMapping(value = "/screen/assist/record/create")
    CaseScreenAssistCreateResp createScreenAssistRecord(@Valid @RequestBody CaseScreenAssistCreateReq req);

    /**
     * callId下同屏辅助流水校验
     *
     * @param req req
     * @return CaseScreenAssistCallIdCheckResp
     */
    @ApiOperation(value = "callId下同屏辅助流水校验", notes = "callId下同屏辅助流水校验")
    @PostMapping(value = "/screen/assist/record/callId/check")
    CaseScreenAssistCallIdCheckResp checkCallIdHasScreenAssist(@Valid @RequestBody CaseScreenAssistCallIdCheckReq req);

    /**
     * 同屏辅助流水列表
     *
     * @param req req
     * @return PageResponse<CaseScreenAssistRecordListResp>
     */
    @ApiOperation(value = "同屏辅助流水列表", notes = "同屏辅助流水列表")
    @PostMapping(value = "/screen/assist/record/list")
    PageResponse<CaseScreenAssistRecordListResp> listScreenAssistRecord(@Valid @RequestBody CaseScreenAssistRecordListReq req);

    /**
     * 计算是否催收达成
     * @param caseNumber caseNumber
     */
    @ApiOperation(value = "计算是否催收达成", notes = "计算是否催收达成")
    @GetMapping(value = "/calculate/collection/achieve")
    void calculateCollectionAchieve(@RequestParam(value = "caseNumber") String caseNumber);

    /**
     * 计算是否催收达成
     * @param req req
     */
    @ApiOperation(value = "批量计算是否催收达成", notes = "批量计算是否催收达成")
    @PostMapping(value = "/calculate/collection/achieve/list")
    void calculateCollectionAchieve(@RequestBody @Valid CollectionAchieveListReq req);

    /**
     * 协商还款自动计算信息查询接口
     *
     * @param req req
     * @return CommonResult<ConsultRepaymentAutoCalculateResp>
     */
    @PostMapping("/consult/repayment/autoCalculate")
    @ApiOperation("协商还款自动计算信息查询接口")
    CommonResult<ConsultRepaymentAutoCalculateResp> calculateConsultRepayment(@Valid @RequestBody ConsultRepaymentAutoCalculateReq req);

    /**
     * 协商还款新增
     *
     * @param req req
     * @return CommonResult<ConsultRepaymentAddResp
     */
    @ApiOperation("协商还款新增")
    @PostMapping("/consult/repayment/add")
    CommonResult<ConsultRepaymentAddResp> addConsultRepayment(@Valid @RequestBody ConsultRepaymentAddReq req);

    /**
     * 协商还款更新
     *
     * @param req req
     * @return CommonResult<ConsultRepaymentUpdateResp>
     */
    @ApiOperation("协商还款更新")
    @PostMapping("/consult/repayment/update")
    CommonResult<ConsultRepaymentUpdateResp> updateConsultRepayment(@Valid @RequestBody ConsultRepaymentUpdateReq req);

    /**
     * 协商还款列表查询
     *
     * @param req req
     * @return CommonResult<PageResponse < ConsultRepaymentListResp>>
     */
    @ApiOperation("协商还款列表查询")
    @PostMapping("/consult/repayment/list")
    CommonResult<PageResponse<ConsultRepaymentListResp>> listConsultRepayment(@Valid @RequestBody ConsultRepaymentListReq req);

    /**
     * 协商还款详情查询
     *
     * @param req req
     * @return CommonResult<ConsultRepaymentGetResp>
     */
    @ApiOperation("协商还款详情")
    @PostMapping("/consult/repayment/get")
    CommonResult<ConsultRepaymentGetResp> getConsultRepayment(@Valid @RequestBody ConsultRepaymentGetReq req);

    /**
     * 新增案件黑名单
     *
     * @param req req
     * @return CommonResult<BlackCaseAddResp>
     */
    @ApiOperation("新增案件黑名单")
    @PostMapping("/black/add")
    CommonResult<BlackCaseAddResp> addBlackCase(@Valid @RequestBody BlackCaseAddReq req);

    /**
     * 删除案件黑名单
     *
     * @param req req
     * @return CommonResult<BlackCaseDelResp>
     */
    @ApiOperation("删除案件黑名单")
    @PostMapping("/black/del")
    CommonResult<BlackCaseDelResp> delBlackCase(@Valid @RequestBody BlackCaseDelReq req);

    /**
     * 检查案件黑名单
     *
     * @param req req
     * @return CommonResult<BlackCaseCheckResp>
     */
    @ApiOperation("检查案件黑名单")
    @PostMapping("/black/check")
    CommonResult<BlackCaseCheckResp> checkBlackCase(@Valid @RequestBody BlackCaseCheckReq req);

    /**
     * 人工发起失联修复报送
     *
     * @param request 报送请求
     * @return 报送响应
     */
    @ApiOperation("人工发起失联修复报送")
    @PostMapping("/lostContact/submit")
    CommonResult<LostContactSubmitResponse> submitLostContact(@Valid @RequestBody LostContactSubmitRequest request);

}
