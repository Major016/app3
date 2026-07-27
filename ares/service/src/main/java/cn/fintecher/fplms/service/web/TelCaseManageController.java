package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.caseinfo.TelAllCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelNextCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelPersonalCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelTeamCasePoolRequestBase;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.model.QueueResponse;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CaseTransferModel;
import cn.fintecher.fplms.service.model.response.PageDataResponse;
import cn.fintecher.fplms.service.model.response.TelAllCasePoolResponse;
import cn.fintecher.fplms.service.model.response.TelSettleCasePoolResponse;
import cn.fintecher.fplms.service.service.TelCaseManageService;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: jian.li
 * @Description: 电催案件管理
 * @Date 2018/9/21
 * @version
 */
@RestController
@RequestMapping("/api/telCaseManageController")
@Api(value = "电催案件管理")
public class TelCaseManageController {

    private static final Logger logger = LoggerFactory.getLogger(TelCaseManageController.class);

    @Autowired
    private TelCaseManageService telCaseManageService;
    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private Configs configs;

    @ApiOperation(value = "全部案件池查询列表", notes = "全部案件池查询列表")
    @PostMapping(value = "/allCasePool")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<?> allCasePool(Pageable pageable,
                                         @RequestBody TelAllCasePoolRequestBaseBase telAllCasePoolRequest,
                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        TelAllCasePoolRequestBase req = modelMapper.map(telAllCasePoolRequest, new TypeToken<TelAllCasePoolRequestBase>() {
        }.getType());
        req.setPage(pageable.getPageNumber());
        req.setSize(pageable.getPageSize());
        req.setSorts(pageable.getSort().stream().map(order -> order.getProperty().concat(Constant.COMMA_EN).concat(order.getDirection().toString())).collect(Collectors.toList()));
        Optional.ofNullable(telAllCasePoolRequest.getFollowupStatus()).ifPresent(code -> req.setFollowupStatus(code.name()));
        PageInfo<cn.caijiajia.aresplus.dto.resp.caseinfo.TelAllCasePoolResponse> response = aresPlusFeignClient.queryAllCaseInfo(req, userModel.getToken());
        if (response == null) {
            return ResponseEntity.ok().build();
        }
        PageDataResponse<cn.caijiajia.aresplus.dto.resp.caseinfo.TelAllCasePoolResponse> pageDataResponse = new PageDataResponse<>();
        pageDataResponse.setTotalPages(response.getPages());
        pageDataResponse.setTotalElements(response.getTotal());
        pageDataResponse.setContent(response.getList());
        return ResponseEntity.ok().body(pageDataResponse);

    }

    @ApiOperation(value = "停催案件池查询列表", notes = "停催案件池查询列表")
    @GetMapping(value = "/stopCasePool")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<TelAllCasePoolResponse>> stopCasePool(Pageable pageable, TelStopCasePoolRequestBaseBase telAllCasePoolRequest,
                                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get personalCasePool");
        Page<TelAllCasePoolResponse> result = telCaseManageService.stopCasePool(pageable, telAllCasePoolRequest, userModel);
        return ResponseEntity.ok().body(result);
    }
    @ApiOperation(value = "查询该客户号状态", notes = "查询该客户号状态")
    @GetMapping(value = "/queryCaseNumberStatue")
    public ResponseEntity<Map<String,Object>> queryCaseNumberStatue(TelPersonalCasePoolRequestBaseBase telPersonalCasePoolRequest,
                                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get queryCaseNumber");
        Map<String,Object> result = telCaseManageService.queryCaseNumberStatus(telPersonalCasePoolRequest, userModel);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "个人案件池查询列表", notes = "个人案件池查询列表")
    @PostMapping(value = "/personalCasePoolV2")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<?> personalCasePoolV2(Pageable pageable,
                                              @RequestBody TelPersonalCasePoolRequestBaseBase telPersonalCasePoolRequest,
                                                                            @ApiIgnore @CurrentOperator UserModel userModel) {
        // 映射请求体到TelPersonalCasePoolRequestBase
        TelPersonalCasePoolRequestBase req = modelMapper.map(telPersonalCasePoolRequest, new TypeToken<TelPersonalCasePoolRequestBase>() {
        }.getType());
        req.setPage(pageable.getPageNumber());
        req.setSize(pageable.getPageSize());
        req.setSorts(pageable.getSort().stream().map(order -> order.getProperty().concat(Constant.COMMA_EN).concat(order.getDirection().toString())).collect(Collectors.toList()));
        Optional.ofNullable(telPersonalCasePoolRequest.getFollowupStatus()).ifPresent(code -> req.setFollowupStatus(code.name()));

        // 创建一个BaseUserModel
        BaseUserModel baseUserModel = new BaseUserModel();
        baseUserModel.setUserId(userModel.getUserId());
        baseUserModel.setIsAdmin(userModel.getIsAdmin());
        baseUserModel.setDataAuthDeptIds(userModel.getDataAuthDeptIds());
        baseUserModel.setSelectTenantCode(userModel.getSelectTenantCode());
        baseUserModel.setDeptId(userModel.getDeptId());
        baseUserModel.setDeptAllUserId(userModel.getDeptAllUserId());
        req.setUserModel(baseUserModel);
        // 调用AresPlusFeignClient查询个人案件池
        PageInfo<cn.caijiajia.aresplus.dto.resp.caseinfo.TelPersonalCasePoolResponse> response = aresPlusFeignClient.queryPersonalCaseInfo(req);
        if (response == null) {
            return ResponseEntity.ok().build();
        }
        // 映射AresPlusFeignClient响应到PageDataResponse
        PageDataResponse<cn.caijiajia.aresplus.dto.resp.caseinfo.TelPersonalCasePoolResponse> pageDataResponse = new PageDataResponse<>();
        pageDataResponse.setTotalPages(response.getPages());
        pageDataResponse.setTotalElements(response.getTotal());
        pageDataResponse.setContent(response.getList());
        return ResponseEntity.ok().body(pageDataResponse);
    }


    @ApiOperation(value = "下一个客户号", notes = "下一个客户号")
    @PostMapping(value = "/queryNextCaseInfo")
    public ResponseEntity<?> queryNextCaseInfo(Pageable pageable,
                                               @RequestBody TelPersonalCasePoolRequestBaseBase telPersonalCasePoolRequest,
                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        // 映射请求体到TelNextCasePoolRequestBase
        TelNextCasePoolRequestBase req = modelMapper.map(telPersonalCasePoolRequest, new TypeToken<TelNextCasePoolRequestBase>() {
        }.getType());
        req.setSorts(pageable.getSort().stream().map(order -> order.getProperty().concat(Constant.COMMA_EN).concat(order.getDirection().toString())).collect(Collectors.toList()));
        Optional.ofNullable(telPersonalCasePoolRequest.getFollowupStatus()).ifPresent(code -> req.setFollowupStatus(code.name()));

        // 创建一个BaseUserModel
        BaseUserModel baseUserModel = new BaseUserModel();
        baseUserModel.setUserId(userModel.getUserId());
        baseUserModel.setIsAdmin(userModel.getIsAdmin());
        baseUserModel.setDataAuthDeptIds(userModel.getDataAuthDeptIds());
        baseUserModel.setSelectTenantCode(userModel.getSelectTenantCode());
        baseUserModel.setDeptId(userModel.getDeptId());
        baseUserModel.setDeptAllUserId(userModel.getDeptAllUserId());
        req.setUserModel(baseUserModel);
        // 调用AresPlusFeignClient查询下一个客户号
        Map<String, Object> response = aresPlusFeignClient.queryNextCaseInfo(req);
        if (response == null) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.ok().body(response);
    }

    @ApiOperation(value = "查询该客户号状态", notes = "查询该客户号状态")
    @GetMapping(value = "/queryCaseNumber")
    public ResponseEntity<Map<String,Object>> queryCaseNumber(TelPersonalCasePoolRequestBaseBase telPersonalCasePoolRequest,
                                                                @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get queryCaseNumber");
        Map<String,Object> result = telCaseManageService.queryCaseNumber(telPersonalCasePoolRequest, userModel);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "团队案件池查询列表", notes = "团队案件池查询列表")
    @PostMapping(value = "/teamCasePool")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<PageDataResponse<cn.caijiajia.aresplus.dto.resp.caseinfo.TelTeamCasePoolResponse>> teamCasePool(Pageable pageable,
                                          @RequestBody TelTeamCasePoolRequestBaseBase telTeamCasePoolRequestBaseBase,
                                          @ApiIgnore @CurrentOperator UserModel userModel) {
        // 创建一个TelTeamCasePoolRequestBase
        TelTeamCasePoolRequestBase req = modelMapper.map(telTeamCasePoolRequestBaseBase, new TypeToken<TelTeamCasePoolRequestBase>() {}.getType());
        req.setPage(pageable.getPageNumber());
        req.setSize(pageable.getPageSize());
        req.setSorts(pageable.getSort().stream().map(order -> order.getProperty().concat(Constant.COMMA_EN).concat(order.getDirection().toString())).collect(Collectors.toList()));
        Optional.ofNullable(telTeamCasePoolRequestBaseBase.getFollowupStatus()).ifPresent(code -> req.setFollowupStatus(code.name()));
        // 创建一个BaseUserModel
        BaseUserModel baseUserModel = new BaseUserModel();
        baseUserModel.setUserId(userModel.getUserId());
        baseUserModel.setIsAdmin(userModel.getIsAdmin());
        baseUserModel.setDataAuthDeptIds(userModel.getDataAuthDeptIds());
        baseUserModel.setSelectTenantCode(userModel.getSelectTenantCode());
        baseUserModel.setDeptId(userModel.getDeptId());
        baseUserModel.setDeptAllUserId(userModel.getDeptAllUserId());
        req.setUserModel(baseUserModel);
        PageInfo<cn.caijiajia.aresplus.dto.resp.caseinfo.TelTeamCasePoolResponse> response = aresPlusFeignClient.queryTeamCaseInfo(req);
        // 处理响应
        if (response == null) {
            return ResponseEntity.ok().build();
        }
        // 构建PageDataResponse
        PageDataResponse<cn.caijiajia.aresplus.dto.resp.caseinfo.TelTeamCasePoolResponse> pageDataResponse = new PageDataResponse<>();
        pageDataResponse.setTotalPages(response.getPages());
        pageDataResponse.setTotalElements(response.getTotal());
        pageDataResponse.setContent(response.getList());
        return ResponseEntity.ok().body(pageDataResponse);

    }

    @ApiOperation(value = "出催案件池查询列表", notes = "结清案件池查询列表")
    @GetMapping(value = "/settleCasePool")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<TelSettleCasePoolResponse>> settleCasePool(Pageable pageable, TelSettleCasePoolRequestBaseBase telSettleCasePoolRequest,
                                                                          @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to settleCasePool");
        Page<TelSettleCasePoolResponse> result = telCaseManageService.settleCasePool(pageable, telSettleCasePoolRequest, userModel);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "电催团队案件池转派下一步", notes = "电催团队案件池转派下一步")
    @PostMapping(value = "/telTransferCaseNext")
    public ResponseEntity<List<CaseTransferModel>> telTransferCaseNext(@RequestBody @Valid TransferCaseRequest request,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to telTransferCase {}", request);
        List<CaseTransferModel> caseTransferModels = telCaseManageService.telTransferCaseNext(request, userModel);
        return ResponseEntity.ok().body(caseTransferModels);
    }

    @ApiOperation(value = "电催团队案件池转派确定", notes = "电催团队案件池转派确定")
    @PostMapping(value = "/telTransferCaseConfirm")
    public ResponseEntity<Void> telTransferCaseConfirm(@RequestBody @Valid TransferCaseRequest request,
                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to telTransferCase {}", request);
        telCaseManageService.telTransferCaseConfirm(request, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "根据队列类型获取生效队列", notes = "根据队列类型获取生效队列")
    @PostMapping(value = "/findQueuesByQueueType")
    public ResponseEntity<List<QueueResponse>> findQueuesByQueueType(RuleCategory request,
                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to findQueuesByQueueType {}", request);
        List<QueueResponse> queuesByQueueType = telCaseManageService.findQueuesByQueueType(Collections.singletonList(request));
        return ResponseEntity.ok().body(queuesByQueueType);
    }

    @ApiOperation(value = "获取所有生效队列", notes = "获取所有生效队列")
    @GetMapping(value = "/findAllValidQueues")
    public ResponseEntity<List<QueueResponse>> findAllValidQueues(@ApiIgnore @CurrentOperator UserModel userModel) {
        List<RuleCategory> categoryList = Arrays.asList(RuleCategory.SELF, RuleCategory.OUTER, RuleCategory.LAWSUIT);
        List<QueueResponse> queuesByQueueType = telCaseManageService.findQueuesByQueueType(categoryList);
        return ResponseEntity.ok().body(queuesByQueueType);
    }

    @ApiOperation(value = "查看队列信息", notes = "查看队列信息")
    @GetMapping(value = "/getQueueInfo")
    public ResponseEntity<RuleCode> getQueueInfo(@RequestParam Long queueId) {
        return ResponseEntity.ok().body(telCaseManageService.getQueueInfo(queueId));
    }

    @ApiOperation("获取客服转接路由号码")
    @GetMapping("/customersystem/callIn/routeNo")
    public String getCustomerSystemCallInRouteNo(){
        return configs.getCcRouteNo();
    }

    @ApiOperation("获取催收转接客服路由号码")
    @GetMapping("/collectiontocs/routeNo")
    public String getCollectionToCsRouteNo(){
        return configs.getCollectionToCsRouteNo();
    }


    @ApiOperation("获取话务路由")
    @GetMapping("/collectiontocs/getAllRouteNo")
    public Map<String,String> getAllRouteNo(){
        Map<String,String> routeNoMap = new HashMap<>();
        routeNoMap.put("ccRouteNo",configs.getCcRouteNo());
        routeNoMap.put("csRouteNo",configs.getCollectionToCsRouteNo());
        routeNoMap.put("aiRouteNo",configs.getAiRouteNo());
        return routeNoMap;
    }



}
