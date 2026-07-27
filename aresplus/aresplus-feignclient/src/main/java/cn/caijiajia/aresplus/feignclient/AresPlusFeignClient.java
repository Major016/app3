package cn.caijiajia.aresplus.feignclient;

import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.dto.model.UserSchedulingExcelModel;
import cn.caijiajia.aresplus.dto.req.agentinfo.*;
import cn.caijiajia.aresplus.dto.req.approval.*;
import cn.caijiajia.aresplus.dto.req.call.FollowupRecordReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.*;
import cn.caijiajia.aresplus.dto.req.login.PasswdAttemptValidReq;
import cn.caijiajia.aresplus.dto.req.notary.*;
import cn.caijiajia.aresplus.dto.req.outsource.*;
import cn.caijiajia.aresplus.dto.req.personmgm.BatchStopReq;
import cn.caijiajia.aresplus.dto.req.personmgm.PersonManagementTaskCreateRequest;
import cn.caijiajia.aresplus.dto.req.personmgm.RuleConfigReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeAddReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeGetReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeListReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeUpdateReq;
import cn.caijiajia.aresplus.dto.req.sms.QuerySmsRecordRequest;
import cn.caijiajia.aresplus.dto.req.sms.SendFlashLetterRequest;
import cn.caijiajia.aresplus.dto.req.sms.SendSmsRequest;
import cn.caijiajia.aresplus.dto.req.synthesize.CaseTurnRecordQueryRequest;
import cn.caijiajia.aresplus.dto.req.synthesize.InBoundQueryRequest;
import cn.caijiajia.aresplus.dto.req.system.UserModifyRequest;
import cn.caijiajia.aresplus.dto.req.system.UserRequest;
import cn.caijiajia.aresplus.dto.req.user.BatchUpdateUserRequest;
import cn.caijiajia.aresplus.dto.req.valid.ValidCodeReq;
import cn.caijiajia.aresplus.dto.req.workOrder.*;
import cn.caijiajia.aresplus.dto.req.workbech.RiskAdjustAmountRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.approval.*;
import cn.caijiajia.aresplus.dto.resp.call.FollowupQueryResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.CaseTurnHistoryResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelAllCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelPersonalCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelTeamCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.login.SysLoginValidResp;
import cn.caijiajia.aresplus.dto.resp.notary.*;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyIdResp;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import cn.caijiajia.aresplus.dto.resp.outsource.OutsourceCaseInfoResponse;
import cn.caijiajia.aresplus.dto.resp.outsource.OutsourcingRecordsResponse;
import cn.caijiajia.aresplus.dto.resp.personmgm.RuleConfigResponse;
import cn.caijiajia.aresplus.dto.resp.personmgm.RuleTaskResponse;
import cn.caijiajia.aresplus.dto.resp.role.RoleModel;
import cn.caijiajia.aresplus.dto.resp.rule.RuleCodeResponse;
import cn.caijiajia.aresplus.dto.resp.sms.QuerySmsRecordResp;
import cn.caijiajia.aresplus.dto.resp.synthesize.CaseTurnQueryResponse;
import cn.caijiajia.aresplus.dto.resp.synthesize.InBoundQueryResponse;
import cn.caijiajia.aresplus.dto.resp.valid.ValidCodeGenerateResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.TransferUserQueryResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderCreateResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderEnumResp;
import cn.caijiajia.aresplus.dto.resp.workOrder.WorkOrderQueryWorkOrderResp;
import cn.caijiajia.aresplus.dto.resp.workbech.RiskAdjustAmountFieldConfigResponse;
import cn.caijiajia.aresplus.dto.resp.workbech.RiskAdjustAmountListResponse;
import cn.caijiajia.aresplus.dto.vo.rule.AssistRuleCodeListVo;
import cn.caijiajia.aresplus.dto.vo.rule.AssistRuleCodeVo;
import cn.caijiajia.aresplus.dto.vo.workOrder.*;
import cn.caijiajia.collectionbase.req.GetAllUsersRequest;
import cn.caijiajia.collectionbase.req.ManualAllotRequest;
import cn.caijiajia.collectionbase.resp.GetAllUsersResponse;
import com.github.pagehelper.PageInfo;
import feign.Response;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * Aresplus
 *
 * @author shijianpeng
 */
@FeignClient(name = "aresplus", path = "/aresplus")
public interface AresPlusFeignClient {

    /**
     * 查询所有案件池
     * @param telAllCasePoolRequest 请求参数
     * @param token token
     * @return PageInfo<TelAllCasePoolResponse>
     */
    @ApiOperation(value = "查询所有案件池", notes = "查询所有案件信息")
    @PostMapping(value = "/api/telCaseManageController/queryAllCaseInfo")
    PageInfo<TelAllCasePoolResponse> queryAllCaseInfo(@RequestBody TelAllCasePoolRequestBase telAllCasePoolRequest,
                                                      @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 新查询团队案件池
     * @param telTeamCasePoolRequest 请求参数
     * @return PageInfo<TelTeamCasePoolResponse>
     */
    @ApiOperation(value = "新查询团队案件池", notes = "新查询团队案件信息")
    @PostMapping(value = "/api/telCaseManageController/newQueryTeamCaseInfo")
    PageInfo<TelTeamCasePoolResponse> queryTeamCaseInfo(@RequestBody TelTeamCasePoolRequestBase telTeamCasePoolRequest);

    /**
     * 新查询个人案件池信息
     * @param telPersonalCasePoolRequest 请求参数
     * @return PageInfo<TelPersonalCasePoolResponse>
     */
    @ApiOperation(value = "新查询个人案件池信息", notes = "新查询个人案件池信息")
    @PostMapping(value = "/api/telCaseManageController/newQueryPersonalCaseInfo")
    PageInfo<TelPersonalCasePoolResponse> queryPersonalCaseInfo(@RequestBody TelPersonalCasePoolRequestBase telPersonalCasePoolRequest);

    /**
     * 新下一个客户号
     * @param telNextCasePoolRequestBase 请求参数
     * @return Map<String, Object>
     */
    @ApiOperation(value = "新下一个客户号", notes = "新下一个客户号")
    @PostMapping(value = "/api/telCaseManageController/newQueryNextCaseInfo")
    Map<String, Object> queryNextCaseInfo(@RequestBody TelNextCasePoolRequestBase telNextCasePoolRequestBase);

    /**
     * 查询团队案件池
     * @param telTeamCasePoolRequest 请求参数
     * @param token token
     * @return PageInfo<TelTeamCasePoolResponse>
     */
    @ApiOperation(value = "查询团队案件池", notes = "查询团队案件信息")
    @PostMapping(value = "/api/telCaseManageController/queryTeamCaseInfo")
    PageInfo<TelTeamCasePoolResponse> queryTeamCaseInfo(@RequestBody TelTeamCasePoolRequestBase telTeamCasePoolRequest,
                                                        @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 查询个人案件池信息
     * @param telPersonalCasePoolRequest 请求参数
     * @param token token
     * @return PageInfo<TelPersonalCasePoolResponse>
     */
    @ApiOperation(value = "查询个人案件池信息", notes = "查询个人案件池信息")
    @PostMapping(value = "/api/telCaseManageController/queryPersonalCaseInfo")
    PageInfo<TelPersonalCasePoolResponse> queryPersonalCaseInfo(@RequestBody TelPersonalCasePoolRequestBase telPersonalCasePoolRequest,
                                                                @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 下一个客户号
     * @param telNextCasePoolRequestBase 请求参数
     * @param token token
     * @return Map<String, Object>
     */
    @ApiOperation(value = "下一个客户号", notes = "下一个客户号")
    @PostMapping(value = "/api/telCaseManageController/queryNextCaseInfo")
    Map<String, Object> queryNextCaseInfo(@RequestBody TelNextCasePoolRequestBase telNextCasePoolRequestBase,
                                          @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 委外催收下一个客户号
     * @param baseOutSourceCasePoolRequest 请求参数
     * @param token token
     * @return Map<String, Object>
     */
    @ApiOperation(value = "委外催收下一个客户号", notes = "下一个客户号")
    @PostMapping(value = "/api/outSourceCase/queryNextCaseInfo")
    Map<String, Object> queryNextCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest,
                                          @RequestHeader(Constants.X_USER_TOKEN) String token);


    /**
     * 查询委外个人案件池信息
     * @param baseOutSourceCasePoolRequest 请求参数
     * @param token token
     * @return PageInfo<OutsourceCaseInfoResponse>
     */
    @ApiOperation(value = "查询委外个人案件池信息", notes = "查询个人案件池信息")
    @PostMapping(value = "/api/outSourceCase/queryPersonalCaseInfo")
    PageInfo<OutsourceCaseInfoResponse> queryPersonalCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest,
                                                              @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 查询委外所有案件池
     * @param baseOutSourceCasePoolRequest 请求参数
     * @param token token
     * @return PageInfo<OutsourceCaseInfoResponse>
     */
    @ApiOperation(value = "查询委外所有案件池", notes = "查询所有案件信息")
    @PostMapping(value = "/api/outSourceCase/queryAllCaseInfo")
    PageInfo<OutsourceCaseInfoResponse> queryAllCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest,
                                                         @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 查询委外团队案件池
     * @param baseOutSourceCasePoolRequest 请求参数
     * @param token token
     * @return PageInfo<OutsourceCaseInfoResponse>
     */
    @ApiOperation(value = "查询委外团队案件池", notes = "查询团队案件信息")
    @PostMapping(value = "/api/outSourceCase/queryTeamCaseInfo")
    PageInfo<OutsourceCaseInfoResponse> queryTeamCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest,
                                                          @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 新委外催收下一个客户号
     * @param baseOutSourceCasePoolRequest 请求参数
     * @return Map<String, Object>
     */
    @ApiOperation(value = "新委外催收下一个客户号", notes = "新下一个客户号")
    @PostMapping(value = "/api/outSourceCase/newQueryNextCaseInfo")
    Map<String, Object> queryNextCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest);

    /**
     * 新查询委外个人案件池信息
     * @param baseOutSourceCasePoolRequest 请求参数
     * @return PageInfo<OutsourceCaseInfoResponse>
     */
    @ApiOperation(value = "新查询委外个人案件池信息", notes = "新查询个人案件池信息")
    @PostMapping(value = "/api/outSourceCase/newQueryPersonalCaseInfo")
    PageInfo<OutsourceCaseInfoResponse> queryPersonalCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest);

    /**
     * 新查询委外团队案件池
     * @param baseOutSourceCasePoolRequest 请求参数
     * @return PageInfo<OutsourceCaseInfoResponse>
     */
    @ApiOperation(value = "新查询委外团队案件池", notes = "新查询团队案件信息")
    @PostMapping(value = "/api/outSourceCase/newQueryTeamCaseInfo")
    PageInfo<OutsourceCaseInfoResponse> queryTeamCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest);

    /**
     * 风险调额信息搜索项数据获取
     *
     * @param token token
     * @return RiskAdjustAmountFieldConfigResponse
     */
    @ApiOperation(value = "风险调额信息搜索项数据获取", notes = "风险调额信息搜索项数据获取")
    @GetMapping("/api/workbench/risk/adjustment/field/config")
    RiskAdjustAmountFieldConfigResponse getRiskAdjustmentFieldConfig(@RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 风险调额信息数据获取
     *
     * @param request request
     * @param token   token
     * @return PageData<RiskAdjustAmountListResponse>
     */
    @ApiOperation(value = "风险调额信息数据获取", notes = "风险调额信息数据获取")
    @PostMapping("/api/workbench/risk/adjustment/list")
    PageResponse<RiskAdjustAmountListResponse> getRiskAdjustmentList(@Valid @RequestBody RiskAdjustAmountRequest request,
                                                                     @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 保存规则配置
     *
     * @param req   req
     * @param tok   tok
     * @return ResponseEntity<Object>
     */
    @ApiOperation(value = "保存规则配置", notes = "保存规则配置项")
    @PostMapping(value = "/api/peopleManage/ruleConfig/save")
    ResponseEntity<Object> saveRuleConfig(@RequestBody RuleConfigReq req, @RequestHeader(Constants.X_USER_TOKEN) String tok);

    /**
     * 查询规则配置
     * @param page                  page
     * @param size                  size
     * @param ruleName              ruleName
     * @param adjustType            adjustType
     * @param status                status
     * @param bpmSecondCategory     bpmSecondCategory
     * @param bpmThirdCategory      bpmThirdCategory
     * @return ResponseEntity<PageInfo<RuleConfigResponse>>
     */
    @ApiOperation(value = "查询规则配置", notes = "查询规则配置项")
    @GetMapping(value = "/api/peopleManage/ruleConfig/query")
    ResponseEntity<PageInfo<RuleConfigResponse>> queryRuleConfig(@RequestParam(value = "page", required = true) int page,
                                                             @RequestParam(value = "size", required = true) int size,
                                                             @RequestParam(value = "ruleName", required = false, defaultValue = "") String ruleName,
                                                             @RequestParam(value = "ruleConfigType", required = false, defaultValue = "") String adjustType,
                                                             @RequestParam(value = "status", required = false, defaultValue = "") String status,
                                                             @RequestParam(value = "bpmSecondCategory", required = false, defaultValue = "") String bpmSecondCategory,
                                                             @RequestParam(value = "bpmThirdCategory", required = false, defaultValue = "") String bpmThirdCategory);

    @ApiOperation(value = "编辑规则配置", notes = "编辑规则配置项")
    @PostMapping(value = "/api/peopleManage/ruleConfig/update")
    ResponseEntity<Object> updateRuleConfig(@RequestBody RuleConfigReq req, @RequestHeader(Constants.X_USER_TOKEN) String tok);

    @ApiOperation(value = "批量停用规则配置", notes = "批量停用规则配置项")
    @PostMapping(value = "/api/peopleManage/ruleConfig/batchStop")
    ResponseEntity<Object> batchStopRuleConfig(@RequestBody BatchStopReq batchStopReq, @RequestHeader(Constants.X_USER_TOKEN) String tok);

    @ApiOperation(value = "复制规则配置", notes = "复制规则配置")
    @GetMapping(value = "/api/peopleManage/ruleConfig/copy")
    ResponseEntity<RuleConfigResponse> copyRuleConfig(@RequestParam("ruleConfigId") Long ruleConfigId);

    @ApiOperation(value = "文件校验", notes = "上传文件校验")
    @PostMapping(value = "/api/peopleManage/ruleConfig/checkSchedulingTemplate",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<Map<String, Object>> checkSchedulingTemplate(@RequestPart(value = "file") MultipartFile multipartFile,
                                                                @RequestParam(value = "itemCode") String itemCode,
                                                                @RequestParam(value = "primaryUserIds", required = false) List<String> primaryUserIds,
                                                                @RequestParam(value = "replaceUserIds", required = false) List<String> replaceUserIds,
                                                                @RequestParam(value = "configId", required = false) Long configId,
                                                                @RequestHeader(Constants.X_USER_TOKEN) String tok);

    @ApiOperation(value = "查询所有的角色信息", notes = "查询所有的角色信息")
    @GetMapping(value = "/api/roleController/getAllRoles")
    ResponseEntity<List<RoleModel>> getAllRoles(@RequestHeader(Constants.X_USER_TOKEN) String tok);

    @ApiOperation(value = "查询所有规则码", notes = "试跑规则码查询")
    @GetMapping(value = "/api/ruleController/getEnableRule")
    ResponseEntity<List<RuleCodeResponse>> getAllRuleCodes(@RequestHeader(Constants.X_USER_TOKEN) String tok) ;

    /**
     * 协催规则码列表查询
     *
     * @param req   req
     * @return CommonResult<PageResponse<AssistRuleCodeListVo>>
     */
    @ApiOperation(value = "协催规则码列表查询", notes = "协催规则码列表查询")
    @PostMapping(value = "/api/ruleController/assistRuleCode/list")
    CommonResult<PageResponse<AssistRuleCodeListVo>> listAssistRuleCode(@Valid @RequestBody AssistRuleCodeListReq req);

    /**
     * 新增协催规则码
     *
     * @param req   req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "新增协催规则码", notes = "新增协催规则码")
    @PostMapping(value = "/api/ruleController/assistRuleCode/add")
    CommonResult<?> addAssistRuleCode(@Valid @RequestBody AssistRuleCodeAddReq req);

    /**
     * 更新协催规则码
     *
     * @param req   req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "更新协催规则码", notes = "更新协催规则码")
    @PostMapping(value = "/api/ruleController/assistRuleCode/update")
    CommonResult<?> updateAssistRuleCode(@Valid @RequestBody AssistRuleCodeUpdateReq req);


    /**
     * 协催规则码详情
     *
     * @param req   req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "协催规则码详情", notes = "协催规则码详情")
    @PostMapping(value = "/api/ruleController/assistRuleCode/get")
    CommonResult<AssistRuleCodeVo> getAssistRuleCode(@Valid @RequestBody AssistRuleCodeGetReq req);

    @ApiOperation(value = "规则调用任务创建接口", notes = "规则调用任务创建接口")
    @PostMapping(value = "/api/peopleManage/taskInfo/create")
    CommonResult personManagementTaskCreate(@Valid @RequestBody PersonManagementTaskCreateRequest personManagementTaskCreateRequest,@RequestHeader(Constants.X_USER_TOKEN) String tok);

    @PostMapping("/api/synthesize/inboundQuery")
    @ApiModelProperty("inbound查询")
    public PageResponse<InBoundQueryResponse> inboundQuery(@RequestBody InBoundQueryRequest inBoundQueryRequest,
                                                           @RequestHeader(Constants.X_USER_TOKEN) String token);



    @PostMapping("/api/userAgentInfo/getAllUserList")
    @ApiModelProperty("列表查询")
    public CommonResult getAllUserList(@RequestBody GetAllUserListRequest req);

    @PostMapping("/api/userAgentInfo/batchAllocation")
    @ApiModelProperty("批量分配")
    public CommonResult batchAllocation(@RequestBody BatchAllocationRequest req, @RequestHeader(Constants.X_USER_TOKEN) String token);

    @PostMapping("/api/userAgentInfo/batchRemove")
    @ApiModelProperty("批量移除")
    public CommonResult batchRemove(@RequestBody BatchRemoveRequest req, @RequestHeader(Constants.X_USER_TOKEN) String token);

    @PostMapping("/api/userAgentInfo/allocation")
    @ApiModelProperty("分配")
    public CommonResult allocation(@RequestBody AllocationRequest req, @RequestHeader(Constants.X_USER_TOKEN) String token);

    @PostMapping("/api/userAgentInfo/remove")
    @ApiModelProperty("移除")
    public CommonResult remove(@RequestBody RemoveRequest req, @RequestHeader(Constants.X_USER_TOKEN) String token);

    @GetMapping(value = "/api/peopleManage/ruleConfig/downloadSchedulingTemplate")
    @ApiOperation(value = "班表调整文件下载", notes = "班表调整文件下载")
    @ResponseBody
    public String downloadSchedulingTemplate(@RequestParam(value = "itemCode") String itemCode);

    @ApiOperation(value = "变更任务信息查看", notes = "变更任务信息查看")
    @GetMapping(value = "/api/peopleManage/taskInfo/query")
    public ResponseEntity<PageInfo<RuleTaskResponse>> queryRuleTask(@RequestParam(required = true, value = "page") Integer page,
                                                                    @RequestParam(required = true, value = "size") Integer size,
                                                                    @RequestParam(required = false, value = "bpmOrderNo") String bpmOrderNo,
                                                                    @RequestParam(required = false, value = "bpmStatus") String bpmStatus,
                                                                    @RequestParam(required = false, value = "createdBy") String createdBy,
                                                                    @RequestParam(required = false, value = "startingTime") String startingTime,
                                                                    @RequestParam(required = false, value = "endingTime") String endingTime,
                                                                    @RequestParam(required = false, value = "startEffectiveTime") String startEffectiveTime,
                                                                    @RequestParam(required = false, value = "endEffectiveTime") String endEffectiveTime,
                                                                    @RequestParam(required = false, value = "ruleName") String ruleName,
                                                                    @RequestParam(required = false, value = "mainRuleCategory") String mainRuleCategory,
                                                                    @RequestParam(required = false, value = "subRuleCategory") String subRuleCategory,
                                                                    @RequestParam(required = false, value = "ruleConfigType") String ruleConfigType,
                                                                    @RequestParam(required = false, value = "executionState") String executionState,
                                                                    @RequestParam(required = false, value = "taskId") Long taskId);


    @ApiOperation(value = "中止任务执行", notes = "中止任务执行")
    @PostMapping(value = "/api/peopleManage/taskInfo/suspend")
    public ResponseEntity<Object> stopTask(@RequestParam(required = true, value = "taskIds") List<Long> taskIds,
                                           @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation(value = "查看任务执行明细", notes = "查看任务执行明细")
    @GetMapping(value = "/api/peopleManage/taskInfo/detail")
    public ResponseEntity<Object> queryTaskDetails(@RequestParam(required = true, value = "taskId") Long taskId);

    @ApiOperation(value = "查看上传Excel文件", notes = "查看上传Excel文件")
    @GetMapping(value = "/api/peopleManage/taskInfo/file")
    public String getUploadFile(@RequestParam(required = true, value = "taskId") Long taskId,
                                @RequestParam(required = true, value = "itemCode") String itemCode);

    @ApiOperation(value = "获取班表信息", notes = "获取班表信息")
    @GetMapping(value = "/api/peopleManage/ruleConfig/queryPersonExcelModel")
    public List<UserSchedulingExcelModel> getPersonExcelModel(@RequestParam("bucketName") String bucketName,
                                                              @RequestParam("folder") String folder,
                                                              @RequestParam("fileName") String fileName);

    @ApiOperation(value = "获取排班信息", notes = "获取排班信息")
    @GetMapping(value = "/api/peopleManage/ruleConfig/queryScheduleExcelModel")
    public List<PersonSchedulingExcelModel> getScheduleExcelModel(@RequestParam("bucketName") String bucketName,
                                                                  @RequestParam("folder") String folder,
                                                                  @RequestParam("fileName") String fileName,
                                                                  @RequestParam("itemCode") String itemCode) ;

    @ApiOperation(value = "查询可以发起诉讼的订单", notes = "查询可以发起诉讼的订单")
    @PostMapping(value = "/api/notary/manage/queryNotaryList")
    public PageResponse reconContract(@RequestBody QueryNotaryListRequest queryNotaryListRequest);

    @ApiOperation(value = "赋强公证签署进展", notes = "赋强公证签署进展")
    @GetMapping(value = "/api/notary/manage/queryNotaryStatus")
    public CommonResult queryContractByOrderNo(@RequestParam(value = "businessNo", required = true) String businessNo);



    @ApiOperation(value = "发短信", notes = "发短信")
    @PostMapping(value = "/api/notary/manage/sendSms")
    public CommonResult sendSms(@RequestBody SendSmsReq req, @RequestHeader(Constants.X_USER_TOKEN) String token);


    @ApiOperation(value = "还款信息查询", notes = "还款信息查询")
    @GetMapping(value = "/api/notary/manage/queryRepayInfoList")
    public PageResponse queryRepayInfoList(@RequestParam(value = "businessNo", required = true) String businessNo,
                                                      @RequestParam(value = "page", required = true) Integer page,
                                                      @RequestParam(value = "size", required = true) Integer size,
                                                      @RequestHeader(Constants.X_USER_TOKEN) String token);


    @ApiOperation(value = "诉讼文件信息查询", notes = "诉讼文件信息查询")
    @GetMapping(value = "/api/notary/manage/queryFileInfoList")
    public CommonResult queryFileInfoList(@RequestParam(value = "businessNo", required = true) String businessNo);


    @ApiOperation(value = "诉讼文件信息查询", notes = "诉讼文件信息查询")
    @GetMapping(value = "/api/notary/manage/queryFileInfo")
    public Response queryFileInfo(@RequestParam(value = "id", required = true) Long id);

    @ApiOperation(value = "诉讼文件信息查询", notes = "诉讼文件信息查询")
    @PostMapping(value = "/api/notary/manage/queryFileInfoByAudit")
    public Response queryFileInfoByAudit(@RequestBody NotaryFileInfoReq req);

    @ApiOperation(value = "补充材料上传", notes = "补充材料上传")
    @PostMapping(value = "/api/notary/manage/replenishFileInfo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CommonResult replenishFileInfo(@RequestPart("file") MultipartFile file, @RequestParam("businessNo") String businessNo, @RequestHeader(Constants.X_USER_TOKEN) String token);


    @ApiOperation(value = "还款计划查询", notes = "还款计划查询")
    @GetMapping(value = "/api/notary/manage/queryRepayPlan")
    public CommonResult queryRepayPlan(@RequestParam("businessNo") String businessNo, @RequestParam("orderNo") String orderNo);


    @ApiOperation(value = "速猿-借据还款状态查询", notes = "速猿-借据还款状态查询")
    @PostMapping(value = "/api/notary/manage/queryRepayInfo")
    public QueryRepayInfoResponse queryRepayInfo(@RequestBody RepayInfoRequest req);

    @ApiOperation(value = "查询可以发起诉讼的订单", notes = "查询可以发起诉讼的订单")
    @GetMapping(value = "/api/notary/apply/queryOrderInfoByCaseNumber")
    public List<NotaryOrderInfoResponse> queryNotaryByCaseNumber(@RequestParam(value = "caseNumber", required = true) String caseNumber);


    @ApiOperation(value = "根据订单查询协议", notes = "根据订单查询协议")
    @GetMapping(value = "/api/notary/apply/queryContractByOrderNo")
    public List<NotaryContractResponse> queryContractByOrderNo(@RequestParam(value = "orderNo", required = true) String orderNo,
                                                               @RequestParam(value = "uid", required = true) String uid,
                                                               @RequestParam(value = "businessMode", required = true) String businessMode);

    @ApiOperation(value = "根据协议号对账", notes = "根据协议号对账")
    @PostMapping(value = "/api/notary/apply/reconContract")
    public ReconContractResponse reconContract(@RequestBody ReconContractRequest reconContractRequest);

    @ApiOperation(value = "生成还款计划", notes = "生成还款计划")
    @PostMapping(value = "/api/notary/apply/createRepayPlant")
    public List<RepayPlantResponse> createRepayPlant(@RequestBody RepayPlantRequest repayPlantRequest);

    @ApiOperation(value = "诉讼申请", notes = "诉讼申请")
    @PostMapping(value = "/api/notary/apply/apply")
    public CommonResult apply(@RequestBody NotaryApplyRequest notaryApplyRequest);

    @ApiOperation(value = "获取本金余额", notes = "获取本金余额")
    @GetMapping(value = "/api/notary/execute/queryOverdueAmount")
    public NotaryOverdueAmountResponse queryOverdueAmount(@RequestParam(value = "businessNo", required = true) String businessNo,@RequestParam(value = "isExecute", required = false) String isExecute);

    @ApiOperation(value = "诉讼执行", notes = "诉讼执行")
    @PostMapping(value = "/api/notary/execute/execute")
    public CommonResult execute(@RequestBody NotaryExecuteApiReq notaryExecuteApiReq);



    @PostMapping(value = "/api/peopleManage/taskInfo/attachment/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation(value = "上传附件", notes = "上传附件")
    public CommonResult uploadAttachment(@RequestPart(value = "file") MultipartFile multipartFile);


    /**
     *
     * @param currentPage
     * @param pageSize
     * @param collectionStartAt
     * @param collectionEndAt
     * @param custNo
     * @param collectionStatus
     * @param collectionType
     * @param contactsName
     * @param token
     * @return
     */
    @ApiOperation(value = "委外催记", notes = "委外催记")
    @GetMapping("/api/collectionHistory/queryOutSourceAiFollowup")
    public OutsourcingRecordsResponse queryOutSourceAiFollowup( @RequestParam("currentPage") Integer currentPage,
                                                                @RequestParam("pageSize") Integer pageSize,
                                                                @RequestParam(value = "collectionStartAt", required = false) String collectionStartAt,
                                                                @RequestParam(value = "collectionEndAt", required = false) String collectionEndAt,
                                                                @RequestParam("custNo") String custNo,
                                                                @RequestParam(value = "collectionStatus", required = false) String collectionStatus,
                                                                @RequestParam(value = "collectionType", required = false) String collectionType,
                                                                @RequestParam(value = "contactsName", required = false) String contactsName,
                                                                @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation(value = "短信发送", notes = "短信发送")
    @PostMapping(value = "/api/smsTemplate/sendSms")
    public CommonResult sendSms(@RequestBody SendSmsRequest smsTemplateRequest,@RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 发送闪信
     *
     * @param req req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "发送闪信", notes = "发送闪信")
    @PostMapping("/api/smsTemplate/sendFlashLetter")
    CommonResult<?> sendFlashLetter(@Valid @RequestBody SendFlashLetterRequest req);

    @ApiOperation(value = "by渠道查出所有可以使用短信模板信息", notes = "查出所有的短信模板信息")
    @GetMapping(value = "/api/smsTemplate/getOriginalSmsTemplate")
    public CommonResult getOriginalSmsTemplate(@RequestParam("overDueDays") Integer overDueDays,
                                               @RequestParam("mobileType") String mobileType,
                                               @RequestParam("contId") Long contId,
                                               @RequestHeader(Constants.X_USER_TOKEN) String token);


    @ApiOperation(value = "查出当前用户私有短信模板信息", notes = "查出所有的短信模板信息")
    @GetMapping(value = "/api/smsTemplate/getAoChuangSmsTemplate")
    public CommonResult getAoChuangSmsTemplate(@RequestParam("overDueDays") Integer overDueDays,
                                               @RequestParam("mobileType") String mobileType,
                                               @RequestParam("contId") Long contId,
                                               @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation(value = "更新用户密码", notes = "更新用户密码")
    @PostMapping("/api/system/password/update")
    CommonResult updateUserPassword(@Valid @RequestBody UserModifyRequest req);

    @ApiOperation(value = "获取密码过期天数", notes = "获取密码过期天数")
    @GetMapping("/api/system/password/overdue/day")
    CommonResult getPasswordOverdueDay(@Valid @SpringQueryMap UserRequest req);

    @ApiOperation(value = "公证申请阶段过期", notes = "公证申请阶段过期")
    @PostMapping(value = "/api/notary/manage/notaryApplyCancel")
    public CommonResult notaryApplyCancel(@RequestBody NotaryApplyCancelRequest req);

    @ApiOperation(value = "停催", notes = "停催")
    @PostMapping(value = "/api/notary/apply/stopCall")
    public void stopCall();

    @ApiOperation(value = "公司信息", notes = "公司信息")
    @GetMapping("/api/outsource/company/get")
    OutSourceCompanyResponse getCompany(@SpringQueryMap OutSourceCompanyRequest req);

    /**
     * 根据公司Id，获取公司Code
     *
     * @param req req
     * @return List<String>
     */
    @Deprecated
    @ApiOperation(value = "根据公司Id，获取公司Code", notes = "根据公司Id，获取公司Code")
    @PostMapping("/api/outsource/company/code/get")
    List<String> getCompanyCode(@RequestBody OutSourceCompanyRequest req);

    /**
     * 根据公司Id，获取公司Code
     *
     * @param req req
     * @return List<String>
     */
    @ApiOperation(value = "根据公司Id，获取公司Code", notes = "根据公司Id，获取公司Code")
    @PostMapping("/api/outsource/company/code/get")
    List<String> getCompanyCode(@RequestBody OutSourceCompanyCodeReq req);

    /**
     * 公司列表
     * @param req req
     * @return PageResponse<OutSourceCompanyResponse>
     */
    @ApiOperation(value = "公司列表", notes = "公司列表")
    @PostMapping("/api/outsource/company/list")
    PageResponse<OutSourceCompanyResponse> getCompanyList(@Valid @RequestBody OutSourceCompanyListRequest req);

    /**
     * 根据机构Id，获取公司Id
     *
     * @param deptIdList 机构Id
     * @return List<Long>
     */
    @Deprecated
    @GetMapping("/api/outsource/company/companyId/get")
    List<Long> getCompanyIdByDeptIdList(@RequestParam("deptIdList") List<Long> deptIdList);

    /**
     * 根据机构Id，获取公司Id
     *
     * @param req req
     * @return List<Long>
     */
    @PostMapping("/api/outsource/company/companyId/get")
    OutSourceCompanyIdResp getCompanyIdByDeptIdList(@Valid @RequestBody OutSourceCompanyIdReq req);

    /**
     * 根据公司Id，获取机构Id
     *
     * @param companyId 公司Id
     * @return List<Long>
     */
    @GetMapping("/api/outsource/company/deptId/get")
    List<Long> getDeptIdByCompanyId(@RequestParam("companyId") Long companyId);

    @ApiOperation(value = "批量更新用户", notes = "批量更新用户")
    @PostMapping("/api/user/batchUpdateUsers")
    void batchUpdateUsers(@Valid @RequestBody BatchUpdateUserRequest request, @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 审批文件上传
     *
     * @param req req
     * @return ApprovalUploadFileResp
     */
    @ApiOperation("审批文件上传")
    @PostMapping("/approval/file/upload")
    ApprovalUploadFileResp uploadFile(@Valid @RequestBody ApprovalUploadFileReq req);

    /**
     * 创建审批
     *
     * @param req req
     * @return ApprovalCreateResp
     */
    @ApiOperation("创建审批")
    @PostMapping("/approval/create")
    ApprovalCreateResp createApproval(@Valid @RequestBody ApprovalCreateReq req);

    /**
     * 创建并且自动审批
     *
     * @param req req
     * @return ApprovalResultResp
     */
    @ApiOperation("创建并且自动审批")
    @PostMapping("/approval/auto/create/approve")
    ApprovalResultResp createAndAutoApproval(@Valid @RequestBody ApprovalCreateReq req);

    /**
     * 更新审批
     *
     * @param req req
     * @return ApprovalUpdateResp
     */
    @ApiOperation("更新审批")
    @PostMapping("/approval/update")
    ApprovalUpdateResp updateApproval(@Valid @RequestBody ApprovalUpdateReq req);

    /**
     * 获取审批申请
     *
     * @param applyNo 审批号
     * @return ApprovalDetailResp
     */
    @ApiOperation("获取审批申请")
    @GetMapping("/approval/detail")
    ApprovalDetailResp getApproval(@RequestParam("applyNo") String applyNo);

    /**
     * 获取审批敏感数据
     *
     * @param req req
     * @return ApprovalSensitiveDetailResp
     */
    @ApiOperation("获取审批敏感数据")
    @PostMapping("/approval/sensitive/data/get")
    ApprovalSensitiveDetailResp getApprovalSensitiveData(@RequestBody @Valid ApprovalSensitiveDetailReq req);

    /**
     * 获取审批文件
     *
     * @param req ApprovalFileReq
     * @return ApprovalFileResp
     */
    @ApiOperation("获取审批文件")
    @PostMapping("/approval/file/get")
    ApprovalFileResp getApprovalFile(@RequestBody @Valid ApprovalFileReq req);

    /**
     * 审批
     *
     * @param req   req
     * @param token token
     * @return ApprovalResultResp
     */
    @ApiOperation("审批")
    @PostMapping("/approval/approve")
    ApprovalResultResp approve(@Valid @RequestBody ApprovalReq req, @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 尝试自动审批
     *
     * @param req req
     * @return ApprovalResultResp
     */
    @ApiOperation("尝试自动审批")
    @PostMapping("/approval/approve/auto")
    ApprovalResultResp tryAutoApprove(@Valid @RequestBody ApprovalAutoReq req);

    /**
     * 系统审批拒绝
     *
     * @param req req
     * @return CommonResult
     */
    @ApiOperation("系统审批拒绝")
    @PostMapping("/approval/reject")
    CommonResult<?> rejectApproval(@Valid @RequestBody ApprovalRejectReq req);

    /**
     * 系统审批过期
     *
     * @param req req
     * @return CommonResult
     */
    @ApiOperation("系统审批过期")
    @PostMapping("/approval/overdue")
    CommonResult<?> overdueApproval(@Valid @RequestBody ApprovalOverdueReq req);

    @ApiOperation(value = "我的申请", notes = "我的申请")
    @PostMapping(value = "/approval/my/record")
    PageResponse<ApprovalMyRecordResp> getMyApprovalRecord(@RequestBody ApprovalMyRecordReq req);

    @ApiOperation(value = "生成验证码", notes = "生成验证码")
    @PostMapping("/valid/code/generate")
    ValidCodeGenerateResp generateValidCode();

    @ApiOperation(value = "验证验证码", notes = "验证验证码")
    @PostMapping("/valid/code/valid")
    CommonResult validCode(@RequestBody ValidCodeReq req);

    @ApiOperation(value = "登录密码尝试次数验证", notes = "登录密码尝试次数验证")
    @PostMapping("/login/passwd/attempt/valid")
    SysLoginValidResp validPasswdAttemptCount(@RequestBody PasswdAttemptValidReq req);

    @ApiOperation(value = "累加登录密码尝试次数", notes = "累加登录密码尝试次数")
    @PostMapping("/login/passwd/attempt/count")
    CommonResult addAndGetPasswdAttemptCount(@RequestBody PasswdAttemptValidReq req);

    @ApiOperation(value = "删除登录密码尝试次数", notes = "删除登录密码尝试次数")
    @PostMapping("/login/passwd/attempt/delete")
    CommonResult deletePasswdAttemptCount(@RequestBody PasswdAttemptValidReq req);

    @ApiOperation(value = "分案场景查询所有用户", notes = "分案场景查询所有用户")
    @PostMapping(value = "/api/user/getAllUsersByDistribute")
    public PageResponse<GetAllUsersResponse> getAllUsersByDistribute(@RequestBody GetAllUsersRequest request);
    @ApiOperation(value = "综合管理案件流水查询", notes = "综合管理案件流水查询")
    @PostMapping(value = "/api/synthesize/queryCaseTurnRecord")
    public PageResponse<CaseTurnQueryResponse> queryCaseTurnRecord(@RequestBody CaseTurnRecordQueryRequest caseTurnRecordQueryRequest, @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation(value = "综合管理案件流水查询", notes = "综合管理案件流水查询")
    @PostMapping(value = "/api/synthesize/getCaseTurnHistory")
    public PageResponse<CaseTurnQueryResponse> getCaseTurnHistory(@RequestBody CaseTurnRecordQueryRequest caseTurnRecordQueryRequest, @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation(value = "分页查询历史轨迹", notes = "分页查询历史轨迹")
    @PostMapping(value = "/api/caseTurnRecordController/getCaseTurnHistory")
    public PageResponse<CaseTurnHistoryResponse> getCaseTurnHistory(@RequestBody CaseTurnHistoryRequest request, @RequestHeader(Constants.X_USER_TOKEN) String token) ;

    @ApiOperation(value = "委外分案", notes = "委外主催和协催分案")
    @PostMapping("/api/outSource/allot")
    public void outSourceManualAllot(@RequestBody @Valid ManualAllotRequest request, @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 工单列表
     *
     * @param req req
     * @return PageResponse < WorkOrderListVO>
     */
    @ApiOperation(value = "工单列表", notes = "工单列表")
    @PostMapping("/work/order/list")
    PageResponse<WorkOrderListVO> queryWorkOrderList(@RequestBody @Valid WorkOrderListReq req);

    /**
     * 工单详情
     *
     * @param req req
     * @return WorkOrderDetailVO
     */
    @ApiOperation(value = "工单详情", notes = "工单详情")
    @PostMapping("/work/order/get")
    WorkOrderDetailVO queryWorkOrderDetail(@RequestBody @Valid WorkOrderDetailReq req);

    /**
     * 工单处理历史列表
     *
     * @param req req
     * @return PageResponse<WorkOrderHandleRecordVO>
     */
    @ApiOperation(value = "工单处理历史列表", notes = "工单处理历史列表")
    @PostMapping("/work/order/handle/record/list")
    PageResponse<WorkOrderHandleRecordVO> queryWorkOrderHandleRecord(@RequestBody @Valid WorkOrderHandleListReq req);

    /**
     * 发送工单处理结果Mq
     *
     * @param req req
     */
    @ApiOperation(value = "发送工单处理结果Mq", notes = "发送工单处理结果Mq")
    @PostMapping("/work/order/result/msg/send")
    void sendWorkOrderResultMq(@RequestBody @Valid WorkOrderResultSendReq req);

    /**
     * 查询号码明文
     *
     * @param req req
     * @return WorkOrderSensitiveDetailVO
     */
    @ApiOperation(value = "查询号码明文", notes = "查询号码明文")
    @PostMapping(value = "/work/order/mobile/decode")
    WorkOrderSensitiveDetailVO decodeContactMobile(@RequestBody @Valid WorkOrderSensitiveDetailReq req);

    /**
     * 发起工单
     *
     * @param req req
     * @return CommonResult<WorkOrderCreateResp>
     */
    @ApiOperation(value = "发起工单", notes = "发起工单")
    @PostMapping("/work/order/create")
    CommonResult<WorkOrderCreateResp> createWorkOrder(@RequestBody WorkOrderCreateReq req);

    /**
     * 工单Uid编辑
     *
     * @param req req
     * @return CommonResp<?>
     */
    @ApiOperation(value = "工单Uid编辑", notes = "工单Uid编辑")
    @PostMapping("/work/order/uid/update")
    CommonResult<?> updateOrderUid(@RequestBody @Valid WorkOrderUpdaterUidReq req);

    /**
     * 工单处理
     *
     * @param req req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "工单处理", notes = "工单处理")
    @PostMapping("/work/order/handle")
    CommonResult<?> handleOrder(@RequestBody @Valid WorkOrderHandleReq req);

    /**
     * 工单转派用户名单
     *
     * @param req req
     * @return CommonResult<Page < TransferUserQueryResp>>
     */
    @ApiOperation(value = "工单转派用户名单", notes = "工单转派用户名单")
    @PostMapping("/work/order/transfer/user/list")
    PageResponse<TransferUserQueryResp> workOrderTransferUserList(@RequestBody @Valid TransferUserQueryReq req);

    /**
     * 工单转派
     *
     * @param req req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "工单转派", notes = "工单转派")
    @PostMapping("/work/order/transfer")
    CommonResult<?> workOrderTransfer(@RequestBody @Valid WorkOrderTransferReq req);

    /**
     * 工单处理各种下拉选项
     *
     * @param req req
     * @return WorkOrderEnumResp
     */
    @ApiOperation(value = "工单处理各种下拉选项", notes = "工单处理各种下拉选项")
    @PostMapping("/work/order/enum/get")
    WorkOrderEnumResp getWorkOrderEnum(@RequestBody @Valid WorkOrderEnumReq req);

    /**
     * 根据类型获取规则代码列表
     *
     * @param type 规则类型，用于区分不同类型的规则代码
     * @return ResponseEntity对象，包含规则代码列表和HTTP响应状态码
     */
    @ApiOperation(value = "根据类型查询规则码", notes = "根据类型查询规则码")
    @GetMapping(value = "/api/ruleController/getRuleCodesByType")
    ResponseEntity<List<RuleCodeResponse>> getRuleCodesByType(@RequestParam("type")String type) ;

    /**
     * 工单作废
     * @param req req
     * @param token token
     * @return CommonResult<?>
     */
    @ApiOperation(value = "工单作废", notes = "工单作废")
    @PostMapping("/work/order/cancel")
    CommonResult<?> orderCancel(@RequestBody @Valid WorkOrderCancelReq req, @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 查出当前用户云手机短信模板信息
     * @param overDueDays 逾期天数
     * @param contId 联系人id
     * @param token token
     * @return CommonResult<?>
     */
    @ApiOperation(value = "by渠道查出所有可以使用短信模板信息", notes = "查出所有的短信模板信息")
    @GetMapping(value = "/api/smsTemplate/getCloudMobileSmsTemplate")
    public CommonResult getCloudMobileSmsTemplate(@RequestParam("overDueDays") Integer overDueDays,
                                               @RequestParam("contId") Long contId,
                                               @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 创建质检单
     *
     * @param req req
     */
    @ApiOperation(value = "创建质检单", notes = "创建质检单")
    @PostMapping("/work/order/quality/create")
    void qualityCreate(@RequestBody @Valid WorkOrderQualityCreateReq req);

    /**
     * 工单查询
     * @param req req
     * @return ResponseEntity<WorkOrderQueryWorkOrderResp>
     */
    @ApiOperation(value = "工单查询", notes = "工单查询")
    @PostMapping("/work/order/queryWorkOrder")
    ResponseEntity<WorkOrderQueryWorkOrderResp> queryWorkOrder(@RequestBody @Valid WorkOrderDetailReq req);

    /**
     * 查询凭证
     *
     * @param bpmNo bpmNo
     * @return List<CertificateVO>
     */
    @ApiOperation(value = "查询凭证", notes = "查询凭证")
    @GetMapping("/work/order/queryCertificateList")
    List<CertificateVO> queryCertificateList(@RequestParam("bpmNo") @Valid @NotNull(message = "工单号不能为空") String bpmNo);

    /**
     * 催单
     *
     * @param req req
     * @return CommonResult
     */
    @ApiOperation(value = "催单", notes = "工单查询")
    @PostMapping("/work/order/urge")
    CommonResult urgeOrder(@RequestBody @Valid UrgeWorkOrderReq req);


    /**
     * 查询电话流水或者AI自动总结
     * @param req FollowupRecordReq
     * @return PageResponse<AiAutoRecordQueryResp>
     */
    @Deprecated
    @ApiOperation(value = "查询电话流水或者AI自动总结", notes = "查询电话流水或者AI自动总结")
    @PostMapping(value = "/api/call/query/followuporai")
    PageResponse<FollowupQueryResp> queryFollowUpOrAiAutoRecordList(@RequestBody FollowupRecordReq req);

    /**
     * 查询电话总结流水
     *
     * @param req FollowupRecordReq
     * @return PageResponse<AiAutoRecordQueryResp>
     */
    @ApiOperation(value = "查询电话总结流水", notes = "查询电话总结流水")
    @PostMapping(value = "/api/call/query/followuporai")
    PageResponse<FollowupQueryResp> queryFollowUpRecordList(@Valid @RequestBody FollowupRecordReq req);

    /**
     * 调解案件发生换手
     * @param request   request
     */
    @ApiOperation(value = "调解案件发生换手", notes = "调解案件发生换手")
    @PostMapping(value = "/api/caseTurnRecordController/medCaseChange")
    void medCaseChange(@RequestBody MedCaseChangeListRequest request);

    /**
     * 获取短信流水记录
     * @param req QuerySmsRecordRequest
     * @return PageResponse<QuerySmsRecordResp>
     */
    @PostMapping("/api/smsRecord/querySms")
    @ApiOperation(value = "获取短信流水记录", notes = "获取短信流水记录")
    PageResponse<QuerySmsRecordResp> querySms(@RequestBody QuerySmsRecordRequest req);
}
