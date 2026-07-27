package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CaseStatus;
import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.enums.InnerCaseState;
import cn.fintecher.fplms.common.model.DataDict;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.*;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.PhoneCode;
import cn.fintecher.fplms.service.model.CaseSearchExportModel;
import cn.fintecher.fplms.service.model.CaseSearchExportTelFollowModel;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CaseInfoSearchResponse;
import cn.fintecher.fplms.service.model.response.EliminateCaseSearchResponse;
import cn.fintecher.fplms.service.model.response.InBoundQueryResponse;
import cn.fintecher.fplms.service.model.response.SynthesizeQueryResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.HttpUtil;
import cn.fintecher.fplms.service.utils.StopUtil;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.QueryResults;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.QBean;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.entity.ContentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * @program: fplms-server
 * @description: 综合业务查询
 * @author: fan.cheng
 * @create: 2019/9/11 16:22
 */
@Service
@Slf4j
public class SynthesizeQueryService {
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    private UploadFileService uploadFileService;
    @Autowired
    private CaseInfoService caseInfoService;
    @Autowired
    private RuleCodeRepository ruleCodeRepository;
    @Autowired
    public JPAQueryFactory jPAQueryFactory;
    @Autowired
    private LoanInfoRepository loanInfoRepository;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private PhoneCodeRepository phoneCodeRepository;
    @Value("${shuhe.xuzhao}")
    private String xuzhuanhao;


    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.CaseSearchModelResponse>
     * @Author fan.cheng
     * 功能描述: inBound查询
     * 方法名:<caseSearch>
     * @Date 2019/9/11 16:45
     * @Param [userModel, request, pageable]
     **/
    public Page<InBoundQueryResponse> inBoundQuery(UserModel userModel, InBoundQueryRequest request, Pageable pageable) {
        List<String> caseNumberList = new ArrayList<>();

        if (StringUtils.isNotBlank(request.getOrderNo())) {
            BooleanBuilder builder = new BooleanBuilder();
            builder.and(QLoanInfo.loanInfo.loanNo.eq(request.getOrderNo()));
            if (StringUtils.isNotBlank(request.getCaseNumber())) {
                builder.and(QLoanInfo.loanInfo.caseNumber.eq(request.getCaseNumber()));
            }
            Optional<LoanInfo> loanInfo = loanInfoRepository.findOne(builder);
            loanInfo.ifPresent(info -> caseNumberList.add(info.getCaseNumber()));
        }
        if (StringUtils.isNotBlank(request.getMobileNo())) {
            request.setMobileNo(HttpUtil.doGet(xuzhuanhao + request.getMobileNo()));
            List<PersonalContact> personalContactList = personalContactRepository.findByContValue(request.getMobileNo());
            if (CollectionUtils.isEmpty(personalContactList)) {
                return new PageImpl<>(new ArrayList<>(), pageable, 0);
            }
            personalContactList.forEach(personalContact -> caseNumberList.add(personalContact.getCaseNumber()));
        }
        if (StringUtils.isNotBlank(request.getCaseNumber())) {
            caseNumberList.add(request.getCaseNumber());
        }
        BooleanBuilder builder = request.generateQueryBuilder();
        if (CollectionUtils.isNotEmpty(caseNumberList)) {
            if (CollectionUtils.isNotEmpty(request.getCaseNumberList())) {
                // 取交集
                caseNumberList.removeIf(caseNumber -> !request.getCaseNumberList().contains(caseNumber));
            }
        } else {
            if (CollectionUtils.isNotEmpty(request.getCaseNumberList())) {
                caseNumberList.addAll(request.getCaseNumberList());
            }
        }
        if (!caseNumberList.isEmpty()) {
            builder.and(QCaseInfo.caseInfo.caseNumber.in(caseNumberList));
        }
        builder.and(QCaseInfo.caseInfo.tenantCode.eq(userModel.getSelectTenantCode()));
        Page<CaseInfo> search = caseInfoRepository.findAll(builder, pageable);
        List<InBoundQueryResponse> responses = new ArrayList<>();
        for (CaseInfo caseInfoSearch : search.getContent()) {
            InBoundQueryResponse response = new InBoundQueryResponse();
            response.setCaseId(caseInfoSearch.getId());
            response.setCaseNumber(caseInfoSearch.getCaseNumber());
            response.setUid(caseInfoSearch.getUid());
            response.setCustomerName(caseInfoSearch.getCustomerName());
            response.setCollectionStatus(caseInfoSearch.getCollectionStatus());
            response.setRuleName(caseInfoSearch.getRuleName());
            response.setOverdueDays(caseInfoSearch.getOverdueDays());
            response.setOverdueStage(caseInfoSearch.getCollectionStatus());
            response.setTotalOverdueAmount(caseInfoSearch.getTotalOverdueAmount());
            response.setTotalUnpaidAmount(caseInfoSearch.getTotalUnpaidAmount());
            response.setApiChannelList(caseInfoSearch.getApiChannelList());
            response.setApiCustomer(caseInfoSearch.getApiCustomer());

            if (StringUtils.isNotBlank(caseInfoSearch.getStopCollectionStatus())) {
                response.setStopCollectionStatus(caseInfoSearch.getStopCollectionStatus().equals("YES") ? "停催" : "");
            }
            response.setStopOverDate(caseInfoSearch.getStopOverDate());
            BooleanBuilder booleanBuilder = new BooleanBuilder();
            QCaseInfoRecord qCaseInfoRecord = QCaseInfoRecord.caseInfoRecord;
            booleanBuilder.and(qCaseInfoRecord.caseInfo.id.eq(caseInfoSearch.getId()));
            Iterable<CaseInfoRecord> caseInfoRecordIterable = caseInfoRecordRepository.findAll(booleanBuilder);
            if (Lists.newArrayList(caseInfoRecordIterable).size() > 0) {
                List<CaseInfoRecord> caseInfoRecordList = Lists.newArrayList(caseInfoRecordIterable);
                response.setCurrentCollectorRealName(caseInfoRecordList.get(0).getCurrentCollectorRealName());
                response.setDeptName(caseInfoRecordList.get(0).getDeptName());
            }
            CaseFollowupRecord caseFollowupRecord = caseFollowupRecordRepository.findFirstPhoneCode(caseInfoSearch.getCaseNumber());
            if (null != caseFollowupRecord) {
                if (StringUtils.isNotBlank(caseFollowupRecord.getPhoneCode())) {
                    PhoneCode firstByTelephoneCode = phoneCodeRepository.findFirstByTelephoneCode(caseFollowupRecord.getPhoneCode());
                    if (null != firstByTelephoneCode) {
                        response.setPhoneCode(firstByTelephoneCode.getPhoneCodeParaphrase());
                        response.setPhoneCodeDate(caseFollowupRecord.getCreatedAt());
                    }
                }
            }
            responses.add(response);
        }
        return new PageImpl<>(responses, pageable, search.getTotalElements());
    }


    public Page<SynthesizeQueryResponse> synthesizeCaseQuery(UserModel userModel, SynthesizeQueryRequest request, Pageable pageable) {
        List<String> caseNumberList = new ArrayList<>();
        AtomicBoolean flag = queryLoanInfoList(request, caseNumberList);

        List<SynthesizeQueryResponse> casePoolResponses = new ArrayList<>();

        if (!flag.get()) {
            return new PageImpl<>(casePoolResponses, PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()), 0);
        }

        if (StringUtils.isNotBlank(request.getCaseNumber())) {
            caseNumberList.add(request.getCaseNumber());
        }
        if (StringUtils.isNotEmpty(request.getMobileNo())) {
            List<String> caseNumbers = personalContactRepository.getCaseNumberBycontValue(request.getMobileNo());
            caseNumberList.addAll(caseNumbers);
        }

        BooleanBuilder builder = request.generateQueryBuilder();
        List<String> overdueStatusList = new ArrayList<>();
        if (null != request.getOverdueStatusStr() && !request.getOverdueStatusStr().isEmpty()) {
            for (String overdueStatus : request.getOverdueStatusStr().split(",")) {
                overdueStatusList.add(overdueStatus.replace("M", ""));
            }
        }
        if(CollectionUtils.isNotEmpty(request.getCaseNumberList())){
            builder.and(QCaseInfo.caseInfo.caseNumber.in(request.getCaseNumberList()));
        }
        if (!overdueStatusList.isEmpty()) {
            builder.and(QCaseInfo.caseInfo.overdueStatus.in(overdueStatusList));
        }
        if (!caseNumberList.isEmpty()) {
            if(CollectionUtils.isNotEmpty(request.getCaseNumberList())){
                // 取交集
                caseNumberList.removeIf(caseNumber -> !request.getCaseNumberList().contains(caseNumber));
            }
            builder.and(QCaseInfo.caseInfo.caseNumber.in(caseNumberList));
        }
        if (!builder.hasValue()) {
            return new PageImpl<>(casePoolResponses, PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()), 0);
        }
        builder.and(QCaseInfo.caseInfo.tenantCode.eq(userModel.getSelectTenantCode()));
        // 逾期天数升序
        Sort sort = new Sort(Sort.Direction.ASC, "overdueDays");
        // 逾期总金额降序
        sort.and(new Sort(Sort.Direction.DESC, "totalOverdueAmount"))
                // 客户号升序
                .and(new Sort(Sort.Direction.DESC, "caseNumber"));

        Pageable pageableNew = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);

        Page<CaseInfo> search = caseInfoRepository.findAll(builder, pageableNew);
        for (CaseInfo caseInfoSearch : search.getContent()) {
            SynthesizeQueryResponse response = new SynthesizeQueryResponse();
            response.setCaseId(caseInfoSearch.getId());
            response.setCaseNumber(caseInfoSearch.getCaseNumber());
            response.setUid(caseInfoSearch.getUid());
            response.setCustomerName(caseInfoSearch.getCustomerName());
            response.setCollectionStatus(caseInfoSearch.getCollectionStatus());
            response.setRuleName(caseInfoSearch.getRuleName());
            response.setOverdueDays(caseInfoSearch.getOverdueDays());
            response.setOverdueStage("M" + caseInfoSearch.getOverdueStatus());
            response.setTotalOverdueAmount(caseInfoSearch.getTotalOverdueAmount());
            response.setTotalUnpaidAmount(caseInfoSearch.getTotalUnpaidAmount());
            response.setStopOverDate(caseInfoSearch.getStopOverDate());
            response.setAllocatedStatus(caseInfoSearch.getAllocatedStatus());
            response.setApiChannelList(caseInfoSearch.getApiChannelList());
            response.setApiCustomer(caseInfoSearch.getApiCustomer());

            if (StringUtils.isNotBlank(caseInfoSearch.getStopCollectionStatus())) {
                response.setStopCollectionStatus(caseInfoSearch.getStopCollectionStatus().equals("YES") ? StopUtil.getStopOrMediateMsg(userModel.getSelectTenantCode()) : "");
            }

            BooleanBuilder booleanBuilder = new BooleanBuilder();
            QCaseInfoRecord qCaseInfoRecord = QCaseInfoRecord.caseInfoRecord;
            booleanBuilder.and(qCaseInfoRecord.caseInfo.id.eq(caseInfoSearch.getId()));
            Iterable<CaseInfoRecord> caseInfoRecordIterable = caseInfoRecordRepository.findAll(booleanBuilder);
            if (Lists.newArrayList(caseInfoRecordIterable).size() > 0) {
                List<CaseInfoRecord> caseInfoRecordList = Lists.newArrayList(caseInfoRecordIterable);
                response.setCurrentCollectorRealName(caseInfoRecordList.get(0).getCurrentCollectorRealName());
                response.setDeptName(caseInfoRecordList.get(0).getDeptName());
            }

            response.setPhoneCodeDate(caseInfoSearch.getLatelyFollowupTime());

            if (StringUtils.isNotBlank(caseInfoSearch.getPhoneCode())) {
                PhoneCode phoneCode = phoneCodeRepository.findFirstByTelephoneCode(caseInfoSearch.getPhoneCode());
                if (null != phoneCode) {
                    response.setPhoneCode(phoneCode.getPhoneCodeParaphrase());
                }
            }

            casePoolResponses.add(response);
        }
        return new PageImpl<>(casePoolResponses, search.getPageable(), search.getTotalElements());
    }

    private AtomicBoolean queryLoanInfoList(SynthesizeQueryRequest request, List<String> caseNumberList) {
        AtomicBoolean flag = new AtomicBoolean(true);
        if (StringUtils.isNotBlank(request.getOrderNo())) {
            BooleanBuilder builder = new BooleanBuilder();
            builder.and(QLoanInfo.loanInfo.loanNo.eq(request.getOrderNo()));
            if (StringUtils.isNotBlank(request.getCaseNumber())) {
                builder.and(QLoanInfo.loanInfo.caseNumber.eq(request.getCaseNumber()));
                flag.set(false);
            }
            Optional<LoanInfo> loanInfo = loanInfoRepository.findOne(builder);
            loanInfo.ifPresent(info -> {
                caseNumberList.add(info.getCaseNumber());
                flag.set(true);
            });
        }
        return flag;
    }

    public Map<String, Object> queryNextCaseInfo(Pageable pageable, SynthesizeQueryRequest request, UserModel userModel) {
        List<String> caseNumberList = new ArrayList<>();
        AtomicBoolean flag = queryLoanInfoList(request, caseNumberList);

        if (!flag.get()) {
            Map<String, Object> message = new HashMap<>();
            message.put("result", "201");
            message.put("description", "已经是最后一个案件！");
            return message;
        }

        if (StringUtils.isNotBlank(request.getCaseNumber())) {
            caseNumberList.add(request.getCaseNumber());
        }
        if (StringUtils.isNotEmpty(request.getMobileNo())) {
            List<String> caseNumbers = personalContactRepository.getCaseNumberBycontValue(request.getMobileNo());
            caseNumberList.addAll(caseNumbers);
        }

        BooleanBuilder builder = request.generateQueryBuilder();
        // toB改造后,案件池默认加上tenant_code查询
        builder.and(QCaseInfo.caseInfo.tenantCode.eq(userModel.getSelectTenantCode()));
        List<String> overdueStatusList = new ArrayList<>();
        if (null != request.getOverdueStatusStr() && !request.getOverdueStatusStr().isEmpty()) {
            for (String overdueStatus : request.getOverdueStatusStr().split(",")) {
                overdueStatusList.add(overdueStatus.replace("M", ""));
            }
        }
        if(CollectionUtils.isNotEmpty(request.getCaseNumberList())){
            builder.and(QCaseInfo.caseInfo.caseNumber.in(request.getCaseNumberList()));
        }
        if (!overdueStatusList.isEmpty()) {
            builder.and(QCaseInfo.caseInfo.overdueStatus.in(overdueStatusList));
        }
        if (!caseNumberList.isEmpty()) {
            if(CollectionUtils.isNotEmpty(request.getCaseNumberList())){
                // 取交集
                caseNumberList.removeIf(caseNumber -> !request.getCaseNumberList().contains(caseNumber));
            }
            builder.and(QCaseInfo.caseInfo.caseNumber.in(caseNumberList));
        }
        if (!builder.hasValue()) {
            Map<String, Object> message = new HashMap<>();
            message.put("result", "201");
            message.put("description", "已经是最后一个案件！");
            return message;
        }
        // 逾期天数升序
        Sort sort = new Sort(Sort.Direction.ASC, "overdueDays");
        // 逾期总金额降序
        sort.and(new Sort(Sort.Direction.DESC, "totalOverdueAmount"))
                // 客户号升序
                .and(new Sort(Sort.Direction.DESC, "caseNumber"));

        Pageable pageableNew = PageRequest.of(request.getPageNumber(), 1, sort);

        Page<CaseInfo> search = caseInfoRepository.findAll(builder, pageableNew);

        List<CaseInfo> caseInfoSearchList = search.getContent();
        if (caseInfoSearchList.isEmpty()) {
            Map<String, Object> message = new HashMap<>();
            message.put("result", "201");
            message.put("description", "已经是最后一个案件！");
            return message;
        }

        Map<String, Object> message = new HashMap<>();
        message.put("result", "200");
        message.put("description", "查询成功！");
        message.put("caseNumber", caseInfoSearchList.get(0).getCaseNumber());
        message.put("uid", caseInfoSearchList.get(0).getUid());
        message.put("index", 1);
        message.put("page", request.getPageNumber());
        message.put("size", 1);
        return message;
    }

    /**
     * @return java.util.List<java.lang.Long>
     * @Author fan.cheng
     * 功能描述: 获取内催案件ID
     * 方法名:<getInnerLongs>
     * @Date 2019/12/23 10:05
     * @Param [queryBuilder]
     **/
    private List<Long> getInnerLongs(BooleanBuilder builder) {
        return new ArrayList<>();
    }

    /**
     * file.delete();
     * @return java.lang.String
     * @Author fan.cheng
     * 功能描述: 案件导出
     * 方法名:<caseSearchExportCase>
     * @Date 2019/12/9 16:09
     * @Param [request, userModel]
     **/
    public String caseSearchExportCase(CaseInfoRecordSearchRequest request, UserModel userModel) {
        BooleanBuilder builder = new BooleanBuilder();
        if (Objects.nonNull(request.getCaseIds()) && request.getCaseIds().size() > 0) {
            builder.and(QCaseInfoRecord.caseInfoRecord.id.in(request.getCaseIds()));
        } else {
            builder = request.generateCaseSearchQueryBuilder();
        }
        Iterable<CaseInfoRecord> search = caseInfoRecordRepository.findAll(builder);
        List<CaseSearchExportModel> responses = new ArrayList<>();
        for (CaseInfoRecord caseInfoRecordSearch : search) {
            CaseSearchExportModel response = new CaseSearchExportModel();
            response.setCaseId(caseInfoRecordSearch.getCaseInfo().getId());
            response.setCaseNumber(caseInfoRecordSearch.getCaseInfo().getCaseNumber());
            response.setOverdueDays(caseInfoRecordSearch.getCaseInfo().getOverdueDays());
            response.setOverdueAmount(caseInfoRecordSearch.getCaseInfo().getTotalOverdueAmount());
            response.setBatchNumber(caseInfoRecordSearch.getCaseInfo().getBatchNumber());
            response.setDistributeDate(caseInfoRecordSearch.getDistributeTime());
            response.setCurrentCollectorRealName(caseInfoRecordSearch.getCurrentCollectorRealName());
            response.setCollectorName(caseInfoRecordSearch.getCurrentCollectorRealName());
            responses.add(response);
        }

        Generic<CaseSearchExportModel> generic = new Generic<>();
        generic.settList(responses);
        generic.setT(new CaseSearchExportModel());
        File file = ExcelExportUtil.generateExcel(generic, String.format("案件导出_%s", ShortUUID.generateShortUuid()));
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(), ContentType.APPLICATION_OCTET_STREAM.toString(), fileInputStream);
            UploadFile uploadFile = uploadFileService.fileUpload(multipartFile);
            return uploadFile.getUrl();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 删除临时文件
            if (Objects.nonNull(file) && (file.exists() && file.isFile())) {
                try {
                    Files.delete(file.toPath());
                } catch (IOException exception) {
                    exception.printStackTrace();
                }
            }
        }
        return null;
    }

    /**
     * @return java.util.List<cn.fintecher.fplms.common.model.DataDict>
     * @Author fan.cheng
     * 功能描述:
     * 方法名:<getCaseCollectionStatus>
     * @Date 2019/12/9 14:21
     * @Param [caseType]
     **/
    public List<DataDict> getCaseCollectionStatus(CaseType caseType) {
        List<DataDict> dataDictArrayList = new ArrayList<>();
        switch (caseType) {
            case VISIT:
            case TEL: {
                DataDict dataDict0 = getDataDict(CaseStatus.INNER_WAIT_DISTRIBUTE);
                DataDict dataDict1 = getDataDict(CaseStatus.INNER_COLLECTING);
                DataDict dataDict2 = getDataDict(CaseStatus.INNER_BANKC);
                DataDict dataDict3 = getDataDict(CaseStatus.INNER_PAYOFF);
                DataDict dataDict4 = getDataDict(CaseStatus.INNER_RETURN);
                DataDict dataDict5 = getDataDict(CaseStatus.INNER_PAUSE);
                dataDictArrayList.add(dataDict0);
                dataDictArrayList.add(dataDict1);
                dataDictArrayList.add(dataDict2);
                dataDictArrayList.add(dataDict3);
                dataDictArrayList.add(dataDict4);
                dataDictArrayList.add(dataDict5);
                break;
            }
            case OUTER: {
                DataDict dataDict0 = getDataDict(CaseStatus.OUTER_WAIT_DISTRIBUTE);
                DataDict dataDict1 = getDataDict(CaseStatus.OUTER_COLLECTING);
                DataDict dataDict2 = getDataDict(CaseStatus.OUTER_BANKC);
                DataDict dataDict3 = getDataDict(CaseStatus.OUTER_PAYOFF);
                DataDict dataDict4 = getDataDict(CaseStatus.OUTER_RETURN);
                dataDictArrayList.add(dataDict0);
                dataDictArrayList.add(dataDict1);
                dataDictArrayList.add(dataDict2);
                dataDictArrayList.add(dataDict3);
                dataDictArrayList.add(dataDict4);
                break;
            }
            case WAIT_DISTRIBUTE:
            case GRAB_CASE: {
                DataDict dataDict0 = getDataDict(CaseStatus.WAIT_DISTRIBUTE);
                dataDictArrayList.add(dataDict0);
                break;
            }
            case VERIFIER: {
                DataDict dataDict0 = getDataDict(CaseStatus.WAIT_VERIFY);
                DataDict dataDict1 = getDataDict(CaseStatus.VERIFIED);
                dataDictArrayList.add(dataDict0);
                dataDictArrayList.add(dataDict1);
                break;
            }
            default:
                break;
        }
        return dataDictArrayList;
    }

    /**
     * @return cn.fintecher.fplms.common.model.DataDict
     * @Author fan.cheng
     * 功能描述:
     * 方法名:<getDataDict>
     * @Date 2019/12/9 14:26
     * @Param [collectionStatus]
     **/
    private DataDict getDataDict(CaseStatus caseStatus) {
        return new DataDict(caseStatus.name(), EnumUtil.getNameByEnum(caseStatus));
    }

    /**
     * file.delete();
     * @return java.lang.String
     * @Author fan.cheng
     * 功能描述: 跟进导出
     * 方法名:<caseSearchExportFollow>
     * @Date 2019/12/9 17:31
     * @Param [request, userModel]
     **/
    public String caseSearchExportFollow(CaseInfoSearchRequest request, UserModel userModel) {
        BooleanBuilder builder = new BooleanBuilder();
        if (Objects.nonNull(request.getCaseIds()) && request.getCaseIds().size() > 0) {
            builder.and(QCaseInfo.caseInfo.id.in(request.getCaseIds()));
        } else {
            builder = request.generateQueryBuilder();
            if (Objects.nonNull(request.getChannelCode())) {//渠道号搜索
                //由于队列没有分案之前渠道号是空的,所以根据渠道号去查询队列代码,然后再过滤队列代码满足的账户信息
                BooleanBuilder queueBuilder = new BooleanBuilder();
                queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.eq(request.getChannelCode()));
                List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
                List<String> collect = ruleCodeList.stream().map(RuleCode::getRuleCode).collect(Collectors.toList());
                if (!collect.isEmpty()) {
                    builder.and(QCaseInfo.caseInfo.ruleCode.in(collect));
                }
            }
        }
        Iterable<CaseInfo> search = caseInfoRepository.findAll(builder);
        List<CaseSearchExportTelFollowModel> telList = new ArrayList<>();
        Map<String, Generic> map = new HashMap<>(16);
        Generic<CaseSearchExportTelFollowModel> innerGeneric = new Generic<>();
        innerGeneric.setT(new CaseSearchExportTelFollowModel());
        innerGeneric.settList(telList);
        map.put("电催催记", innerGeneric);
        File file = ExcelExportUtil.generateMoreExcel(map, "案件跟进记录");
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(), ContentType.APPLICATION_OCTET_STREAM.toString(), fileInputStream);
            UploadFile uploadFile = uploadFileService.fileUpload(multipartFile);
            return uploadFile.getUrl();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 删除临时文件
            if (Objects.nonNull(file) && (file.exists() && file.isFile())) {
                try {
                    Files.delete(file.toPath());
                } catch (IOException exception) {
                    exception.printStackTrace();
                }
            }
        }
        return null;
    }

    /**
     * 业务查询-案件查询
     *
     * @param userModel
     * @param request
     * @param pageable
     * @return
     */
    public Page<CaseInfoSearchResponse> caseInfoRecordSearch(UserModel userModel, CaseInfoSearchRequest request, Pageable pageable) {
        BooleanBuilder builder = request.generateQueryBuilder();
        if (Objects.nonNull(request.getChannelCode())) {//渠道号搜索
            //由于队列没有分案之前渠道号是空的,所以根据渠道号去查询队列代码,然后再过滤队列代码满足的账户信息
            BooleanBuilder queueBuilder = new BooleanBuilder();
            queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.eq(request.getChannelCode()));
            List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
            List<String> collect = ruleCodeList.stream().map(RuleCode::getRuleCode).collect(Collectors.toList());
            if (!collect.isEmpty()) {
                builder.and(QCaseInfo.caseInfo.ruleCode.in(collect));
            } else {
                return new PageImpl<>(new ArrayList<>(), pageable, 0);
            }
        }
        Map<String, RuleCode> queueCollect = IterableUtils.toList(ruleCodeRepository.findAll()).stream().collect(Collectors.toMap(RuleCode::getRuleCode, queue -> queue));
        Page<CaseInfo> search = caseInfoRepository.findAll(builder, pageable);
        List<CaseInfoSearchResponse> casePoolResponses = new ArrayList<>();
        search.getContent().forEach(e -> {
            CaseInfoSearchResponse caseInfoSearchResponse = new CaseInfoSearchResponse();
            MyBeanUtils.copyPropertiesIgnoreNull(e, caseInfoSearchResponse);
            if (!e.getCaseInfoRecords().isEmpty() && Objects.nonNull(e.getCaseInfoRecords().get(0).getCurrentCollectorId())) {
                caseInfoSearchResponse.setInnerCaseState(InnerCaseState.COLLECTION);
            } else if (e.getCaseInfoRecords().isEmpty() || (!e.getCaseInfoRecords().isEmpty() && Objects.isNull(e.getCaseInfoRecords().get(0).getCurrentCollectorId()))) {
                caseInfoSearchResponse.setInnerCaseState(InnerCaseState.WAIT_DSITRIBUTE);
            }
            casePoolResponses.add(caseInfoSearchResponse);
        });
        return new PageImpl<>(casePoolResponses, search.getPageable(), search.getTotalElements());
    }

    /**
     * 业务查询金额统计
     *
     * @param request
     * @param userModel
     * @return
     */
    public Map<String, String> caseSearchAmount(CaseInfoSearchRequest request, UserModel userModel) {
        BooleanBuilder builder = request.generateQueryBuilder();
        if (Objects.nonNull(request.getChannelCode())) {//渠道号搜索
            //由于队列没有分案之前渠道号是空的,所以根据渠道号去查询队列代码,然后再过滤队列代码满足的账户信息
            BooleanBuilder queueBuilder = new BooleanBuilder();
            queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.eq(request.getChannelCode()));
            List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
            List<String> collect = ruleCodeList.stream().map(RuleCode::getRuleCode).collect(Collectors.toList());
            if (!collect.isEmpty()) {
                builder.and(QCaseInfo.caseInfo.ruleCode.in(collect));
            } else {
                Map<String, String> map = new HashMap<>(16);
                map.put("totalOverdueAmount", "0");
                map.put("totalCaseMoney", "0");
                map.put("totalAcount", "0");
                map.put("totalEntity", "0");
                return map;
            }
        }
        Iterable<CaseInfo> allCaseInfo = caseInfoRepository.findAll(builder);
        return caseInfoService.getTotalInfoByCaseInfo(IterableUtils.toList(allCaseInfo));
    }

    /**
     * 业务查询-剔除案件池
     *
     * @param request
     * @param pageable
     * @return
     */
    public Page<EliminateCaseSearchResponse> queryEliminateCaseList(EliminateCaseSearchRequest request, Pageable pageable, UserModel userModel) {
        BooleanBuilder booleanBuilder = request.generateQueryBuilder();
        QRecordDetailSearch qBaseEntity1 = QRecordDetailSearch.recordDetailSearch;
        QCaseInfo qBaseEntity2 = QCaseInfo.caseInfo;
        QBean<EliminateCaseSearchResponse> qBean = Projections.bean(EliminateCaseSearchResponse.class,
                qBaseEntity2.id,
                qBaseEntity2.caseNumber,
                qBaseEntity2.overdueDays,
                qBaseEntity2.totalOverdueAmount,
                qBaseEntity2.ruleCode,
                qBaseEntity1.eliminateChannel,
                qBaseEntity1.strategyEliminateType,
                qBaseEntity1.strategyNo,
                qBaseEntity1.effectiveDate,
                qBaseEntity1.expirationDate);
        JPAQuery<EliminateCaseSearchResponse> query = jPAQueryFactory.select(qBean)
                .from(qBaseEntity1)
                .leftJoin(qBaseEntity2).on(qBaseEntity1.caseNumber.eq(qBaseEntity2.caseNumber));
        query.orderBy(qBaseEntity1.expirationDate.asc());
        query.offset(pageable.getPageNumber() * pageable.getPageSize()).limit(pageable.getPageSize());
        query.where(booleanBuilder);
        QueryResults<EliminateCaseSearchResponse> queryResults = query.fetchResults();
        return new PageImpl<>(queryResults.getResults(), pageable, queryResults.getTotal());
    }
}
