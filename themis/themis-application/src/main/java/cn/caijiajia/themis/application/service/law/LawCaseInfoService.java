package cn.caijiajia.themis.application.service.law;

import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.aresplus.dto.enums.ApplyCategory;
import cn.caijiajia.aresplus.dto.enums.ApplyStatus;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyRequest;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.collectionbase.algorithm.AlgorithmHandle;
import cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel;
import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.collectionbase.algorithm.model.DistributeContext;
import cn.caijiajia.collectionbase.algorithm.model.UserInfoModel;
import cn.caijiajia.collectionbase.enums.AlgorithmAmountTypeEnum;
import cn.caijiajia.collectionbase.enums.AlgorithmType;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionchannel.dto.resp.repay.RepayPageResp;
import cn.caijiajia.collectionchannel.dto.vo.Repay.RepayVO;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.IRedisClient;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.QueryDeductBillReq;
import cn.caijiajia.repayengine.common.resp.QueryDeductBillResp;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.caijiajia.themis.application.converter.law.*;
import cn.caijiajia.themis.application.feginClient.FeignClientWrapper;
import cn.caijiajia.themis.application.manager.law.LawCaseAuthManager;
import cn.caijiajia.themis.application.manager.law.LawCaseInfoManager;
import cn.caijiajia.themis.application.manager.law.LawCaseTurnManager;
import cn.caijiajia.themis.application.manager.system.OperationLogManger;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.model.CaseAllotUpdateWrapper;
import cn.caijiajia.themis.application.service.AsyncService;
import cn.caijiajia.themis.application.service.approval.ApprovalService;
import cn.caijiajia.themis.application.service.general.TransferSubjectService;
import cn.caijiajia.themis.application.service.system.CompanyService;
import cn.caijiajia.themis.application.service.system.SysUserService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.service.tag.TagService;
import cn.caijiajia.themis.application.utils.*;
import cn.caijiajia.themis.domain.config.FundsPartner;
import cn.caijiajia.themis.domain.config.ThemisCaseConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.constant.ThreadPoolConstants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.law.LawBatchCountBO;
import cn.caijiajia.themis.domain.law.LawLeaveCaseInfoBO;
import cn.caijiajia.themis.domain.law.LawOperatorUidCountBO;
import cn.caijiajia.themis.domain.law.LawUidCountBO;
import cn.caijiajia.themis.domain.law.approval.LawCaseLeaveApprovalBO;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.law.*;
import cn.caijiajia.themis.dto.resp.AsyncDataResp;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.*;
import cn.caijiajia.themis.dto.vo.law.SmsTemplateVO;
import cn.caijiajia.themis.dto.vo.system.DictVO;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.*;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.base.Joiner;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * The type Law case info service.
 *
 * @Author dengyuanshuai
 * @Description 案件信息相关服务 :案件池列表、案件详情各个tab页、委案流水
 * @Date 2023 /9/14
 */
@Slf4j
@Service
public class LawCaseInfoService {
    @Resource
    private LawCaseTurnRecordDAO lawCaseTurnRecordDAO;
    @Resource
    private LawEvidenceInfoDAO lawEvidenceInfoDAO;
    @Resource
    private LawCaseMergeInfoDAO lawCaseMergeInfoDAO;
    @Resource
    private LawRepayInfoDAO lawRepayInfoDAO;
    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;
    @Resource
    private LawBatchInfoDAO lawBatchInfoDAO;
    @Resource
    private ConsultRepaymentDAO consultRepaymentDAO;
    @Resource
    private ConsultRepaymentDetailDAO consultRepaymentDetailDAO;
    @Resource
    private RepaymentRecordDAO repaymentRecordDAO;
    @Resource
    private LawCaseTurnManager lawCaseTurnManager;
    @Resource
    private LawCaseAuthManager lawCaseAuthManager;
    @Resource
    private SysRoleDataAuthManger userRoleDataAuthManger;
    @Resource
    private OperationLogManger operationLogManger;
    @Resource
    private LawCaseInfoManager lawCaseInfoManager;
    @Resource
    private TagService tagService;
    @Resource
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Autowired
    private RepayFeignClient repayFeignClient;
    @Resource
    private FeignClientWrapper feignClientWrapper;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private LawFetchEvidenceFileService lawFetchEvidenceFileService;
    @Resource
    private LawSmsService lawSmsService;
    @Resource
    private ApprovalService approvalService;
    @Resource
    private TransferSubjectService transferSubjectService;
    @Resource
    private CompanyService companyService;
    @Resource
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;
    @Resource
    private ConsultRepaymentConverter consultRepaymentConverter;
    @Resource
    private LawCaseTurnRecordConverter lawCaseTurnRecordConverter;
    @Resource
    private RepaymentRecordConverter repaymentRecordConverter;
    @Resource
    private LawCaseInfoConverter lawCaseInfoConverter;
    @Resource
    private LawRepayInfoConverter lawRepayInfoConverter;
    @Resource
    private LawEvidenceInfoConverter lawEvidenceInfoConverter;
    @Resource
    private LawCaseAllocatedService lawCaseAllocatedService;
    @Resource
    private Configs configs;
    @Resource
    private DistributedLock distributedLock;
    @Resource(name = ThreadPoolConstants.THEMIS_TASK_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource(name = "stringStringRedis")
    private IRedisClient<String, String> stringStringRedisClient;
    @Resource
    private AlgorithmHandle algorithmHandle;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private AsyncService asyncService;

    /**
     * 案件信息分页查询
     *
     * @param req          req
     * @return PageResp<LawAllCaseInfoResp> page resp
     */
    public PageResp<LawAllCaseInfoResp> queryAllCaseInfoPage(LawCaseInfoQueryReq req) {
        // 数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            return PageResp.empty();
        }
        SysUserBO userBO = UserContext.get();
        LawCaseInfoExample lawCaseInfoExample = new LawCaseInfoExample();
        LawCaseInfoExample.Criteria criteria = lawCaseInfoExample.createCriteria();
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                return PageResp.empty();
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        // 构建查询
        this.buildLawCaseInfoCriteria(req, CaseListType.ALL, criteria);
        try (Page<LawCaseInfo> page = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            lawCaseInfoExample.setOrderByClause("id desc");
            List<LawCaseInfo> lawCaseInfos = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
            if (CollectionUtils.isEmpty(lawCaseInfos)) {
                return PageResp.empty();
            }
            List<LawAllCaseInfoResp> lawCaseRespList = lawCaseInfos.stream()
                    .map(lawCaseInfo -> {
                        LawAllCaseInfoResp resp = lawCaseInfoConverter.lawCaseInfo2LawAllCaseResp(lawCaseInfo);
                        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(lawCaseInfo.getSubMai());
                        resp.setSubMai(transferSubjectDesc);
                        return resp;
                    })
                    .collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPages(), lawCaseRespList);
        }
    }

    /**
     * 案件信息分页查询
     *
     * @param req req
     * @return PageResp<LawCaseInfoResp> page resp
     */
    public PageResp<LawCaseInfoResp> queryMyCaseInfoPage(LawCaseInfoQueryReq req) {
        SysUserBO userBO = UserContext.get();
        LawCaseInfoExample lawCaseInfoExample = new LawCaseInfoExample();
        LawCaseInfoExample.Criteria criteria = lawCaseInfoExample.createCriteria();
        // 数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            criteria.andOperatorNameEqualTo(userBO.getRealName());
        }
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                return PageResp.empty();
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        // 我的案件池
        criteria.andCaseStatusIn(LawCaseAuthManager.MY_LIST_CASE_STATUS);
        // 构建查询
        this.buildLawCaseInfoCriteria(req, CaseListType.MY, criteria);
        try (Page<LawCaseInfo> page = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            lawCaseInfoExample.setOrderByClause("id desc");
            List<LawCaseInfo> lawCaseInfos = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
            if (CollectionUtils.isEmpty(lawCaseInfos)) {
                return PageResp.empty();
            }
            List<LawCaseInfoResp> lawCaseRespList = lawCaseInfos.stream()
                    .map(lawCaseInfo -> {
                        LawCaseInfoResp resp = lawCaseInfoConverter.lawCaseInfo2LawCaseResp(lawCaseInfo);
                        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(lawCaseInfo.getSubMai());
                        resp.setSubMai(transferSubjectDesc);
                        return resp;
                    })
                    .collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPages(), lawCaseRespList);
        }
    }

    /**
     * 构建案件信息查询条件
     *
     * @param req          req
     * @param caseListType caseListType
     * @return LawCaseInfoExample law case info example
     */
    public LawCaseInfoExample buildAndCheckCasePoolQuery(LawCaseInfoQueryReq req, CaseListType caseListType) {
        SysUserBO userBO = UserContext.get();
        LawCaseInfoExample lawCaseInfoExample = new LawCaseInfoExample();
        LawCaseInfoExample.Criteria criteria = lawCaseInfoExample.createCriteria();
        // 数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            criteria.andOperatorNameEqualTo(userBO.getRealName());
        }
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                throw new CjjClientException(ResponseCode.CASE_EMPTY_ERROR.getCode(), ResponseCode.CASE_EMPTY_ERROR.getMsg());
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        if (CaseListType.MY.equals(caseListType)) {
            // 我的案件池
            criteria.andCaseStatusIn(LawCaseAuthManager.MY_LIST_CASE_STATUS);
        }
        this.buildLawCaseInfoCriteria(req, caseListType, criteria);
        int count = lawCaseInfoDAO.countByExample(lawCaseInfoExample);
        if (count == 0) {
            throw new CjjClientException(ResponseCode.CASE_EMPTY_ERROR.getCode(), ResponseCode.CASE_EMPTY_ERROR.getMsg());
        }
        return lawCaseInfoExample;
    }

    /**
     * 构建待分配案件信息查询条件
     *
     * @param req req
     * @return PageResp<LawWaitCaseInfoResp> page resp
     */
    public PageResp<LawWaitCaseInfoResp> queryWaitCaseInfoPage(LawCaseInfoQueryReq req) {
        // 数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            return PageResp.empty();
        }
        SysUserBO userBO = UserContext.get();
        LawCaseInfoExample lawCaseInfoExample = new LawCaseInfoExample();
        LawCaseInfoExample.Criteria criteria = lawCaseInfoExample.createCriteria();
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                return PageResp.empty();
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        // 待分配案件池
        criteria.andCaseStatusIn(LawCaseAuthManager.WAIT_LIST_CASE_STATUS);
        this.buildLawCaseInfoCriteria(req, CaseListType.WAIT, criteria);
        try (Page<LawCaseInfo> page = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            lawCaseInfoExample.setOrderByClause("id desc");
            List<LawCaseInfo> lawCaseInfos = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
            if (CollectionUtils.isEmpty(lawCaseInfos)) {
                return PageResp.empty();
            }
            List<LawWaitCaseInfoResp> lawCaseRespList = lawCaseInfos.stream()
                    .map(lawCaseInfo -> {
                        LawWaitCaseInfoResp resp = lawCaseInfoConverter.lawCaseInfo2LawWaitCaseInfoResp(lawCaseInfo);
                        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(lawCaseInfo.getSubMai());
                        resp.setSubMai(transferSubjectDesc);
                        return resp;
                    })
                    .collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPages(), lawCaseRespList);
        }
    }

    /**
     * 待分配案件池查询-仅查询OrderNo
     *
     * @param req req
     * @return LawCaseInfoExample law case info example
     */
    public LawCaseInfoExample buildAndCheckCaseWaitPoolQuery(LawCaseInfoQueryReq req) {
        // 数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            throw new CjjClientException(ResponseCode.CASE_EMPTY_ERROR.getCode(), ResponseCode.CASE_EMPTY_ERROR.getMsg());
        }
        SysUserBO userBO = UserContext.get();
        LawCaseInfoExample lawCaseInfoExample = new LawCaseInfoExample();
        LawCaseInfoExample.Criteria criteria = lawCaseInfoExample.createCriteria();
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                throw new CjjClientException(ResponseCode.CASE_EMPTY_ERROR.getCode(), ResponseCode.CASE_EMPTY_ERROR.getMsg());
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        // 待分配案件池
        criteria.andCaseStatusIn(LawCaseAuthManager.WAIT_LIST_CASE_STATUS);
        this.buildLawCaseInfoCriteria(req, CaseListType.WAIT, criteria);
        int count = lawCaseInfoDAO.countByExample(lawCaseInfoExample);
        if (count == 0) {
            throw new CjjClientException(ResponseCode.CASE_EMPTY_ERROR.getCode(), ResponseCode.CASE_EMPTY_ERROR.getMsg());
        }
        return lawCaseInfoExample;
    }

    /**
     * 构建案件池查询条件
     *
     * @param req          req
     * @param caseListType caseListType
     * @param criteria     criteria
     */
    private void buildLawCaseInfoCriteria(LawCaseInfoQueryReq req, CaseListType caseListType, LawCaseInfoExample.Criteria criteria) {
        if (StringUtils.isNotBlank(req.getBatchNo())) {
            criteria.andBatchNoEqualTo(req.getBatchNo());
        } else {
            // 我的案件池排除没有批次号的数据
            if (CaseListType.MY.equals(caseListType)) {
                criteria.andBatchNoNotEqualTo(StringUtils.EMPTY);
            }
        }
        if (StringUtils.isNotBlank(req.getOrderNo())) {
            criteria.andOrderNoEqualTo(req.getOrderNo());
        }
        if (CollectionUtils.isNotEmpty(req.getUid())) {
            criteria.andUidIn(req.getUid());
        }
        if (StringUtils.isNotBlank(req.getCustomerName())) {
            criteria.andCusNamEqualTo(req.getCustomerName());
        }
        if (StringUtils.isNotBlank(req.getCaseStatus())) {
            criteria.andCaseStatusEqualTo(req.getCaseStatus());
        }
        if (StringUtils.isNotBlank(req.getCaseProcess())) {
            criteria.andCaseProgressEqualTo(req.getCaseProcess());
        }
        if (StringUtils.isNotBlank(req.getCompanyShortName())) {
            criteria.andCompanyShortNameLike(StringConvertUtil.escapeAllLike_(req.getCompanyShortName()));
        }
        if (StringUtils.isNotBlank(req.getTransferSubject())) {
            criteria.andSubMaiEqualTo(req.getTransferSubject());
        }
        if (Objects.nonNull(req.getEntrustStartTime())) {
            criteria.andEntrustEndDateGreaterThanOrEqualTo(req.getEntrustStartTime());
        }
        if (Objects.nonNull(req.getEntrustEndTime())) {
            criteria.andEntrustEndDateLessThanOrEqualTo(req.getEntrustEndTime());
        }
        if (StringUtils.isNotBlank(req.getTagStatus())) {
            criteria.andTagStatusEqualTo(req.getTagStatus());
        }
        if (StringUtils.isNotBlank(req.getRemarkLike())) {
            criteria.andRemarkLike(StringConvertUtil.escapeAllLike_(req.getRemarkLike()));
        }
        // 跟进人查询条件
        if (StringUtils.isNotBlank(req.getOperatorName())) {
            criteria.andOperatorNameEqualTo(req.getOperatorName());
        }
        // 分配状态查询条件
        if (StringUtils.isNotBlank(req.getAllotStatus())) {
            criteria.andAllotStatusEqualTo(req.getAllotStatus());
        }
        // 分配时间查询条件：开始时间
        if (Objects.nonNull(req.getAllotStartDate())) {
            criteria.andAllotDateGreaterThanOrEqualTo(req.getAllotStartDate());
        }
        // 分配时间查询条件：结束时间
        if (Objects.nonNull(req.getAllotEndDate())) {
            criteria.andAllotDateLessThanOrEqualTo(req.getAllotEndDate());
        }
    }

    /**
     * 案件池导出csv
     *
     * @param response     the response
     * @param req          the req
     * @param caseListType the case list type
     * @param logOperation the log operation
     */
    public void exportCsv(HttpServletResponse response, LawCaseInfoQueryReq req, CaseListType caseListType, LogOperation logOperation) {
        //添加导出操作日志
        operationLogManger.addOperationLog(logOperation);

        //设置导出上线
        ThemisCaseConfig themisCaseConfig = configs.getThemisCaseConfig();
        req.setPageSize(themisCaseConfig.getExportLimit());
        req.setPageNum(1);

        if (CaseListType.MY.equals(caseListType)) {
            PageResp<LawCaseInfoResp> myCaseInfoPageResp = this.queryMyCaseInfoPage(req);
            List<LawCaseInfoResp> list = myCaseInfoPageResp.getList();
            exportCsv(response, list, LawCaseInfoResp.class);
            return;
        }
        if (CaseListType.WAIT.equals(caseListType)) {
            PageResp<LawWaitCaseInfoResp> waitCaseInfoPageResp = this.queryWaitCaseInfoPage(req);
            List<LawWaitCaseInfoResp> list = waitCaseInfoPageResp.getList();
            exportCsv(response, list, LawWaitCaseInfoResp.class);
            return;
        }
        PageResp<LawAllCaseInfoResp> allCaseInfoPageResp = this.queryAllCaseInfoPage(req);
        List<LawAllCaseInfoResp> list = allCaseInfoPageResp.getList();
        exportCsv(response, list, LawAllCaseInfoResp.class);
    }

    private <T> void exportCsv(HttpServletResponse response, List<T> list, Class<T> clazz) {
        //文件名构建
        StringBuilder fileNameStringBuilder = new StringBuilder();
        fileNameStringBuilder.append("案件导出-")
                .append(OldDateUtil.format(new Date(), OldDateUtil.YMDHMS))
                .append("-")
                .append(RandomStringUtils.randomNumeric(4))
                .append(ExcelTypeEnum.CSV.getValue());

        EasyExcelUtil.exportCsv(response, fileNameStringBuilder.toString(), clazz, list);
    }

    /**
     * 案件详情查看
     *
     * @param orderNo      订单号
     * @param caseListType 允许的案件状态
     * @return LawCaseDetailInfoResp law case detail info resp
     */
    public LawCaseDetailInfoResp queryLawCaseDetailInfo(String orderNo, CaseListType caseListType) {
        LawCaseMergeInfo lawCaseMergeInfo = lawCaseMergeInfoDAO.selectLawCaseInfoMergeByOrderNo(orderNo);
        if (Objects.isNull(lawCaseMergeInfo)) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        lawCaseAuthManager.checkCaseAuth(lawCaseMergeInfo.getCompanyCode(), lawCaseMergeInfo.getCaseStatus(), caseListType);
        LawCaseDetailInfoResp lawCaseDetailInfoResp = lawCaseInfoConverter.lawCaseMergeInfo2LawCaseDetailInfoResp(lawCaseMergeInfo);
        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(lawCaseMergeInfo.getSubMai());
        lawCaseDetailInfoResp.setSubMai(transferSubjectDesc);
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = feignClientWrapper.getLoanInfoFromTnqBill(orderNo);
        if (loanInfoNewItemFeignV2 == null) {
            return lawCaseDetailInfoResp;
        }
        // 剩余未还总额，单位元，精度到分
        Integer lftUnpaidAmt = loanInfoNewItemFeignV2.getUnpaidAmt();
        lawCaseDetailInfoResp.setLftUnpaidAmt(BigDecimalUtil.toYuan(lftUnpaidAmt).doubleValue());
        // 剩余未还本金，单位分
        List<LoanTermNewItemFeignV2> termList = loanInfoNewItemFeignV2.getTermList();
        if (CollectionUtils.isEmpty(termList)) {
            return lawCaseDetailInfoResp;
        }
        int lftUnpaidPrc = termList.stream()
                .map(LoanTermNewItemFeignV2::getBnpList)
                .flatMap(Collection::parallelStream)
                .filter(term -> BnpTypeEnum.PRINCIPAL.getBnpType().equals(term.getBnpType()) && term.getUnpaidAmt() != null)
                .mapToInt(LoanBnpNewItemFeignV2::getUnpaidAmt)
                .sum();
        lawCaseDetailInfoResp.setLftUnpaidPrc(BigDecimalUtil.toYuan(lftUnpaidPrc).doubleValue());
        return lawCaseDetailInfoResp;
    }

    /**
     * 案件详情-分期计划查看
     *
     * @param orderNo      订单号
     * @param caseListType 允许的案件状态
     * @return List<LawCaseStagePlanResp> list
     */
    public List<LawCaseStagePlanResp> queryLawCaseStagePlanResp(String orderNo, CaseListType caseListType) {
        lawCaseAuthManager.checkCaseAuth(orderNo, caseListType);
        List<LawRepayInfo> lawRepayInfoList = lawRepayInfoDAO.selectByOrderNo(orderNo);
        if (CollectionUtils.isEmpty(lawRepayInfoList)) {
            return Collections.emptyList();
        }
        return lawRepayInfoList.stream().map(lawRepayInfoConverter::lawRepayInfo2LawCaseStagePlanResp).collect(Collectors.toList());
    }

    /**
     * 查看证据列表
     *
     * @param orderNo      订单号
     * @param caseListType 允许的案件状态
     * @return List<LawEvidenceInfoResp> list
     */
    public List<LawEvidenceInfoResp> queryLawEvidenceInfo(String orderNo, CaseListType caseListType) {
        //案件权限check
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        lawCaseAuthManager.checkCaseAuth(lawCaseInfo.getCompanyCode(), lawCaseInfo.getCaseStatus(), caseListType);
        // 本地材料完整性补充
        try {
            this.autoLocalEvidenceInfoFix(orderNo, lawCaseInfo);
        } catch (Exception e) {
            log.warn("本地证据材料补充异常 orderNo{}", orderNo, e);
        }
        List<LawEvidenceInfo> lawEvidenceInfoListNew = lawEvidenceInfoDAO.selectByOrderNo(orderNo);
        return lawEvidenceInfoConverter.lawEvidenceInfo2LawEvidenceInfoResp(lawEvidenceInfoListNew);
    }

    /**
     * 本地证据列表修复
     * 若本地缺失需要从线上获取存本地
     *
     * @param orderNo     the order no
     * @param lawCaseInfo the law case info
     * @throws IOException the io exception
     */
    public void autoLocalEvidenceInfoFix(String orderNo, LawCaseInfo lawCaseInfo) throws IOException {
        List<LawEvidenceInfo> lawEvidenceInfoList = lawEvidenceInfoDAO.selectByOrderNo(orderNo);
        List<String> fileTypesList;
        if (CollectionUtils.isEmpty(lawEvidenceInfoList)) {
            fileTypesList = new ArrayList<>();
        } else {
            fileTypesList = lawEvidenceInfoList.stream().filter(i -> Objects.nonNull(LawEvidenceFileType.getByCode(i.getFileType()))).map(LawEvidenceInfo::getFileType).collect(Collectors.toList());
        }
        for (LawEvidenceFileType lawEvidenceFileType : LawEvidenceFileType.values()) {
            if (CollectionUtils.isEmpty(fileTypesList) || !fileTypesList.contains(lawEvidenceFileType.name())) {
                lawFetchEvidenceFileService.fetchEvidenceFile(lawEvidenceFileType, lawCaseInfo);
            }
        }
    }

    /**
     * 证据材料查看下载
     *
     * @param response     the response
     * @param id           the id
     * @param caseListType the case list type
     * @param logOperation the log operation
     */
    public void downloadLawEvidence(HttpServletResponse response, Long id, CaseListType caseListType, LogOperation logOperation) {
        LawEvidenceInfo lawEvidenceInfo = lawEvidenceInfoDAO.selectByPrimaryKey(id);
        if (Objects.isNull(lawEvidenceInfo)) {
            throw new CjjClientException(ResponseCode.CASE_LAW_EVIDENCE_DOWNLOAD_ERROR.getCode(), ResponseCode.CASE_LAW_EVIDENCE_DOWNLOAD_ERROR.getMsg());
        }
        // 案件权限check
        String orderNo = lawEvidenceInfo.getOrderNo();
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        lawCaseAuthManager.checkCaseAuth(lawCaseInfo.getCompanyCode(), lawCaseInfo.getCaseStatus(), caseListType);
        String fileType = lawEvidenceInfo.getFileType();
        LawEvidenceFileType lawEvidenceFileType = LawEvidenceFileType.getByCode(fileType);
        // 操作日志
        Map<String, String> param = new HashMap<>(2);
        param.put("orderNo", orderNo);
        param.put("fileType", fileType);
        operationLogManger.addOperationLog(logOperation, param);
        //获取证据材料
        byte[] bytes;
        try {
            bytes = lawFetchEvidenceFileService.fetchEvidenceFileLocal(lawEvidenceInfo);
        } catch (Exception e) {
            log.error("获取材料异常,orderNo:{}", orderNo, e);
            throw new CjjClientException(ResponseCode.CASE_LAW_EVIDENCE_DOWNLOAD_ERROR.getCode(), ResponseCode.CASE_LAW_EVIDENCE_DOWNLOAD_ERROR.getMsg());
        }
        if (Objects.isNull(bytes) || bytes.length == 0) {
            log.debug("获取材料为空");
            throw new CjjClientException(ResponseCode.CASE_LAW_EVIDENCE_DOWNLOAD_ERROR.getCode(), ResponseCode.CASE_LAW_EVIDENCE_DOWNLOAD_ERROR.getMsg());
        }
        try {
            OutputStream out = response.getOutputStream();
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(lawEvidenceFileType.getFileName(), "utf-8"));
            out.write(bytes);
            out.flush();
        } catch (Exception e) {
            log.error("数据流写入异常,orderNo:{}", orderNo, e);
            throw new CjjClientException(ResponseCode.CASE_LAW_EVIDENCE_DOWNLOAD_ERROR.getCode(), ResponseCode.CASE_LAW_EVIDENCE_DOWNLOAD_ERROR.getMsg());
        }
    }

    /**
     * 分页还款交易查询
     *
     * @param orderNo      订单号
     * @param pageNum      页码
     * @param pageSize     每页大小
     * @param caseListType 案件池类型
     * @return PageResp<RepayVO> page resp
     */
    public PageResp<RepayVO> queryRepayApply(String orderNo, int pageNum, int pageSize, CaseListType caseListType) {
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(lawCaseInfo.getBatchNo());
        if (Objects.isNull(lawBatchInfo)) {
            return PageResp.empty();
        }
        lawCaseAuthManager.checkCaseAuth(lawCaseInfo.getCompanyCode(), lawCaseInfo.getCaseStatus(), caseListType);
        Date entrustTime = lawBatchInfo.getEntrustTime();
        String timeStart = Optional.ofNullable(entrustTime)
                .flatMap(start -> Optional.of(OldDateUtil.convert2Str(entrustTime, OldDateUtil.YMDHMS2)))
                .orElse(StringUtils.EMPTY);
        List<String> repayStatusList = Stream.of("SUCCESS", "PROCESSING").collect(Collectors.toList());
        RepayPageResp repayPageResp = collectionChannelFeignClient.getRepayList(lawCaseInfo.getUid()
                , orderNo
                , repayStatusList
                , timeStart
                , StringUtils.EMPTY
                , pageNum
                , pageSize
                , "shuhe");
        return PageResp.of(repayPageResp.getTotal(), repayPageResp.getPageNum(), repayPageResp.getData());
    }

    /**
     * 分页扣款记录查询
     *
     * @param req QueryDeductBillReq
     * @return PageResp<DeductBillInfoResponse> page resp
     */
    public PageResp<DeductBillInfoResponse> queryDeductBill(QueryDeductBillReq req) {
        QueryDeductBillResp queryDeductBillResp = repayFeignClient.queryDeductBillForDataManage(req);
        List<DeductBillVo> deductBillVoList = queryDeductBillResp.getDeductBillVoList();
        if (CollectionUtils.isEmpty(deductBillVoList)) {
            return PageResp.empty();
        }
        Map<String, String> repayChannel = configs.getRepayChannel();
        Map<String, FundsPartner> fundsPartnerConfig = configs.getFundsPartnerConfig();
        List<DeductBillInfoResponse> list = new LinkedList<>();
        List<DeductStatus> removeDeductStatus = Stream.of(DeductStatus.DEDUCT_FAILED, DeductStatus.RECORD_FAILED, DeductStatus.ABORTED).collect(Collectors.toList());
        for (DeductBillVo res : deductBillVoList) {
            // 过滤 DEDUCT_FAILED("扣款失败"),  RECORD_FAILED("⼊账失败"), ABORTED("已作废")
            if (removeDeductStatus.contains(res.getDeductStatus())) {
                continue;
            }
            DeductBillInfoResponse deductBillInfoResponse = new DeductBillInfoResponse();
            deductBillInfoResponse.setIncomeSerialNo(res.getIncomeSerialNo());
            String orderNos = Joiner.on(",").join(res.getStageOrderNoList());
            deductBillInfoResponse.setStageOrderNoList(StringUtils.isNotBlank(orderNos) ? orderNos : null);
            deductBillInfoResponse.setRealDeductAmount(new BigDecimal(res.getRealDeductAmount()).divide(new BigDecimal(100)));
            deductBillInfoResponse.setDeductAmount(new BigDecimal(res.getDeductAmount()).divide(new BigDecimal(100)));
            deductBillInfoResponse.setPayType(res.getPayType().getCaption());
            deductBillInfoResponse.setDeductStatus(res.getDeductStatus().getCaption());
            // 银行卡支付 处理
            if (PayType.DEBIT_CARD.equals(res.getPayType()) && StringUtils.isNotBlank(res.getPayInstrumentNo())) {
                //根据银行号查询银行
                String cardNo = res.getPayInstrumentNo();
                String uid = res.getUid();
                // new sdk
                CardWrapper cardWrapper = customerCardFeignClientProxy.getCardByCardNo(cardNo, uid, null, false);
                if (cardWrapper != null) {
                    CardVo card = cardWrapper.getCard();
                    deductBillInfoResponse.setBankName(Optional.ofNullable(card).orElse(new CardVo()).getBankName());
                }
                //银行卡号脱敏
                String instrumentNo = PrivacyUtil.encryptBankAcct(res.getPayInstrumentNo());
                deductBillInfoResponse.setPayInstrumentNo(instrumentNo);
            }
            //扣款渠道 处理
            String deductionChannel;
            try {
                switch (res.getPayChannel()) {
                    case "PAYMENT":
                        String channel = repayChannel.get(res.getRepayChannel());
                        if (channel == null) {
                            deductionChannel = res.getRepayChannel();
                        } else {
                            deductionChannel = channel;
                        }
                        break;
                    case "DOCKING":
                        FundsPartner fundsPartner = fundsPartnerConfig.get(res.getRepayChannel());
                        if (fundsPartner == null) {
                            deductionChannel = res.getRepayChannel();
                        } else {
                            deductionChannel = fundsPartner.getBankName() + fundsPartner.getAssetName();
                        }
                        break;
                    default:
                        deductionChannel = res.getRepayChannel();
                        break;
                }
            } catch (Exception e) {
                deductionChannel = res.getPayChannel();
            }
            deductBillInfoResponse.setRepayChannel(deductionChannel);
            //扣款方 处理
            PayChannel payChannel = INameConvertEnumUtils.convertToEnum(PayChannel.class, res.getPayChannel());
            if (Objects.nonNull(payChannel)) {
                deductBillInfoResponse.setPayChannel(payChannel.getCaption());
            }
            list.add(deductBillInfoResponse);
        }
        return PageResp.of(Long.valueOf(queryDeductBillResp.getPageCount()), queryDeductBillResp.getPage(), list);
    }

    /**
     * 分页查看委案流水
     *
     * @param orderNo      订单号
     * @param pageNum      页码
     * @param pageSize     每页大小
     * @param caseListType 允许的案件状态
     * @return PageResp<LawCaseTurnRecordResp> page resp
     */
    public PageResp<LawCaseTurnRecordResp> queryCaseTurnRecordPage(String orderNo, int pageNum, int pageSize, CaseListType caseListType) {
        //案件权限check
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        lawCaseAuthManager.checkCaseAuth(lawCaseInfo.getCompanyCode(), lawCaseInfo.getCaseStatus(), caseListType);
        // 分页查询
        try (Page<LawCaseTurnRecord> page = PageHelper.startPage(pageNum, pageSize)) {
            List<LawCaseTurnRecord> lawCaseTurnRecords = lawCaseTurnRecordDAO.selectLawCaseTurnRecordByOrderNo(orderNo);
            if (CollectionUtils.isEmpty(lawCaseTurnRecords)) {
                return PageResp.empty();
            }
            List<LawCaseTurnRecordResp> lawCaseTurnRecordRespList = lawCaseTurnRecords.stream().map(lawCaseTurnRecordConverter::lawCaseTurnRecord2LawCaseTurnRecordResp).collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPages(), lawCaseTurnRecordRespList);
        }
    }

    /**
     * 案件手动回收统计
     *
     * @param lawCaseInfoExample 案件查询条件
     * @return LawCaseCountResp law case count resp
     */
    public LawCaseCountResp caseManualRecycleCount(LawCaseInfoExample lawCaseInfoExample) {
        List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        return this.caseManualRecycleCount(lawCaseInfoList);
    }

    /**
     * 案件手动回收统计
     *
     * @param lawCaseInfoList 案件
     * @return LawCaseCountResp law case count resp
     */
    public LawCaseCountResp caseManualRecycleCount(List<LawCaseInfo> lawCaseInfoList) {
        // 所选案件为空
        if (CollectionUtils.isEmpty(lawCaseInfoList)) {
            throw new CjjClientException(ResponseCode.CASE_EMPTY_ERROR.getCode(), ResponseCode.CASE_EMPTY_ERROR.getMsg());
        }
        // 仅允许同时回收一种案件状态
        List<String> caseStatusList = lawCaseInfoList.stream().map(LawCaseInfo::getCaseStatus).distinct().collect(Collectors.toList());
        if (caseStatusList.size() > 1) {
            throw new CjjClientException(ResponseCode.RECYCLE_CASE_STATUS_SINGLE_ERROR.getCode(), ResponseCode.RECYCLE_CASE_STATUS_SINGLE_ERROR.getMsg());
        }
        String caseStatus = caseStatusList.get(0);
        LawCaseStatus lawCaseStatus = LawCaseStatus.getByCode(caseStatus);
        if (lawCaseStatus == null) {
            throw new CjjClientException(ResponseCode.RECYCLE_CASE_STATUS_ERROR.getCode(), ResponseCode.RECYCLE_CASE_STATUS_ERROR.getMsg());
        }
        switch (lawCaseStatus) {
            case TO_BE_ENTRUST:
                // 待委案回收
                return this.caseManualRecycleWaitEntrustCheck(lawCaseInfoList);
            case ENTRUSTED:
                // 委案中回收
                return this.caseManualRecycleEntrustedCheck(lawCaseInfoList);
            default:
                throw new CjjClientException(ResponseCode.RECYCLE_CASE_STATUS_ERROR.getCode(), ResponseCode.RECYCLE_CASE_STATUS_ERROR.getMsg());
        }
    }

    /**
     * 案件手动回收校验并统计-委案中
     *
     * @param lawCaseInfoList 案件信息
     * @return LawCaseCountResp
     */
    private LawCaseCountResp caseManualRecycleEntrustedCheck(List<LawCaseInfo> lawCaseInfoList) {
        // 统计数据
        Set<String> companyCodeNameSet = new HashSet<>();
        Set<String> companyShortNameSet = new HashSet<>();
        Set<String> batchNoSet = new HashSet<>();
        BigDecimal lftReqPrcTotal = new BigDecimal("0");
        Map<String, Long> uidOrderNoCountMap = new HashMap<>(4);
        for (LawCaseInfo lawCaseInfo : lawCaseInfoList) {
            String batchNo = lawCaseInfo.getBatchNo();
            if (StringUtils.isNotBlank(batchNo)) {
                batchNoSet.add(batchNo);
            }
            String companyShortName = lawCaseInfo.getCompanyShortName();
            if (StringUtils.isNotBlank(companyShortName)) {
                companyShortNameSet.add(companyShortName);
            }
            String companyCode = lawCaseInfo.getCompanyCode();
            if (StringUtils.isNotBlank(companyCode)) {
                companyCodeNameSet.add(companyCode);
            }
            BigDecimal lftReqPrc = lawCaseInfo.getLftRepPrc();
            if (lftReqPrc != null) {
                lftReqPrcTotal = lftReqPrcTotal.add(lftReqPrc);
            }
            String uid = lawCaseInfo.getUid();
            long orderNoCount = uidOrderNoCountMap.getOrDefault(uid, 0L);
            uidOrderNoCountMap.put(uid, ++orderNoCount);
        }
        // 一次操作中所选案件需属于同一家法诉公司，校验失败提示“所选案件包含多家法诉公司，请按法诉公司的维度分批操作！”
        if (companyShortNameSet.size() > 1) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件包含多家法诉公司，请按法诉公司的维度分批操作！");
        }
        String companyShortName = companyShortNameSet.iterator().next();
        // 数据权限
        lawCaseAuthManager.checkCaseDataAuth(companyCodeNameSet.iterator().next());
        // 一次操作所选的案件中需包含案件对应的客户全部委案中的案件，校验失败提示“客户XXX的案件未全部勾选回收，请确认后重新发起！”
        String errorMsg = this.checkUserAllCaseIsChoose(uidOrderNoCountMap);
        if (StringUtils.isNotBlank(errorMsg)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "客户" + errorMsg + "的案件未全部勾选回收，请确认后重新发起！");
        }
        // 一次操作所选的案件需属于相同“业务模式”，校验失败提示“所选案件中包含多种业务模式，请选择其中一种分批操作！”
        List<String> lawSuitModeList = lawBatchInfoDAO.selectLawSuitModeByBatchNo(batchNoSet);
        if (lawSuitModeList.size() > 1) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件中包含多种业务模式，请选择其中一种分批操作！");
        }
        String lawsuitMode = lawSuitModeList.get(0);
        LawCaseCountResp resp = new LawCaseCountResp();
        // 债转模式
        if (LawMode.DEBT_FOR_DEBT.getCode().equals(lawsuitMode)||LawMode.DEBT_FOR_ARB.getCode().equals(lawsuitMode)) {
            List<String> subMaiList = lawCaseInfoList.stream()
                    .map(LawCaseInfo::getSubMai)
                    .distinct()
                    .collect(Collectors.toList());
            List<SmsTemplateVO> smsTemplateList = lawSmsService.getSmsTemplateByTransferSubjectAndStatus(subMaiList, LawCaseStatus.TO_SEND_BUY_BACK_MSG.getCode());
            if (subMaiList.size() != smsTemplateList.size()) {
                throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
            }
            resp.setSmsTemplates(smsTemplateList);
        }
        resp.setCompanyShortName(companyShortName);
        resp.setUidCount((long) uidOrderNoCountMap.size());
        resp.setCaseCount((long) lawCaseInfoList.size());
        resp.setLftRepPrcSum(lftReqPrcTotal.doubleValue());
        resp.setLawsuitMode(lawsuitMode);
        resp.setLawsuitModeDesc(LawMode.getDescByCode(lawsuitMode));
        resp.setCaseStatus(LawCaseStatus.ENTRUSTED.getCode());
        resp.setCaseStatusDesc(LawCaseStatus.ENTRUSTED.getDesc());
        return resp;
    }

    /**
     * 案件手动回收校验并统计-待委案
     *
     * @param lawCaseInfoList 案件信息
     * @return LawCaseCountResp
     */
    private LawCaseCountResp caseManualRecycleWaitEntrustCheck(List<LawCaseInfo> lawCaseInfoList) {
        // 统计数据
        Set<String> companyCodeNameSet = new HashSet<>();
        Set<String> companyShortNameSet = new HashSet<>();
        BigDecimal lftReqPrcTotal = new BigDecimal("0");
        Set<String> uidSet = new HashSet<>();
        for (LawCaseInfo lawCaseInfo : lawCaseInfoList) {
            String companyShortName = lawCaseInfo.getCompanyShortName();
            if (StringUtils.isNotBlank(companyShortName)) {
                companyShortNameSet.add(companyShortName);
            }
            String companyCode = lawCaseInfo.getCompanyCode();
            if (StringUtils.isNotBlank(companyCode)) {
                companyCodeNameSet.add(companyCode);
            }
            BigDecimal lftReqPrc = lawCaseInfo.getLftRepPrc();
            if (lftReqPrc != null) {
                lftReqPrcTotal = lftReqPrcTotal.add(lftReqPrc);
            }
            String uid = lawCaseInfo.getUid();
            uidSet.add(uid);
        }
        // 一次操作中所选案件需属于同一家法诉公司，校验失败提示“所选案件包含多家法诉公司，请按法诉公司的维度分批操作！”
        if (companyShortNameSet.size() > 1) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件包含多家法诉公司，请按法诉公司的维度分批操作！");
        }
        String companyShortName = companyShortNameSet.iterator().next();
        // 数据权限
        lawCaseAuthManager.checkCaseDataAuth(companyCodeNameSet.iterator().next());
        LawCaseCountResp resp = new LawCaseCountResp();
        resp.setCompanyShortName(companyShortName);
        resp.setUidCount((long) uidSet.size());
        resp.setCaseCount((long) lawCaseInfoList.size());
        resp.setLftRepPrcSum(lftReqPrcTotal.doubleValue());
        resp.setCaseStatus(LawCaseStatus.TO_BE_ENTRUST.getCode());
        resp.setCaseStatusDesc(LawCaseStatus.TO_BE_ENTRUST.getDesc());
        return resp;
    }

    /**
     * 案件手动回收
     *
     * @param req req
     * @param lawCaseInfoExample 案件查询条件
     */
    public void caseManualRecycle(LawCaseRecycleReq req, LawCaseInfoExample lawCaseInfoExample) {
        List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        // check
        this.caseManualRecycleCount(lawCaseInfoList);
        // recycle
        SysUserBO sysUserBO = UserContext.get();
        lawCaseInfoList.parallelStream().forEach(lawCaseInfo -> {
            try {
                UserContext.set(sysUserBO);
                this.tryCaseManualRecycle(req, lawCaseInfo);
            } catch (CjjException e) {
                log.warn("orderNo:{}", lawCaseInfo.getOrderNo(), e);
            } catch (Exception e) {
                log.error("orderNo:{}", lawCaseInfo.getOrderNo(), e);
            } finally {
                UserContext.remove();
            }
        });
    }

    /**
     * 案件手动回收
     *
     * @param lawCaseInfo 案件
     */
    private void tryCaseManualRecycle(LawCaseRecycleReq req, LawCaseInfo lawCaseInfo) {
        String orderNo = lawCaseInfo.getOrderNo();
        String key = RedisLockKey.LAW_CASE_RECYCLE.getCode() + orderNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.debug("tryLock fail,orderNo:{}", orderNo);
            return;
        }
        try {
            // 查询最新的案件状态，确保状态未被其他线程修改
            String caseStatus = lawCaseInfoDAO.selectCaseStatusByOrderNo(orderNo);
            lawCaseInfo.setCaseStatus(caseStatus);
            // 状态转换
            LawCaseStatus lawCaseStatus = LawCaseStatus.getByCode(caseStatus);
            if (lawCaseStatus == null) {
                throw new CjjClientException(ResponseCode.RECYCLE_CASE_STATUS_ERROR.getCode(), ResponseCode.RECYCLE_CASE_STATUS_ERROR.getMsg());
            }
            switch (lawCaseStatus) {
                case TO_BE_ENTRUST:
                    // 待委案回收
                    lawCaseInfoManager.caseWaitEntrustRecycle(req, lawCaseInfo);
                    break;
                case ENTRUSTED:
                    // 委案中回收
                    this.caseEntrustedRecycle(req, lawCaseInfo, true, LawCaseTurnAction.MANUAL_RECYCLE);
                    break;
                default:
                    throw new CjjClientException(ResponseCode.RECYCLE_CASE_STATUS_ERROR.getCode(), ResponseCode.RECYCLE_CASE_STATUS_ERROR.getMsg());
            }
        } catch (CjjClientException e) {
            log.warn("warn,orderNo:{}", orderNo, e);
        } catch (Exception e) {
            log.error("error,orderNo:{}", orderNo, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 案件手动/自动回收-委案中
     *
     * @param req               req
     * @param lawCaseInfo       案件
     * @param sendSms           发送短信：true 是 false 否
     * @param lawCaseTurnAction 流水类型
     */
    private void caseEntrustedRecycle(LawCaseRecycleReq req, LawCaseInfo lawCaseInfo,
                                      boolean sendSms, LawCaseTurnAction lawCaseTurnAction) {
        // 校验批次
        String caseStatus = lawCaseInfo.getCaseStatus();
        String batchNo = lawCaseInfo.getBatchNo();
        if (StringUtils.isBlank(batchNo)) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // 查询批次
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        if (lawBatchInfo == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // 校验业务模式
        LawMode lawMode = LawMode.getByCode(lawBatchInfo.getLawsuitMode());
        if (lawMode == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getMsg());
        }
        // 当前操作人
        SysUserBO sysUserBO = UserContext.get();
        String realName = sysUserBO == null ? Constants.SYSTEM : sysUserBO.getRealName();
        // 根据业务模式不同，处理
        String orderNo = lawCaseInfo.getOrderNo();
        String companyCode = lawCaseInfo.getCompanyCode();
        switch (lawMode) {
            // 代理仲裁
            case PROXY_ARB:
            // 代理诉讼
            case PROXY: {
                // 幂等
                if (LawCaseStatus.RECYCLE.getCode().equals(caseStatus)) {
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "案件已操作过回收");
                }
                // 撤销标
                tagService.tryTagCaseAsync(orderNo, companyCode, TagTypeEnum.LITIGATION_REVERT);
                // 更新案件、产生流水
                lawCaseInfoManager.caseProxyEntrustedRecycle(lawCaseInfo, lawCaseTurnAction, realName, req);
                break;
            }
            // 债转仲裁
            case DEBT_FOR_ARB:
            // 债转诉讼
            case DEBT_FOR_DEBT: {
                // 幂等
                if (LawCaseStatus.TO_SEND_BUY_BACK_MSG.getCode().equals(caseStatus)) {
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "案件已操作过回收");
                }
                // 撤销标
                tagService.tryTagCaseAsync(orderNo, companyCode, TagTypeEnum.LITIGATION_REVERT);
                // 更新案件、产生流水
                LawCaseInfo updateLawCaseInfo = lawCaseInfoManager.caseDebtEntrustedRecycle(lawCaseInfo, lawCaseTurnAction, realName, req);
                // 是否
                if (sendSms) {
                    // 是否回收&剔除
                    boolean recycleEliminate = req != null && CommonFlag.YES.getCodeIntValue().equals(req.getRecycleEliminate());
                    if (recycleEliminate) {
                        // 添加到缓存
                        stringStringRedisClient.getRedisOps().opsForHash().put(RedisCacheConfig.LAW_RECYCLE_ELIMINATE_LIST.getCode(), orderNo, realName);
                        // 设置过期时间
                        stringStringRedisClient.getRedisOps().expire(RedisCacheConfig.LAW_RECYCLE_ELIMINATE_LIST.getCode(), RedisCacheConfig.LAW_RECYCLE_ELIMINATE_LIST.getExpire(), RedisCacheConfig.LAW_RECYCLE_ELIMINATE_LIST.getTimeUnit());
                    }
                    // 发送回购短信
                    lawCaseInfo.setCaseStatus(updateLawCaseInfo.getCaseStatus());
                    lawCaseInfo.setUpdatedBy(realName);
                    lawSmsService.sendCaseBuyBackSmsAsync(lawCaseInfo, realName);
                }
                break;
            }
            default:
                throw new CjjClientException(ResponseCode.BATCH_LAW_MODE_NOT_SUPPORT_ERROR.getCode(), ResponseCode.BATCH_LAW_MODE_NOT_SUPPORT_ERROR.getMsg());
        }
    }

    /**
     * 查询需要做自动回收的订单号
     *
     * @param shardingTotal 分片总数
     * @param shardingItem  当前分片
     * @return List<String> need auto recycle order no
     */
    public List<String> getNeedAutoRecycleOrderNo(Integer shardingTotal, Integer shardingItem) {
        return lawCaseInfoDAO.selectNeedRecycleOrderNo(LawCaseStatus.ENTRUSTED.getCode(), shardingTotal, shardingItem);
    }

    /**
     * 案件自动回收
     *
     * @param orderNo 订单号
     */
    public void tryCaseAutoRecycle(String orderNo) {
        String key = RedisLockKey.LAW_CASE_RECYCLE.getCode() + orderNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.debug("tryLock fail,orderNo:{}", orderNo);
            return;
        }
        try {
            LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
            this.caseEntrustedRecycle(null, lawCaseInfo, false, LawCaseTurnAction.AUTO_RECYCLE);
        } catch (CjjClientException e) {
            log.warn("warn,orderNo:{}", orderNo, e);
        } catch (Exception e) {
            log.error("error,orderNo:{}", orderNo, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 留案统计
     *
     * @param lawCaseInfoExample 案件查询条件
     * @return LawLeaveCountResp law leave count resp
     */
    public LawLeaveCountResp caseLeaveCount(LawCaseInfoExample lawCaseInfoExample) {
        List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        return this.caseLeaveCheckAndCount(lawCaseInfoList);
    }

    /**
     * 留案校验并统计
     *
     * @param lawCaseInfoList 案件
     * @return LawLeaveCountResp
     */
    private LawLeaveCountResp caseLeaveCheckAndCount(List<LawCaseInfo> lawCaseInfoList) {
        // 所选案件为空
        if (CollectionUtils.isEmpty(lawCaseInfoList)) {
            throw new CjjClientException(ResponseCode.CASE_EMPTY_ERROR.getCode(), ResponseCode.CASE_EMPTY_ERROR.getMsg());
        }
        // 仅允许操作委案中的案件
        List<String> caseStatusList = lawCaseInfoList.stream().map(LawCaseInfo::getCaseStatus).distinct().collect(Collectors.toList());
        if (caseStatusList.size() > 1) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件状态需为“委案中”！");
        }
        String caseStatus = caseStatusList.get(0);
        LawCaseStatus lawCaseStatus = LawCaseStatus.getByCode(caseStatus);
        if (!LawCaseStatus.ENTRUSTED.equals(lawCaseStatus)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件状态需为“委案中”！");
        }
        // 校验案件统一批次
        List<String> batchNoList = lawCaseInfoList.stream().map(LawCaseInfo::getBatchNo).distinct().collect(Collectors.toList());
        if (batchNoList.size() > 1) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件需属于同一批次！");
        }
        // 统计数据
        BigDecimal lftReqPrcTotal = new BigDecimal("0");
        Map<String, Long> uidOrderNoCountMap = new HashMap<>(4);
        for (LawCaseInfo lawCaseInfo : lawCaseInfoList) {
            BigDecimal lftReqPrc = lawCaseInfo.getLftRepPrc();
            if (lftReqPrc != null) {
                lftReqPrcTotal = lftReqPrcTotal.add(lftReqPrc);
            }
            String uid = lawCaseInfo.getUid();
            long orderNoCount = uidOrderNoCountMap.getOrDefault(uid, 0L);
            uidOrderNoCountMap.put(uid, ++orderNoCount);
        }
        String batchNo = batchNoList.get(0);
        // 需按户留案，即该批次下所选案件对应的客户所有“委案中”的案件需包含在内
        String errorMsg = this.checkUserAllCaseIsChoose(batchNo, uidOrderNoCountMap);
        if (StringUtils.isNotBlank(errorMsg)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "客户" + errorMsg + "的案件未全部勾选留案，请确认后重新发起！");
        }
        LawLeaveCountResp resp = new LawLeaveCountResp();
        resp.setUidCount(uidOrderNoCountMap.keySet().size());
        resp.setCaseCount(lawCaseInfoList.size());
        resp.setLftRepPrcSum(lftReqPrcTotal.doubleValue());
        resp.setBatchNo(batchNo);
        return resp;
    }

    /**
     * 发起留案
     *
     * @param req                req
     * @param lawCaseInfoExample 案件查询条件
     */
    public void caseLeave(LawCaseLeaveReq req, LawCaseInfoExample lawCaseInfoExample) {
        List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        // 检查并统计
        LawLeaveCountResp lawLeaveCountResp = this.caseLeaveCheckAndCount(lawCaseInfoList);
        // 审批内容
        List<String> orderNoList = lawCaseInfoList.stream().map(LawCaseInfo::getOrderNo).collect(Collectors.toList());
        LawCaseLeaveApprovalBO data = this.assembleLawCaseLeaveApprovalBo(req, lawLeaveCountResp, lawCaseInfoList, orderNoList);
        // 发起审批
        SysUserBO sysUserBO = UserContext.get();
        Long userId = sysUserBO.getUserId();
        String realName = sysUserBO.getRealName();
        ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
        approvalCreateReq.setApplyCategory(ApplyCategory.LAW_LEAVE_CASE.name());
        approvalCreateReq.setApplyUserId(userId);
        approvalCreateReq.setData(JsonUtil.writeValueAsString(data));
        ApprovalResultResp resp = approvalService.createAndAutoApproval(approvalCreateReq);
        if (resp == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "发起留案审批失败");
        }
        String applyNo = resp.getApplyNo();
        if (StringUtils.isBlank(applyNo)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "发起留案审批失败");
        }
        // 更新案件
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setCaseStatus(LawCaseStatus.LEAVE_APPLYING.getCode());
        updateLawCaseInfo.setUpdatedBy(realName);
        LawCaseInfoExample updateLawCaseInfoExample = new LawCaseInfoExample();
        updateLawCaseInfoExample.createCriteria()
                .andOrderNoIn(orderNoList)
                .andCaseStatusEqualTo(LawCaseStatus.ENTRUSTED.getCode());
        lawCaseInfoDAO.updateByExampleSelective(updateLawCaseInfo, updateLawCaseInfoExample);
        // 审批后
        this.tryCaseLeaveAfterApproval(resp);
    }

    /**
     * 留案-审批后
     *
     * @param resp resp
     */
    public void tryCaseLeaveAfterApproval(ApprovalResultResp resp) {
        String applyCategory = resp.getApplyCategory();
        if (!ApplyCategory.LAW_LEAVE_CASE.name().equals(applyCategory)) {
            log.error("not law leave case,resp:{}", resp);
            return;
        }
        String applyStatus = resp.getApplyStatus();
        if (ApplyStatus.PENDING.name().equals(applyStatus)) {
            log.debug("approval pending,resp:{}", resp);
            return;
        }
        String applyNo = resp.getApplyNo();
        ApprovalDetailResp approvalDetailResp = approvalService.getApproval(applyNo);
        if (approvalDetailResp == null) {
            log.error("approvalDetailResp is null,resp:{}", resp);
            return;
        }
        String data = approvalDetailResp.getData();
        LawCaseLeaveApprovalBO lawCaseLeaveApprovalBO = JsonUtil.readValue(data, new TypeReference<LawCaseLeaveApprovalBO>() {
        });
        if (lawCaseLeaveApprovalBO == null) {
            log.error("lawCaseLeaveApprovalBO is null,resp:{},data:{}", resp, data);
            return;
        }
        String applyRealName = approvalDetailResp.getApplyRealName();
        String batchNo = lawCaseLeaveApprovalBO.getBatchNo();
        String key = RedisLockKey.LAW_CASE_LEAVE.getCode() + applyNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.debug("tryLock fail,applyNo:{},batchNo:{}", applyNo, batchNo);
            return;
        }
        try {
            if (ApplyStatus.REJECT.name().equals(applyStatus) || ApplyStatus.OVERDUE.name().equals(applyStatus)) {
                lawCaseInfoManager.caseLeaveWhenApprovalRejectOrOverdue(applyNo, lawCaseLeaveApprovalBO, applyRealName);
                return;
            }
            if (ApplyStatus.PASS.name().equals(applyStatus)) {
                lawCaseInfoManager.caseLeaveWhenApprovalPass(applyNo, lawCaseLeaveApprovalBO, applyRealName);
            }
        } catch (Exception e) {
            log.error("error,applyNo:{},batchNo:{}", applyNo, batchNo, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 手动分配统计
     *
     * @param req                req
     * @param lawCaseInfoExample lawCaseInfoExample
     * @return LawCaseAllotCountResp
     */
    public LawCaseAllotCountResp allotCaseCount(LawCaseInfoQueryReq req, LawCaseInfoExample lawCaseInfoExample) {
        // 必填
        String batchNo = req.getBatchNo();
        allotPreCheck(lawCaseInfoExample, batchNo);
        LawBatchCountBO countBO = lawCaseInfoDAO.countDataByExample(lawCaseInfoExample);
        // 组装返回结果
        return buildLawCaseAllotCountResp(batchNo, countBO);
    }

    /**
     * 构建法 案件 分配次数 推荐
     *
     * @param batchNo 批次编号
     * @param countBO 统计对象
     * @return {@link LawCaseAllotCountResp }
     */
    private LawCaseAllotCountResp buildLawCaseAllotCountResp(String batchNo, LawBatchCountBO countBO) {
        LawCaseAllotCountResp lawCaseAllotCountResp = new LawCaseAllotCountResp();
        //2.1 批次号：展示查询条件所填的批次号
        lawCaseAllotCountResp.setBatchNo(batchNo);
        //2.2 UID总数：根据查询条件，汇总满足条件的UID去重后的总数
        lawCaseAllotCountResp.setUidCount(countBO.getUidCount() != null ? countBO.getUidCount().intValue() : 0);
        //2.3 案件总数：根据查询条件，汇总满足条件的案件（即订单）总数
        lawCaseAllotCountResp.setCaseCount(countBO.getCaseCount().intValue());
        //2.4 委案总金额：根据查询条件，累加满足条件的案件【委案总额】（剩余未还总额）
        BigDecimal lftRepPrcSum = countBO.getLftRepPrcSum() != null ? countBO.getLftRepPrcSum() : BigDecimal.ZERO;
        lawCaseAllotCountResp.setLftUnpaidAmt(lftRepPrcSum.doubleValue());
        //2.5 分案方式：下拉框，选项包括：户数均分-NUM_AVG_NOSTOCK_RANDOM_SNAKE、户数注水-NUMBER_WATER_RANDOM
        List<DictVO> allotTypes = new ArrayList<>();
        DictVO numAvgDict = new DictVO();
        numAvgDict.setCode(AlgorithmType.NUM_AVG_NOSTOCK_RANDOM_SNAKE.name());
        numAvgDict.setName("户数均分");
        allotTypes.add(numAvgDict);
        DictVO numberWaterDict = new DictVO();
        numberWaterDict.setCode(AlgorithmType.NUMBER_WATER_RANDOM.name());
        numberWaterDict.setName("户数注水");
        allotTypes.add(numberWaterDict);
        lawCaseAllotCountResp.setAllotTypes(allotTypes);
        return lawCaseAllotCountResp;
    }

    /**
     * 手动分配
     *
     * @param req                req
     * @param lawCaseInfoExample lawCaseInfoExample
     * @return AsyncDataResp
     */
    public CommonResp<AsyncDataResp> allotCase(LawCaseAllotReq req, LawCaseInfoExample lawCaseInfoExample) {
        // 前置校验
        String batchNo = req.getBatchNo();
        allotPreCheck(lawCaseInfoExample, batchNo);
        // 获取待分配的跟进人信息
        List<UserInfoModel> userInfoModels = sysUserService.getAllUserModel(req.getUserIds());
        if (CollectionUtils.isEmpty(userInfoModels)) {
            log.warn("法诉分案：没有有效的跟进人，批次号：{}", batchNo);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "没有有效的跟进人信息");
        }
        // 过滤出分案系数有效的用户（大于0）
        List<UserInfoModel> validUsers = userInfoModels.stream()
                .filter(user -> user.getProportion() != null && user.getProportion().compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(validUsers)) {
            log.warn("法诉分案：所有跟进人的分案系数均无效，批次号：{}", batchNo);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所有跟进人的分案系数均无效");
        }
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        // 异步执行任务
        log.info("法诉分案：提交分案任务，批次号：{}", batchNo);
        return asyncService.asyncCall(threadPoolTaskExecutor, () -> ThreadLocalUtil.wrapperSysUserBOCallable(() -> executeCaseAllot(req, validUsers, lawCaseInfoExample), sysUserBO));
    }

    /**
     * 执行案件分配
     *
     * @param req                需求
     * @param validUsers         有效用户
     * @param lawCaseInfoExample 法律案件信息示例
     * @return {@link LawCaseAllotResp }
     */
    private CommonResp<LawCaseAllotResp> executeCaseAllot(LawCaseAllotReq req, List<UserInfoModel> validUsers, LawCaseInfoExample lawCaseInfoExample) {
        String batchNo = req.getBatchNo();
        // lock
        String key = RedisLockKey.LAW_CASE_ALLOT.getCode() + batchNo;
        boolean isLock = distributedLock.tryLockV1(key, -1, -1);
        if (!isLock) {
            throw new CjjClientException(ResponseCode.REPEAT_ERROR.getCode(), ResponseCode.REPEAT_ERROR.getMsg());
        }
        LawCaseAllotResp lawCaseAllotResp = new LawCaseAllotResp();
        try {
            // 2. 获取待分配案件列表
            List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
            if (CollectionUtils.isEmpty(lawCaseInfoList)) {
                log.info("法诉分案：没有待分配的案件，批次号：{}", batchNo);
                return CommonResp.error(ResponseCode.COMMON_ERROR.getCode(), "没有待分配案件");
            }
            int total = lawCaseInfoList.size();
            lawCaseAllotResp.setTotal((long) total);
            log.info("法诉分案：开始分案，批次号：{}，算法类型：{}，案件数量：{}", batchNo, req.getAllotType(), total);
            // 3. 执行分配算法
            AlgorithmType algorithmType = AlgorithmType.valueOf(req.getAllotType());
            int successCount = 0;
            log.info("法诉分案：执行分配算法，算法类型：{}，批次号：{}，案件数量：{}", algorithmType, batchNo, lawCaseInfoList.size());
            // 根据算法类型执行不同的分配逻辑
            switch (algorithmType) {
                case NUM_AVG_NOSTOCK_RANDOM_SNAKE:
                    // 户数均分随机蛇形分配
                    successCount = processNumAvgSnakeAllot(lawCaseInfoList, validUsers, batchNo);
                    break;
                case NUMBER_WATER_RANDOM:
                    // 户数注水
                    successCount = processNumWaterRandomAllot(lawCaseInfoList, validUsers, batchNo);
                    break;
                default:
                    // 默认处理：使用通用算法处理
                    log.warn("法诉分案：未知的算法类型：{}，使用默认处理", algorithmType);
                    break;
            }
            // 4. 更新案件信息和转案记录
            lawCaseAllotResp.setSuc((long) successCount);
            lawCaseAllotResp.setFail((long) (total - successCount));
            log.info("法诉分案：分案成功，批次号：{}，总数：{}，成功：{}，失败：{}", batchNo, total, successCount, total - successCount);
        } catch (Exception e) {
            log.error("法诉分案：分案异常，批次号：{}", batchNo, e);
        } finally {
            distributedLock.unlock(key);
        }
        return CommonResp.ok(lawCaseAllotResp);
    }

    /**
     * 执行户数均分蛇形算法分配
     *
     * @param lawCaseInfoList 待分配案件列表
     * @param validUsers      有效用户列表
     * @param batchNo         批次号
     * @return 分配结果
     */
    private int processNumAvgSnakeAllot(List<LawCaseInfo> lawCaseInfoList, List<UserInfoModel> validUsers, String batchNo) {
        // 转换案件信息为算法模型
        List<CaseInfoModel> caseInfoModels = convertToCaseInfoModels(lawCaseInfoList);
        // 构建分配算法上下文
        DistributeContext distributeContext = new DistributeContext();
        distributeContext.setAlgorithmType(AlgorithmType.NUM_AVG_NOSTOCK_RANDOM_SNAKE);
        distributeContext.setCaseInfoList(caseInfoModels);
        distributeContext.setAmountType(AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType());
        distributeContext.setRuleCode(batchNo);
        // 执行算法分配
        algorithmHandle.getStrategyImpl(distributeContext).allot(distributeContext, validUsers);
        // 获取分配结果
        return updateCaseAndTurnRecords(distributeContext.getUserList(), lawCaseInfoList, validUsers);
    }

    /**
     * 执行户数均分切片不考虑存量算法分配
     *
     * @param lawCaseInfoList 待分配案件列表
     * @param validUsers      有效用户列表
     * @param batchNo         批次号
     * @return 分配结果
     */
    private int processNumWaterRandomAllot(List<LawCaseInfo> lawCaseInfoList, List<UserInfoModel> validUsers, String batchNo) {
        // 转换案件信息为算法模型
        List<CaseInfoModel> caseInfoModels = convertToCaseInfoModels(lawCaseInfoList);
        // 构建分配算法上下文
        DistributeContext distributeContext = new DistributeContext();
        distributeContext.setAlgorithmType(AlgorithmType.NUMBER_WATER_RANDOM);
        distributeContext.setCaseInfoList(caseInfoModels);
        distributeContext.setAmountType(AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType());
        distributeContext.setRuleCode(batchNo);

        // 查询用户存量案件数量（根据uid去重计数）
        List<Long> operatorIds = validUsers.stream()
                .map(UserInfoModel::getUserId)
                .collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(operatorIds)) {
            // 查询每个操作人当前的存量案件数（委案中状态，按uid去重）
            List<LawOperatorUidCountBO> stockCountList = lawCaseInfoDAO.countUidByOperatorIds(operatorIds, LawCaseStatus.ENTRUSTED.getCode());
            // 构建operatorId到存量数量的映射
            Map<Long, Long> operatorStockMap = stockCountList.stream()
                    .collect(Collectors.toMap(LawOperatorUidCountBO::getOperatorId, LawOperatorUidCountBO::getUidCount, (v1, v2) -> v2));
            // 设置每个用户的存量数据
            for (UserInfoModel user : validUsers) {
                Long stockCount = operatorStockMap.getOrDefault(user.getUserId(), 0L);
                // 将存量数量设置到用户模型中，用于注水算法计算
                user.setStockCount(stockCount.intValue());
                log.info("法诉分案：户数注水算法-设置用户存量，userId:{}，userName:{}，stockNum:{}",
                        user.getUserId(), user.getRealName(), stockCount);
            }
        }

        // 执行算法分配
        algorithmHandle.getStrategyImpl(distributeContext).allot(distributeContext, validUsers);
        // 获取分配结果
        return updateCaseAndTurnRecords(distributeContext.getUserList(), lawCaseInfoList, validUsers);
    }

    /**
     * 转换案件信息为算法模型
     *
     * @param lawCaseInfoList 待分配案件列表
     * @return 案件信息模型列表
     */
    private List<CaseInfoModel> convertToCaseInfoModels(List<LawCaseInfo> lawCaseInfoList) {
        // 第一步：按 uid 分组，计算每个 uid 下所有案件的未还总金额总和
        Map<String, List<LawCaseInfo>> uidCaseMap = lawCaseInfoList.stream().collect(Collectors.groupingBy(LawCaseInfo::getUid, Collectors.toList()));
        // 第三步：转换为 CaseInfoModel 列表，并设置 uid 维度的总金额
        return uidCaseMap.entrySet().stream()
                .map(entry -> {
                    CaseInfoModel caseInfoModel = new CaseInfoModel();
                    caseInfoModel.setCaseNumber(entry.getKey());
                    caseInfoModel.setUid(entry.getKey());
                    caseInfoModel.setCustomerName(entry.getValue().get(0).getCusNam());
                    // 计算未还总金额：本金 + 利息 + 滞纳金 + 罚息 + 担保费
                    BigDecimal totalUnpaidAmount = BigDecimal.ZERO;
                    // 剩余未还本金
                    BigDecimal unpaidPrincipal = BigDecimal.ZERO;
                    for (LawCaseInfo lawCaseInfo : entry.getValue()) {
                        totalUnpaidAmount = totalUnpaidAmount.add(Optional.ofNullable(lawCaseInfo.getLftRepPrc()).orElse(BigDecimal.ZERO))
                                .add(Optional.ofNullable(lawCaseInfo.getLftRepInt()).orElse(BigDecimal.ZERO))
                                .add(Optional.ofNullable(lawCaseInfo.getLftRepLatFee()).orElse(BigDecimal.ZERO))
                                .add(Optional.ofNullable(lawCaseInfo.getLftRepIts()).orElse(BigDecimal.ZERO))
                                .add(Optional.ofNullable(lawCaseInfo.getLftRepGuaFee()).orElse(BigDecimal.ZERO));
                        unpaidPrincipal = unpaidPrincipal.add(Optional.ofNullable(lawCaseInfo.getLftRepPrc()).orElse(BigDecimal.ZERO));
                    }
                    caseInfoModel.setTotalLimit(totalUnpaidAmount);
                    caseInfoModel.setTotalOverdueAmount(totalUnpaidAmount);
                    caseInfoModel.setTotalUnpaidAmount(totalUnpaidAmount);
                    caseInfoModel.setTotalOverduePrincipal(unpaidPrincipal);
                    caseInfoModel.setTotalUnpaidPrincipal(unpaidPrincipal);

                    return caseInfoModel;
                }).collect(Collectors.toList());
    }

    /**
     * 更新案件信息和转案记录
     *
     * @param allocatedUsers  分配结果
     * @param lawCaseInfoList 案件信息列表
     * @param validUsers      有效用户列表
     * @return 成功分配的案件数量
     */
    private int updateCaseAndTurnRecords(List<AllotRunningModel> allocatedUsers, List<LawCaseInfo> lawCaseInfoList,
                                         List<UserInfoModel> validUsers) {
        // 构建用户信息映射表
        Map<Long, UserInfoModel> userModelMap = validUsers.stream()
                .collect(Collectors.toMap(UserInfoModel::getUserId, Function.identity(), (key1, key2) -> key2));
        Map<String, List<LawCaseInfo>> caseInfoMap = lawCaseInfoList.stream()
                .collect(Collectors.groupingBy(LawCaseInfo::getUid, Collectors.toList()));
        // 第一步：遍历所有已分配用户，构建案件更新包装对象列表
        List<CaseAllotUpdateWrapper> updateWrappers = lawCaseAllocatedService.buildCaseUpdateWrappers(allocatedUsers, caseInfoMap, userModelMap);
        if (CollectionUtils.isEmpty(updateWrappers)) {
            return 0;
        }
        // 第二步：按案件ID正序排序
        updateWrappers.sort(Comparator.comparing(CaseAllotUpdateWrapper::getCaseId));
        log.info("法诉分案：按案件ID排序完成，数量：{}", updateWrappers.size());

        // 第三步：分批次更新到数据库（每200条一个批次）
        int batchSize = 200;
        int totalCount = updateWrappers.size();
        int processedCount = 0;
        int batchIndex = 0;
        // 分批次处理
        for (int i = 0; i < totalCount; i += batchSize) {
            batchIndex++;
            int endIndex = Math.min(i + batchSize, totalCount);
            List<CaseAllotUpdateWrapper> batchWrappers = updateWrappers.subList(i, endIndex);
            log.info("法诉分案：处理批次 {}，范围：[{}-{}]，数量：{}", batchIndex, i, endIndex - 1, batchWrappers.size());
            if (CollectionUtils.isEmpty(batchWrappers)) {
                break;
            }
            try {
                lawCaseAllocatedService.batchHandle(batchWrappers);
                processedCount += batchWrappers.size();
            } catch (Exception e) {
                log.warn("法诉分案：处理批次 {} 发生异常，范围：[{}-{}]，数量：{}", batchIndex, i, endIndex - 1, batchWrappers.size(), e);
            }
        }
        log.info("法诉分案：批量更新完成，总数：{}，已处理：{}", totalCount, processedCount);
        return processedCount;
    }

    /**
     * 分配前置通用校验预检
     *
     * @param lawCaseInfoExample lawCaseInfoExample
     * @param batchNo            批次编号
     */
    private void allotPreCheck(LawCaseInfoExample lawCaseInfoExample, String batchNo) {
        if (StringUtils.isBlank(batchNo)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "批次号必填");
        }
        // 查询案件
        // 通过 SQL 统计案件数据（UID总数、案件总数、委案总金额）
        int count = lawCaseInfoDAO.countByExample(lawCaseInfoExample);
        if (count == 0) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "未查询到数据");
        }
        // 案件清单不超过配置的上限
        int maxLimit = configs.getCaseAllotSize();
        if (count > maxLimit) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "案件清单不超过" + maxLimit + "条");
        }
    }

    /**
     * 手动委案案件校验并统计
     *
     * @param lawCaseInfoExample 案件查询条件
     * @return LawManualDistributeCountResp law manual distribute count resp
     */
    public LawManualDistributeCountResp caseManualDistributeCheckAndCount(LawCaseInfoExample lawCaseInfoExample) {
        List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        return this.caseManualDistributeCheckAndCount(lawCaseInfoList);
    }

    /**
     * 手动委案案件校验并统计
     *
     * @param lawCaseInfoList 案件
     * @return LawManualDistributeCountResp law manual distribute count resp
     */
    public LawManualDistributeCountResp caseManualDistributeCheckAndCount(List<LawCaseInfo> lawCaseInfoList) {
        // 所选案件为空
        if (CollectionUtils.isEmpty(lawCaseInfoList)) {
            throw new CjjClientException(ResponseCode.CASE_EMPTY_ERROR.getCode(), ResponseCode.CASE_EMPTY_ERROR.getMsg());
        }
        // 统计数据
        Set<String> subMaiList = new HashSet<>();
        BigDecimal lftReqPrcTotal = new BigDecimal("0");
        Map<String, Long> uidOrderNoCountMap = new HashMap<>(4);
        for (LawCaseInfo lawCaseInfo : lawCaseInfoList) {
            String subMai = lawCaseInfo.getSubMai();
            if (StringUtils.isNotBlank(subMai)) {
                subMaiList.add(subMai);
                // 所选案件需属于同一个“债权主体”
                if (subMaiList.size() > 1) {
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件需属于同一个“债权主体”！");
                }
            }
            BigDecimal lftReqPrc = lawCaseInfo.getLftRepPrc();
            if (lftReqPrc != null) {
                lftReqPrcTotal = lftReqPrcTotal.add(lftReqPrc);
            }
            String uid = lawCaseInfo.getUid();
            long orderNoCount = uidOrderNoCountMap.getOrDefault(uid, 0L);
            uidOrderNoCountMap.put(uid, ++orderNoCount);
        }
        String transferSubjectCode = subMaiList.iterator().next();
        LawManualDistributeCountResp resp = new LawManualDistributeCountResp();
        resp.setTransferSubject(transferSubjectCode);
        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(transferSubjectCode);
        resp.setTransferSubjectDesc(transferSubjectDesc);
        resp.setCaseCount(lawCaseInfoList.size());
        resp.setUidCount(uidOrderNoCountMap.keySet().size());
        resp.setLftRepPrcSum(lftReqPrcTotal.doubleValue());
        return resp;
    }

    /**
     * 手动委案
     *
     * @param req                req
     * @param lawCaseInfoExample 案件查询条件
     * @return CommonResp<?> common resp
     */
    public CommonResp<?> caseManualDistribute(LawCaseDistributeReq req, LawCaseInfoExample lawCaseInfoExample) {
        List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        // 校验
        LawManualDistributeCountResp resp = this.caseManualDistributeCheckAndCount(lawCaseInfoList);
        List<String> orderNoList = lawCaseInfoList.stream().map(LawCaseInfo::getOrderNo).collect(Collectors.toList());
        req.setOrderNos(orderNoList);
        // 手动委案
        return this.caseManualDistribute(req, resp);
    }

    /**
     * 手动委案
     *
     * @param req  req
     * @param resp resp
     * @return CommonResp<?> common resp
     */
    public CommonResp<?> caseManualDistribute(LawCaseDistributeReq req, LawManualDistributeCountResp resp) {
        String companyCode = req.getCompanyCode();
        String transferSubjectDesc = resp.getTransferSubjectDesc();
        // 生成批次
        OutSourceCompanyRequest outSourceCompanyRequest = new OutSourceCompanyRequest();
        outSourceCompanyRequest.setCompanyCode(companyCode);
        OutSourceCompanyResponse outSourceCompanyResponse = aresPlusFeignClient.getCompany(outSourceCompanyRequest);
        if (outSourceCompanyResponse == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "公司不存在，公司Code:" + companyCode);
        }
        String companyShortName = outSourceCompanyResponse.getCompanyName();
        if (StringUtils.isBlank(companyShortName)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "公司不存在，公司Code:" + companyCode);
        }
        // 生成批次号
        String batchNo = UniqueNoUtil.getCaseBatchNo(companyShortName, transferSubjectDesc, NewDateUtil.UUUUMMDD_FORMATTER_STRICT.format(LocalDate.now()));
        // 查询相似的待委案批次
        List<LawBatchInfo> lawBatchInfoList = lawBatchInfoDAO.selectByBatchNoLike(batchNo + "%");
        Optional<LawBatchInfo> lawBatchInfoOptional = lawBatchInfoList.stream()
                .filter(item -> LawBatchStatus.TO_BE_ENTRUST.getCode().equals(item.getBatchStatus()))
                .findFirst();
        if (lawBatchInfoOptional.isPresent()) {
            // 若该批次已存在且状态为“待委案”，则将选中的案件纳入此批次中，并提示“已将案件纳入批次{批次号}”
            LawBatchInfo lawBatchInfo = lawBatchInfoOptional.get();
            lawCaseInfoManager.mergeNewCaseInfoBatch(req, lawBatchInfo, companyShortName);
            return CommonResp.okWithMsg("已将案件纳入批次" + lawBatchInfo.getBatchNo());
        }
        if (CollectionUtils.isNotEmpty(lawBatchInfoList)) {
            // 若该批次已存在且状态不为“待委案”，则重新生成批次，批次号规则：公司简称+债权主体+批次生成日期+3位0~9随机数，并提示“委案批次{批次号}生成成功”
            batchNo = batchNo + RandomStringUtils.randomNumeric(3);
        }
        // 若该批次不存在，则生成对应批次，并提示“委案批次{批次号}生成成功”
        lawCaseInfoManager.generateBatch(req, resp, batchNo, companyShortName);
        return CommonResp.okWithMsg("委案批次" + batchNo + "生成成功");
    }

    /**
     * 案件剔除校验并统计
     *
     * @param lawCaseInfoExample 案件查询条件
     * @return LawCaseCountResp law case count resp
     */
    public LawCaseCountResp caseManualEliminateCheckAndCount(LawCaseInfoExample lawCaseInfoExample) {
        List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        // 所选案件为空
        if (CollectionUtils.isEmpty(lawCaseInfoList)) {
            throw new CjjClientException(ResponseCode.CASE_EMPTY_ERROR.getCode(), ResponseCode.CASE_EMPTY_ERROR.getMsg());
        }
        // 统计数据
        BigDecimal lftReqPrcTotal = new BigDecimal("0");
        Set<String> uidSet = new HashSet<>();
        for (LawCaseInfo lawCaseInfo : lawCaseInfoList) {
            BigDecimal lftReqPrc = lawCaseInfo.getLftRepPrc();
            if (lftReqPrc != null) {
                lftReqPrcTotal = lftReqPrcTotal.add(lftReqPrc);
            }
            String uid = lawCaseInfo.getUid();
            uidSet.add(uid);
        }
        LawCaseCountResp lawCaseCountResp = new LawCaseCountResp();
        lawCaseCountResp.setUidCount((long) uidSet.size());
        lawCaseCountResp.setCaseCount((long) lawCaseInfoList.size());
        lawCaseCountResp.setLftRepPrcSum(lftReqPrcTotal.doubleValue());
        return lawCaseCountResp;
    }

    /**
     * 案件剔除
     *
     * @param req                req
     * @param lawCaseInfoExample 案件查询条件
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void caseManualEliminate(LawCaseEliminateReq req, LawCaseInfoExample lawCaseInfoExample) {
        List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        // 所选案件为空
        if (CollectionUtils.isEmpty(lawCaseInfoList)) {
            throw new CjjClientException(ResponseCode.CASE_EMPTY_ERROR.getCode(), ResponseCode.CASE_EMPTY_ERROR.getMsg());
        }
        SysUserBO sysUserBO = UserContext.get();
        String realName = sysUserBO.getRealName();
        // 生成剔除流水
        lawCaseTurnManager.batchInsertEliminateCaseTurnRecordAsync(lawCaseInfoList, realName);
        // 更新案件
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setCaseStatus(LawCaseStatus.ELIMINATE.getCode());
        updateLawCaseInfo.setRemark(req.getRemark());
        updateLawCaseInfo.setUpdatedBy(realName);
        lawCaseInfoDAO.updateByExampleSelective(updateLawCaseInfo, lawCaseInfoExample);
    }

    /**
     * 校验用户所有的案件是否都选中了
     *
     * @param batchNo            批次号
     * @param uidOrderNoCountMap uid的订单号统计
     * @return String 错误的Uid
     */
    private String checkUserAllCaseIsChoose(String batchNo, Map<String, Long> uidOrderNoCountMap) {
        List<LawUidCountBO> lawUidCountBOList = lawCaseInfoDAO.countByBatchNoUidAndCaseStatus(batchNo, uidOrderNoCountMap.keySet(), LawCaseStatus.ENTRUSTED.getCode());
        return this.checkUserAllCaseIsChoose(uidOrderNoCountMap, lawUidCountBOList);
    }

    /**
     * 校验用户所有的案件是否都选中了
     *
     * @param uidOrderNoCountMap uid的订单号统计
     * @return String 错误的Uid
     */
    private String checkUserAllCaseIsChoose(Map<String, Long> uidOrderNoCountMap) {
        List<LawUidCountBO> lawUidCountBOList = lawCaseInfoDAO.countByUidAndCaseStatus(uidOrderNoCountMap.keySet(), LawCaseStatus.ENTRUSTED.getCode());
        return this.checkUserAllCaseIsChoose(uidOrderNoCountMap, lawUidCountBOList);
    }

    /**
     * 校验用户所有的案件是否都选中了
     *
     * @param uidOrderNoCountMap uid的订单号统计
     * @return String 错误的Uid
     */
    private String checkUserAllCaseIsChoose(Map<String, Long> uidOrderNoCountMap, List<LawUidCountBO> lawUidCountBOList) {
        List<String> errorUidList = new ArrayList<>();
        final int maxLength = 10;
        for (LawUidCountBO lawUidCountBO : lawUidCountBOList) {
            String uid = lawUidCountBO.getUid();
            Long orderNoCountAll = lawUidCountBO.getOrderNoCount();
            Long orderNoCount = uidOrderNoCountMap.get(uid);
            if (!orderNoCountAll.equals(orderNoCount)) {
                errorUidList.add(uid);
                if (errorUidList.size() >= maxLength) {
                    // 已达错误条数展示上限
                    break;
                }
            }
        }
        if (errorUidList.isEmpty()) {
            return StringUtils.EMPTY;
        }
        return String.join(Constants.COMMA_EN, errorUidList.subList(0, errorUidList.size()))
                + (errorUidList.size() > maxLength ? "等" : StringUtils.EMPTY);
    }

    /**
     * 已还清案件
     *
     * @param orderNoList 订单号list
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void payOffCase(List<String> orderNoList) {
        // 更新案件
        LawCaseInfoExample lawCaseInfoExample = new LawCaseInfoExample();
        lawCaseInfoExample.createCriteria()
                .andOrderNoIn(orderNoList)
                .andCaseStatusNotIn(Arrays.asList(LawCaseStatus.ELIMINATE.getCode(), LawCaseStatus.SQUARE.getCode()));
        List<LawCaseInfo> lawCaseInfoDbList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        if (CollectionUtils.isEmpty(lawCaseInfoDbList)) {
            log.debug("lawCaseInfoDbList is empty,orderNoList:{}", orderNoList);
            return;
        }
        List<Long> otherStatusCaseIdList = new ArrayList<>();
        List<LawCaseInfo> toBeEntrustList = new ArrayList<>();
        for (LawCaseInfo lawCaseInfo : lawCaseInfoDbList) {
            String caseStatus = lawCaseInfo.getCaseStatus();
            if (LawCaseStatus.TO_BE_ENTRUST.getCode().equals(caseStatus)) {
                toBeEntrustList.add(lawCaseInfo);
            } else {
                otherStatusCaseIdList.add(lawCaseInfo.getId());
            }
        }
        if (CollectionUtils.isNotEmpty(otherStatusCaseIdList)) {
            // 非待委案案件
            this.payOffNotToBeEntrustCase(otherStatusCaseIdList);
            return;
        }
        if (CollectionUtils.isNotEmpty(toBeEntrustList)) {
            // 待委案案件
            this.payOffToBeEntrustCase(toBeEntrustList);
        }
    }

    /**
     * 非待委案案件-已还清
     *
     * @param otherStatusCaseIdList 非待委案案件
     */
    private void payOffNotToBeEntrustCase(List<Long> otherStatusCaseIdList) {
        // 非待委案案件
        LawCaseInfoExample updateLawCaseInfoExample = new LawCaseInfoExample();
        updateLawCaseInfoExample.createCriteria()
                .andIdIn(otherStatusCaseIdList)
                .andCaseStatusNotIn(Arrays.asList(LawCaseStatus.ELIMINATE.getCode(), LawCaseStatus.SQUARE.getCode()));
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setCaseStatus(LawCaseStatus.SQUARE.getCode());
        updateLawCaseInfo.setUpdatedBy(Constants.SYSTEM);
        int row = lawCaseInfoDAO.updateByExampleSelective(updateLawCaseInfo, updateLawCaseInfoExample);
        log.debug("pay off case,caseId:{},row:{}", otherStatusCaseIdList, row);
    }

    /**
     * 待委案案件-已还清
     *
     * @param toBeEntrustList 待委案案件
     */
    private void payOffToBeEntrustCase(List<LawCaseInfo> toBeEntrustList) {
        // 更新案件
        List<Long> caseIdList = toBeEntrustList.stream().map(LawCaseInfo::getId).collect(Collectors.toList());
        LawCaseInfoExample updateLawCaseInfoExample = new LawCaseInfoExample();
        updateLawCaseInfoExample.createCriteria()
                .andIdIn(caseIdList)
                .andCaseStatusNotIn(Arrays.asList(LawCaseStatus.ELIMINATE.getCode(), LawCaseStatus.SQUARE.getCode()));
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setBatchNo(StringUtils.EMPTY);
        updateLawCaseInfo.setCompanyCode(StringUtils.EMPTY);
        updateLawCaseInfo.setCompanyShortName(StringUtils.EMPTY);
        updateLawCaseInfo.setCaseStatus(LawCaseStatus.SQUARE.getCode());
        updateLawCaseInfo.setUpdatedBy(Constants.SYSTEM);
        int row = lawCaseInfoDAO.updateByExampleSelective(updateLawCaseInfo, updateLawCaseInfoExample);
        log.debug("pay off case,caseId:{},row:{}", caseIdList, row);
        // 更新批次
        toBeEntrustList.forEach(lawCaseInfo -> {
            String batchNo = lawCaseInfo.getBatchNo();
            LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
            if (lawBatchInfo != null && LawBatchStatus.TO_BE_ENTRUST.getCode().equals(lawBatchInfo.getBatchStatus())) {
                LawBatchCountBO lawBatchCountBO = lawCaseInfoDAO.countBatchByBatchNoAndCaseStatus(batchNo, LawCaseStatus.TO_BE_ENTRUST.getCode());
                LawBatchInfoExample updateLawBatchInfoExample = new LawBatchInfoExample();
                updateLawBatchInfoExample.createCriteria()
                        .andIdEqualTo(lawBatchInfo.getId())
                        .andBatchStatusEqualTo(LawBatchStatus.TO_BE_ENTRUST.getCode());
                LawBatchInfo updateLawBatchInfo = new LawBatchInfo();
                updateLawBatchInfo.setCustomerCount(lawBatchCountBO.getUidCount());
                updateLawBatchInfo.setCaseCount(lawBatchCountBO.getCaseCount());
                updateLawBatchInfo.setTotalUnpaidPrincipal(lawBatchCountBO.getLftRepPrcSum());
                updateLawBatchInfo.setUpdatedBy(Constants.SYSTEM);
                int batchRow = lawBatchInfoDAO.updateByExampleSelective(updateLawBatchInfo, updateLawBatchInfoExample);
                log.debug("pay off case,batchNo:{},row:{}", batchNo, batchRow);
            }
        });
    }

    /**
     * 还款流水
     *
     * @param req req
     * @return PageResp<LawRepaymentRecordResp> repayment record list
     */
    public PageResp<LawRepaymentRecordResp> getRepaymentRecordList(LawCasePageReq req) {
        String orderNo = req.getOrderNo();
        // 案件权限check
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        lawCaseAuthManager.checkCaseDataAuth(lawCaseInfo.getCompanyCode());
        RepaymentRecordExample example = new RepaymentRecordExample();
        RepaymentRecordExample.Criteria criteria = example.createCriteria();
        String batchNo = lawCaseInfo.getBatchNo();
        if (StringUtils.isNotBlank(batchNo)) {
            criteria.andBatchNoEqualTo(batchNo);
        }
        criteria.andOrderNoEqualTo(lawCaseInfo.getOrderNo());
        criteria.andDeleteFlagEqualTo(CommonFlag.NO.getCode());
        example.setOrderByClause("id desc");
        try (Page<ConsultRepayment> page = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            List<RepaymentRecord> repaymentRecords = repaymentRecordDAO.selectByExample(example);
            if (CollectionUtils.isEmpty(repaymentRecords)) {
                return PageResp.empty();
            }
            List<LawRepaymentRecordResp> list = repaymentRecords.stream().map(repaymentRecordConverter::repaymentRecord2LawRepaymentRecordResp).collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPages(), list);
        }
    }

    /**
     * 协商还款
     *
     * @param req req
     * @return ConsultRepaymentResp consult repayment list
     */
    public ConsultRepaymentResp getConsultRepaymentList(LawCaseReq req) {
        String orderNo = req.getOrderNo();
        // 案件权限check
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        lawCaseAuthManager.checkCaseDataAuth(lawCaseInfo.getCompanyCode());
        ConsultRepayment consultRepayment = this.getCaseConsultRepayment(lawCaseInfo);
        if (consultRepayment == null) {
            return null;
        }
        ConsultRepaymentDetailExample consultRepaymentDetailExample = new ConsultRepaymentDetailExample();
        consultRepaymentDetailExample.createCriteria().andConsultRepaymentIdEqualTo(consultRepayment.getId());
        List<ConsultRepaymentDetail> consultRepaymentDetailList = consultRepaymentDetailDAO.selectByExample(consultRepaymentDetailExample);
        List<ConsultRepaymentDetailResp> stageInfos = consultRepaymentConverter.toConsultRepaymentDetailResp(consultRepaymentDetailList);
        ConsultRepaymentResp consultRepaymentResp = consultRepaymentConverter.toCaseConsultDetailResp(consultRepayment);
        consultRepaymentResp.setStageInfos(stageInfos);
        return consultRepaymentResp;
    }

    /**
     * 获取协商还款
     *
     * @param lawCaseInfo 案件
     * @return ConsultRepayment
     */
    private ConsultRepayment getCaseConsultRepayment(LawCaseInfo lawCaseInfo) {
        ConsultRepaymentExample consultRepaymentExample = new ConsultRepaymentExample();
        ConsultRepaymentExample.Criteria criteria = consultRepaymentExample.createCriteria();
        String batchNo = lawCaseInfo.getBatchNo();
        if (StringUtils.isNotBlank(batchNo)) {
            criteria.andBatchNoEqualTo(batchNo);
        }
        criteria.andOrderNoEqualTo(lawCaseInfo.getOrderNo());
        criteria.andRepayStatusIn(Arrays.asList(ConsultRepayStatusEnum.REPAYMENT_IN_PROGRESS.getCode(), ConsultRepayStatusEnum.SETTLED.getCode()));
        consultRepaymentExample.setOrderByClause("id desc");
        try (Page<ConsultRepayment> ignored = PageHelper.startPage(1, 1)) {
            List<ConsultRepayment> repaymentRecords = consultRepaymentDAO.selectByExample(consultRepaymentExample);
            if (CollectionUtils.isEmpty(repaymentRecords)) {
                return null;
            }
            return repaymentRecords.get(0);
        }
    }

    /**
     * 组装留案审批信息
     *
     * @param req               req
     * @param lawLeaveCountResp 留案统计
     * @param lawCaseInfoList   案件信息
     * @param orderNoList       orderNoList
     * @return LawCaseLeaveApprovalBO
     */
    private LawCaseLeaveApprovalBO assembleLawCaseLeaveApprovalBo(LawCaseLeaveReq req, LawLeaveCountResp lawLeaveCountResp,
                                                                  List<LawCaseInfo> lawCaseInfoList, List<String> orderNoList) {
        String reason = req.getReason();
        LawCaseLeaveApprovalBO data = new LawCaseLeaveApprovalBO();
        data.setBatchNo(lawLeaveCountResp.getBatchNo());
        data.setCustomerCount(lawLeaveCountResp.getUidCount());
        data.setCaseCount(lawLeaveCountResp.getCaseCount());
        data.setTotalUnpaidPrincipal(String.valueOf(lawLeaveCountResp.getLftRepPrcSum()));
        Date entrustDate = req.getEntrustDate();
        data.setEntrustDurationDesc(OldDateUtil.format(entrustDate, OldDateUtil.YMD2));
        data.setReason(reason);
        data.setCases(this.assembleLeaveCaseInfo(lawCaseInfoList));
        data.setOrderNos(orderNoList);
        data.setEntrustEndDate(entrustDate);
        return data;
    }

    /**
     * 组装留案信息
     *
     * @param lawCaseInfoList lawCaseInfoList
     * @return List<LawLeaveCaseInfoBO>
     */
    private List<LawLeaveCaseInfoBO> assembleLeaveCaseInfo(List<LawCaseInfo> lawCaseInfoList) {
        List<LawLeaveCaseInfoBO> lawLeaveCaseInfoBOList = new ArrayList<>();
        lawCaseInfoList.stream()
                .collect(Collectors.groupingBy(LawCaseInfo::getUid))
                .forEach((uid, cases) -> {
                    LawLeaveCaseInfoBO lawLeaveCaseInfoBO = new LawLeaveCaseInfoBO();
                    lawLeaveCaseInfoBO.setUid(uid);
                    LawCaseInfo lawCaseInfo = cases.get(0);
                    lawLeaveCaseInfoBO.setCusNam(lawCaseInfo.getCusNam());
                    lawLeaveCaseInfoBOList.add(lawLeaveCaseInfoBO);
                });
        return lawLeaveCaseInfoBOList;
    }

    /**
     * 案件打标
     *
     * @param req req
     */
    public void tagCase(LawCaseTagReq req) {
        String orderNo = req.getOrderNo();
        String tagType = req.getTagType();
        // 校验打标类型
        TagTypeEnum tagTypeEnum = INameConvertEnumUtils.convertToEnum(TagTypeEnum.class, tagType);
        if (tagTypeEnum == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "该标签类型不支持，请勿操作！");
        }
        // 查询公司Code
        String companyCode = lawCaseInfoDAO.selectCompanyCodeByOrderNo(orderNo);
        // 打标
        String errorMsg = tagService.tagCase(orderNo, companyCode, tagTypeEnum);
        // 页面报错
        if (StringUtils.isNotBlank(errorMsg)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), errorMsg);
        }
    }

    /**
     * 全部案件池-案件批量打标统计
     *
     * @param lawCaseInfoExample 案件查询条件
     * @return LawCaseTagCountResp
     */
    public LawCaseTagCountResp caseManualTagCount(LawCaseInfoExample lawCaseInfoExample) {
        List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        return this.caseManualTagCheckAndCount(lawCaseInfoList);
    }

    /**
     * 全部案件池-案件批量打标
     *
     * @param lawCaseInfoExample 案件查询条件
     */
    public void caseManualTag(LawCaseBatchTagReq req, LawCaseInfoExample lawCaseInfoExample) {
        List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        // 校验
        this.caseManualTagCheckAndCount(lawCaseInfoList);
        // 打标类型
        String tagType = req.getTagType();
        // 校验打标类型
        TagTypeEnum tagTypeEnum = INameConvertEnumUtils.convertToEnum(TagTypeEnum.class, tagType);
        if (tagTypeEnum == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "该标签类型不支持，请勿操作！");
        }
        // 获取操作人
        SysUserBO sysUserBO = UserContext.get();
        // 默认系统
        String operator = sysUserBO == null ? Constants.SYSTEM : sysUserBO.getRealName();
        // 订单
        List<String> orderNoList = lawCaseInfoList.stream().map(LawCaseInfo::getOrderNo).collect(Collectors.toList());
        // 批次号
        String batchNo = lawCaseInfoList.get(0).getBatchNo();
        // 打标
        tagService.tryTagBatchWhenManual(batchNo, orderNoList, tagTypeEnum, operator);
    }

    /**
     * 全部案件池-案件批量打标校验
     *
     * @param lawCaseInfoList 案件
     * @return LawCaseTagCountResp
     */
    private LawCaseTagCountResp caseManualTagCheckAndCount(List<LawCaseInfo> lawCaseInfoList) {
        // 所选案件为空
        if (CollectionUtils.isEmpty(lawCaseInfoList)) {
            throw new CjjClientException(ResponseCode.CASE_EMPTY_ERROR.getCode(), ResponseCode.CASE_EMPTY_ERROR.getMsg());
        }
        // 统计数据
        Set<String> companyCodeSet = new HashSet<>();
        Set<String> batchNoSet = new HashSet<>();
        Set<String> uidSet = new HashSet<>();
        BigDecimal lftReqPrcTotal = new BigDecimal("0");
        for (LawCaseInfo lawCaseInfo : lawCaseInfoList) {
            String batchNo = lawCaseInfo.getBatchNo();
            if (StringUtils.isNotBlank(batchNo)) {
                batchNoSet.add(batchNo);
                // 一次操作中所选案件需为同一批次案件，校验失败提示“所选案件需属于同一批次！”
                if (batchNoSet.size() > 1) {
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件需属于同一批次！");
                }
            }
            String companyCode = lawCaseInfo.getCompanyCode();
            if (StringUtils.isNotBlank(companyCode)) {
                companyCodeSet.add(companyCode);
                // 一次操作中所选案件需属于同一家法诉公司，校验失败提示“所选案件包含多家法诉公司，请按法诉公司的维度分批操作！”
                if (companyCodeSet.size() > 1) {
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件包含多家法诉公司，请按法诉公司的维度分批操作！");
                }
            }
            // 必须打标失败，才可以重新打标
            if (!TagStatus.FAIL.getCode().equals(lawCaseInfo.getTagStatus())) {
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "请选择打标失败的案件！");
            }
            BigDecimal lftReqPrc = lawCaseInfo.getLftRepPrc();
            if (lftReqPrc != null) {
                lftReqPrcTotal = lftReqPrcTotal.add(lftReqPrc);
            }
            String uid = lawCaseInfo.getUid();
            uidSet.add(uid);
        }
        LawCaseTagCountResp lawCaseTagCountResp = new LawCaseTagCountResp();
        lawCaseTagCountResp.setUidCount((long) uidSet.size());
        lawCaseTagCountResp.setCaseCount((long) lawCaseInfoList.size());
        lawCaseTagCountResp.setLftRepPrcSum(lftReqPrcTotal.doubleValue());
        // 回收后，案件上批次、公司均已清空
        if (CollectionUtils.isNotEmpty(companyCodeSet)) {
            String companyCode = companyCodeSet.iterator().next();
            lawCaseTagCountResp.setCompanyFullName(companyService.getCompanyFullName(companyCode));
        }
        return lawCaseTagCountResp;
    }

    /**
     * 全部案件池-案件批量发短信统计
     *
     * @param lawCaseInfoExample 案件查询条件
     * @return LawCaseSmsCountResp
     */
    public LawCaseSmsCountResp caseManualSmsCount(LawCaseInfoExample lawCaseInfoExample) {
        List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        return this.caseManualSmsCheckAndCount(lawCaseInfoList);
    }

    /**
     * 全部案件池-案件批量发短信
     *
     * @param lawCaseInfoExample 案件查询条件
     */
    public void caseManualSms(LawCaseInfoExample lawCaseInfoExample) {
        // 查询所有数据
        List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        // 校验
        LawCaseSmsCountResp lawCaseSmsCountResp = this.caseManualSmsCheckAndCount(lawCaseInfoList);
        String batchNo = lawCaseSmsCountResp.getBatchNo();
        // 加锁
        String key = RedisLockKey.LAW_CASE_MANUAL_SMS.getCode() + batchNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.debug("tryLock fail,batchNo:{}", batchNo);
            throw new CjjClientException(ResponseCode.REPEAT_ERROR.getCode(), ResponseCode.REPEAT_ERROR.getMsg());
        }
        try {
            // 发送短信
            lawSmsService.sendCaseSms(batchNo, lawCaseInfoList);
        } catch (CjjClientException e) {
            log.warn("warn,batchNo:{}", batchNo, e);
        } catch (Exception e) {
            log.error("error,batchNo:{}", batchNo, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 全部案件池-案件批量发短信校验
     *
     * @param lawCaseInfoList 案件
     * @return LawCaseSmsCountResp
     */
    private LawCaseSmsCountResp caseManualSmsCheckAndCount(List<LawCaseInfo> lawCaseInfoList) {
        // 所选案件为空
        if (CollectionUtils.isEmpty(lawCaseInfoList)) {
            throw new CjjClientException(ResponseCode.CASE_EMPTY_ERROR.getCode(), ResponseCode.CASE_EMPTY_ERROR.getMsg());
        }
        // 统计数据
        String caseStatus = lawCaseInfoList.get(0).getCaseStatus();
        Set<String> batchNoSet = new HashSet<>();
        Set<String> subMaiList = new HashSet<>();
        BigDecimal lftReqPrcTotal = new BigDecimal("0");
        Set<String> uidSet = new HashSet<>();
        // 一次操作中所选案件需为待发送债转短信或待发送回购短信
        if (!LawCaseStatus.TO_SEND_TRANSFER_MSG.getCode().equals(caseStatus) && !LawCaseStatus.TO_SEND_BUY_BACK_MSG.getCode().equals(caseStatus)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件状态需属于待发送债转短信或待发送回购短信！");
        }
        for (LawCaseInfo lawCaseInfo : lawCaseInfoList) {
            // 一次操作中所选案件需属于同一案件状态
            if (!caseStatus.equals(lawCaseInfo.getCaseStatus())) {
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件需属于同一个状态（待发送债转短信或待发送回购短信）！");
            }
            String batchNo = lawCaseInfo.getBatchNo();
            if (StringUtils.isNotBlank(batchNo)) {
                batchNoSet.add(batchNo);
                // 一次操作中所选案件需为同一批次案件，校验失败提示“所选案件需属于同一批次！”
                if (batchNoSet.size() > 1) {
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件需属于同一批次！");
                }
            }
            String subMai = lawCaseInfo.getSubMai();
            if (StringUtils.isNotBlank(subMai)) {
                subMaiList.add(subMai);
                // 所选案件需属于同一个“债权主体”
                if (subMaiList.size() > 1) {
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件需属于同一个“债权主体”！");
                }
            }
            BigDecimal lftReqPrc = lawCaseInfo.getLftRepPrc();
            if (lftReqPrc != null) {
                lftReqPrcTotal = lftReqPrcTotal.add(lftReqPrc);
            }
            String uid = lawCaseInfo.getUid();
            uidSet.add(uid);
        }
        // 一次操作中所选案件需为批次下案件，校验失败提示“所选案件需属于批次！”
        if (CollectionUtils.isEmpty(batchNoSet)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件需属于批次！");
        }
        // 一次操作中所选案件必有债权主体，校验失败提示“所选案件债权主体信息缺失！”
        if (CollectionUtils.isEmpty(subMaiList)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "所选案件债权主体信息缺失！");
        }
        // 批次号
        String batchNo = batchNoSet.iterator().next();
        // 组装返回
        LawCaseSmsCountResp lawCaseSmsCountResp = new LawCaseSmsCountResp();
        lawCaseSmsCountResp.setBatchNo(batchNo);
        // 债转主体
        String transferSubjectCode = subMaiList.iterator().next();
        lawCaseSmsCountResp.setTransferSubject(transferSubjectCode);
        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(transferSubjectCode);
        lawCaseSmsCountResp.setTransferSubjectDesc(transferSubjectDesc);
        // 统计值
        lawCaseSmsCountResp.setUidCount((long) uidSet.size());
        lawCaseSmsCountResp.setCaseCount((long) lawCaseInfoList.size());
        lawCaseSmsCountResp.setLftRepPrcSum(lftReqPrcTotal.doubleValue());
        lawCaseSmsCountResp.setCaseStatus(caseStatus);
        lawCaseSmsCountResp.setCaseStatusDesc(LawCaseStatus.getDescByCode(caseStatus));
        // 短信模板
        List<SmsTemplateVO> smsTemplateList = lawSmsService.getSmsTemplateByTransferSubjectAndStatus(new ArrayList<>(subMaiList), caseStatus);
        if (CollectionUtils.isEmpty(smsTemplateList)) {
            throw new CjjClientException(ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getCode(), ResponseCode.SMS_TEMPLATE_EMPTY_ERROR.getMsg());
        }
        lawCaseSmsCountResp.setSmsTemplates(smsTemplateList);
        return lawCaseSmsCountResp;
    }

}
