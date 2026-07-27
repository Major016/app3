package cn.caijiajia.themis.application.service.law;

import cn.caijiajia.aresplus.dto.enums.ApplyCategory;
import cn.caijiajia.aresplus.dto.enums.ApplyStatus;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.converter.law.ConsultRepaymentConverter;
import cn.caijiajia.themis.application.feginClient.FeignClientWrapper;
import cn.caijiajia.themis.application.manager.system.OperationLogManger;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.EasyExcelUtil;
import cn.caijiajia.themis.application.utils.NewDateUtil;
import cn.caijiajia.themis.application.utils.OldDateUtil;
import cn.caijiajia.themis.application.utils.StringConvertUtil;
import cn.caijiajia.themis.domain.config.ThemisCaseConfig;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.law.ConsultRepaymentApprovalBO;
import cn.caijiajia.themis.domain.law.ConsultRepaymentExportBO;
import cn.caijiajia.themis.domain.law.ConsultRepaymentRealTimeDebtInfoBO;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.law.ConsultLoanInfoQueryReq;
import cn.caijiajia.themis.dto.req.law.ConsultRepaymentAddReq;
import cn.caijiajia.themis.dto.req.law.ConsultRepaymentDetailUpdateReq;
import cn.caijiajia.themis.dto.req.law.ConsultRepaymentPageReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.ConsultRepaymentAutoCalculateResp;
import cn.caijiajia.themis.dto.resp.law.ConsultRepaymentDetailResp;
import cn.caijiajia.themis.dto.resp.law.ConsultRepaymentPageResp;
import cn.caijiajia.themis.dto.resp.law.ConsultRepaymentResp;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.ConsultRepaymentDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.ConsultRepaymentDetailDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.RepaymentRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;


/**
 * The type Consult repayment service.
 *
 * @author andone1024
 */
@Slf4j
@Service
public class ConsultRepaymentService {
    @Resource
    private ConsultRepaymentDAO consultRepaymentDAO;
    @Resource
    private ConsultRepaymentDetailDAO consultRepaymentDetailDAO;
    @Resource
    private ConsultRepaymentConverter converter;
    @Resource
    private FeignClientWrapper feignClientWrapper;
    @Resource
    private Configs configs;
    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;
    @Resource
    private ApplicationContext applicationContext;
    @Resource
    private RepaymentRecordDAO repaymentRecordDAO;
    @Resource
    private SysRoleDataAuthManger userRoleDataAuthManger;
    @Resource
    private OperationLogManger operationLogManger;


    /**
     * List page resp.
     *
     * @param req the req
     * @return the page resp
     */
    public PageResp<ConsultRepaymentPageResp> list(ConsultRepaymentPageReq req) {
        ConsultRepaymentExample example = new ConsultRepaymentExample();
        ConsultRepaymentExample.Criteria criteria = example.createCriteria();
        this.buildListQueryExample(req, criteria);
        // 排序
        example.setOrderByClause("created_at desc");
        Page<ConsultRepayment> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<ConsultRepayment> consultRepayments = consultRepaymentDAO.selectByExample(example);
        if (CollectionUtils.isEmpty(consultRepayments)) {
            return PageResp.empty();
        }
        List<ConsultRepaymentPageResp> pageDate = consultRepayments.stream().map(converter::toConsultRepaymentPageResp).collect(Collectors.toList());
        return PageResp.of(page.getTotal(), page.getPages(), pageDate);
    }

    /**
     * 构建列表查询条件
     *
     * @param req      the req
     * @param criteria criteria
     */
    private void buildListQueryExample(ConsultRepaymentPageReq req, ConsultRepaymentExample.Criteria criteria) {
        SysUserBO userBO = UserContext.get();

        //数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            criteria.andCreatedByEqualTo(userBO.getRealName());
        }
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }

        if (StringUtils.isNotBlank(req.getBatchNo())) {
            criteria.andBatchNoEqualTo(req.getBatchNo());
        }
        if (StringUtils.isNotBlank(req.getOrderNo())) {
            criteria.andOrderNoEqualTo(req.getOrderNo());
        }
        if (StringUtils.isNotBlank(req.getUid())) {
            criteria.andUidEqualTo(req.getUid());
        }

        if (Objects.nonNull(req.getConsultDateBegin())) {
            criteria.andConsultDateGreaterThanOrEqualTo(req.getConsultDateBegin());
        }
        if (Objects.nonNull(req.getConsultDateEnd())) {
            criteria.andConsultDateLessThanOrEqualTo(req.getConsultDateEnd());
        }

        if (Objects.nonNull(req.getCreatedAtBegin())) {
            criteria.andCreatedAtGreaterThanOrEqualTo(req.getCreatedAtBegin());
        }
        if (Objects.nonNull(req.getCreatedAtEnd())) {
            criteria.andCreatedAtLessThanOrEqualTo(req.getCreatedAtEnd());
        }

        if (StringUtils.isNotBlank(req.getRepayStatus())) {
            criteria.andRepayStatusEqualTo(req.getRepayStatus());
        }
        if (StringUtils.isNotBlank(req.getCompanyShortName())) {
            criteria.andCompanyShortNameLike(StringConvertUtil.escapeAllLike_(req.getCompanyShortName()));
        }
    }


    /**
     * Detail consult repayment resp.
     *
     * @param id the id
     * @return the consult repayment resp
     */
    public ConsultRepaymentResp detail(Long id) {
        ConsultRepayment consultRepayment = consultRepaymentDAO.selectByPrimaryKey(id);
        if (consultRepayment == null) {
            throw new CjjClientException(ResponseCode.CONSULT_NOT_EXIST.getCode(), ResponseCode.CONSULT_NOT_EXIST.getMsg());
        }
        ConsultRepaymentDetailExample example = new ConsultRepaymentDetailExample();
        ConsultRepaymentDetailExample.Criteria criteria = example.createCriteria();
        criteria.andConsultRepaymentIdEqualTo(id);
        List<ConsultRepaymentDetail> consultRepaymentDetails = consultRepaymentDetailDAO.selectByExample(example);
        ConsultRepaymentResp consultRepaymentDetailResp = converter.toCaseConsultDetailResp(consultRepayment);
        List<ConsultRepaymentDetailResp> stageInfos = consultRepaymentDetails.stream().map(converter::toConsultRepaymentDetailResp).collect(Collectors.toList());
        consultRepaymentDetailResp.setStageInfos(stageInfos);
        return consultRepaymentDetailResp;
    }

    /**
     * Edit.
     *
     * @param req the req
     */
    public void edit(ConsultRepaymentDetailUpdateReq req) {
        ConsultRepayment consultRepayment = getConsultRepaymentAfterCheck(req);
        updateConsultRepaymentDetail(req);
        updateConsultRepayment(req, consultRepayment);
    }

    /**
     * Update consult repayment.
     * @param req req
     * @param consultRepayment consultRepayment
     */
    private void updateConsultRepayment(ConsultRepaymentDetailUpdateReq req, ConsultRepayment consultRepayment) {
        ConsultRepaymentDetailExample example = new ConsultRepaymentDetailExample();
        ConsultRepaymentDetailExample.Criteria criteria = example.createCriteria();
        criteria.andConsultRepaymentIdEqualTo(req.getId());
        criteria.andRepayStatusEqualTo(ConsultRepayStatusEnum.REPAID.getCode());
        int settledCount = consultRepaymentDetailDAO.countByExample(example);

        ConsultRepayment updateConsultRepayment = new ConsultRepayment();
        updateConsultRepayment.setId(req.getId());
        updateConsultRepayment.setUpdatedBy(UserContext.get().getRealName());
        updateConsultRepayment.setRepayStatus(settledCount == consultRepayment.getConsultTotalPeriods() ? ConsultRepayStatusEnum.SETTLED.getCode() : ConsultRepayStatusEnum.REPAYMENT_IN_PROGRESS.getCode());
        consultRepaymentDAO.updateByPrimaryKeySelective(updateConsultRepayment);
    }

    /**
     * Update consult repayment detail.
     *
     * @param req the req
     */
    private void updateConsultRepaymentDetail(ConsultRepaymentDetailUpdateReq req) {
        //4、更新
        List<ConsultRepaymentDetail> details = req.getStageInfos().stream().map(stageInfo -> {
            ConsultRepaymentDetail updateRecord = new ConsultRepaymentDetail();
            updateRecord.setId(stageInfo.getDetailId());
            updateRecord.setRepayStatus(stageInfo.getRepayStatus());
            updateRecord.setRepayNo(stageInfo.getRepayNo());
            return updateRecord;
        }).collect(Collectors.toList());

        consultRepaymentDetailDAO.batchUpdateByPrimaryKeySelective(details);
    }

    /**
     * Gets consult repayment after check.
     *
     * @param req the req
     * @return the consult repayment after check
     */
    private ConsultRepayment getConsultRepaymentAfterCheck(ConsultRepaymentDetailUpdateReq req) {
        //已结清状态下流水号必填
        ConsultRepaymentDetailUpdateReq.StageInfo stageInfo = req.getStageInfos().stream().filter(stage -> ConsultRepayStatusEnum.REPAID.getCode().equals(stage.getRepayStatus()) && StringUtils.isBlank(stage.getRepayNo())).findAny().orElse(null);
        if (stageInfo != null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "第" + stageInfo.getConsultPeriods() + "期，【已还款】状态时流水号必填");
        }

        // 1、协商记录存在性，是否已审核通过
        ConsultRepayment consultRepayment = consultRepaymentDAO.selectByPrimaryKey(req.getId());
        log.info("consultRepayment:{}", JSON.toJSONString(consultRepayment));
        if (consultRepayment == null) {
            throw new CjjClientException(ResponseCode.CONSULT_NOT_EXIST.getCode(), ResponseCode.CONSULT_NOT_EXIST.getMsg());
        }
        if (ConsultRepayStatusEnum.UNDER_APPROVAL.getCode().equals(consultRepayment.getRepayStatus()) || ConsultRepayStatusEnum.APPROVAL_REJECTION.getCode().equals(consultRepayment.getRepayStatus())) {
            throw new CjjClientException(ResponseCode.NOT_REPAYMENT_IN_PROGRESS.getCode(), ResponseCode.NOT_REPAYMENT_IN_PROGRESS.getMsg());
        }
        //2、流水存在,并且核对，还款流水订单号需和当前协商案件订单相同
        List<String> repayNos = req.getStageInfos().stream().map(ConsultRepaymentDetailUpdateReq.StageInfo::getRepayNo).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(repayNos)){
            checkRepaymentRecord(consultRepayment.getOrderNo(), repayNos);
        }

        return consultRepayment;
    }


    /**
     * Check repayment record.
     *
     * @param orderNo  the order no
     * @param repayNos the repay nos
     */
    private void checkRepaymentRecord(String orderNo, List<String> repayNos) {
        RepaymentRecordExample example = new RepaymentRecordExample();
        RepaymentRecordExample.Criteria criteria = example.createCriteria();
        criteria.andRepayNoIn(repayNos);
        List<RepaymentRecord> repaymentRecordList = repaymentRecordDAO.selectByExample(example);
        if (CollectionUtils.isEmpty(repaymentRecordList)) {
            throw new CjjClientException(ResponseCode.REPAY_NOS_NOT_INCORRECT.getCode(), ResponseCode.REPAY_NOS_NOT_INCORRECT.getMsg());
        }
        RepaymentRecord repaymentRecord = repaymentRecordList.stream().filter(repayment -> !orderNo.equals(repayment.getOrderNo()) || !RepaymentRecordStatusEnum.VERIFIED_SUCCESS.getCode().equals(repayment.getStatus())).findAny().orElse(null);
        if (repaymentRecord != null) {
            throw new CjjClientException(ResponseCode.REPAY_NOS_NOT_INCORRECT.getCode(), ResponseCode.REPAY_NOS_NOT_INCORRECT.getMsg());
        }
    }


    /**
     * Add.
     *
     * @param req the req
     */
    public void add(ConsultRepaymentAddReq req) {
        //1、参数校验
        LawCaseInfo lawCaseInfo = checkParam(req);

        //2、实时欠款信息查询同时校验页面计算金额字段准确性 校验减免金额、协商还款金额占本金比例是否正确
        ConsultRepaymentRealTimeDebtInfoBO calculatedValue = getCalculatedValueAndCheck(req.getOrderNo(), req.getConsultTotalAmt(), req.getExemptionAmt(), req.getConsultAmtProportion());

        // 3、创建审批工单
        ApprovalResultResp approvalResp = createAndAutoApproval(req, lawCaseInfo);
        if (approvalResp == null || StringUtils.isBlank(approvalResp.getApplyNo())) {
            throw new CjjClientException(ResponseCode.CREATE_AND_AUTO_APPROVAL_ERROR.getCode(), ResponseCode.CREATE_AND_AUTO_APPROVAL_ERROR.getMsg());
        }
        ConsultRepayStatusEnum approvalStatus = Objects.nonNull(approvalResp.getApplyCategory()) && ApplyStatus.PASS.name().equals(approvalResp.getApplyStatus()) ? ConsultRepayStatusEnum.REPAYMENT_IN_PROGRESS : ConsultRepayStatusEnum.UNDER_APPROVAL;
        // 4、落地
        Long consultRepaymentId = this.saveConsultRepayment(req, lawCaseInfo, approvalResp.getApplyNo(), calculatedValue, approvalStatus);
        this.saveConsultRepaymentDetail(req, approvalStatus, consultRepaymentId);

    }

    /**
     * createAndAutoApproval
     * @param req req
     * @param lawCaseInfo lawCaseInfo
     * @return ApprovalResultResp
     */
    private ApprovalResultResp createAndAutoApproval(ConsultRepaymentAddReq req, LawCaseInfo lawCaseInfo) {
        ConsultRepaymentApprovalBO data = new ConsultRepaymentApprovalBO();
        data.setBatchNo(lawCaseInfo.getBatchNo());
        data.setOrderNo(lawCaseInfo.getOrderNo());
        data.setCusName(lawCaseInfo.getCusNam());
        data.setUid(lawCaseInfo.getUid());
        data.setConsultTotalAmt(req.getConsultTotalAmt());
        data.setExemptionAmt(req.getExemptionAmt());
        data.setConsultAmtProportion(req.getConsultAmtProportion());
        data.setConsultDate(req.getConsultDate());
        data.setConsultPeriods(req.getConsultPeriods());
        data.setFirstRepayDate(req.getFirstRepayDate());
        List<ConsultRepaymentApprovalBO.StageInfo> stageInfos = req.getStageInfos().stream().map(stage -> {
            ConsultRepaymentApprovalBO.StageInfo stageInfo = new ConsultRepaymentApprovalBO.StageInfo();
            stageInfo.setConsultPeriods(stage.getConsultPeriods());
            stageInfo.setConsultRepayDate(stage.getConsultRepayDate());
            stageInfo.setConsultAmt(stage.getConsultAmt());
            return stageInfo;
        }).collect(Collectors.toList());
        data.setStageInfos(stageInfos);

        String applyCategory = req.getConsultAmtProportion().compareTo(new BigDecimal(configs.getConsultAmtProportionLimit())) >= 0 ? ApplyCategory.LAW_CONSULT_REPAYMENT_SINGLE.name() : ApplyCategory.LAW_CONSULT_REPAYMENT_TWO.name();
        return feignClientWrapper.createAndAutoApproval(applyCategory, data);
    }

    /**
     * 1）还款计划的期数与协商还款期数一致
     * <p>
     * 2）首期还款日与第一期的应还日期一致
     * <p>
     * 3）还款计划越大期数的协商还款日需大于期数小的协商还款日
     * <p>
     * 4）还款计划所有应还金额之和等于协商还款金额
     * <p>
     * 5）当案件已存在协商还款时，提示“该案件已添加协商还款，请至协商还款菜单查看”
     */
    private LawCaseInfo checkParam(ConsultRepaymentAddReq req) {
        if (CollectionUtils.isEmpty(req.getStageInfos())) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
        //1、是否已存在协商记录,快速失败
        List<ConsultRepayment> consultRepayments = consultRepaymentDAO.selectByOrderNo(req.getOrderNo());
        if (CollectionUtils.isNotEmpty(consultRepayments) && !ConsultRepayStatusEnum.APPROVAL_REJECTION.getCode().equals(consultRepayments.get(0).getRepayStatus())) {
            throw new CjjClientException(ResponseCode.CONSULT_EXIST.getCode(), ResponseCode.CONSULT_EXIST.getMsg());
        }
        //2、案件是否存在、状态是否是委案中
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(req.getOrderNo());
        if (lawCaseInfo == null || !LawCaseStatus.ENTRUSTED.getCode().equals(lawCaseInfo.getCaseStatus())) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXIST_OR_STATUS_ERROR.getCode(), ResponseCode.CASE_NOT_EXIST_OR_STATUS_ERROR.getMsg());
        }

        //3、还款计划的期数与协商还款期数一致
        if (req.getConsultPeriods()>60||req.getConsultPeriods() != req.getStageInfos().size()) {
            throw new CjjClientException(ResponseCode.CONSULT_PERIODS_ERROR.getCode(), ResponseCode.CONSULT_PERIODS_ERROR.getMsg());
        }

        //4、首期还款日与第一期的应还日期一致
        ConsultRepaymentAddReq.StageInfo stageInfo = req.getStageInfos().stream().filter(stage -> stage.getConsultPeriods() == 1).findFirst().orElse(null);
        if (stageInfo == null || stageInfo.getConsultRepayDate().compareTo(req.getFirstRepayDate()) != 0) {
            throw new CjjClientException(ResponseCode.FIRST_REPAY_DATE_ERROR.getCode(), ResponseCode.FIRST_REPAY_DATE_ERROR.getMsg());
        }
        //5、首期还款日 - 当前日期 ≤ 30（confplus配置）
        if (NewDateUtil.dateDiff(req.getFirstRepayDate(), new Date()) > configs.getConsultFirstPayDateNumLimit()) {
            throw new CjjClientException(ResponseCode.FIRST_REPAY_DATE_LIMIT.getCode(), ResponseCode.FIRST_REPAY_DATE_LIMIT.getMsg());
        }

        //6、还款计划越大期数的协商还款日需大于期数小的协商还款日
        List<ConsultRepaymentAddReq.StageInfo> sortedStageInfos = req.getStageInfos().stream().sorted(Comparator.comparing(ConsultRepaymentAddReq.StageInfo::getConsultPeriods)).collect(Collectors.toList());
        for (int i = 0; i < sortedStageInfos.size() - 1; i++) {
            if (sortedStageInfos.get(i).getConsultRepayDate().compareTo(sortedStageInfos.get(i + 1).getConsultRepayDate()) >= 0) {
                throw new CjjClientException(ResponseCode.CONSULT_REPAY_DATE_ERROR.getCode(), ResponseCode.CONSULT_REPAY_DATE_ERROR.getMsg());
            }
        }
        //分期总金额是否与协商总金额一致
        BigDecimal totalStageAmt = req.getStageInfos().stream().map(ConsultRepaymentAddReq.StageInfo::getConsultAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (req.getConsultTotalAmt().compareTo(totalStageAmt) != 0) {
            throw new CjjClientException(ResponseCode.STATE_AMT_NOT_EQUALS_CONSULT_AMT.getCode(), ResponseCode.STATE_AMT_NOT_EQUALS_CONSULT_AMT.getMsg());
        }
        return lawCaseInfo;
    }

    /**
     * 保存还款计划明细
     * @param req req
     * @param approvalStatus lawCaseInfo
     * @param consultRepaymentId consultRepaymentId
     * @return
     */
    private void saveConsultRepaymentDetail(ConsultRepaymentAddReq req, ConsultRepayStatusEnum approvalStatus, Long consultRepaymentId) {
        List<ConsultRepaymentDetail> consultRepaymentDetails = req.getStageInfos().stream().map(stage -> {
            ConsultRepaymentDetail consultRepaymentDetail = new ConsultRepaymentDetail();
            consultRepaymentDetail.setConsultRepaymentId(consultRepaymentId);
            consultRepaymentDetail.setOrderNo(req.getOrderNo());
            consultRepaymentDetail.setConsultPeriods(stage.getConsultPeriods());
            consultRepaymentDetail.setConsultAmt(stage.getConsultAmt());
            consultRepaymentDetail.setConsultRepayDate(stage.getConsultRepayDate());
            consultRepaymentDetail.setRepayStatus(approvalStatus.getCode());
            return consultRepaymentDetail;
        }).collect(Collectors.toList());
        consultRepaymentDetailDAO.batchInsertSelective(consultRepaymentDetails);
    }


    /**
     * 保存还款计划
     * @param req req
     * @param lawCaseInfo lawCaseInfo
     * @param approvalNo approvalNo
     * @param calculatedValue calculatedValue
     * @param approvalStatus approvalStatus
     * @return Long
     */
    private Long saveConsultRepayment(ConsultRepaymentAddReq req, LawCaseInfo lawCaseInfo, String approvalNo, ConsultRepaymentRealTimeDebtInfoBO calculatedValue, ConsultRepayStatusEnum approvalStatus) {
        ConsultRepayment addConsultRepayment = new ConsultRepayment();
        addConsultRepayment.setApprovalNo(approvalNo);
        addConsultRepayment.setBatchNo(lawCaseInfo.getBatchNo());
        addConsultRepayment.setCompanyCode(lawCaseInfo.getCompanyCode());
        addConsultRepayment.setCompanyShortName(lawCaseInfo.getCompanyShortName());
        addConsultRepayment.setUid(lawCaseInfo.getUid());
        addConsultRepayment.setOrderNo(req.getOrderNo());
        addConsultRepayment.setTotalAmountOwed(calculatedValue.getUnpaidAmt());
        addConsultRepayment.setConsultTotalAmt(req.getConsultTotalAmt());
        addConsultRepayment.setExemptionAmt(req.getExemptionAmt());
        addConsultRepayment.setLftRepPrc(calculatedValue.getPrincipalUnpaidAmt());
        addConsultRepayment.setConsultAmtProportion(calculatedValue.getConsultAmtProportion());
        addConsultRepayment.setConsultDate(req.getConsultDate());
        addConsultRepayment.setConsultTotalPeriods(req.getConsultPeriods());
        addConsultRepayment.setFirstRepayDate(req.getFirstRepayDate());
        addConsultRepayment.setRepayStatus(approvalStatus.getCode());
        addConsultRepayment.setCreatedBy(UserContext.get().getRealName());

        consultRepaymentDAO.insertSelective(addConsultRepayment);
        return addConsultRepayment.getId();
    }

    /**
     * 校验前端上传减免金额是否与用户欠款信息查询接口返回字段值一致
     *
     * @param consultTotalAmt      协商还款金额
     * @param exemptionAmt         减免金额
     * @param consultAmtProportion 协商还款金额占本金比例
     */
    private ConsultRepaymentRealTimeDebtInfoBO getCalculatedValueAndCheck(String orderNo, BigDecimal consultTotalAmt, BigDecimal exemptionAmt, BigDecimal consultAmtProportion) {
        ConsultRepaymentRealTimeDebtInfoBO consultRepaymentRealTimeDebtInfoBO = this.autoCalculate(orderNo, consultTotalAmt);
        if (exemptionAmt.compareTo(consultRepaymentRealTimeDebtInfoBO.getExemptionAmt()) != 0 || consultAmtProportion.compareTo(consultRepaymentRealTimeDebtInfoBO.getConsultAmtProportion()) != 0) {
            throw new CjjClientException(ResponseCode.AUTO_CALCULATED_VALUE_ERROR.getCode(), ResponseCode.AUTO_CALCULATED_VALUE_ERROR.getMsg());
        }
        return consultRepaymentRealTimeDebtInfoBO;
    }


    /**
     * 计算减免金额及协商还款占未还本金比例等信息
     *
     * @param orderNo         the order no
     * @param consultTotalAmt 协商还款金额
     * @return consult repayment real time debt info bo
     */
    public ConsultRepaymentRealTimeDebtInfoBO autoCalculate(String orderNo, BigDecimal consultTotalAmt) {
        TnqBillRespFeignV2 tnqBillRespFeignV2 = feignClientWrapper.getTnqBillRespFeignV2(orderNo);
        if (tnqBillRespFeignV2 == null || CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
            throw new CjjClientException(ResponseCode.LOAN_INFO_EMPTY.getCode(), ResponseCode.LOAN_INFO_EMPTY.getMsg());
        }
        LoanInfoNewItemFeignV2 currentOrder = tnqBillRespFeignV2.getLoanList().stream().filter(loan -> orderNo.equals(loan.getBillNo())).findFirst().orElse(null);
        if (currentOrder == null) {
            throw new CjjClientException(ResponseCode.ORDER_NOT_EXIST.getCode(), ResponseCode.ORDER_NOT_EXIST.getMsg());
        }
        if (currentOrder.getUnpaidAmt() == null) {
            throw new CjjClientException(ResponseCode.UNPAID_TOTAL_AMT_NOT_EXIST.getCode(), ResponseCode.UNPAID_TOTAL_AMT_NOT_EXIST.getMsg());
        }
        //剩余未还总额，单位元，精度到分
        BigDecimal unpaidAmt = new BigDecimal(currentOrder.getUnpaidAmt()).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);

        if (consultTotalAmt.compareTo(unpaidAmt) > 0) {
            throw new CjjClientException(ResponseCode.CONSULT_AMT_OVER_UNPAID_AMT.getCode(), ResponseCode.CONSULT_AMT_OVER_UNPAID_AMT.getMsg());
        }

        //减免金额，单位元，精度到分
        BigDecimal exemptionAmt = unpaidAmt.subtract(consultTotalAmt);

        //剩余未还本金，单位分
        int totalPrincipalUnpaidAmt = currentOrder.getTermList().stream().map(LoanTermNewItemFeignV2::getBnpList).flatMap(Collection::parallelStream).filter(term -> BnpTypeEnum.PRINCIPAL.getBnpType().equals(term.getBnpType())).mapToInt(LoanBnpNewItemFeignV2::getUnpaidAmt).sum();
        if (totalPrincipalUnpaidAmt <= 0) {
            throw new CjjClientException(ResponseCode.PRINCIPAL_UNPAID_AMT_NOT_EXIST.getCode(), ResponseCode.PRINCIPAL_UNPAID_AMT_NOT_EXIST.getMsg());
        }
        //剩余未还本金,单位元，精度到分
        BigDecimal principalUnpaidAmt = new BigDecimal(totalPrincipalUnpaidAmt).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
        // 协商还款金额占未还本金比例
        BigDecimal consultAmtProportion = consultTotalAmt.divide(principalUnpaidAmt, 4, RoundingMode.HALF_UP);

        log.info("unpaidAmt:{},exemptionAmt:{},totalPrincipalUnpaidAmt:{},principalUnpaidAmt:{},consultAmtProportion:{}", unpaidAmt, exemptionAmt, totalPrincipalUnpaidAmt, principalUnpaidAmt, consultAmtProportion);

        return ConsultRepaymentRealTimeDebtInfoBO.builder().orderNo(orderNo).consultTotalAmt(consultTotalAmt).exemptionAmt(exemptionAmt).consultAmtProportion(consultAmtProportion).unpaidAmt(unpaidAmt).principalUnpaidAmt(principalUnpaidAmt).consultFirstPayDateNumLimit(configs.getConsultFirstPayDateNumLimit()).build();


    }

    /**
     * Gets loan info.
     *
     * @param req the req
     * @return the loan info
     */
    public ConsultRepaymentAutoCalculateResp getLoanInfo(ConsultLoanInfoQueryReq req) {
        ConsultRepaymentRealTimeDebtInfoBO consultRepaymentRealTimeDebtInfoBO = this.autoCalculate(req.getOrderNo(), req.getConsultTotalAmt());
        return converter.toAutoCalculateResp(consultRepaymentRealTimeDebtInfoBO);
    }

    /**
     * Consume approval result.
     *
     * @param approvalResult the approval result
     */
    public void consumeApprovalResult(ApprovalResultResp approvalResult) {
        if (StringUtils.isAnyBlank(approvalResult.getApplyNo(), approvalResult.getApplyCategory(), approvalResult.getApplyStatus())) {
            log.warn("审批结果字段缺失");
            return;
        }
        ConsultRepayment consultRepayment = consultRepaymentDAO.selectByApprovalNo(approvalResult.getApplyNo());
        if (consultRepayment == null || !ConsultRepayStatusEnum.UNDER_APPROVAL.getCode().equals(consultRepayment.getRepayStatus())) {
            log.warn("consultRepayment:{};协商还款记录不存在或状态非待审批状态", JSON.toJSONString(consultRepayment));
            return;
        }
        ConsultRepayStatusEnum repayStatus = ApplyStatus.PASS.name().equals(approvalResult.getApplyStatus()) ? ConsultRepayStatusEnum.REPAYMENT_IN_PROGRESS : ConsultRepayStatusEnum.APPROVAL_REJECTION;
        ConsultRepaymentService consultRepaymentService = applicationContext.getBean("consultRepaymentService", ConsultRepaymentService.class);
        consultRepaymentService.updateRepayStatus(consultRepayment.getId(), repayStatus);
    }

    /**
     * Update repay status.
     *
     * @param id          the id
     * @param repayStatus the repay status
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void updateRepayStatus(Long id, ConsultRepayStatusEnum repayStatus) {
        ConsultRepayment updateConsultRepayment = new ConsultRepayment();
        updateConsultRepayment.setId(id);
        updateConsultRepayment.setRepayStatus(repayStatus.getCode());
        consultRepaymentDAO.updateByPrimaryKeySelective(updateConsultRepayment);

        ConsultRepaymentDetailExample example = new ConsultRepaymentDetailExample();
        ConsultRepaymentDetailExample.Criteria criteria = example.createCriteria();
        criteria.andConsultRepaymentIdEqualTo(id);
        ConsultRepaymentDetail consultRepaymentDetail = new ConsultRepaymentDetail();
        consultRepaymentDetail.setRepayStatus(repayStatus.getCode());
        consultRepaymentDetailDAO.updateByExampleSelective(consultRepaymentDetail, example);

    }

    /**
     * 协商还款-导出
     *
     * @param response response
     * @param req      req
     */
    public void exportCsvAll(HttpServletResponse response, ConsultRepaymentPageReq req) {
        // 添加导出操作日志
        operationLogManger.addOperationLog(LogOperation.CONSULT_REPAYMENT_EXPORT);
        // 设置导出上限
        ThemisCaseConfig themisCaseConfig = configs.getThemisCaseConfig();
        req.setPageSize(themisCaseConfig.getExportLimit());
        req.setPageNum(1);
        // 查询
        ConsultRepaymentExample example = new ConsultRepaymentExample();
        ConsultRepaymentExample.Criteria criteria = example.createCriteria();
        this.buildListQueryExample(req, criteria);
        // 排除没有审批通过的
        criteria.andRepayStatusNotIn(Arrays.asList(ConsultRepayStatusEnum.APPROVAL_REJECTION.getCode(),
                ConsultRepayStatusEnum.UNDER_APPROVAL.getCode()));
        // 查询所有数据
        List<ConsultRepayment> consultRepaymentList;
        try (Page<ConsultRepayment> ignored = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            consultRepaymentList = consultRepaymentDAO.selectByExample(example);
        }
        // 文件名构建
        String fileName = "法诉-协商还款-导出-" +
                OldDateUtil.format(new Date(), OldDateUtil.YMDHMS) + "-" +
                RandomStringUtils.randomNumeric(4) +
                ExcelTypeEnum.CSV.getValue();
        if (CollectionUtils.isEmpty(consultRepaymentList)) {
            // 导出
            EasyExcelUtil.exportCsv(response, fileName, ConsultRepaymentExportBO.class, new ArrayList<>());
            return;
        }
        // 查询所有明细数据
        Map<Long, ConsultRepayment> consultRepaymentIdMap = consultRepaymentList.stream()
                .collect(Collectors.toMap(ConsultRepayment::getId, item -> item, (v1, v2) -> v2));
        Collection<Long> idList = new ArrayList<>(consultRepaymentIdMap.keySet());
        List<ConsultRepaymentDetail> consultRepaymentDetailList = consultRepaymentDetailDAO.selectSimpleByConsultRepaymentId(idList);
        // 转换
        List<ConsultRepaymentExportBO> consultRepaymentExportBOList = consultRepaymentDetailList.stream().map(consultRepaymentDetail -> {
                    Long consultRepaymentId = consultRepaymentDetail.getConsultRepaymentId();
                    // 转化协商还款数据
                    ConsultRepayment consultRepayment = consultRepaymentIdMap.get(consultRepaymentId);
                    idList.remove(consultRepaymentId);
                    ConsultRepaymentExportBO consultRepaymentExportBO = converter.consultRepayment2ConsultRepaymentExportBo(consultRepayment);
                    // 补充明细字段
                    Integer consultPeriods = consultRepaymentDetail.getConsultPeriods();
                    Date consultRepayDate = consultRepaymentDetail.getConsultRepayDate();
                    BigDecimal consultAmt = consultRepaymentDetail.getConsultAmt();
                    String repayStatus = consultRepaymentDetail.getRepayStatus();
                    String repayNo = consultRepaymentDetail.getRepayNo();
                    consultRepaymentExportBO.setConsultPeriods(consultPeriods);
                    consultRepaymentExportBO.setConsultRepayDate(consultRepayDate);
                    consultRepaymentExportBO.setConsultAmt(consultAmt);
                    consultRepaymentExportBO.setRepayStatusDesc(ConsultRepayStatusEnum.getDescByCode(repayStatus));
                    consultRepaymentExportBO.setRepayNo(repayNo);
                    return consultRepaymentExportBO;
                })
                .collect(Collectors.toList());
        // 无明细数据导
        idList.forEach(consultRepaymentId -> {
            // 转化协商还款数据
            ConsultRepayment consultRepayment = consultRepaymentIdMap.get(consultRepaymentId);
            ConsultRepaymentExportBO consultRepaymentExportBO = converter.consultRepayment2ConsultRepaymentExportBo(consultRepayment);
            consultRepaymentExportBOList.add(consultRepaymentExportBO);
        });
        // 排序
        consultRepaymentExportBOList.sort(Comparator.comparing(ConsultRepaymentExportBO::getOrderNo).thenComparing(ConsultRepaymentExportBO::getConsultPeriods, Comparator.nullsLast(Integer::compareTo)));
        // 导出
        EasyExcelUtil.exportCsv(response, fileName, ConsultRepaymentExportBO.class, consultRepaymentExportBOList);
    }

}
