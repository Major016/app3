package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.LostContactSubmitRequest;
import cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseAddReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseCheckReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.BlackCaseDelReq;
import cn.caijiajia.aresplus.dto.req.med.HistoryMedCaseInfoReq;
import cn.caijiajia.aresplus.dto.req.med.MedCaseInfoCloseReq;
import cn.caijiajia.aresplus.dto.req.person.GetPersonalContactsReq;
import cn.caijiajia.aresplus.dto.req.person.PersonalContactRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.LostContactSubmitResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseAddResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseCheckResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseDelResp;
import cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse;
import cn.caijiajia.aresplus.dto.resp.med.HistoryMedCaseInfoResp;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.collectionbase.resp.PageCommonResponse;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.StopCollectionCategory;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.response.*;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseTurnRecord;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.auth.CaseAuthComponent;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.CaseApplyRecordRepository;
import cn.fintecher.fplms.service.repository.CaseTurnRecordRepository;
import cn.fintecher.fplms.service.service.CardService;
import cn.fintecher.fplms.service.service.CaseOperatorPageService;
import cn.fintecher.fplms.service.service.auth.CaseAuthService;
import cn.fintecher.fplms.service.utils.AddressUtils;
import cn.fintecher.fplms.service.utils.UserUtil;
import com.alibaba.excel.util.CollectionUtils;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.*;
import org.apache.commons.collections4.IterableUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: jian.li
 * @Description: 催收执行页的ControllercaseFollowupRecord
 * @Date 2018/9/29
 */
@RestController
@RequestMapping("/api/caseOperatorPageController")
@Api(value = "案件执行页操作")
public class CaseOperatorPageController {
    private static final Logger logger = LoggerFactory.getLogger(CaseOperatorPageController.class);
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private CaseApplyRecordRepository caseApplyRecordRepository;
    @Autowired
    private CaseTurnRecordRepository caseTurnRecordRepository;

    @Autowired
    private CaseOperatorPageService caseOperatorPageService;
    @Resource
    private CardService cardService;

    @Autowired
    private CaseInfoFeignClient caseInfoFeignClient;
    @Resource
    private CaseAuthService caseAuthService;
    @Resource
    private CaseAuthComponent caseAuthComponent;


//    @ApiOperation(value = "获取还款信息", notes = "获取还款信息")
//    @GetMapping(value = "/queryRepayRecords")
//    public ResponseEntity<RepayRecordResponse> queryRepayRecords(RepayRecordRequest request) {
//        logger.debug("REST request to query repay records by request: {}", request);
//        RepayRecordResponse response = caseOperatorPageService.queryRepayRecords(request);
//        return ResponseEntity.ok().body(response);
//    }

    @ApiOperation(value = "获取客户信息", notes = "获取客户信息")
    @GetMapping(value = "/queryPersonalInfo")
    public ResponseEntity<CasePersonalResponse> queryPersonalInfo(@RequestParam("caseNumber") String caseNumber,
                                                                  @CurrentOperator UserModel userModel) {
        logger.debug("REST request to query personalInfo by caseNumber: {}", caseNumber);
        CasePersonalResponse response = caseOperatorPageService.queryPersonalInfo(caseNumber, userModel);
        return ResponseEntity.ok().body(response);
    }

    @ApiOperation(value = "查询账户明细信息", notes = "查询账户明细信息")
    @GetMapping(value = "/queryCaseDetailInfo")
    public ResponseEntity<CaseDetailInfoResponse> queryCaseDetailInfo(@RequestParam("caseNumber") String caseNumber,
                                                                      @CurrentOperator UserModel userModel) {
        CaseDetailInfoResponse caseInfoResponse = caseOperatorPageService.queryCaseDetailInfo(caseNumber, userModel);
        return ResponseEntity.ok().body(caseInfoResponse);
    }

    @ApiOperation(value = "查询账户明细信息", notes = "查询账户明细信息")
    @GetMapping(value = "/queryCaseInfo")
    public ResponseEntity<CaseDetailInfoResponse> queryCaseInfo(@RequestParam("caseNumber") String caseNumber,@ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to queryCaseBaseInfo");
        CaseDetailInfoResponse caseInfoResponse = caseOperatorPageService.queryCaseInfo(caseNumber,userModel.getSelectTenantCode());
        return ResponseEntity.ok().body(caseInfoResponse);
    }

    @ApiOperation(value = "查询账户逾期信息", notes = "查询账户逾期信息")
    @GetMapping(value = "/queryCaseOverdueInfo")
    public ResponseEntity<CaseOverdueInfoResponse> queryCaseOverdueInfo(@RequestParam("caseId") Long caseId) {
        logger.debug("REST request to queryCaseOverdueInfo");
        CaseOverdueInfoResponse caseInfoResponse = caseOperatorPageService.queryCaseOverdueInfo(caseId);
        return ResponseEntity.ok().body(caseInfoResponse);
    }

    @ApiOperation(value = "查询账户实体信息", notes = "查询账户实体信息")
    @GetMapping(value = "/queryCaseEntityInfo")
    public ResponseEntity<CaseEntityInfoResponse> queryCaseEntityInfo(@RequestParam("caseId") Long caseId) {
        logger.debug("REST request to queryCaseEntityInfo");
        CaseEntityInfoResponse caseInfoResponse = caseOperatorPageService.queryCaseEntityInfo(caseId);
        return ResponseEntity.ok().body(caseInfoResponse);
    }

    @ApiOperation(value = "查询账户还款信息", notes = "查询账户还款信息")
    @GetMapping(value = "/queryCaseRepaymentInfo")
    public ResponseEntity<CaseRepaymentInfoResponse> queryCaseRepaymentInfo(@RequestParam("caseId") Long caseId) {
        logger.debug("REST request to queryCaseRepaymentInfo");
        CaseRepaymentInfoResponse caseInfoResponse = caseOperatorPageService.queryCaseRepaymentInfo(caseId);
        return ResponseEntity.ok().body(caseInfoResponse);
    }

    @ApiOperation(value = "查询借据信息", notes = "查询借据信息")
    @GetMapping(value = "/queryLoanInfo")
    public ResponseEntity<LoanInfoResponse> queryLoanInfo(@RequestParam(name = "caseNumber") String caseNumber,
                                                          @RequestParam(name = "loanNo", required = false) String loanNo) {
        logger.debug("REST request to queryLoanInfo");
        LoanInfoResponse response = caseOperatorPageService.queryLoanInfo(caseNumber, loanNo);
        return ResponseEntity.ok().body(response);
    }

    @ApiOperation(value = "查询订单列表", notes = "查询订单列表")
    @GetMapping(value = "/queryLoanInfoList1")
    public ResponseEntity< List<LoanInfoResponse>> queryLoanInfoList1(@RequestParam(name = "caseNumber") String caseNumber,
                                                          @RequestParam(name = "loanNo", required = false) String loanNo) {
        logger.debug("REST request to queryLoanInfolist");
        List<LoanInfoResponse> list = caseOperatorPageService.queryLoanInfoList(caseNumber);
        return ResponseEntity.ok(list);
    }

    @ApiOperation(value = "查询订单列表", notes = "查询订单列表")
    @GetMapping(value = "/queryLoanInfoList")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<LoanInfoResponse>> queryLoanInfoList(Pageable pageable, @RequestParam(name = "caseNumber") String caseNumber
            , @RequestParam(name = "uid") String uid, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to query LoanInfo");
        // default sort
        if (!pageable.getSort().isSorted()) {
            List<Sort.Order> orders = new ArrayList<>();
            orders.add(new Sort.Order(Sort.Direction.DESC, "overdueDays"));
            orders.add(new Sort.Order(Sort.Direction.DESC, "lastRepaymentTime"));
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
        }
        Page<LoanInfoResponse> page = caseOperatorPageService.queryLoanInfo(pageable, caseNumber, uid, userModel);
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "app端数据查询", notes = "app端数据查询")
    @GetMapping(value = "/queryApp")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<AppResponse>> queryApp(Pageable pageable, @RequestParam(name = "caseNumber") String caseNumber,
                                                      @ApiIgnore @CurrentOperator UserModel userModel, @RequestParam(name = "uid", required = false ) String uid) {
        logger.debug("REST request to query App");
        Page<AppResponse> page = caseOperatorPageService.queryApp(pageable, caseNumber,userModel, uid);
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "电子律师函", notes = "电子律师函")
    @GetMapping(value = "/lawyerLetterList")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<LawyerLetterResponse>> lawyerLetterList(Pageable pageable, @RequestParam(name = "caseNumber") String caseNumber,
                                                                       @RequestParam(name = "uid", required = false ) String uid) {
        logger.debug("REST request to query LawyerLetter");
        Page<LawyerLetterResponse> page = caseOperatorPageService.lawyerLetterList(pageable, caseNumber, uid);
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "征信查询", notes = "征信查询")
    @GetMapping(value = "/credit")
    public ResponseEntity<Map<String,Object>> credit(@RequestParam(name = "caseNumber") String caseNumber) {
        logger.debug("REST request to query LawyerLetter");
        Map<String,Object> page = caseOperatorPageService.credit(caseNumber);
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "停催记录", notes = "停催记录")
    @GetMapping(value = "/queryStopList")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<CaseStopRecordResponse>> queryStopList(Pageable pageable, @RequestParam(name = "caseNumber") String caseNumber
            , @RequestParam(name = "stopCollectionDateStart",required = false) Date startTime
            , @RequestParam(name = "stopCollectionDateEnd",required = false) Date endTime
            , @RequestParam(name = "stopCollectionCategory",required = false) StopCollectionCategory stopCollectionCategory,
            @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to query StopPushResponse");
        Page<CaseStopRecordResponse> page = caseOperatorPageService.queryStopList(pageable, caseNumber, startTime, endTime, stopCollectionCategory, userModel);
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "还款计划详情", notes = "还款计划详情")
    @GetMapping(value = "/stagePlans")
    public ResponseEntity<List<StagePlansResponse>> stagePlans(@RequestParam(name = "orderNo") String orderNo,
                                                               @RequestParam(name = "uid",required = false) String uid,
                                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to query StagePlansResponse");
        List<StagePlansResponse> list = caseOperatorPageService.getLoanStage(orderNo, uid, userModel);
        return ResponseEntity.ok().body(list);
    }

    @ApiOperation(value = "客户联系人信息查询", notes = "客户联系人信息查询")
    @GetMapping(value = "/personalContacts")
    public ResponseEntity<Object> personalContacts(@RequestParam("caseNumber") String caseNumber,
                                                                           @RequestParam(value = "needSort",required = false,defaultValue = "true") Boolean needSort,
                                                                           @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(caseInfoFeignClient.getPersonalContacts(caseNumber, needSort, userModel.getToken()));
    }

    /**
     * 新客户联系人信息查询(策略版)
     * @param caseNumber caseNumber
     * @param needSort needSort
     * @param userModel userModel
     * @return ResponseEntity<Object>
     */
    @ApiOperation(value = "新客户联系人信息查询(策略版)", notes = "新客户联系人信息查询(策略版)")
    @GetMapping(value = "/personalContactsByNumberStrategy")
    public ResponseEntity<Object> personalContactsByNumberStrategy(@RequestParam("caseNumber") String caseNumber,
                                                   @RequestParam(value = "needSort",required = false,defaultValue = "true") Boolean needSort,
                                                   @ApiIgnore @CurrentOperator UserModel userModel) {
        GetPersonalContactsReq req = new GetPersonalContactsReq();
        req.setCaseNumber(caseNumber);
        req.setNeedSort(needSort);
        req.setUserId(userModel.getUserId());
        req.setUserName(userModel.getUserName());
        req.setSelectTenantCode(userModel.getSelectTenantCode());
        req.setRoleIds(userModel.getRoleIds());
        req.setDepartmentType(userModel.getDepartmentType().name());
        return ResponseEntity.ok().body(caseInfoFeignClient.getPersonalContactsByNumberStrategy(req));
    }

    /**
     * 新增联系人信息
     * @param personalContactRequest personalContactRequest
     * @param userModel userModel
     * @return ResponseEntity<Map<String, Object>>
     */
    @ApiOperation(value = "新增联系人信息", notes = "新增联系人信息")
    @PostMapping(value = "/addPersonalContact")
    public ResponseEntity<Map<String, Object>> addPersonalContact(@RequestBody @Valid PersonalContactRequest personalContactRequest,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to add personal contact {}", personalContactRequest);
//        Map<String, Object> map = caseOperatorPageService.addPersonalContact(personalContactRequest, userModel);
        return ResponseEntity.ok().body(caseInfoFeignClient.addPersonalContact(personalContactRequest, userModel.getToken()));

    }

    @ApiOperation(value = "获取所有联系人电话等级去重", notes = "获取所有联系人电话等级去重")
    @GetMapping(value = "/getPhoneRankList")
    public ResponseEntity<List<String>> getPhoneRankList(@ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to getPhoneRankList");
        List<String> phoneRankList = caseOperatorPageService.getPhoneRankList();
        return ResponseEntity.ok().body(phoneRankList);
    }

    @ApiOperation(value = "删除联系人信息", notes = "删除联系人信息")
    @DeleteMapping(value = "/deletePersonalContact")
    public ResponseEntity<Void> deletePersonalContact(@RequestParam(value = "id") Long id, @ApiIgnore @CurrentOperator UserModel userModel) {
        caseOperatorPageService.deletePersonalContact(id);
        return ResponseEntity.ok().body(null);
    }



    @ApiOperation(value = "新增联系人地址", notes = "新增联系人地址")
    @PostMapping(value = "/addPersonalAddress")
    public ResponseEntity<PersonalAddressResponse> addPersonalAddress(@RequestBody @Valid PersonalAddressRequest personalAddressRequest,
                                                                      @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to add personal contact {}", personalAddressRequest);
        PersonalAddressResponse personalAddressResponse = caseOperatorPageService.addPersonalAddress(personalAddressRequest);
        return ResponseEntity.ok().body(personalAddressResponse);
    }

    @ApiOperation(value = "删除联系人地址", notes = "删除联系人地址")
    @DeleteMapping(value = "/deletePersonalAddress")
    public ResponseEntity<Void> deletePersonalAddress(@RequestParam(value = "id") Long id, @ApiIgnore @CurrentOperator UserModel userModel) {
        caseOperatorPageService.deletePersonalAddress(id);
        return ResponseEntity.ok().body(null);
    }



    @ApiOperation(value = "分页查询电话总结", notes = "分页查询电话总结")
    @GetMapping(value = "/caseFollowupRecord")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<CaseFollowupRecordQueryResponse>> queryCaseFollowupRecord(Pageable pageable, @Valid CaseFollowupRecordQueryRequestBase caseFollowupRecordQueryRequest,
                                                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        // 案件详情首页的电话总结流水查询
        Page<CaseFollowupRecordQueryResponse> page = caseOperatorPageService.queryCaseFollowupRecord(pageable, caseFollowupRecordQueryRequest, userModel);
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "分页查询跟进(催收查询调解记录)", notes = "分页查询跟进(催收查询调解记录)")
    @GetMapping(value = "/caseFollowupRecord/colFindMed")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<CaseFollowupRecordQueryResponse>> queryCaseFollowupRecordColFindMed(Pageable pageable, @Valid CaseFollowupRecordQueryRequestBase caseFollowupRecordQueryRequest,
                                                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to query caseFollowupRecord");
        Page<CaseFollowupRecordQueryResponse> page = caseOperatorPageService.queryCaseFollowupRecordColFindMed(pageable, caseFollowupRecordQueryRequest, userModel);
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "分页查询跟进(调解查询催收记录)", notes = "分页查询跟进(调解查询催收记录)")
    @GetMapping(value = "/caseFollowupRecord/medAndCol")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<CaseFollowupRecordQueryResponse>> queryCaseFollowupRecordMedAndCol(Pageable pageable, @Valid CaseFollowupRecordQueryRequestBase caseFollowupRecordQueryRequest,
                                                                                                   @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to query caseFollowupRecord");
        Page<CaseFollowupRecordQueryResponse> page = caseOperatorPageService.queryCaseFollowupRecordMedAndCol(pageable, caseFollowupRecordQueryRequest, userModel);
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "行动流水列表查询", notes = "行动流水列表查询")
    @GetMapping(value = "/queryCaseAction")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<CaseActionQueryResponse>> queryCaseAction(Pageable pageable, @Valid CaseActionQueryRequestBase caseActionQueryRequestBase,
                                                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to query caseFollowupRecord");
        Page<CaseActionQueryResponse> page = caseOperatorPageService.queryCaseAction(pageable, caseActionQueryRequestBase, userModel);
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "案件历史轨迹", notes = "案件历史轨迹")
    @GetMapping(value = "/caseHistoryTrack")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<CaseHistoryTrackQueryResponse>> queryCaseHistoryTrack(Pageable pageable, @Valid CaseHistoryTrackQueryRequest caseFollowupRecordQueryRequest,
                                                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        BooleanBuilder booleanBuilder = caseFollowupRecordQueryRequest.generateQueryBuilder();
        Page<CaseTurnRecord> caseTurnRecordRepositoryAll = caseTurnRecordRepository.findAll(booleanBuilder, PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), new Sort(Sort.Direction.DESC, "caseTurnTime")));
        Type type = new TypeToken<List<CaseHistoryTrackQueryResponse>>() {
        }.getType();
        List<CaseHistoryTrackQueryResponse> telPauseCasePoolResponses = modelMapper.map(caseTurnRecordRepositoryAll.getContent(), type);
        Page<CaseHistoryTrackQueryResponse> result = new PageImpl<>(telPauseCasePoolResponses, caseTurnRecordRepositoryAll.getPageable(), caseTurnRecordRepositoryAll.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "共债信息查询", notes = "共债信息查询")
    @GetMapping(value = "/queryDebtCaseInfo")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<DebtCaseInfoResponse>> queryDebtCaseInfo(Pageable pageable, @RequestParam("caseId") Long taskId,
                                                                        @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to query DebtCaseInfo {}", taskId);
        Page<DebtCaseInfoResponse> result = caseOperatorPageService.queryDebtCaseInfo(pageable, taskId);
        return ResponseEntity.ok().body(result);
    }

//    @ApiOperation(value = "电话录音查询列表", notes = "电话录音查询列表")
//    @GetMapping(value = "/caseTelRecord")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
//                    value = "页数 (0..N)"),
//            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
//                    value = "每页大小."),
//            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
//                    value = "依据什么排序: 属性名(,asc|desc). ")
//    })
//    public ResponseEntity<Page<CaseTelRecordResponse>> queryCaseTelRecord(Pageable pageable, @Valid CaseTelRecordQueryRequestBase caseTelRecordQueryRequest,
//                                                                          @ApiIgnore @CurrentOperator UserModel userModel) {
//        logger.debug("REST request to query caseTelRecord");
//        BooleanBuilder booleanBuilder = caseTelRecordQueryRequest.generateQueryBuilder();
//        booleanBuilder.and(QCaseTelRecord.caseTelRecord.recordOutUrl.isNotNull());
//        Page<CaseTelRecord> caseTelRecordPage = caseTelRecordRepository.findAll(booleanBuilder, pageable);
//        Type type = new TypeToken<List<CaseTelRecordResponse>>() {
//        }.getType();
//        List<CaseTelRecordResponse> caseTelRecordResponseList = modelMapper.map(caseTelRecordPage.getContent(), type);
//        Page<CaseTelRecordResponse> page = new PageImpl<>(caseTelRecordResponseList, caseTelRecordPage.getPageable(), caseTelRecordPage.getTotalElements());
//        return ResponseEntity.ok().body(page);
//    }


//    @ApiOperation(value = "查询催收总结", notes = "查询催收总结")
//    @GetMapping(value = "/findCaseTelRecord")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
//                    value = "页数 (0..N)"),
//            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
//                    value = "每页大小."),
//            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
//                    value = "依据什么排序: 属性名(,asc|desc). ")
//    })
//    public ResponseEntity<Page<CaseTelResponse>> findCaseTelRecord(Pageable pageable, @Valid CaseTelRecordRequestBase caseTelRecordRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
//        logger.debug("REST request to find CaseTelRecord");
//        try {
//            caseTelRecordRequest.setRelationship(caseTelRecordRequest.getRelationship());
//        } catch (Exception e) {
//
//        }
//        BooleanBuilder booleanBuilder = caseTelRecordRequest.generateQueryBuilder();
//        Sort.Order order = new Sort.Order(Sort.Direction.DESC, "phoneStatusDate").nullsLast();
//        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(order));
//        Page<CaseTelRecord> caseTelRecordPage = caseTelRecordRepository.findAll(booleanBuilder, pageable);
//        Type type = new TypeToken<List<CaseTelResponse>>() {
//        }.getType();
//        List<CaseTelResponse> caseTelRecordResponseList = modelMapper.map(caseTelRecordPage.getContent(), type);
//        Page<CaseTelResponse> page = new PageImpl<>(caseTelRecordResponseList, caseTelRecordPage.getPageable(), caseTelRecordPage.getTotalElements());
//        return ResponseEntity.ok().body(page);
//    }


    @ApiOperation(value = "案件申请历史", notes = "案件申请历史")
    @GetMapping(value = "/caseApplyHistory")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<CaseApplyHistoryResponse>> caseApplyHistory(@Valid CaseApplyHistoryRequestBase caseApplyHistoryRequest, Pageable pageable, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST to request to query record history : {}", caseApplyHistoryRequest);
        // record
        BooleanBuilder recordBuilder = caseApplyHistoryRequest.generateRecordBuilder();

        Iterable<CaseApplyRecord> caseApplyRecordIterable = caseApplyRecordRepository.findAll(recordBuilder);
        List<CaseApplyRecord> caseApplyRecords = IterableUtils.toList(caseApplyRecordIterable);

        List<CaseApplyHistoryResponse> responseList = new ArrayList<>();

        for (CaseApplyRecord caseApplyRecord : caseApplyRecords) {
            CaseApplyHistoryResponse response = new CaseApplyHistoryResponse();
            MyBeanUtils.copyProperties(caseApplyRecord, response);
            response.setApplyId(caseApplyRecord.getId());
            responseList.add(response);
        }
        int total = responseList.size();
        List<CaseApplyHistoryResponse> collect = responseList.stream().sorted((o1, o2) -> (int) (o2.getApplyTime().getTime() - o1.getApplyTime().getTime()))
                .skip(pageable.getPageNumber() * pageable.getPageSize())
                .limit(pageable.getPageSize()).collect(Collectors.toList());
        Page<CaseApplyHistoryResponse> page = new PageImpl<>(collect, pageable, total);
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "案件注记查询", notes = "案件注记查询")
    @GetMapping(value = "/caseRemark")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<CaseRemarkResponse>> queryCaseRemark(Pageable pageable, @RequestParam String caseNumber) {
        // default sort
        if (!pageable.getSort().isSorted()) {
            Sort sort = new Sort(Sort.Direction.DESC, "createdAt");
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        }
        return ResponseEntity.ok(caseOperatorPageService.queryCaseRemark(pageable, caseNumber));
    }

    /**
     * 查询最近案件注记
     *
     * @param pageable pageable
     * @param caseNumber caseNumber
     * @return ResponseEntity<Page<CaseRemarkResponse>>
     */
    @ApiOperation(value = "查询最近案件注记", notes = "查询最近案件注记")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). "),
            @ApiImplicitParam(name = "caseNumber", dataType = "string", paramType = "query",
                    value = "客户号")
    })
    @GetMapping(value = "/queryRecentCaseRemark")
    public ResponseEntity<Page<CaseRemarkResponse>> queryRecentCaseRemark(@ApiIgnore Pageable pageable,
                                                                          @RequestParam String caseNumber) {
        // default sort
        if (!pageable.getSort().isSorted()) {
            Sort sort = new Sort(Sort.Direction.DESC, "createdAt");
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        }
        return ResponseEntity.ok(caseOperatorPageService.queryRecentCaseRemark(pageable, caseNumber));
    }

    @ApiOperation(value = "添加案件备注", notes = "添加案件备注")
    @PostMapping(value = "/addCaseRemark")
    public ResponseEntity<Void> addCaseRemark(@RequestBody @Valid CaseRemarkAddRequest caseRemarkAddRequest,
                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to add caseRemark {}", caseRemarkAddRequest);
        caseOperatorPageService.addCaseRemark(caseRemarkAddRequest, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "案件备注置顶", notes = "案件备注置顶")
    @GetMapping(value = "/updateCaseRemarkTop")
    public ResponseEntity<Void> updateCaseRemarkTop(@Valid CaseRemarkUpdateRequest request,
                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to updateCaseRemarkTop {}", request);

        caseOperatorPageService.updateCaseRemarkTop(request, userModel);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "催收执行页-获取流转记录", notes = "催收执行页-获取流转记录")
    @GetMapping(value = "/getAllCaseTurnRecords")
    public ResponseEntity<Page<CaseTurnRecordResponse>> getAllCaseTurnRecords(Pageable pageable, CaseTurnRecordRequestBase caseTurnRecordRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        CaseInfo caseInfo = caseOperatorPageService.getCaseInfo(caseTurnRecordRequest.getCaseId());
        caseTurnRecordRequest.setCaseId(caseInfo.getId());
        BooleanBuilder booleanBuilder = caseTurnRecordRequest.generateQueryBuilder();
        Page<CaseTurnRecord> caseTurnRecordRepositoryAll = caseTurnRecordRepository.findAll(booleanBuilder, PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), new Sort(Sort.Direction.DESC, "caseTurnTime")));
        Type type = new TypeToken<List<CaseTurnRecordResponse>>() {
        }.getType();
        List<CaseTurnRecordResponse> telPauseCasePoolResponses = modelMapper.map(caseTurnRecordRepositoryAll.getContent(), type);
        Page<CaseTurnRecordResponse> result = new PageImpl<>(telPauseCasePoolResponses, caseTurnRecordRepositoryAll.getPageable(), caseTurnRecordRepositoryAll.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "更改风险客户标识", notes = "更改风险客户标识")
    @GetMapping(value = "/modifyRiskFlag")
    public ResponseEntity<Void> modifyRiskFlag(@RequestParam("caseId") Long taskId, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to modifyRiskFlag {}", taskId);
        caseOperatorPageService.modifyRiskFlag(taskId, userModel);
        return ResponseEntity.ok().body(null);
    }

//    @ApiOperation(value = "外放总结获取联系人信息", notes = "外放总结获取联系人信息")
//    @PostMapping(value = "/getPersonalContactInfo")
//    public ResponseEntity<PersonalContactsResponse> getPersonalContactInfo(@Valid @RequestBody CaseFollowupRecordAddVisitRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
//        logger.debug("REST request to getPersonalContactInfo {}", request);
//        PersonalContactsResponse personalContactInfo = caseOperatorPageService.getPersonalContactInfo(request);
//        return ResponseEntity.ok().body(personalContactInfo);
//    }

    @ApiOperation(value = "通过案件任务id查看案件当前信息", notes = "通过案件任务id查看案件当前信息")
    @GetMapping(value = "/getCaseInfoRecordIdById")
    public ResponseEntity<Boolean> getCaseInfoRecordIdById(@RequestParam("caseInfoRecordId") Long caseInfoRecordId, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get CaseInfoRecordIdById");
        Boolean flag = caseOperatorPageService.getCaseInfoRecordIdById(caseInfoRecordId, userModel);
        return ResponseEntity.ok().body(flag);
    }

    @ApiOperation(value = "查询最新逾期信息", notes = "查询最新逾期信息")
    @GetMapping(value = "/queryRepayLoanInfo")
    public ResponseEntity<LoanInfoResponse> queryRepayLoanInfo(@RequestParam(name = "caseNumber") String caseNumber,
                                                               @RequestParam(name = "loanNo", required = false) String loanNo) {
        logger.debug("REST request to queryLoanInfo");
        LoanInfoResponse response = caseOperatorPageService.queryRepayLoanInfo(caseNumber, loanNo);
        return ResponseEntity.ok().body(response);
    }

    @ApiOperation(value = "记录稽核信息", notes = "记录稽核信息")
    @PostMapping(value = "/saveOperationLog")
    public ResponseEntity<Void> saveOperationLog(HttpServletRequest request ,@RequestBody CaseQueryRequest caseQueryRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to saveOperationLog");
        //记录稽核信息
        String ipAddr = AddressUtils.getIpAddr(request);
        caseOperatorPageService.saveCaseQueryOperation(userModel,caseQueryRequest.getCaseNumber(),caseQueryRequest.getEventType(),caseQueryRequest.getEventDetail(),ipAddr);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "还款交易查询", notes = "还款交易查询")
    @PostMapping(value = "/queryRepayApply")
    public ResponseEntity<QueryRepayApplyResponse> queryRepayApply(
            @Valid @RequestBody QueryRepayApplyRequest request,
            @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("start queryRepayApply...");
        QueryRepayApplyResponse response = caseOperatorPageService.queryRepayApply(request, userModel);
        return ResponseEntity.ok().body(response);
    }

    @ApiOperation(value = "还款交易明细查询", notes = "还款交易明细查询")
    @PostMapping(value = "/queryDeductBill")
    public ResponseEntity<QueryDeductBillResponse> queryDeductBill(
            @RequestBody QueryDeductBillRequest request,
            @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("start queryDeductBill...");
        QueryDeductBillResponse response = caseOperatorPageService.queryDeductBill(request, userModel);
        return ResponseEntity.ok().body(response);
    }

    /**
     * 查询脱敏后的银行卡信息列表
     *
     * @param uid uid
     * @return ResponseEntity<CardResponse>
     */
    @ApiOperation(value = "查询脱敏后的银行卡信息列表", notes = "查询脱敏后的银行卡信息列表")
    @GetMapping("/queryDesensitizationCardList")
    public ResponseEntity<CardResponse> queryDesensitizationCardList(@RequestParam String uid, @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(cardService.queryDesensitizationCardList(uid, userModel));
    }

    @ApiOperation(value = "查询客服进线记录", notes = "查询客服进线记录")
    @GetMapping("/KFInboundRecord/list")
    public PageCommonResponse<KFInboundRecordResp> getKFInboundRecord(@Valid KfInboundRequest req) {
        return caseOperatorPageService.getKFInboundRecord(req);
    }

    /**
     * 关联案件列表
     *
     * @param req req
     * @return PageResponse<HistoryMedCaseInfoResp>
     */
    @ApiOperation(value = "关联案件列表", notes = "关联案件列表")
    @PostMapping("/relationCaseList")
    public cn.caijiajia.aresplus.dto.common.PageResponse<AresHistoryMedCaseInfoResp> relationCaseList(@RequestBody @Valid HistoryMedCaseInfoReq req,
                                                 @ApiIgnore @CurrentOperator UserModel userModel
    ) {
        req.setTenantCode(userModel.getSelectTenantCode());
        cn.caijiajia.aresplus.dto.common.PageResponse<HistoryMedCaseInfoResp> list = caseInfoFeignClient.relationCaseList(req);
        if (Objects.isNull(list) || CollectionUtils.isEmpty(list.getContent())) {
            return cn.caijiajia.aresplus.dto.common.PageResponse.of(null, list.getTotalElements(), list.getTotalPages());
        }
        List<HistoryMedCaseInfoResp> content = list.getContent();
        List<AresHistoryMedCaseInfoResp> resList = new ArrayList<>(content.size());
        for (HistoryMedCaseInfoResp resp: list.getContent()) {
            AresHistoryMedCaseInfoResp newResponse =  new AresHistoryMedCaseInfoResp();
            MyBeanUtils.copyProperties(resp, newResponse);
            resList.add(newResponse);
        }
        return cn.caijiajia.aresplus.dto.common.PageResponse.ofPageSize(resList, list.getTotalElements(), list.getTotalPages());
    }

    /**
     * 结案
     *
     * @param req req
     * @return ResponseEntity<Void>
     */
    @ApiOperation(value = "调解案件结案", notes = "调解案件结案")
    @PostMapping("/medCaseClose")
    public ResponseEntity<Map<String, String>> medCaseClose(@RequestBody @Valid MedCaseInfoCloseReq req, @ApiParam(hidden = true) @CurrentOperator UserModel userModel) {
        caseInfoFeignClient.medCaseClose(req, userModel.getToken());
        //构建返回成功的map
        Map<String, String> resultMap = new HashMap<>();
        resultMap.put("result", "200");
        resultMap.put("msg", "结案申请成功");

        return ResponseEntity.ok().body(resultMap);
    }

    /**
     * 获取不同的呼叫类型
     * @return List<ConstantConfigResponse>
     */
    @ApiOperation(value = "获取不同的呼叫类型", notes = "获取不同的呼叫类型")
    @GetMapping("/getCallType")
    public List<ConstantConfigResponse> getCallType() {
        return caseOperatorPageService.getCallType();
    }

    /**
     * 新增案件黑名单
     *
     * @param req req
     * @return CommonResult<BlackCaseAddResp>
     */
    @ApiOperation("新增案件黑名单")
    @PostMapping("/black/add")
    public CommonResult<BlackCaseAddResp> addBlackCase(@RequestBody BlackCaseAddReq req,
                                                       @ApiParam(hidden = true) @CurrentOperator UserModel userModel) {
        // 新增
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        CommonResult<BlackCaseAddResp> result = caseAuthService.addBlackCase(req);
        // 加载缓存
        caseAuthService.checkBlackCase(req.getCaseNumber());
        return result;
    }

    /**
     * 删除案件黑名单
     *
     * @param req req
     * @return CommonResult<BlackCaseDelResp>
     */
    @ApiOperation("删除案件黑名单")
    @PostMapping("/black/del")
    public CommonResult<BlackCaseDelResp> delBlackCase(@RequestBody BlackCaseDelReq req,
                                                       @ApiParam(hidden = true) @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));
        return caseAuthService.delBlackCase(req);
    }

    /**
     * 检查案件黑名单及停催访问
     *
     * @param req req
     * @return CommonResult<BlackCaseCheckResp>
     */
    @ApiOperation("检查案件黑名单及停催访问权限")
    @PostMapping("/black/check")
    public CommonResult<BlackCaseCheckResp> checkBlackCase(@RequestBody BlackCaseCheckReq req,
                                                           @ApiParam(hidden = true) @CurrentOperator UserModel userModel) {
        // 检查
        String caseAccess = caseAuthComponent.checkCaseAccess(req.getCaseNumber(), userModel.getDataAuth());
        // 构建返回结果
        BlackCaseCheckResp resp = new BlackCaseCheckResp();
        resp.setBlackCaseFlag(caseAccess);
        return CommonResultUtil.success(resp);
    }

    /**
     * 人工发起失联修复报送
     *
     * @param req 报送请求
     * @param userModel 当前操作人
     * @return 报送响应
     */
    @ApiOperation("人工发起失联修复报送")
    @PostMapping(value = "/lostContact/submit")
    public CommonResult<LostContactSubmitResponse> submitLostContact(@Valid @RequestBody LostContactSubmitRequest req,
                                                                     @ApiParam(hidden = true) @CurrentOperator UserModel userModel) {
        req.setBaseUserModel(UserUtil.getSimpleBaseUserModel(userModel));

        return caseInfoFeignClient.submitLostContact(req);
    }

}
