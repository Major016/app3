package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalFileReq;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalMyRecordReq;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalSensitiveDetailReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalFileResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalMyRecordResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalSensitiveDetailResp;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.AccessLimit;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.resource.FileResource;
import cn.fintecher.fplms.service.service.CaseApplyRecordService;
import cn.fintecher.fplms.service.service.CaseCancelService;
import cn.fintecher.fplms.service.service.CaseInfoService;
import cn.fintecher.fplms.service.service.CasePauseActiveService;
import cn.fintecher.fplms.service.service.enums.StopActionEnum;
import cn.fintecher.fplms.service.service.enums.StopTypeEnum;
import cn.fintecher.fplms.service.utils.AddressUtils;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Splitter;
import com.google.common.reflect.TypeToken;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: qijigui
 * @Date: 2018-10-09 14:54
 * @Description: 审批管理相关接口
 */
@RestController
@RequestMapping("/api/caseApplyRecord")
@Api(value = "审批管理相关接口")
public class CaseApplyRecordController {

    private static final Logger logger = LoggerFactory.getLogger(CaseApplyRecordController.class);

    @Autowired
    private CaseApplyRecordService caseApplyRecordService;
    @Autowired
    private CaseApplyRecordRepository caseApplyRecordRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private CaseApplyRecordHistoryRepository caseApplyRecordHistoryRepository;
    @Autowired
    private FileResource commonClient;

    @Autowired
    private ConstantConfigRepository constantConfigRepository;

    @Autowired
    private OutSourceBatchRecordTempRepository batchRecordTempRepository;
    @Autowired
    private HorizontalUltraViresAuth horizontalUltraViresAuth;

    @Autowired
    private StopCollectionRecordRepository stopCollectionRecordRepository;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private CaseInfoService caseInfoService;

    private final CasePauseActiveService casePauseActiveService;
    private final CaseCancelService caseCancelService;

    @Autowired
    private SystemBasisFeignClient systemBasisFeignClient;


    public CaseApplyRecordController(CasePauseActiveService casePauseActiveService
            , CaseCancelService caseCancelService) {
        this.casePauseActiveService = casePauseActiveService;
        this.caseCancelService = caseCancelService;
    }

    @ApiOperation(value = "暂停催收申请", notes = "暂停催收申请")
    @PostMapping(value = "/applyPauseCase")
    public ResponseEntity<ApplyResponse> applyPauseCase(@RequestBody @Valid PauseCaseRequest pauseCaseRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        return null;
    }

    @ApiOperation(value = "催收激活申请", notes = "催收激活申请")
    @PostMapping(value = "/applyPauseCaseActive")
    public ResponseEntity<Void> applyPauseCaseActive(@RequestBody @Valid PauseCaseActiveRequest pauseCaseActiveRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        return null;
    }

    @ApiOperation(value = "留案申请", notes = "留案申请")
    @PostMapping(value = "/applyLeaveCase")
    public ResponseEntity<ApplyResponse> applyLeaveCase(@RequestBody ApplyCaseStayRequest applyCaseStayRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        return null;
    }

    @ApiOperation(value = "业务查询--留案记录日志查询", notes = "业务查询--留案记录日志查询")
    @GetMapping(value = "/getAllCaseStayQueryLog")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<CaseStayQueryLogResponse>> getAllCaseStayQueryLog(CaseStayQueryLogRequest caseStayQueryLogRequest, @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.info("caseCancelQueryLogRequest:{},pageable:{}", caseStayQueryLogRequest, pageable);
        Page<CaseStayQueryLogResponse> allCaseStayQueryLog = caseCancelService.getAllCaseStayQueryLog(caseStayQueryLogRequest, userModel, pageable);
        return ResponseEntity.ok().body(allCaseStayQueryLog);
    }

    @ApiOperation(value = "催收执行页-快捷菜单-申请协催", notes = "催收执行页-快捷菜单-申请协催")
    @PostMapping(value = "/applyCaseAssist")
    public ResponseEntity<ApplyResponse> applyCaseAssist(@RequestBody CaseAssistApplyRequest caseAssistApplyRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        return null;
    }

    @ApiOperation(value = "协催留案申请", notes = "协催留案申请")
    @PostMapping(value = "/applyAssistLeaveCase")
    public ResponseEntity<ApplyResponse> applyAssistLeaveCase(@RequestBody ApplyCaseStayRequest applyCaseStayRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        return null;
    }

    @ApiOperation(value = "委外回收-申请流转申请", notes = "委外回收-申请流转申请")
    @PostMapping(value = "/applyCirculationCase")
    public ResponseEntity<ApplyResponse> applyCirculationCase(@RequestBody CaseTurnApplyRequest recoveryCasePoolRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        return null;
    }

    @AccessLimit(seconds=5000,maxCount=1,needLogin=true)
    @ApiOperation(value = "审批管理-我的审核-审批", notes = "审批管理-我的审核-审批")
    @PostMapping(value = "/dealApply")
    public ResponseEntity<Map<String,Object>> dealApply(@Valid @RequestBody DealApplyRequest dealApplyRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.info("REST to request to deal apply : {}", dealApplyRequest);
        Map<String, Object> objectObjectHashMap = new HashMap<>();
        caseApplyRecordService.tryApprove(dealApplyRequest, userModel);
        objectObjectHashMap.put("result","200");
        objectObjectHashMap.put("description","成功！");
        return ResponseEntity.ok().body(objectObjectHashMap);
    }

    @ApiOperation(value = "手动回收", notes = "手动回收")
    @PostMapping(value = "/handRecover")
    public ResponseEntity<Map<String,Object>> handRecover(@Validated @RequestBody HandRecoveryRequest handRecoveryRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.info("REST to request to deal dealApply : {}", handRecoveryRequest);
        Map<String, Object> objectObjectHashMap = new HashMap<>();
        handRecoveryRequest.getCaseNumber().forEach(e->{
            casePauseActiveService.handRecovery(e,handRecoveryRequest.getType(), userModel);
        });
        objectObjectHashMap.put("result","200");
        objectObjectHashMap.put("description","成功！");


        horizontalUltraViresAuth.updateCaseListAuth(handRecoveryRequest.getCaseNumber());
        return ResponseEntity.ok().body(objectObjectHashMap);
    }

    @ApiOperation(value = "申请审批历史记录", notes = "申请审批历史记录")
    @GetMapping(value = "/queryApplyRecordHistoryList")
    public ResponseEntity<List<CaseApplyHistoryResponse>> recordHistory(@RequestParam String applyNo,
                                                                        @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST to request to query record history : {}", applyNo);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QCaseApplyRecordHistory.caseApplyRecordHistory.applyNo.eq(applyNo));
        Iterable<CaseApplyRecordHistory> caseApplyRecordHistories = caseApplyRecordHistoryRepository.findAll(booleanBuilder, new Sort(Sort.Direction.ASC, "approvalTime"));
        Type listType = new TypeToken<List<CaseApplyHistoryResponse>>() {
        }.getType();
        List<CaseApplyHistoryResponse> caseApplyRecordResponses = modelMapper.map(IterableUtils.toList(caseApplyRecordHistories), listType);
        return ResponseEntity.ok().body(caseApplyRecordResponses);
    }

    @ApiOperation(value = "根据业务ID查询申请审批历史记录", notes = "根据业务ID查询申请审批历史记录")
    @GetMapping(value = "/recordHistoryByTaskId")
    public ResponseEntity<List<CaseApplyHistoryResponse>> recordHistoryByTaskId(@RequestParam Long caseTaskId, @RequestParam String applyCategory,
                                                                                @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST to request to query record history : {}", caseTaskId);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (StringUtils.isNotEmpty(applyCategory)) {
            booleanBuilder.and(QCaseApplyRecordHistory.caseApplyRecordHistory.applyCategory.eq(ApplyCategory.valueOf(applyCategory)));
        }
        Iterable<CaseApplyRecordHistory> caseApplyRecordHistories = caseApplyRecordHistoryRepository.findAll(booleanBuilder, new Sort(Sort.Direction.ASC, "approvalTime"));
        Type listType = new TypeToken<List<CaseApplyHistoryResponse>>() {
        }.getType();
        List<CaseApplyHistoryResponse> caseApplyRecordResponses = modelMapper.map(IterableUtils.toList(caseApplyRecordHistories), listType);
        return ResponseEntity.ok().body(caseApplyRecordResponses);
    }


    @ApiOperation(value = "审批管理-我的审核-获取所有审核记录", notes = "审批管理-我的审核-获取所有审核记录")
    @GetMapping(value = "/getAllCaseApplyRecords")
    public ResponseEntity<Page<CaseApplyRecordResponse>> getAllCaseApplyRecords(CaseApplyRecordRequestBase caseApplyRecordRequest, @ApiIgnore @CurrentOperator UserModel userModel,
                                                                                Pageable pageable) {
        logger.debug("REST to request to get all case apply records : {}", caseApplyRecordRequest);
        BooleanBuilder booleanBuilder = caseApplyRecordRequest.generateQueryBuilder();
        Page<CaseApplyRecord> caseApplyRecordRepositoryAll = caseApplyRecordRepository.findAll(booleanBuilder, pageable);
        Type listType = new TypeToken<List<CaseApplyRecordResponse>>() {
        }.getType();
        List<CaseApplyRecordResponse> caseApplyRecordResponses = modelMapper.map(caseApplyRecordRepositoryAll.getContent(), listType);

        for (CaseApplyRecordResponse applyRecordResponse : caseApplyRecordResponses) {
            Splitter splitter = Splitter.on(",").trimResults();
            List<String> userIds = splitter.splitToList(applyRecordResponse.getCheckUserLinked()).stream().filter(id -> !"".equals(id)).collect(Collectors.toList());
            applyRecordResponse.setCheckUserLinkedList(userIds);
            List<CaseApplyRecordResponse.FileInfo> list = new ArrayList<>();
            if (StringUtils.isNotBlank(applyRecordResponse.getFileIds())) {
                Arrays.stream(applyRecordResponse.getFileIds().split(",")).forEach(e -> {
                    Long id = Long.parseLong(e);
                    UploadFile uploadFile = commonClient.getFileById(id);
                    if (!Objects.isNull(uploadFile)) {
                        CaseApplyRecordResponse.FileInfo fileInfo = new CaseApplyRecordResponse().new FileInfo();
                        fileInfo.setFileId(id.toString());
                        fileInfo.setFileName(uploadFile.getOriginalName());
                        fileInfo.setUrl(uploadFile.getUrl());
                        list.add(fileInfo);
                    }
                });
            }
            applyRecordResponse.setFileInfoList(list);
        }
        Page<CaseApplyRecordResponse> result = new PageImpl<>(caseApplyRecordResponses, caseApplyRecordRepositoryAll.getPageable(), caseApplyRecordRepositoryAll.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "审批管理-我的审核-获取账户审批详情", notes = "审批管理-我的审核-获取账户审批详情")
    @GetMapping(value = "/getAccountApplyDetails")
    public ResponseEntity<CaseApplyRecordResponse> getAccountApplyDetails(@RequestParam(value = "applyId") Long applyId,
                                                                          @ApiIgnore @CurrentOperator UserModel userModel) {
        CaseApplyRecordResponse response = caseApplyRecordService.getAccountApplyDetails(applyId, userModel);
        return ResponseEntity.ok().body(response);
    }

    @ApiOperation(value = "流转申请", notes = "流转申请")
    @PostMapping(value = "/applyTurnCase")
    public ResponseEntity<ApplyResponse> applyTurnCase(@RequestBody CaseTurnApplyRequest caseTurnApplyRequest, @ApiIgnore @CurrentOperator UserModel userModel) {

        return null;
    }

    @ApiOperation(value = "催收执行页-地址簿-外访撤回", notes = "催收执行页-地址簿-外访撤回")
    @GetMapping(value = "/revertVisitAssist")
    public ResponseEntity<Void> revertVisitAssist(@RequestParam Long caseId,
                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to revert case visit {}", caseId);
        caseApplyRecordService.revertVisitAssist(caseId);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "审批详情-客户停催查询接口", notes = "客户停催查询接口")
    @GetMapping(value = "/getCaseStopRecord")
    public ResponseEntity<List<CaseApplyStopRecordResponse>> getCaseStopRecord(@RequestParam String applyNo, @RequestParam String applyType) {
        String[] split = applyNo.split(",");

        ArrayList<String> applyNoList = new ArrayList<>(Arrays.asList(split));

        BooleanBuilder applyBuilder = new BooleanBuilder();
        applyBuilder.and(QCaseApplyRecord.caseApplyRecord.applyNo.in(applyNoList));
        Iterable<CaseApplyRecord> caseApplyRecordIterable = caseApplyRecordRepository.findAll(applyBuilder);
        if (!caseApplyRecordIterable.iterator().hasNext()) {
            return ResponseEntity.ok().body(Collections.emptyList());
        }
        List<CaseApplyStopRecordResponse> result = new ArrayList<>();
        for (CaseApplyRecord caseApplyRecord : caseApplyRecordIterable) {
            BooleanBuilder stopRecordBuilder = new BooleanBuilder();
            stopRecordBuilder.and(QStopCollectionRecord.stopCollectionRecord.applyNo.eq(caseApplyRecord.getApplyNo()));

            Long id = caseApplyRecord.getId();
            String fileIdEn = null;
            try {
                //查看是否有图片
                fileIdEn = systemBasisFeignClient.findOneByUnionIdAndCategory(id, "APPLY_PAUSE_CASE");
            } catch (Exception e) {
                logger.warn("查询图片异常 caseApplyRecord.id：{}", id, e);
            }

            Iterable<StopCollectionRecord> stopCollectionRecordIterable = stopCollectionRecordRepository.findAll(stopRecordBuilder);
            if (stopCollectionRecordIterable.iterator().hasNext()) {
                CaseApplyStopRecordResponse response = new CaseApplyStopRecordResponse();
                StopCollectionRecord next = stopCollectionRecordIterable.iterator().next();
                response.setIdEn(fileIdEn);
                response.setApplyNo(next.getApplyNo());
                response.setCaseNumber(next.getCaseNumber());
                CaseInfo caseInfo = caseInfoService.findCaseInfo(next.getCaseNumber());
                response.setCustomerName(Objects.nonNull(caseInfo) ? caseInfo.getCustomerName() : "");
                response.setStopExpireDate(next.getStopEndDate());
                response.setApplyReason(next.getReason());
                response.setRemark(next.getRemark());
                Optional.ofNullable(next.getContId()).ifPresent(contId -> {
                    Optional<PersonalContact> personalContactOptional = personalContactRepository.findById(contId);
                    personalContactOptional.ifPresent(personalContact -> {
                        response.setPausePhone(PrivacyUtil.encryptMobile(personalContact.getContValue()));
                        response.setSocialRelation(personalContact.getSocialRelation());
                    });
                });
                result.add(response);
            }
            // 如果查不到,代表历史版本,数据无法根据applyNo关联,只能通过停催开始时间来参考(适配历史版本)
            else {
                BooleanBuilder stopRecordBuilder2 = new BooleanBuilder();
                stopRecordBuilder2.and(QStopCollectionRecord.stopCollectionRecord.caseNumber.eq(caseApplyRecord.getCaseNumber()));
                stopRecordBuilder2.and(QStopCollectionRecord.stopCollectionRecord.stopType.eq(StopTypeEnum.CASE.getType()));
                String dateTime = DateUtils.convert2Str(caseApplyRecord.getApplyTime(), DateUtils.YMD2);
                Date date = DateUtils.parseDateTime(dateTime, DateUtils.YMD2);
                stopRecordBuilder2.and(QStopCollectionRecord.stopCollectionRecord.stopBizDate.eq(date));
                if (Objects.equals(caseApplyRecord.getApplyCategory(), ApplyCategory.CASE_STOP) || Objects.equals(caseApplyRecord.getApplyCategory(), ApplyCategory.CASE_MEDIATE)) {
                    stopRecordBuilder2.and(QStopCollectionRecord.stopCollectionRecord.stopAction.eq(StopActionEnum.STOP.getAction()));
                } else if (Objects.equals(caseApplyRecord.getApplyCategory(), ApplyCategory.CASE_STOP_REMOVE) || Objects.equals(caseApplyRecord.getApplyCategory(), ApplyCategory.CASE_MEDIATE_REMOVE)) {
                    stopRecordBuilder2.and(QStopCollectionRecord.stopCollectionRecord.stopAction.eq(StopActionEnum.STOP_REMOVE.getAction()));
                }
                Iterable<StopCollectionRecord> iterable = stopCollectionRecordRepository.findAll(stopRecordBuilder2);
                CaseApplyStopRecordResponse response = new CaseApplyStopRecordResponse();
                response.setApplyNo(caseApplyRecord.getApplyNo());
                response.setCaseNumber(caseApplyRecord.getCaseNumber());
                CaseInfo caseInfo = caseInfoService.findCaseInfo(caseApplyRecord.getCaseNumber());
                response.setCustomerName(Objects.nonNull(caseInfo) ? caseInfo.getCustomerName() : "");
                response.setApplyReason(caseApplyRecord.getApplyDescription());
                response.setRemark(caseApplyRecord.getRemark());
                response.setIdEn(fileIdEn);
                if (iterable.iterator().hasNext()) {
                    response.setStopExpireDate(iterable.iterator().next().getStopEndDate());
                }
                result.add(response);
            }

        }

        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "委外查询接口", notes = "委外查询接口")
    @GetMapping(value = "/getBatchRecord")
    public ResponseEntity< List<OutSourceBatchRecordTemp>> getBatchRecord(@RequestParam String applyNo) {
        logger.info("REST to request to get all case apply records : {}", applyNo);
        Iterable<OutSourceBatchRecordTemp> all = batchRecordTempRepository.findAll(QOutSourceBatchRecordTemp.outSourceBatchRecordTemp.applyNo.in(applyNo.split(",")));
        List<OutSourceBatchRecordTemp> list = IterableUtils.toList(all);
            if (!list.isEmpty()){
                list.stream().forEach(batchNoRecord ->{
                    batchNoRecord.setHandLevel(constantConfigRepository.findParamNameByCode(batchNoRecord.getHandLevel()));
                });
            }
        return ResponseEntity.ok().body(list);
    }

    @ApiOperation(value = "审批管理-审批查询", notes = "审批管理-审批查询")
    @GetMapping(value = "/queryAllApplyRecord")
    public Page<CaseApplyRecordResponse> queryAllApplyRecord(CaseApplyRecordRequestBase caseApplyRecordRequest, Pageable pageable,
                                                             @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseApplyRecordService.queryAllApplyRecord(caseApplyRecordRequest, pageable);
    }

    @ApiOperation(value = "审批管理-我的申请", notes = "审批管理-我的申请")
    @GetMapping(value = "/queryMyApplyRecord")
    public cn.caijiajia.aresplus.dto.common.PageResponse<ApprovalMyRecordResp> queryMyApplyRecord(ApprovalMyRecordReq req,
                                                                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseApplyRecordService.queryMyApplyRecord(req, userModel);
    }

    @ApiOperation(value = "审批管理-我的审批-待处理", notes = "审批管理-我的审批-待处理")
    @GetMapping(value = "/queryApprovalPendingRecord")
    public Page<CaseApplyRecordResponse> queryApprovalPendingRecord(CaseApplyRecordRequestBase caseApplyRecordRequest, Pageable pageable,
                                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseApplyRecordService.queryApprovalPendingRecord(caseApplyRecordRequest, pageable, userModel);
    }

    @ApiOperation(value = "审批管理-我的审批-已处理", notes = "审批管理-我的审批-已处理")
    @GetMapping(value = "/queryApprovalHistory")
    public Page<CaseApplyRecordResponse> queryApprovalHistory(CaseApplyRecordRequestBase caseApplyRecordRequest, Pageable pageable,
                                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseApplyRecordService.queryApprovalHistory(caseApplyRecordRequest, pageable, userModel);
    }

    @ApiOperation(value = "审批管理-审批申请详情", notes = "审批管理-审批申请详情")
    @GetMapping(value = "/apply/detail")
    public ApplyDetailResponse<?> getApplyDetail(@RequestParam String applyNo, @ApiParam(hidden = true) @CurrentOperator UserModel userModel) {
        return caseApplyRecordService.getApplyDetail(applyNo, userModel);
    }

    /**
     * 获取审批敏感数据
     *
     * @param req       req
     * @param userModel userModel
     * @param request   request
     * @return ApprovalSensitiveDetailResp
     */
    @ApiOperation(value = "审批管理-获取审批敏感数据", notes = "审批管理-获取审批敏感数据")
    @GetMapping(value = "/apply/sensitive/data/get")
    public ApprovalSensitiveDetailResp getApplyDetail(ApprovalSensitiveDetailReq req,
                                                      @ApiParam(hidden = true) @CurrentOperator UserModel userModel,
                                                      HttpServletRequest request) {
        // 获取Ip
        req.setIp(AddressUtils.getIpAddr(request));
        return caseApplyRecordService.getApprovalSensitiveData(req, userModel);
    }

    /**
     * 审批申请获取审批文件
     *
     * @param req       req
     * @param userModel userModel
     * @param request   request
     * @return byte
     * @throws UnsupportedEncodingException
     */
    @ApiOperation(value = "审批管理-审批申请获取审批文件", notes = "审批管理-审批申请获取审批文件")
    @GetMapping(value = "/apply/file/download")
    public ResponseEntity<?> getApprovalFile(ApprovalFileReq req,
                                             @ApiIgnore @CurrentOperator UserModel userModel,
                                             HttpServletRequest request) throws UnsupportedEncodingException {
        // 获取Ip
        req.setIp(AddressUtils.getIpAddr(request));
        // 获取文件
        ApprovalFileResp resp = caseApplyRecordService.getApprovalFile(req, userModel);
        // 校验resp
        if (resp == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
        }
        // 校验文件
        FileInfo file = resp.getFile();
        if (file == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
        }
        String fileName = file.getFileName();
        String fileBase64 = file.getFileBase64();
        // 校验文件内容
        if (StringUtils.isBlank(fileBase64)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
        }
        // 解码Base64字符串
        byte[] bytes = Base64.getDecoder().decode(fileBase64);
        // 创建一个ByteArrayResource来包装字节数组
        ByteArrayResource resource = new ByteArrayResource(bytes);
        // 构建响应实体
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + URLEncoder.encode(fileName, "utf-8"))
                .body(resource);
    }

}

