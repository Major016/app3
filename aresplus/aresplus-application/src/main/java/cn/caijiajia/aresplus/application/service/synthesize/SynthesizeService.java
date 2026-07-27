package cn.caijiajia.aresplus.application.service.synthesize;

import cn.caijiajia.aresplus.application.converter.CaseTurnRecordConverter;
import cn.caijiajia.aresplus.application.converter.caseInfo.CaseInfoConverter;
import cn.caijiajia.aresplus.application.feignclient.InfoconverterFeignClient;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.application.utils.LocalDateUtils;
import cn.caijiajia.aresplus.domain.vo.synthesize.CaseTurnRecordVo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.loan.CollectionStatus;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.synthesize.CaseTurnRecordQueryRequest;
import cn.caijiajia.aresplus.dto.req.synthesize.InBoundQueryRequest;
import cn.caijiajia.aresplus.dto.req.synthesize.SynthesizeQueryReq;
import cn.caijiajia.aresplus.dto.resp.synthesize.CaseTurnQueryResponse;
import cn.caijiajia.aresplus.dto.resp.synthesize.InBoundQueryResponse;
import cn.caijiajia.aresplus.dto.resp.synthesize.SynthesizeQueryResp;
import cn.caijiajia.aresplus.infrastructure.es.pojo.EsCaseInfo;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.es.core.EsClientManager;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SynthesizeService {

    @Autowired
    private PersonalContactMapper personalContactMapper;
    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Autowired
    private LoanInfoMapper loanInfoMapper;
    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    @Autowired
    private PlcPhoneCodeMapper plcPhoneCodeMapper;
    @Autowired
    private InfoconverterFeignClient infoconverterFeignClient;

    @Autowired
    private PlcCaseTurnRecordHistoryMapper plcCaseTurnRecordHistoryMapper;

    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;

    @Autowired
    private CaseTurnRecordConverter caseTurnRecordConverter;

    @Autowired
    private PlcRuleCodeMapper plcRuleCodeMapper;
    @Resource
    private EsClientManager esClientManager;
    @Resource
    private CaseInfoConverter caseInfoConverter;
    /**
     * ES集群名称
     */
    @Value("${caijiajia.es.clusters[0].clusterName}")
    private String esClusterName;


    public PageResponse<InBoundQueryResponse> inboundQuery(InBoundQueryRequest request, UserModel userModel) {
        List<InBoundQueryResponse> inBoundQueryResponse = Lists.newArrayList();
        Condition<CaseInfo> condition = new Condition<>(CaseInfo.class);
        QueryCondition<CaseInfo> queryCondition = condition.and();
        //订单号
        if (StringUtils.isNotBlank(request.getOrderNo())) {
            LoanInfo loanInfo = loanInfoMapper.findbyLoanNo(request.getOrderNo());
            if (Objects.nonNull(loanInfo)) {
                queryCondition.andEqual(CaseInfo::getCaseNumber, loanInfo.getCaseNumber());
            } else {
                return PageResponse.empty();
            }
        }
        //手机号
        if (StringUtils.isNotBlank(request.getMobileNo())) {
            request.setMobileNo(infoconverterFeignClient.getRealMobile(request.getMobileNo()));
            List<PersonalContact> personalContacts = personalContactMapper.findByContValue(request.getMobileNo());
            if (CollectionUtils.isNotEmpty(personalContacts)) {
                List<String> collect = personalContacts.stream().map(PersonalContact::getCaseNumber).collect(Collectors.toList());
                queryCondition.andIn(CaseInfo::getCaseNumber, collect);
            } else {
                return PageResponse.empty();
            }
        }
        //api标识
        if (StringUtils.isNotBlank(request.getApiCustomer())) {
            queryCondition.andEqual(CaseInfo::getApiCustomer, request.getApiCustomer());
        }
        //身份证
        if (StringUtils.isNotBlank(request.getIdCard())) {
            queryCondition.andEqual(CaseInfo::getIdCard, request.getIdCard());
        }
        //客户姓名
        if (StringUtils.isNotBlank(request.getPersonalName())) {
            queryCondition.andEqual(CaseInfo::getCustomerName, request.getPersonalName());
        }
        //客户号
        if (CollectionUtils.isNotEmpty(request.getCaseNumberList())) {
            queryCondition.andIn(CaseInfo::getCaseNumber, request.getCaseNumberList());
        }
        if (StringUtils.isNotBlank(request.getCaseNumber())) {
            queryCondition.andEqual(CaseInfo::getCaseNumber, request.getCaseNumber());
        }
        //uid
        if (CollectionUtils.isNotEmpty(request.getUidList())) {
            queryCondition.andIn(CaseInfo::getUid, request.getUidList());
        }
        if (StringUtils.isNotBlank(request.getUid())) {
            queryCondition.andEqual(CaseInfo::getUid, request.getUid());
        }
        queryCondition.andEqual(CaseInfo::getTenantCode, userModel.getSelectTenantCode());
        Page<CaseInfo> page = PageHelper.startPage(request.getPage(), request.getSize());
        List<CaseInfo> caseInfos = plcCaseInfoMapper.findAllByCondition(condition);
        buildRes(caseInfos, inBoundQueryResponse);
        return PageResponse.of(inBoundQueryResponse, page.getTotal(), page.getPages());
    }

    private void buildRes(List<CaseInfo> caseInfos, List<InBoundQueryResponse> inBoundQueryResponse) {
        for (CaseInfo caseInfo : caseInfos) {
            InBoundQueryResponse response = new InBoundQueryResponse();
            response.setCaseId(caseInfo.getId());
            response.setCaseNumber(caseInfo.getCaseNumber());
            response.setUid(caseInfo.getUid());
            response.setCustomerName(caseInfo.getCustomerName());
            response.setCollectionStatus(caseInfo.getCollectionStatus());
            response.setRuleName(caseInfo.getRuleName());
            response.setOverdueDays(caseInfo.getOverdueDays().intValue());
            response.setOverdueStage(caseInfo.getCollectionStatus());
            response.setTotalOverdueAmount(caseInfo.getTotalOverdueAmount());
            response.setTotalUnpaidAmount(caseInfo.getTotalUnpaidAmount());
            response.setApiChannelList(caseInfo.getApiChannelList());
            response.setApiCustomer(caseInfo.getApiCustomer());
            if (StringUtils.isNotBlank(caseInfo.getStopCollectionStatus())) {
                response.setStopCollectionStatus(caseInfo.getStopCollectionStatus().equals("YES") ? "停催" : "");
            }
            response.setStopOverDate(caseInfo.getStopOverDate());
            CaseInfoRecord caseInfoRecord = plcCaseInfoRecordMapper.findByCaseNumber(caseInfo.getCaseNumber());
            if (Objects.nonNull(caseInfoRecord)) {
                response.setCurrentCollectorRealName(caseInfoRecord.getCurrentCollectorRealName());
                response.setDeptName(caseInfoRecord.getDeptName());
            }
            response.setPhoneCodeDate(caseInfo.getLatelyFollowupTime());
            if (StringUtils.isNotBlank(caseInfo.getPhoneCode())) {
                PlcPhoneCode firstByTelephoneCode = plcPhoneCodeMapper.findFirstByTelephoneCode(caseInfo.getPhoneCode());
                if (null != firstByTelephoneCode) {
                    response.setPhoneCode(firstByTelephoneCode.getPhoneCodeParaphrase());
                }
            }
            inBoundQueryResponse.add(response);
        }
    }

    public PageResponse<CaseTurnQueryResponse> queryCaseTurnRecord(CaseTurnRecordQueryRequest request, UserModel userModel) {
        Date createdAtStart = request.getCreatedAtStart();
        String caseNumber = request.getCaseNumber();
        String uid = request.getUid();
        String turnProperty = request.getTurnProperty();
        Date createdAtEnd = request.getCreatedAtEnd();

        String tenantCode = userModel.getSelectTenantCode();
        //页面不传参数直接返回
        if (!(StringUtils.isNotBlank(caseNumber) || StringUtils.isNotBlank(uid) || StringUtils.isNotBlank(turnProperty)
                || createdAtStart != null || createdAtEnd != null)) {
            return PageResponse.empty();
        }

        if (StringUtils.isNotBlank(caseNumber)) {
            //根据uid查询案件，未查到返回空
            CaseInfo caseInfo = plcCaseInfoMapper.findByCaseNumberAndTenantCode(caseNumber, tenantCode);
            if (caseInfo == null) {
                return PageResponse.empty();
            }
        }

        if (StringUtils.isNotBlank(uid)) {
            //根据uid查询案件，未查到返回空
            CaseInfo caseInfo = plcCaseInfoMapper.findByUidAndTenantCode(uid, tenantCode);
            if (caseInfo == null) {
                return PageResponse.empty();
            }
            //入参存在客户号 客户号与uid查询到的案件客户号不一致 返回空
            if (StringUtils.isNotBlank(caseNumber) && !StringUtils.equals(caseNumber, caseInfo.getCaseNumber())) {
                return PageResponse.empty();
            }
            caseNumber = caseInfo.getCaseNumber();
        }
        Page<PlcCaseTurnRecordHistory> page;
        List<CaseTurnRecordVo> caseTurnRecordHistoryList = null;
        Date partitionDate = DateUtils.addDays(DateUtils.currentDay(), -100);
        if (Objects.nonNull(createdAtStart) && createdAtStart.before(partitionDate)) {
            //查询历史数据  plcCaseTurnRecordHistory 历史表查询创建时间小于partitionDate的数据
            page = PageHelper.startPage(request.getPage(), request.getSize());
            caseTurnRecordHistoryList = plcCaseTurnRecordHistoryMapper.queryCaseTurnRecord(caseNumber, turnProperty, createdAtStart, createdAtEnd, partitionDate, tenantCode);
        } else {
            //查询plcCaseTurnRecord 查询创建时间大于partitionDate的数据
            page = PageHelper.startPage(request.getPage(), request.getSize());
            caseTurnRecordHistoryList = plcCaseTurnRecordMapper.queryCaseTurnRecord(caseNumber, turnProperty, createdAtStart, createdAtEnd, partitionDate, tenantCode);
        }
        if (CollectionUtils.isEmpty(caseTurnRecordHistoryList)) {
            return PageResponse.empty();
        }
        List<CaseTurnQueryResponse> caseTurnRecordQueryResponses = caseTurnRecordConverter.toCaseTurnQueryResponse(caseTurnRecordHistoryList);
        List<String> ruleCodeList = caseTurnRecordQueryResponses.stream().map(CaseTurnQueryResponse::getRuleCode).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(ruleCodeList)) {
            return PageResponse.of(caseTurnRecordQueryResponses, page.getTotal(), page.getPages());
        }
        List<PlcRuleCode> plcRuleCodeList = plcRuleCodeMapper.findByRuleCodeList(ruleCodeList);
        Map<String, String> ruleCodeMap =
                plcRuleCodeList.stream().collect(Collectors.toMap(PlcRuleCode::getRuleCode, PlcRuleCode::getRuleName, (v1, v2) -> v1));
        caseTurnRecordQueryResponses.forEach(v -> {
            v.setRuleCode(ruleCodeMap.get(v.getRuleCode()));
        });
        return PageResponse.of(caseTurnRecordQueryResponses, page.getTotal(), page.getPages());
    }

    /**
     * 综合查询
     *
     * @param req req
     * @return PageResponse<SynthesizeQueryResp>
     */
    public PageResponse<SynthesizeQueryResp> synthesizeCasePool(SynthesizeQueryReq req) {
        // 组装查询条件
        BoolQueryBuilder boolQueryBuilder = this.assembleSynthesizeCaseQuery(req);
        if (boolQueryBuilder == null) {
            return PageResponse.empty();
        }
        // 排序
        FieldSortBuilder overdueDaysSort = new FieldSortBuilder("overdueDays").order(SortOrder.ASC);
        FieldSortBuilder totalOverdueAmountSort = new FieldSortBuilder("totalOverdueAmount").order(SortOrder.DESC);
        FieldSortBuilder caseNumberSort = new FieldSortBuilder("caseNumber.keyword").order(SortOrder.DESC);
        // 分页
        int page = req.getPage();
        int size = req.getSize();
        PageRequest pageRequest = PageRequest.of(page - 1, size);
        // 构建查询
        NativeSearchQuery nativeSearchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .build();
        // 查询ES
        ElasticsearchRestTemplate elasticsearchRestTemplate = esClientManager.elasticRestTemplate(esClusterName);
        // 统计总数
        long total = elasticsearchRestTemplate.count(nativeSearchQuery, EsCaseInfo.class);
        if (total == 0) {
            return PageResponse.empty();
        }
        // 分页查询
        nativeSearchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withPageable(pageRequest)
                .withSorts(overdueDaysSort, totalOverdueAmountSort, caseNumberSort)
                .build();
        SearchHits<EsCaseInfo> searchHits = elasticsearchRestTemplate.search(nativeSearchQuery, EsCaseInfo.class);
        // 组装响应
        List<SynthesizeQueryResp> respList = this.assembleSynthesizeCaseResp(req, searchHits);
        // 返回
        return PageResponse.ofPageSize(respList, total, size);
    }

    /**
     * 组装响应
     *
     * @param req        req
     * @param searchHits searchHits
     * @return List<SynthesizeQueryResp>
     */
    private List<SynthesizeQueryResp> assembleSynthesizeCaseResp(SynthesizeQueryReq req, SearchHits<EsCaseInfo> searchHits) {
        // 转换结果
        // 租户
        BaseUserModel baseUserModel = req.getBaseUserModel();
        String tenantCode = baseUserModel.getSelectTenantCode();
        // 电话码
        Set<String> phoneCodeSet = new HashSet<>();
        // 遍历
        List<SynthesizeQueryResp> respList = searchHits.getSearchHits().stream()
                .map(esCaseInfoSearchHit -> {
                    EsCaseInfo esCaseInfo = esCaseInfoSearchHit.getContent();
                    // 转换对象
                    SynthesizeQueryResp response = caseInfoConverter.toSynthesizeQueryResp(esCaseInfo);
                    // 设置逾期阶段
                    response.setOverdueStage("M" + esCaseInfo.getOverdueStatus());
                    // 停催日期
                    response.setStopOverDate(LocalDateUtils.toDate(esCaseInfo.getStopOverDate()));
                    // 停催状态
                    response.setStopCollectionStatus(this.transformStopCollectionStatus(esCaseInfo.getStopCollectionStatus(), tenantCode));
                    // 电话码
                    String phoneCode = esCaseInfo.getPhoneCode();
                    if (StringUtils.isNotBlank(esCaseInfo.getPhoneCode())) {
                        phoneCodeSet.add(phoneCode);
                    }
                    return response;
                }).collect(Collectors.toList());
        // 补充
        if (CollectionUtils.isEmpty(phoneCodeSet)) {
            return respList;
        }
        List<PlcPhoneCode> plcPhoneCodeList = plcPhoneCodeMapper.selectFirstByTelephoneCode(phoneCodeSet);
        if (CollectionUtils.isEmpty(plcPhoneCodeList)) {
            return respList;
        }
        // 转Map
        Map<String, String> phoneCodeAndPhoneCodeParaphraseMap = plcPhoneCodeList.stream()
                .collect(Collectors.toMap(PlcPhoneCode::getTelephoneCode, PlcPhoneCode::getPhoneCodeParaphrase,
                        (k1, k2) -> k2));
        respList.forEach(resp -> {
            // 翻译电话码
            resp.setPhoneCode(phoneCodeAndPhoneCodeParaphraseMap.get(resp.getPhoneCode()));
        });
        return respList;
    }

    /**
     * 停催状态转换
     *
     * @param stopCollectionStatus 停催状态
     * @return String
     */
    private String transformStopCollectionStatus(String stopCollectionStatus, String tenantCode) {
        return CommonFlag.YES.name().equals(stopCollectionStatus) ?
                Tenant.isMediationTenant(tenantCode) ? "停调" : "停催"
                : "";
    }

    /**
     * 构建综合查询条件
     *
     * @param req req
     * @return BoolQueryBuilder
     */
    private BoolQueryBuilder assembleSynthesizeCaseQuery(SynthesizeQueryReq req) {
        BaseUserModel baseUserModel = req.getBaseUserModel();
        // 合并caseNumber
        Set<String> allCaseNumberSet = new HashSet<>();
        String caseNumber = req.getCaseNumber();
        if (StringUtils.isNotBlank(caseNumber)) {
            allCaseNumberSet.add(caseNumber);
        }
        // 订单号
        String orderNo = req.getOrderNo();
        if (StringUtils.isNotBlank(orderNo)) {
            List<String> caseNumberByOrderNoList = loanInfoMapper.selectCaseNumberByLoanNo(orderNo, caseNumber);
            // 订单号 & 客户号 均不为空，且查无数据，则返回空
            if (StringUtils.isNotBlank(caseNumber) && CollectionUtils.isEmpty(caseNumberByOrderNoList)) {
                return null;
            }
            allCaseNumberSet.addAll(caseNumberByOrderNoList);
        }
        // 电话号码
        String mobileNo = req.getMobileNo();
        if (StringUtils.isNotBlank(mobileNo)) {
            List<String> caseNumberByMobileNoList = personalContactMapper.selectCaseNumberByContValue(mobileNo);
            allCaseNumberSet.addAll(caseNumberByMobileNoList);
        }
        // 构建ES BoolQuery
        BoolQueryBuilder boolQuery = new BoolQueryBuilder();
        // 客户号
        List<String> caseNumberList = req.getCaseNumberList();
        if (CollectionUtils.isNotEmpty(caseNumberList) && CollectionUtils.isNotEmpty(allCaseNumberSet)) {
            // 取交集
            allCaseNumberSet.retainAll(caseNumberList);
            if (CollectionUtils.isEmpty(allCaseNumberSet)) {
                return null;
            }
            boolQuery.must(QueryBuilders.termsQuery("caseNumber.keyword", allCaseNumberSet));
        } else {
            if (CollectionUtils.isNotEmpty(allCaseNumberSet)) {
                boolQuery.must(QueryBuilders.termsQuery("caseNumber.keyword", allCaseNumberSet));
            }
            if (CollectionUtils.isNotEmpty(caseNumberList)) {
                boolQuery.must(QueryBuilders.termsQuery("caseNumber.keyword", caseNumberList));
            }
        }
        // uid
        String uid = req.getUid();
        if (StringUtils.isNotBlank(uid)) {
            boolQuery.must(QueryBuilders.termsQuery("uid.keyword", uid));
        } else {
            List<String> uidList = req.getUidList();
            if (CollectionUtils.isNotEmpty(uidList)) {
                boolQuery.must(QueryBuilders.termsQuery("uid.keyword", uidList));
            }
        }
        // API标识
        String apiCustomer = req.getApiCustomer();
        if (StringUtils.isNotBlank(apiCustomer)) {
            boolQuery.must(QueryBuilders.matchPhraseQuery("apiCustomer", apiCustomer));
        }
        // 逾期天数
        Integer overdueDaysMin = req.getOverdueDaysMin();
        if (overdueDaysMin != null) {
            boolQuery.must(QueryBuilders.rangeQuery("overdueDays").gte(overdueDaysMin));
        }
        Integer overdueDaysMax = req.getOverdueDaysMax();
        if (overdueDaysMax != null) {
            boolQuery.must(QueryBuilders.rangeQuery("overdueDays").lte(overdueDaysMax));
        }
        // 逾期阶段
        String overdueStatusStr = req.getOverdueStatusStr();
        if (StringUtils.isNotBlank(overdueStatusStr)) {
            List<String> overdueStatusList = Arrays.stream(overdueStatusStr.split(Constants.COMMA_EN))
                    .map(s -> s.replace("M", ""))
                    .collect(Collectors.toList());
            boolQuery.must(QueryBuilders.termsQuery("overdueStatus.keyword", overdueStatusList));
        }
        // 逾期总金额
        BigDecimal overMoneyMin = req.getOverMoneyMin();
        if (overMoneyMin != null) {
            boolQuery.must(QueryBuilders.rangeQuery("totalOverdueAmount").gte(overMoneyMin));
        }
        BigDecimal overMoneyMax = req.getOverMoneyMax();
        if (overMoneyMax != null) {
            boolQuery.must(QueryBuilders.rangeQuery("totalOverdueAmount").lte(overMoneyMax));
        }
        // 总欠款金额
        BigDecimal totalUnpaidAmountMin = req.getTotalUnpaidAmountMin();
        if (totalUnpaidAmountMin != null) {
            boolQuery.must(QueryBuilders.rangeQuery("totalUnpaidAmount").gte(totalUnpaidAmountMin));
        }
        BigDecimal totalUnpaidAmountMax = req.getTotalUnpaidAmountMax();
        if (totalUnpaidAmountMax != null) {
            boolQuery.must(QueryBuilders.rangeQuery("totalUnpaidAmount").lte(totalUnpaidAmountMax));
        }
        // 规则名称
        String ruleName = req.getRuleName();
        if (StringUtils.isNotBlank(ruleName)) {
            boolQuery.must(QueryBuilders.prefixQuery("ruleName.keyword", ruleName));
        }
        // 案件状态
        String collectionStatus = req.getCollectionStatus();
        if (StringUtils.isNotBlank(collectionStatus)) {
            CollectionStatus collectionStatusEnum = INameConvertEnumUtils.convertToEnum(CollectionStatus.class, collectionStatus);
            if (collectionStatusEnum == null) {
                return null;
            }
            boolQuery.must(QueryBuilders.termQuery("collectionStatus.keyword", collectionStatusEnum.getDesc()));
        }
        // 组织机构
        String deptIdStr = req.getDeptIdStr();
        if (StringUtils.isNotBlank(deptIdStr)) {
            List<Long> deptIdList = Arrays.stream(deptIdStr.split(Constants.COMMA_EN))
                    .map(s -> Long.parseLong(s.trim()))
                    .collect(Collectors.toList());
            boolQuery.must(QueryBuilders.termsQuery("currentDeptId", deptIdList));
        }
        // 催收员
        String handleNo = req.getHandleNo();
        if (StringUtils.isNotBlank(handleNo)) {
            boolQuery.must(QueryBuilders.prefixQuery("currentCollectorRealName.keyword", StringUtils.trim(handleNo)));
        }
        // 客户停催
        String stopCollectionStatus = req.getStopCollectionStatus();
        if (StringUtils.isNotBlank(stopCollectionStatus)) {
            boolQuery.must(QueryBuilders.termQuery("stopCollectionStatus.keyword", CommonFlag.YES.getCode().equals(stopCollectionStatus) ? CommonFlag.YES.name() : CommonFlag.NO.name()));
        }
        // 分案状态
        String allocatedStatus = req.getAllocatedStatus();
        if (StringUtils.isNotBlank(allocatedStatus)) {
            boolQuery.must(QueryBuilders.termQuery("allocatedStatus.keyword", allocatedStatus));
        }
        // 停催截止日期: 迁移老逻辑，前端传值min、max反了
        Date leaveDueDateMin = req.getLeaveDueDateMax();
        if (leaveDueDateMin != null) {
            boolQuery.must(QueryBuilders.rangeQuery("stopOverDate").gt(LocalDateUtils.toLocalDate(leaveDueDateMin)));
        }
        Date leaveDueDateMax = req.getLeaveDueDateMin();
        if (leaveDueDateMax != null) {
            boolQuery.must(QueryBuilders.rangeQuery("stopOverDate").lt(LocalDateUtils.toLocalDate(leaveDueDateMax)));
        }
        // 是否有任何搜索条件
        if (!boolQuery.hasClauses()) {
            // 无查询条件,不允许查询数据
            return null;
        }
        // 租户限制
        String tenantCode = baseUserModel.getSelectTenantCode();
        boolQuery.must(QueryBuilders.termQuery("tenantCode.keyword", tenantCode));
        return boolQuery;
    }

}
