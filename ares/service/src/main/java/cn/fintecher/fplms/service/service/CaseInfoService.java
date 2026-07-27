package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.*;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.auth.CaseAuthComponent;
import cn.fintecher.fplms.service.bo.allot.CaseTurnRecordBO;
import cn.fintecher.fplms.service.constant.ConstantParamCode;
import cn.fintecher.fplms.service.model.CaseSearchExportLegalFollowModel;
import cn.fintecher.fplms.service.model.CaseSearchExportTelFollowModel;
import cn.fintecher.fplms.service.model.CaseSearchExportVisitFollowModel;
import cn.fintecher.fplms.service.model.request.CaseBaseSearchRequest;
import cn.fintecher.fplms.service.model.request.CaseDistributeRequest;
import cn.fintecher.fplms.service.model.request.DistributeTransferAmountRequest;
import cn.fintecher.fplms.service.model.response.CaseWaitDistributeExportModel;
import cn.fintecher.fplms.service.model.response.CaseWaitDistributeResponse;
import cn.fintecher.fplms.service.model.response.IdResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.resource.SystemParamResource;
import cn.fintecher.fplms.service.service.enums.CaseInfoRecordSourceEnum;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.QueryResults;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.QBean;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.entity.ContentType;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * @Author: qijigui
 * @Date: 2018-09-13 10:40
 * @Description:
 */
@Service("caseInfoService")
public class CaseInfoService {

    private static final Logger logger = LoggerFactory.getLogger(CaseInfoService.class);
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    ModelMapper modelMapper;
    @Autowired
    private TurnRecordService turnRecordService;
    @Autowired
    private SystemParamResource managementClient;
    @Autowired
    private RuleCodeRepository ruleCodeRepository;
    @Autowired
    private UploadFileService uploadFileService;
    @Autowired
    private JPAQueryFactory jPAQueryFactory;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private LoanInfoRepository loanInfoRepository;

    @Autowired
    private ConstantConfigService constantConfigService;

    @Autowired
    private AllotCaseService allotCaseService;

    @Autowired
    private CaseTurnRecordRepository caseTurnRecordRepository;

    @Autowired
    private MonthAllocatedRecRepository monthAllocatedRecRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CaseAuthComponent caseAuthComponent;


    private static final String UPDATE_SQL = "update plc_case_info set rule_code = ?,rule_category = ?,rule_name = ?,allocated_status = ?,updated_at =now()\n" +
            "where case_number =? ";


    /**
     * @param caseDistributeRequest
     * @param userModel
     */
    public void distributeCaseInfo(CaseDistributeRequest caseDistributeRequest, UserModel userModel) {
        logger.debug("进入方法{}", "distributeCaseInfo");
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("查询案件");
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QCaseInfo.caseInfo.id.in(caseDistributeRequest.getCaseIds()));
        Iterable<CaseInfo> caseInfoRepositoryAll = caseInfoRepository.findAll(booleanBuilder);
        stopWatch.stop();
        stopWatch.start("分配案件");
        List<CaseInfoRecord> caseInfoRecords = new ArrayList<>();
        //内催
        switch (caseDistributeRequest.getDistributeType()) {
            case TEL:
            case VISIT:
            case LEGAL:
                caseInfoRepositoryAll.forEach(e -> {
                    CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
                    caseInfoRecord.setCaseInfo(e);
                    caseInfoRecords.add(caseInfoRecord);
                });
                break;
            case OUTER:
                break;
            default:
                break;
        }
        stopWatch.stop();
        if (!caseInfoRecords.isEmpty()) {
            stopWatch.start("保存caseInfo");
            logger.debug("保存caseInfo");
            caseInfoRepository.saveAll(caseInfoRepositoryAll);
            stopWatch.stop();
        }
        if (!caseInfoRecords.isEmpty()) {
            stopWatch.start("保存caseInfoRecords");
            logger.debug("保存caseInfoRecords");
            caseInfoRecordRepository.saveAll(caseInfoRecords);
            //保存案件流转记录
            turnRecordService.saveTurnRecordList(turnRecordService.makeTurnRecordList(caseInfoRecords,
                    CaseType.valueOf(caseDistributeRequest.getDistributeType().name()), TriggerAction.MANUAL_DISTRIBUTE,
                    "手动分案到内催待分配案件池"));
            stopWatch.stop();
        }
        String str = stopWatch.prettyPrint();
        logger.info("保存案件流转记录{}", str);
    }

    /**
     * 获取案件总金额
     *
     * @param qb
     * @return
     */
    public BigDecimal getTotalAmt(BooleanBuilder qb) {
        Iterable<CaseInfoRecord> all = caseInfoRecordRepository.findAll(qb);
        return null;
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.CaseWaitDistributeResponse>
     * @Author fan.cheng
     * 功能描述: <br>
     * <案件导入-查询所有待分配案件>
     * @Date 2019/8/13 14:36
     * @Param [caseSearchRequest, userModel, pageable]
     **/
    public Page<CaseWaitDistributeResponse> getAllDistributeCaseInfos(CaseBaseSearchRequest caseSearchRequest, UserModel userModel, Pageable pageable) {
        BooleanBuilder queryBuilder = caseSearchRequest.generateQueryBuilder();
        //渠道号搜索
        if (Objects.nonNull(caseSearchRequest.getChannelCode())) {
            //由于队列没有分案之前渠道号是空的,所以根据渠道号去查询队列代码,然后再过滤队列代码满足的账户信息
            BooleanBuilder queueBuilder = new BooleanBuilder();
            queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.eq(caseSearchRequest.getChannelCode()));
            List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
            List<String> collect = ruleCodeList.stream().map(RuleCode::getRuleCode).collect(Collectors.toList());
            if (!collect.isEmpty()) {
                queryBuilder.and(QCaseInfo.caseInfo.ruleCode.in(collect));
            }
        }
        QCaseInfo qCaseInfo = QCaseInfo.caseInfo;
        //待分派案件池查询经办为空的案件
        queryBuilder.and(qCaseInfo.caseInfoRecords.isEmpty().or(qCaseInfo.caseInfoRecords.any().currentCollectorId.isNull()).or(qCaseInfo.caseInfoRecords.any().isNull()));
        Page<CaseInfo> search = caseInfoRepository.findAll(queryBuilder, pageable);
        Type type = new TypeToken<List<CaseWaitDistributeResponse>>() {
        }.getType();
        List<CaseWaitDistributeResponse> telReturnPoolResponses = modelMapper.map(search.getContent(), type);
        return new PageImpl<>(telReturnPoolResponses, search.getPageable(), search.getTotalElements());
    }

    /**
     * 待分配案件金额统计
     *
     * @param caseSearchRequest
     * @param userModel
     * @return
     */
    public Map<String, String> getAllDistributeCaseInfosAmount(CaseBaseSearchRequest caseSearchRequest, UserModel userModel) {
        BooleanBuilder queryBuilder = caseSearchRequest.generateQueryBuilder();
        //渠道号搜索
        if (Objects.nonNull(caseSearchRequest.getChannelCode())) {
            //由于队列没有分案之前渠道号是空的,所以根据渠道号去查询队列代码,然后再过滤队列代码满足的账户信息
            BooleanBuilder queueBuilder = new BooleanBuilder();
            queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.eq(caseSearchRequest.getChannelCode()));
            List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
            List<String> collect = ruleCodeList.stream().map(RuleCode::getRuleCode).collect(Collectors.toList());
            if (!collect.isEmpty()) {
                queryBuilder.and(QCaseInfo.caseInfo.ruleCode.in(collect));
            }
        }
        QCaseInfo qCaseInfo = QCaseInfo.caseInfo;
//        queryBuilder.and(qCaseInfo.reasonCode.ne(ReasonCode.OVER));
        //待分派案件池查询经办为空的案件
        queryBuilder.and(qCaseInfo.caseInfoRecords.isEmpty().or(qCaseInfo.caseInfoRecords.any().currentCollectorId.isNull()).or(qCaseInfo.caseInfoRecords.any().isNull()));
        QCaseInfo qBaseEntity1 = QCaseInfo.caseInfo;
        QBean<IdResponse> qBean = Projections.bean(IdResponse.class, qBaseEntity1.id);
        JPAQuery<IdResponse> query = jPAQueryFactory.select(qBean)
                .from(qBaseEntity1);
        query.where(queryBuilder);
        QueryResults<IdResponse> queryResults = query.fetchResults();
        return getTotalInfoByCaseInfoIds(queryResults.getResults().stream().map(e -> e.getId()).collect(Collectors.toList()));
    }

    /**
     * 待分配案件分案金额统计
     *
     * @param caseSearchRequest
     * @param userModel
     * @return
     */
    public Map<String, String> distributeCaseTransferCaseAmount(DistributeTransferAmountRequest caseSearchRequest, UserModel userModel) {
        Map<String, String> totalInfoByCaseInfoIds;
        if (caseSearchRequest.getIsFullData() && Objects.nonNull(caseSearchRequest.getCaseSearchRequest())) {
            BooleanBuilder queryBuilder = caseSearchRequest.getCaseSearchRequest().generateQueryBuilder();
            if (Objects.nonNull(caseSearchRequest.getCaseSearchRequest().getChannelCode())) {//渠道号搜索
                //由于队列没有分案之前渠道号是空的,所以根据渠道号去查询队列代码,然后再过滤队列代码满足的账户信息
                BooleanBuilder queueBuilder = new BooleanBuilder();
                queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.eq(caseSearchRequest.getCaseSearchRequest().getChannelCode()));
                List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
                List<String> collect = ruleCodeList.stream().map(RuleCode::getRuleCode).collect(Collectors.toList());
                if (!collect.isEmpty()) {
                    queryBuilder.and(QCaseInfo.caseInfo.ruleCode.in(collect));
                }
            }
            QCaseInfo qCaseInfo = QCaseInfo.caseInfo;
//            queryBuilder.and(qCaseInfo.reasonCode.ne(ReasonCode.OVER));
            //待分派案件池查询经办为空的案件
            queryBuilder.and(qCaseInfo.caseInfoRecords.isEmpty().or(qCaseInfo.caseInfoRecords.any().currentCollectorId.isNull()).or(qCaseInfo.caseInfoRecords.any().isNull()));
            QCaseInfo qBaseEntity1 = QCaseInfo.caseInfo;
            QBean<IdResponse> qBean = Projections.bean(IdResponse.class, qBaseEntity1.id);
            JPAQuery<IdResponse> query = jPAQueryFactory.select(qBean)
                    .from(qBaseEntity1);
            query.where(queryBuilder);
            QueryResults<IdResponse> queryResults = query.fetchResults();
//            Map<String, String> totalInfoByCaseInfoIds = getTotalInfoByCaseInfoIds(queryResults.getResults().stream().map(e -> e.getId()).collect(Collectors.toList()));
            totalInfoByCaseInfoIds = getTotalInfoByCaseInfoIds(queryResults.getResults().stream().map(e -> e.getId()).collect(Collectors.toList()));

        } else {
//            Map<String, String> totalInfoByCaseInfoIds = getTotalInfoByCaseInfoIds(caseSearchRequest.getCaseIds());
            totalInfoByCaseInfoIds = getTotalInfoByCaseInfoIds(caseSearchRequest.getCaseIds());

        }
        return totalInfoByCaseInfoIds;
    }

    /**
     * 待分配案件-案件导出
     * file.delete();
     *
     * @param request
     * @param userModel
     * @return
     */
    public String distributeCaseInfosExport(CaseBaseSearchRequest request, UserModel userModel) throws IOException {
        BooleanBuilder queryBuilder = request.generateQueryBuilder();
        if (Objects.nonNull(request.getCaseIds()) && request.getCaseIds().size() > 0) {
            queryBuilder.and(QCaseInfo.caseInfo.id.in(request.getCaseIds()));
        }

        Iterable<CaseInfo> search = caseInfoRepository.findAll(queryBuilder);
        Type type = new TypeToken<List<CaseWaitDistributeResponse>>() {
        }.getType();
        List<CaseWaitDistributeResponse> telReturnPoolResponses = modelMapper.map(IterableUtils.toList(search), type);

        Type type1 = new TypeToken<List<CaseWaitDistributeExportModel>>() {
        }.getType();
        List<CaseWaitDistributeExportModel> list = modelMapper.map(telReturnPoolResponses, type1);

        Generic<CaseWaitDistributeExportModel> generic = new Generic<>();
        generic.settList(list);
        generic.setT(new CaseWaitDistributeExportModel());
        File file = ExcelExportUtil.generateExcel(generic, String.format("待分配案件导出_%s", ShortUUID.generateShortUuid()));
        FileInputStream fileInputStream = null;
        try {
            fileInputStream = new FileInputStream(file);
            MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(), ContentType.APPLICATION_OCTET_STREAM.toString(), fileInputStream);
            UploadFile uploadFile = uploadFileService.fileUpload(multipartFile);
            return uploadFile.getUrl();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            fileInputStream.close();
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
     * 待分配案件-跟进导出
     * file.delete();
     *
     * @param request
     * @param userModel
     * @return
     */
    public String distributeCaseInfosExportFollow(CaseBaseSearchRequest request, UserModel userModel) throws IOException {
        BooleanBuilder queryBuilder = request.generateQueryBuilder();
        if (Objects.nonNull(request.getCaseIds()) && request.getCaseIds().size() > 0) {
            queryBuilder.and(QCaseInfo.caseInfo.id.in(request.getCaseIds()));
        }
        Iterable<CaseInfo> search = caseInfoRepository.findAll(queryBuilder);

        List<CaseSearchExportTelFollowModel> telList = new ArrayList<>();
        List<CaseSearchExportVisitFollowModel> visitList = new ArrayList<>();
        List<CaseSearchExportLegalFollowModel> legalList = new ArrayList<>();

        Map<String, Generic> map = new HashMap<>(16);

        Generic<CaseSearchExportTelFollowModel> innerGeneric = new Generic<>();
        innerGeneric.setT(new CaseSearchExportTelFollowModel());
        innerGeneric.settList(telList);
        map.put("电催催记", innerGeneric);

        Generic<CaseSearchExportVisitFollowModel> visitGeneric = new Generic<>();
        visitGeneric.setT(new CaseSearchExportVisitFollowModel());
        visitGeneric.settList(visitList);
        map.put("外访催记", visitGeneric);

        Generic<CaseSearchExportLegalFollowModel> legalGeneric = new Generic<>();
        legalGeneric.setT(new CaseSearchExportLegalFollowModel());
        legalGeneric.settList(legalList);
        map.put("法务催记", legalGeneric);

        File file = ExcelExportUtil.generateMoreExcel(map, String.format("待分配案件跟进记录_%s", ShortUUID.generateShortUuid()));
        FileInputStream fileInputStream = null;
        try {
            fileInputStream = new FileInputStream(file);
            MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(), ContentType.APPLICATION_OCTET_STREAM.toString(), fileInputStream);
            UploadFile uploadFile = uploadFileService.fileUpload(multipartFile);
            return uploadFile.getUrl();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            fileInputStream.close();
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
     * @return void
     * @Author fan.cheng
     * 功能描述: 案件导入-待分配案件-手工分配-按条件分配
     * 方法名:<distributeCaseInfoByRequest>
     * @Date 2019/9/9 14:47
     * @Param [caseSearchRequest, userModel]
     **/
    public void distributeCaseInfoByRequest(CaseBaseSearchRequest caseSearchRequest, UserModel userModel) {
        List<CaseInfo> caseInfoSearchList = getCaseInfoSearches(caseSearchRequest);
        List<Long> caseIds = caseInfoSearchList.stream().map(e -> e.getId()).collect(Collectors.toList());
        CaseDistributeRequest caseDistributeRequest = new CaseDistributeRequest();
        caseDistributeRequest.setCaseIds(caseIds);
        this.distributeCaseInfo(caseDistributeRequest, userModel);
    }

    /**
     * @return java.util.List<cn.fintecher.fplms.entity.search.CaseInfoSearch>
     * @Author fan.cheng
     * 功能描述: 获取分案全部对象
     * 方法名:<getCaseInfoSearches>
     * @Date 2019/9/9 15:25
     * @Param [caseSearchRequest]
     **/
    private List<CaseInfo> getCaseInfoSearches(CaseBaseSearchRequest caseSearchRequest) {
        BooleanBuilder queryBuilder = caseSearchRequest.generateQueryBuilder();
        logger.info("query:{}", queryBuilder);
        Iterable<CaseInfo> caseInfos = caseInfoRepository.findAll(queryBuilder);
        return IterableUtils.toList(caseInfos);
    }

    /**
     * @return java.lang.Integer
     * @Author fan.cheng
     * 功能描述: 案件导入-待分配案件-手工分配-按条件分配-查询要分配案件个数
     * 方法名:<getCaseCount>
     * @Date 2019/9/9 15:34
     * @Param [caseSearchRequest]
     **/
    public Integer getCaseCount(CaseBaseSearchRequest caseSearchRequest) {
        List<CaseInfo> caseInfoSearchList = getCaseInfoSearches(caseSearchRequest);
        return caseInfoSearchList.size();
    }

    /**
     * @return java.math.BigDecimal
     * @Author fan.cheng
     * 功能描述: 案件导入-待分配案件-手工分配-按条件分配-查询要分配案件总金额
     * 方法名:<getOverdueAmount>
     * @Date 2019/9/9 15:34
     * @Param [caseSearchRequest]
     **/
    public BigDecimal getOverdueAmount(CaseBaseSearchRequest caseSearchRequest) {
        List<CaseInfo> caseInfoSearchList = getCaseInfoSearches(caseSearchRequest);
        BigDecimal overdueAmountSum = new BigDecimal(0);
//        for (CaseInfo caseInfoSearch : caseInfoSearchList) {
//            overdueAmountSum = overdueAmountSum.add(caseInfoSearch.getOverdueAmount());
//        }
        return overdueAmountSum;
    }

    /**
     * 案件导入-待分配案件-手工分配-查询系统参数中部门催收天数
     *
     * @param distributeType
     * @param companyCode
     * @return
     */
    public Integer getCollectionDays(DepartmentType distributeType, String companyCode) {
        Integer collectionDays = null;
        switch (distributeType) {
            case TEL:
                collectionDays = Integer.valueOf(managementClient.getSystemParamValue(SystemParamKey.SYSTEM_PARAM_TEL_COLLECTION_DAYS, companyCode));
                break;
            case VISIT:
                collectionDays = Integer.valueOf(managementClient.getSystemParamValue(SystemParamKey.SYSTEM_PARAM_VISIT_COLLECTION_DAYS, companyCode));
                break;
            case LEGAL:
                collectionDays = Integer.valueOf(managementClient.getSystemParamValue(SystemParamKey.SYSTEM_PARAM_LEGAL_COLLECTION_DAYS, companyCode));
                break;
            default:
                break;
        }
        return collectionDays;
    }

    public List<Long> getAllDistributeCaseIds(CaseBaseSearchRequest caseSearchRequest) {
        BooleanBuilder queryBuilder = caseSearchRequest.generateQueryBuilder();
        if (Objects.nonNull(caseSearchRequest.getChannelCode())) {//渠道号搜索
            //由于队列没有分案之前渠道号是空的,所以根据渠道号去查询队列代码,然后再过滤队列代码满足的账户信息
            BooleanBuilder queueBuilder = new BooleanBuilder();
            queueBuilder.and(QRuleCode.ruleCode1.ruleCategory.eq(caseSearchRequest.getChannelCode()));
            List<RuleCode> ruleCodeList = IterableUtils.toList(ruleCodeRepository.findAll(queueBuilder));
            List<String> collect = ruleCodeList.stream().map(RuleCode::getRuleCode).collect(Collectors.toList());
            if (!collect.isEmpty()) {
                queryBuilder.and(QCaseInfo.caseInfo.ruleCode.in(collect));
            }
        }
        Iterable<CaseInfo> caseInfoIterable = caseInfoRepository.findAll(queryBuilder);
        Set<String> invalidQueues = IterableUtils.toList(ruleCodeRepository.findAll(QRuleCode.ruleCode1.status.ne(CommonState.ENABLED)))
                .stream().map(e -> e.getRuleCode()).collect(Collectors.toSet());
        return IterableUtils.toList(caseInfoIterable).stream().filter(e -> Objects.isNull(e.getRuleCode())
                || invalidQueues.contains(e.getRuleCode())).map(e -> e.getId()).collect(Collectors.toList());
    }

    /**
     * 获取案件的查询列表的汇总信息（总计账户数：12    总计实体数：12     账户逾期总金额：2345.00      账户总金额：3450.00）
     *
     * @param caseInfoList
     * @return
     */
    public Map<String, String> getTotalInfoByCaseInfo(List<CaseInfo> caseInfoList) {
        Map<String, String> map = new HashMap<>(16);
        if (Objects.nonNull(caseInfoList) && !caseInfoList.isEmpty()) {
            Integer totalAcount = caseInfoList.size();
            map.put("totalAcount", totalAcount.toString());
        } else {
            map.put("totalOverdueAmount", "0");
            map.put("totalCaseMoney", "0");
            map.put("totalAcount", "0");
            map.put("totalEntity", "0");
        }
        return map;
    }

    /**
     * 获取案件的查询列表的汇总信息（总计账户数：12    总计实体数：12     账户逾期总金额：2345.00      账户总金额：3450.00）
     *
     * @param caseInfoIds
     * @return
     */
    public Map<String, String> getTotalInfoByCaseInfoIds(List<Long> caseInfoIds) {
        Map<String, String> map = new HashMap<>(16);
        if (Objects.nonNull(caseInfoIds) && !caseInfoIds.isEmpty()) {
            List<Object[]> caseAmountByIds = caseInfoRepository.findCaseAmountByIds(caseInfoIds);
            map.put("totalOverdueAmount", ((BigDecimal) (caseAmountByIds.get(0)[0])).stripTrailingZeros().toPlainString());
            map.put("totalCaseMoney", ((BigDecimal) (caseAmountByIds.get(0)[1])).stripTrailingZeros().toPlainString());
            map.put("totalAcount", caseAmountByIds.get(0)[2].toString());
            map.put("totalEntity", caseAmountByIds.get(0)[3].toString());
        } else {
            map.put("totalOverdueAmount", "0");
            map.put("totalCaseMoney", "0");
            map.put("totalAcount", "0");
            map.put("totalEntity", "0");
        }
        return map;
    }

    public void saveAllCaseInfo(List<CaseInfo> caseInfos) {
        if (caseInfos.size() <= 0) {
            //没有数据就跳出
            return;
        }
        int batchSize = 500;
        int start = 0;
        int size = batchSize;
        do {
            if (caseInfos.size() - start < size) {
                //不足500数量，重新计算size
                size = caseInfos.size() - start;
            }
            try {
                batchInsert(caseInfos, start, size, UPDATE_SQL);
            } catch (Exception e) {
                logger.error("批量保存失败，开始单个保存:saveAllCaseInfo",e);
                //insertOne(size, start, UPDATE_SQL, caseInfos);
                throw new CjjServerException(ErrorResponseConstant.BATCH_SAVE_EXCEPTION_CODE, ErrorResponseConstant.BATCH_SAVE_EXCEPTION_MSG);
            }
            start += size;
        } while (start < caseInfos.size());
    }

    private void batchInsert(final List<CaseInfo> datas, final int start, final int size, String sql) {
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                CaseInfo data = datas.get(start + i);
                //设置具体的参数
                ps.setObject(1, data.getRuleCode());
                ps.setObject(2, data.getRuleCategory().toString());
                ps.setObject(3, data.getRuleName());
                ps.setObject(4, data.getAllocatedStatus().toString());
                ps.setObject(5, data.getCaseNumber());
            }

            @Override
            public int getBatchSize() {
                return size;
            }
        });
    }

    /**
     * 单个保存
     *
     * @param size
     * @param start
     * @param caseInfos
     */
    private void insertOne(int size, int start, String sql, List<CaseInfo> caseInfos) {
        for (int i = 0; i < size; i++) {
            try {
                batchInsert(caseInfos, start + i, 1, sql);
            } catch (Exception e) {
                logger.error("分案修改案件信息失败,id:{},error信息{}:", caseInfos.get(start + i).getCaseNumber(), e.getMessage());
            }
        }
    }

    public Boolean caseNumberExists(String caseNumber) {
        return caseInfoRepository.exists(new BooleanBuilder().and(QCaseInfo.caseInfo.caseNumber.eq(caseNumber)));
    }

    @Autowired
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;

    /**
     * 判断是否是分润客户
     *
     * @param caseNumber
     * @return
     */
    public Boolean judgeFeeSplitting(String caseNumber) {
        Boolean isFrCustomer = true;
        //客户名下在催订单的资金渠道信息
        List<String> fundChannels = loanInfoRepository.findFundChannelByCaseNumber(caseNumber);
        // 分润渠道常量值信息
        List<String> frFundSources = constantConfigService.childrenParamValue(ConstantParamCode.frFundSource);
        // 取交集
        List<String> containValues = fundChannels.stream().filter(item -> frFundSources.contains(item)).collect(Collectors.toList());
        if (containValues.isEmpty()) {
            isFrCustomer = false;
        }
        return isFrCustomer;
    }

    public String isFrFunSource(String caseNumber) {
        String str = "否";
        String key = caseNumber + ":" + ConstantParamCode.frFundSource;
        Boolean hasKey = jacksonObjectRedisTemplate.hasKey(key);
        if (hasKey) {
            str = jacksonObjectRedisTemplate.opsForValue().get(key).toString();
            return str;
        }
        Boolean aBoolean = this.judgeFeeSplitting(caseNumber);
        if (aBoolean) {
            str = "是";
        } else {
            str = "否";
        }
        DateTime dateTime = DateUtil.endOfDay(new Date());
        long expiredTime = DateUtil.between(new Date(), dateTime, DateUnit.SECOND);
        jacksonObjectRedisTemplate.opsForValue().set(key, str, expiredTime, TimeUnit.MINUTES);
        return str;
    }

    public CaseInfo findCaseInfo(String caseNumber) {
        if(StringUtils.isBlank(caseNumber)){
            return null;
        }
        Optional<CaseInfo> caseInfo = caseInfoRepository.findOne(new BooleanBuilder().and(QCaseInfo.caseInfo.caseNumber.eq(caseNumber)));
        return caseInfo.orElse(null);
    }

    public CaseInfo findCaseInfoByUid(String uid){
        Optional<CaseInfo> caseInfo = caseInfoRepository.findOne(new BooleanBuilder().and(QCaseInfo.caseInfo.uid.eq(uid)));
        return caseInfo.orElse(null);
    }


    public JSONObject queryEntrustEndDate(String uid) {
        JSONObject jsonObject = new JSONObject();
        CaseInfo caseInfo = caseInfoRepository.findByUid(uid);
        if (Objects.nonNull(caseInfo)) {
            Date entrustEndDate = caseInfo.getEntrustEndDate();
            if (Objects.nonNull(entrustEndDate)) {
                jsonObject.put("entrustEndDate", DateUtils.convert2Str(entrustEndDate, DateUtils.YMDHMS2));
            }
        }
        return jsonObject;
    }


    public JSONObject queryCaseExpireDate(String uid) {
        JSONObject jsonObject = new JSONObject();
        CaseInfo caseInfo = caseInfoRepository.findByUid(uid);
        if (Objects.nonNull(caseInfo) && !CollectionUtils.isEmpty(caseInfo.getCaseInfoRecords())) {
            CaseInfoRecord caseInfoRecord = caseInfo.getCaseInfoRecords().get(0);
            Date caseExpireDate = caseInfoRecord.getCaseExpireDate();
            if (Objects.nonNull(caseExpireDate)) {
                jsonObject.put("caseExpireDate", DateUtils.convert2Str(caseExpireDate, DateUtils.YMDHMS2));
            }
        }
        return jsonObject;
    }

    /**
     * 把案件分配给用户,目前只支持电催规则码
     * 注意：使用此接口前，需要自行判断案件分配状态,若重复分配会造成不可预知的异常
     * 此外：内含月度累计金额更新操作非原子性，调用方根据并发场景进行锁控制！！！
     *
     * @param user     待分配用户
     * @param caseInfo 案件
     */
    @Transactional(rollbackFor = Exception.class)
    public void allotCaseToUser(User user, CaseInfo caseInfo, CaseTurnRecordBO caseTurnRecordBO, UserModel userModel, CaseInfoRecordSourceEnum caseInfoRecordSourceEnum) {
        Date now = new Date();
        // 更新案件分配状态
        caseInfo.setAllocatedStatus(AllocatedStatus.ALLOCATED);
        caseInfo.setUpdatedAt(now);
        caseInfoRepository.save(caseInfo);

        // 写入案件分配表
        CaseInfoRecord caseInfoRecord;
        if (org.springframework.util.CollectionUtils.isEmpty(caseInfo.getCaseInfoRecords())) {
            //不存在新增
            caseInfoRecord = new CaseInfoRecord();
        } else {
            //存在变更
            caseInfoRecord = caseInfo.getCaseInfoRecords().get(0);
            // 若存在主催,则要记一笔转出流水
            if (caseInfoRecord.getCurrentCollectorId() != null) {
                CaseTurnRecord outRecord = new CaseTurnRecord();
                outRecord.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
                outRecord.setTurnType(caseTurnRecordBO.getTurnTypeOut());
                outRecord.setTurnGoal(TurnGoal.SHIFT_OUT);
                outRecord.setTurnProperty(TurnProperty.MAJOR);
                outRecord.setOperatorRealName(userModel.getRealName());
                outRecord.setOperatorId(userModel.getUserId());
                outRecord.setLeaveDueDate(caseInfoRecord.getCaseExpireDate());
                outRecord.setDeptId(caseInfoRecord.getDeptId());
                outRecord.setDeptName(caseInfoRecord.getDeptName());
                outRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
                outRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
                outRecord.setRuleCode(caseInfoRecord.getRuleCode());
                caseTurnRecordRepository.save(outRecord);
            }
        }
        caseInfoRecord.setCurrentCollectorId(user.getId());
        caseInfoRecord.setCurrentCollectorRealName(user.getRealName());
        caseInfoRecord.setCurrentCollectorCode(user.getEmployeeNumber());
        caseInfoRecord.setDeptId(user.getDepartment().getId());
        caseInfoRecord.setDeptCode(user.getDepartment().getDeptCode());
        caseInfoRecord.setDeptName(user.getDepartment().getDeptName());
        caseInfoRecord.setOperatorId(userModel.getUserId());
        caseInfoRecord.setOperatorRealName(userModel.getRealName());
        caseInfoRecord.setRuleCategory(caseInfo.getRuleCategory());
        caseInfoRecord.setRuleCode(caseInfo.getRuleCode());
        RuleCode ruleCode = ruleCodeRepository.findFirstByRuleCode(caseInfo.getRuleCode());
        if (Objects.isNull(caseTurnRecordBO.getCaseExpireDate())) {
            caseInfoRecord.setCaseExpireDate(allotCaseService.calculateExpireDate(ruleCode, caseInfo.getOverdueDays()));
        } else {
            caseInfoRecord.setCaseExpireDate(caseTurnRecordBO.getCaseExpireDate());
        }
        caseInfoRecord.setDistributeTime(now);
        caseInfoRecord.setCreatedAt(now);
        caseInfoRecord.setUpdatedAt(now);
        caseInfoRecord.setCaseInfo(caseInfo);
        caseInfoRecord.setSource(caseInfoRecordSourceEnum.name());
        caseInfoRecordRepository.save(caseInfoRecord);

        // 记录案件流转流水
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
        caseTurnRecord.setCaseTurnTime(now);
        caseTurnRecord.setCaseTurnInTime(now);
        caseTurnRecord.setTurnType(caseTurnRecordBO.getTurnTypeIn());
        caseTurnRecord.setTurnGoal(caseTurnRecordBO.getTurnGoal());
        caseTurnRecord.setTurnProperty(caseTurnRecordBO.getTurnProperty());
        caseTurnRecord.setOperatorRealName(userModel.getRealName());
        caseTurnRecord.setOperatorId(userModel.getUserId());
        caseTurnRecord.setDeptId(userModel.getDeptId());
        caseTurnRecord.setDeptName(userModel.getDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        caseTurnRecord.setRuleCode(ruleCode.getRuleCode());
        if (Objects.isNull(caseTurnRecordBO.getCaseExpireDate())) {
            caseTurnRecord.setLeaveDueDate(allotCaseService.calculateExpireDate(ruleCode, caseInfo.getOverdueDays()));
        } else {
            caseTurnRecord.setLeaveDueDate(caseTurnRecordBO.getCaseExpireDate());
        }
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecordRepository.save(caseTurnRecord);

        // 更新月度累计分案金额
        String year = DateUtils.convert2Str(now, DateUtils.Y);
        String month = DateUtils.convert2Str(now, DateUtils.M);
        QMonthAllocatedRecord qMonthAllocatedRecord = QMonthAllocatedRecord.monthAllocatedRecord;
        Optional<MonthAllocatedRecord> optional = monthAllocatedRecRepository.findOne(qMonthAllocatedRecord.userId.eq(user.getId())
                .and(qMonthAllocatedRecord.ruleCode.eq(ruleCode.getRuleCode()))
                .and(qMonthAllocatedRecord.allocatedYear.eq(Integer.parseInt(year))
                        .and(qMonthAllocatedRecord.allocatedMonth.eq(Integer.parseInt(month)))
                        .and(qMonthAllocatedRecord.turnProperty.eq(caseTurnRecordBO.getTurnProperty()))));
        MonthAllocatedRecord monthAllocatedRecord;
        if (optional.isPresent()) {
            monthAllocatedRecord = optional.get();
            // 默认增加的是逾期总金额
            monthAllocatedRecord.setAllocatedAmount(monthAllocatedRecord.getAllocatedAmount().add(caseInfo.getTotalOverdueAmount()));
            monthAllocatedRecord.setAllocatedNumber(monthAllocatedRecord.getAllocatedNumber() + 1);
        } else {
            monthAllocatedRecord = new MonthAllocatedRecord();
            monthAllocatedRecord.setRuleCode(ruleCode.getRuleCode());
            monthAllocatedRecord.setUserId(user.getId());
            monthAllocatedRecord.setHandleCode(userRepository.findEmployeeNumberById(user.getId()));
            monthAllocatedRecord.setAllocatedYear(Integer.parseInt(year));
            monthAllocatedRecord.setAllocatedMonth(Integer.parseInt(month));
            monthAllocatedRecord.setAllocatedAmount(caseInfo.getTotalOverdueAmount());
            monthAllocatedRecord.setAllocatedNumber(1);
            monthAllocatedRecord.setTurnProperty(caseTurnRecordBO.getTurnProperty());
            monthAllocatedRecord.setCreatedAt(now);
            monthAllocatedRecord.setUpdatedAt(now);
        }
        monthAllocatedRecRepository.save(monthAllocatedRecord);
        //水平越权
        caseAuthComponent.initRecordAuthDetail(caseInfoRecord);
    }


}
