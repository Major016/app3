package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.synthesize.SynthesizeQueryReq;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.model.DataDict;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.OperatorUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.QSmsTemplate;
import cn.fintecher.fplms.entity.managentment.SmsTemplate;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.MessageSendRecordRepository;
import cn.fintecher.fplms.service.repository.SmsRecordRepository;
import cn.fintecher.fplms.service.repository.SmsTemplateRepository;
import cn.fintecher.fplms.service.resource.UserResource;
import cn.fintecher.fplms.service.service.AresGrayService;
import cn.fintecher.fplms.service.service.SynthesizeQueryService;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author
 */
@Slf4j
@RestController
@RequestMapping("/api/synthesizeQuery")
@Api(value = "综合业务查询")
public class SynthesizeQueryController {

    private static final Logger logger = LoggerFactory.getLogger(SynthesizeQueryController.class);
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private MessageSendRecordRepository messageSendRecordRepository;
    @Autowired
    private UserResource managementClient;
//    @Autowired
//    private CaseTelRecordRepository caseTelRecordRepository;
    @Autowired
    private SynthesizeQueryService synthesizeQueryService;
    @Autowired
    private SmsRecordRepository smsRecordRepository;

    @Autowired
    private SmsTemplateRepository smsTemplateRepository;
    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;

    @Autowired
    private AresGrayService aresGrayService;
    @javax.annotation.Resource
    private CaseInfoFeignClient caseInfoFeignClient;
    @javax.annotation.Resource
    private SwitchConfigs switchConfigs;

    @ApiOperation(value = "综合管理-综合查询", notes = "综合管理-综合查询")
    @PostMapping(value = "/caseSearch")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<?> synthesizeCaseQuery(Pageable pageable, @RequestBody SynthesizeQueryRequest request,
                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        // 是否Es总开关：关闭
        if (cn.caijiajia.collectionbase.enums.CommonFlag.NO.getCodeIntValue().equals(switchConfigs.getEsSwitch())) {
            // 查询Mysql
            return ResponseEntity.ok(synthesizeQueryService.synthesizeCaseQuery(userModel, request, pageable));
        }
        try {
            // 默认查询Es
            SynthesizeQueryReq req = modelMapper.map(request, new TypeToken<SynthesizeQueryReq>() {
            }.getType());
            AllocatedStatus allocatedStatus = request.getAllocatedStatus();
            if (allocatedStatus != null) {
                req.setAllocatedStatus(allocatedStatus.name());
            }
            req.setPage(pageable.getPageNumber() + 1);
            req.setSize(pageable.getPageSize());
            // 创建一个BaseUserModel
            BaseUserModel baseUserModel = new BaseUserModel();
            baseUserModel.setUserId(userModel.getUserId());
            baseUserModel.setIsAdmin(userModel.getIsAdmin());
            baseUserModel.setDataAuthDeptIds(userModel.getDataAuthDeptIds());
            baseUserModel.setSelectTenantCode(userModel.getSelectTenantCode());
            baseUserModel.setDeptId(userModel.getDeptId());
            baseUserModel.setDeptAllUserId(userModel.getDeptAllUserId());
            req.setBaseUserModel(baseUserModel);
            return ResponseEntity.ok(caseInfoFeignClient.synthesizeCasePool(req));
        } catch (Exception e) {
            log.warn("query from es error", e);
            // 查询Mysql
            return ResponseEntity.ok(synthesizeQueryService.synthesizeCaseQuery(userModel, request, pageable));
        }
    }

    @ApiOperation(value = "下一个客户号", notes = "下一个客户号")
    @PostMapping(value = "/queryNextCaseInfo")
    public ResponseEntity<Map<String, Object>> queryNextCaseInfo(Pageable pageable, @RequestBody SynthesizeQueryRequest request,
                                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get queryNextCaseInfo");
        Map<String, Object> result = synthesizeQueryService.queryNextCaseInfo(pageable, request, userModel);
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "案件流转记录查询", notes = "案件流转记录查询")
    @GetMapping(value = "/queryCaseTurnRecord")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public Object queryCaseTurnRecord(Pageable pageable, CaseTurnRecordQueryRequest request,
                                                                           @ApiIgnore @CurrentOperator UserModel userModel) {
        //综合查询
        cn.caijiajia.aresplus.dto.req.synthesize.CaseTurnRecordQueryRequest caseTurnRecordQueryRequest = new cn.caijiajia.aresplus.dto.req.synthesize.CaseTurnRecordQueryRequest();
        caseTurnRecordQueryRequest.setCaseNumber(request.getCaseNumber());
        caseTurnRecordQueryRequest.setTurnProperty(request.getTurnProperty() == null ? null : request.getTurnProperty().name());
        caseTurnRecordQueryRequest.setUid(request.getUid());
        caseTurnRecordQueryRequest.setPage(pageable.getPageNumber() +1);
        caseTurnRecordQueryRequest.setSize(pageable.getPageSize());
        caseTurnRecordQueryRequest.setCreatedAtStart(request.getCreatedAtStart());
        caseTurnRecordQueryRequest.setCreatedAtEnd(request.getCreatedAtEnd());
        return aresPlusFeignClient.queryCaseTurnRecord(caseTurnRecordQueryRequest, userModel.getToken());
    }

    @ApiOperation(value = "InBound查询", notes = "InBound查询")
    @PostMapping(value = "/inBoundQuery")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<?> inBoundQuery(Pageable pageable, @RequestBody InBoundQueryRequest request,
                                                                   @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.info("request to inBoundQuery:{}", request);
        if (StringUtils.isEmpty(request.getCaseNumber())
                && StringUtils.isEmpty(request.getOrderNo())
                && StringUtils.isEmpty(request.getUid())
                && StringUtils.isEmpty(request.getUidList())
                && StringUtils.isEmpty(request.getIdCard())
                && StringUtils.isEmpty(request.getMobileNo())
                && StringUtils.isEmpty(request.getPersonalName())
                && StringUtils.isEmpty(request.getApiCnlLst())
                && StringUtils.isEmpty(request.getApiCustomer())
                && CollectionUtils.isEmpty(request.getCaseNumberList())
        ) {
            return ResponseEntity.ok().body(null);
        }
        if (aresGrayService.isInoundSearchGrayUser(userModel.getUserId())) {
            cn.caijiajia.aresplus.dto.req.synthesize.InBoundQueryRequest req = modelMapper.map(request, new TypeToken<cn.caijiajia.aresplus.dto.req.synthesize.InBoundQueryRequest>() {
            }.getType());
            req.setPage(pageable.getPageNumber() + 1);
            req.setSize(pageable.getPageSize());
            cn.caijiajia.aresplus.dto.common.PageResponse<cn.caijiajia.aresplus.dto.resp.synthesize.InBoundQueryResponse> response = aresPlusFeignClient.inboundQuery(req, userModel.getToken());
            PageDataResponse<cn.caijiajia.aresplus.dto.resp.synthesize.InBoundQueryResponse> pageDataResponse = new PageDataResponse<>();
            pageDataResponse.setTotalPages(response.getTotalPages());
            pageDataResponse.setTotalElements(response.getTotalElements());
            pageDataResponse.setContent(response.getContent());
            return ResponseEntity.ok().body(pageDataResponse);
        }
        Page<InBoundQueryResponse> page = synthesizeQueryService.inBoundQuery(userModel, request, pageable);
        return ResponseEntity.ok().body(page);
    }

    /**
     * 分页查询短信发送记录
     */
    @PostMapping("/smsRecordQuery")
    @ApiOperation(value = "分页查询短信发送记录", notes = "分页查询短信发送记录")
    public ResponseEntity<Page<SmsRecordResponse>> smsRecordQuery(@RequestBody SmsRecordQueryRecord request,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to find all tag logs,{}", request);
        Sort sort = new Sort(Sort.Direction.DESC, "createdAt");
        Pageable pageableNew = PageRequest.of(request.getPage(), request.getSize(), sort);
        if (!StringUtils.isEmpty(request.getUid())) {
            Optional<CaseInfo> one = caseInfoRepository.findOne(QCaseInfo.caseInfo.uid.eq(request.getUid()));
            if (one.isPresent()) {
                one.ifPresent(caseInfo -> request.setCaseNumber(caseInfo.getCaseNumber()));
            } else {
                return ResponseEntity.ok().body(new PageImpl<>(new ArrayList<>(), pageableNew, 0));
            }
        }

        BooleanBuilder builder = request.generateQueryBuilder();

        // toB版本后，只查对应登录态租户的短信模板下的短信流水
        BooleanBuilder templateBuilder = new BooleanBuilder();
        templateBuilder.and(QSmsTemplate.smsTemplate.tenantCode.eq(userModel.getSelectTenantCode()));
        Iterable<SmsTemplate> iterable = smsTemplateRepository.findAll(templateBuilder);
        List<SmsTemplate> smsTemplateList = IterableUtils.toList(iterable);
        if (CollectionUtils.isEmpty(smsTemplateList)) {
            return ResponseEntity.ok().body(new PageImpl<>(new ArrayList<>(), pageableNew, 0));
        }
        builder.and(QSmsRecord.smsRecord.templateCode.in(smsTemplateList.stream().map(SmsTemplate::getTemplateCode).collect(Collectors.toList())));

        Page<SmsRecord> smsRecords = smsRecordRepository.findAll(builder, pageableNew);
        List<SmsRecord> aList = smsRecords.getContent();

        List<SmsRecordResponse> recordResponseList = new ArrayList<>();
        aList.forEach(smsRecord -> {
            SmsRecordResponse recordResponse = new SmsRecordResponse();
            BeanUtils.copyProperties(smsRecord, recordResponse);

            Optional<CaseInfo> one = caseInfoRepository.findOne(QCaseInfo.caseInfo.caseNumber.eq(smsRecord.getCaseNumber()));
            if (one.isPresent()) {
                CaseInfo caseInfo = one.get();
                recordResponse.setUid(caseInfo.getUid());
                recordResponse.setCustomerName(caseInfo.getCustomerName());
            }
            recordResponse.setRelationName(smsRecord.getCustomerName());
            recordResponse.setSmsStatus(this.setSmsStatus(smsRecord.getSmsStatus()));
            recordResponse.setPhone(PrivacyUtil.encryptMobile(recordResponse.getPhone()));
            // 脱敏短链
            recordResponse.setSmsContent(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptShortUrl(smsRecord.getSmsContent()));
            recordResponseList.add(recordResponse);
        });

        Page<SmsRecordResponse> result = new PageImpl<>(recordResponseList, smsRecords.getPageable(), smsRecords.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    private String setSmsStatus(int status) {
        switch (status) {
            case 2:
                return "发送中";
            case 0:
                return "发送成功";
            default:
                return "发送失败";
        }
    }


//    @GetMapping(value = "/bindLockingCollector")
//    @ApiOperation(value = "绑定锁定催收员信息", notes = "绑定锁定催收员信息")
//    public ResponseEntity<Void> bindLockingCollector(@RequestParam Long caseId, @ApiIgnore @CurrentOperator UserModel userModel) {
//        CaseInfo caseInfo = caseInfoRepository.findById(caseId).orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "账户不存在"));
//        return ResponseEntity.ok().build();
//    }

    @ApiOperation(value = "短信发送记录查询", notes = "短信发送记录查询")
    @GetMapping(value = "/queryMessageSendRecord")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<MessageSendRecordResponse>> queryMessageSendRecord(Pageable pageable, MessageSendRecordRequestBase messageSendRecordRequest,
                                                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        BooleanBuilder booleanBuilder = messageSendRecordRequest.generateQueryBuilder();
        if (!OperatorUtil.isAdministrator(userModel)) {
            booleanBuilder.and(QMessageSendRecord.messageSendRecord.companyCode.eq(userModel.getCompanyCode()));
        }
        Sort sort = new Sort(Sort.Direction.DESC, "createTime");
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<MessageSendRecord> messageSendRecords = messageSendRecordRepository.findAll(booleanBuilder, pageable);
        Type type = new TypeToken<List<MessageSendRecordResponse>>() {
        }.getType();
        List<MessageSendRecordResponse> messageSendRecordResposeList = modelMapper.map(messageSendRecords.getContent(), type);
        Page<MessageSendRecordResponse> messageSendRecordResposePage = new PageImpl<>(messageSendRecordResposeList, messageSendRecords.getPageable(), messageSendRecords.getTotalElements());
        return ResponseEntity.ok().body(messageSendRecordResposePage);
    }

//    @ApiOperation(value = "业务查询-过程监控查询-电话码监控", notes = "业务查询-过程监控查询-电话码监控")
//    @GetMapping(value = "/getAllCaseTelRecordCount")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
//                    value = "页数 (0..N)"),
//            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
//                    value = "每页大小."),
//            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
//                    value = "依据什么排序: 属性名(,asc|desc). ")
//    })
//    public ResponseEntity<Page<FollowupBackCountResponse>> getAllCaseTelRecordCount(Pageable pageable, CaseTelRecordRequestBase request, @ApiIgnore @CurrentOperator UserModel userModel) {
//        logger.debug("REST request to get all phone status: {}", request);
//        List<FollowupBackCountResponse> followupBackCountResponses = new ArrayList<>();
//        BooleanBuilder booleanBuilder = request.generateQueryBuilder();
//        if (!OperatorUtil.isAdministrator(userModel)) {
//            booleanBuilder.and(QCaseTelRecord.caseTelRecord.companyCode.eq(userModel.getCompanyCode()));
//        }
//        Iterable<CaseTelRecord> caseTelRecordRepositoryAll = caseTelRecordRepository.findAll(booleanBuilder);
//        if (caseTelRecordRepositoryAll.iterator().hasNext()) {
//            Map<Long, List<CaseTelRecord>> collectGroupByUser = IterableUtils.toList(caseTelRecordRepositoryAll).stream().collect(Collectors.groupingBy(e -> e.getOperatorId()));
//            for (Map.Entry<Long, List<CaseTelRecord>> userIdLong : collectGroupByUser.entrySet()) {
//                Map<PhoneStatus, List<CaseTelRecord>> phoneStatusCollect = userIdLong.getValue().stream().collect(Collectors.groupingBy(e -> e.getPhoneStatus()));
//                for (Map.Entry<PhoneStatus, List<CaseTelRecord>> psEntry : phoneStatusCollect.entrySet()) {
//                    FollowupBackCountResponse followupBackCountResponse = new FollowupBackCountResponse();
//                    followupBackCountResponse.setCollectorId(userIdLong.getKey());
//                    followupBackCountResponse.setPhoneStatus(psEntry.getKey().name());
//                    followupBackCountResponse.setCount(psEntry.getValue().size());
//                    followupBackCountResponses.add(followupBackCountResponse);
//                }
//            }
//        }
//        //机构名称 催收员名称赋值
//        initUserInfo(followupBackCountResponses);
//        Page<FollowupBackCountResponse> result = new PageImpl<>(followupBackCountResponses, pageable, followupBackCountResponses.size());
//        return ResponseEntity.ok().body(result);
//    }

//    private void initUserInfo(List<FollowupBackCountResponse> followupBackCountResponses) {
//        if (!followupBackCountResponses.isEmpty()) {
//            List<UserModel> userModelList = managementClient.getUserById(followupBackCountResponses.stream().map(e -> e.getCollectorId()).collect(Collectors.toList()));
//            followupBackCountResponses.forEach(e -> {
//                Optional<UserModel> model = userModelList.stream()
//                        .filter(f -> Objects.equals(f.getUserId(), e.getCollectorId()))
//                        .findFirst();
//                if (model.isPresent()) {
//                    e.setCollectorName(model.get().getRealName());
//                    e.setDeptName(model.get().getDeptName());
//                }
//            });
//        }
//    }

    @GetMapping(value = "/getStream", produces = "audio/mp3")
    public byte[] getStream(HttpServletResponse response) throws IOException {
        response.setHeader("content_Range", "bytes 0-22175/22176");
        String url = "http://tsn.baidu.com/text2audio?tok=24.a18351a7ffb26c7ebe988bdfec000373.2592000.1553152080.282335-10896680&lan=zh&tex=%E4%BB%8A%E5%A4%A9%E5%A4%A9%E6%B0%94%E8%BF%98%E8%A1%8C&ctp=1&cuid=abcdxxx&vol=9&per=0&spd=6&pit=3";
        ResponseEntity<Resource> entity = new RestTemplate().getForEntity(url, Resource.class);
        InputStream inputStream = entity.getBody().getInputStream();
        //创建存放文件内容的数组
        byte[] buff = new byte[(int) entity.getBody().contentLength()];
        //所读取的内容使用n来接收
        int n;
        //当没有读取完时,继续读取,循环
        while ((n = inputStream.read(buff)) != -1) {
            //将字节数组的数据全部写入到输出流中
        }
        return buff;
    }

    @ApiOperation(value = "业务查询金额统计", notes = "业务查询金额统计")
    @GetMapping(value = "/caseSearchAmount")
    public ResponseEntity<Map> caseSearchAmount(CaseInfoSearchRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get teamCasePoolTotalAmount");
        Map<String, String> map = synthesizeQueryService.caseSearchAmount(request, userModel);
        return ResponseEntity.ok().body(map);
    }

    @ApiOperation(value = "分配案件查找-案件导出", notes = "分配案件查找-案件导出")
    @GetMapping(value = "/caseSearchExportCase")
    public ResponseEntity<String> caseSearchExportCase(CaseInfoRecordSearchRequest request,
                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        String url = synthesizeQueryService.caseSearchExportCase(request, userModel);
        return ResponseEntity.ok().body(url);
    }

    @ApiOperation(value = "分配案件查找-跟进导出", notes = "分配案件查找-跟进导出")
    @GetMapping(value = "/caseSearchExportFollow")
    public ResponseEntity<String> caseSearchExportFollow(CaseInfoSearchRequest request,
                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        String url = synthesizeQueryService.caseSearchExportFollow(request, userModel);

        return ResponseEntity.ok().body(url);
    }

    @ApiOperation(value = "获取案件状态数据", notes = "获取案件状态数据")
    @GetMapping("/getCaseCollectionStatus")
    public ResponseEntity<List<DataDict>> getCaseCollectionStatus(CaseType caseType) {
        if (Objects.isNull(caseType)) {
            return null;
        }
        List<DataDict> caseCollectionStatusList = synthesizeQueryService.getCaseCollectionStatus(caseType);
        return ResponseEntity.ok().body(caseCollectionStatusList);
    }

    /**
     * 业务查询-剔除案件池
     *
     * @return
     */
    @ApiOperation(value = "业务查询-剔除案件池", notes = "业务查询-剔除案件池")
    @GetMapping(value = "/queryEliminateCaseList")
    public ResponseEntity<Page<EliminateCaseSearchResponse>> queryEliminateCaseList(Pageable pageable, EliminateCaseSearchRequest request,
                                                                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to queryEliminateCaseList: {}", request);
        Page<EliminateCaseSearchResponse> eliminateCaseSearchResponses = synthesizeQueryService.queryEliminateCaseList(request, pageable, userModel);
        return ResponseEntity.ok(eliminateCaseSearchResponses);
    }
}
